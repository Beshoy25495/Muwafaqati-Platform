package com.masaratx.auth.service;

import com.masaratx.auth.dto.LoginRequest;
import com.masaratx.auth.dto.LoginResponse;
import com.masaratx.auth.dto.RefreshTokenRequest;
import com.masaratx.auth.dto.RegisterRequest;
import com.masaratx.auth.dto.RegisterResponse;
import com.masaratx.auth.security.JwtTokenProvider;
import com.masaratx.auth.service.client.UserManagementClient;
import com.masaratx.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtTokenProvider tokenProvider;
    private final PasswordEncoder passwordEncoder;
    private final UserManagementClient userManagementClient;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String REFRESH_TOKEN_PREFIX = "refresh_token:";

    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        log.info("Registering new company: {}", request.getCompanyName());

        // Create company and admin user via user-management service
        RegisterResponse response = userManagementClient.registerCompany(request);

        log.info("Company registered successfully with ID: {}", response.getCompanyId());
        return response;
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        log.info("Login attempt for username/email: {}", request.getUsernameOrEmail());

        // First, load user details to verify user exists and get password hash
        UserDetails userDetails = null;
        try {
            userDetails = userDetailsService.loadUserByUsername(request.getUsernameOrEmail());
            log.info("UserDetails loaded - Username: {}, Password hash present: {}, Authorities: {}",
                    userDetails.getUsername(),
                    userDetails.getPassword() != null && !userDetails.getPassword().isEmpty(),
                    userDetails.getAuthorities());
        } catch (Exception e) {
            log.error("Failed to load user details for username/email: {} - {}", request.getUsernameOrEmail(), e.getMessage());
            throw new BusinessException("User not found", HttpStatus.UNAUTHORIZED);
        }

        // Verify password hash format and test password manually for debugging
        String storedPasswordHash = userDetails.getPassword();
        if (storedPasswordHash != null) {
            // Trim any whitespace that might have been introduced
            storedPasswordHash = storedPasswordHash.trim();
            log.info("Stored password hash (first 30 chars): [{}], Full length: {}",
                    storedPasswordHash.length() > 30 ? storedPasswordHash.substring(0, 30) : storedPasswordHash,
                    storedPasswordHash.length());
            log.info("Expected hash from migration (first 30): $2a$10$N9qo8uLOickgx2ZMRZoMye");
            log.info("Hash matches expected format: {}", storedPasswordHash.startsWith("$2a$10$"));

            // Test password manually BEFORE authentication
            boolean passwordMatches = passwordEncoder.matches(request.getPassword(), storedPasswordHash);
            log.info("Manual password verification BEFORE authentication - Password: [{}], Matches: {}",
                    request.getPassword(), passwordMatches);

            if (!passwordMatches) {
                log.error("CRITICAL: Password does not match hash BEFORE authentication!");
                log.error("This means authentication will fail. Possible causes:");
                log.error("1. The password hash in database is incorrect for password: '{}'", request.getPassword());
                log.error("2. The hash format is invalid or corrupted");
                log.error("3. There's an encoding/whitespace issue");

                // Try common passwords
                String[] testPasswords = {"password123", "password", "admin", "superadmin"};
                for (String testPwd : testPasswords) {
                    boolean matches = passwordEncoder.matches(testPwd, storedPasswordHash);
                    log.info("Testing password '{}' against hash: {}", testPwd, matches);
                }
            } else {
                log.info("Password verification successful - authentication should succeed");
            }
        }

        // Now authenticate with the loaded user details
        try {
            log.info("Attempting authentication for username/email: {}", request.getUsernameOrEmail());
            var authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsernameOrEmail(), request.getPassword())
            );

            log.info("Authentication successful for username/email: {}", request.getUsernameOrEmail());
        } catch (org.springframework.security.authentication.BadCredentialsException e) {
            log.error("Bad credentials for username/email: {} - Password hash from DB (first 30): {}",
                    request.getUsernameOrEmail(),
                    userDetails.getPassword() != null ? userDetails.getPassword().substring(0, Math.min(30, userDetails.getPassword().length())) : "null");
            throw new BusinessException("Invalid username/email or password", HttpStatus.UNAUTHORIZED);
        } catch (org.springframework.security.core.AuthenticationException e) {
            log.error("Authentication failed for username/email: {} - {}", request.getUsernameOrEmail(), e.getMessage(), e);
            throw new BusinessException("Authentication failed: " + e.getMessage(), HttpStatus.UNAUTHORIZED);
        }

        // UserDetails already loaded above during authentication
        // Get user info from user-management service
        var response = userManagementClient.getUserByEmailOrUser(request.getUsernameOrEmail());

        if (response == null || !response.isSuccess() || response.getData() == null) {
            log.error("User info not found for username/email: {} - Response: {}",
                    request.getUsernameOrEmail(), response);
            throw new BusinessException("User information not found", HttpStatus.NOT_FOUND);
        }

        var userInfo = response.getData();

        // Extract first role from comma-separated roles string
        String role = userInfo.getRoles() != null && !userInfo.getRoles().isEmpty()
                ? userInfo.getRoles().split(",")[0].trim()
                : "USER";

        // Use branchId as companyId (or null if branchId is null)
        Long companyId = userInfo.getBranchId();

        String accessToken = tokenProvider.generateAccessToken(
                userDetails,
                companyId,
                userInfo.getPortalId(),
                userInfo.getOrganizationId(),
                role
        );
        String refreshToken = tokenProvider.generateRefreshToken(userDetails);

        // Store refresh token in Redis
        storeRefreshToken(refreshToken, request.getUsernameOrEmail());

        log.info("Login successful for email: {}", request.getUsernameOrEmail());

        // Build user info for response
        LoginResponse.UserInfo userInfoResponse = LoginResponse.UserInfo.builder()
                .id(userInfo.getId())
                .username(userInfo.getUsername())
                .email(userInfo.getEmail())
                .firstName(userInfo.getFirstName())
                .lastName(userInfo.getLastName())
                .role(role)
                .portalId(userInfo.getPortalId())
                .organizationId(userInfo.getOrganizationId())
                .organizationName(userInfo.getOrganizationName())
                .build();

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(tokenProvider.getJwtConfig().getAccessTokenExpiration() / 1000) // in seconds
                .user(userInfoResponse)
                .build();
    }

    @Transactional
    public LoginResponse refreshToken(RefreshTokenRequest request) {
        log.info("Refreshing token");

        String refreshToken = request.getRefreshToken();

        if (!tokenProvider.isTokenExpired(refreshToken)) {
            String email = tokenProvider.getUsernameFromToken(refreshToken);

            // Verify refresh token exists in Redis
            if (!isRefreshTokenValid(refreshToken, email)) {
                throw new BusinessException("Invalid refresh token", HttpStatus.UNAUTHORIZED);
            }

            UserDetails userDetails = userDetailsService.loadUserByUsername(email);
            var response = userManagementClient.getUserByEmailOrUser(email);

            if (response == null || !response.isSuccess() || response.getData() == null) {
                throw new BusinessException("User information not found", HttpStatus.NOT_FOUND);
            }

            var userInfo = response.getData();

            // Extract first role from comma-separated roles string
            String role = userInfo.getRoles() != null && !userInfo.getRoles().isEmpty()
                    ? userInfo.getRoles().split(",")[0].trim()
                    : "USER";

            // Use branchId as companyId (or null if branchId is null)
            Long companyId = userInfo.getBranchId();

            String newAccessToken = tokenProvider.generateAccessToken(
                    userDetails,
                    companyId,
                    userInfo.getPortalId(),
                    userInfo.getOrganizationId(),
                    role
            );
            String newRefreshToken = tokenProvider.generateRefreshToken(userDetails);

            // Update refresh token in Redis
            storeRefreshToken(newRefreshToken, email);
            deleteRefreshToken(refreshToken, email);

            return LoginResponse.builder()
                    .accessToken(newAccessToken)
                    .refreshToken(newRefreshToken)
                    .tokenType("Bearer")
                    .expiresIn(tokenProvider.getJwtConfig().getAccessTokenExpiration() / 1000)
                    .build();
        }

        throw new BusinessException("Refresh token expired", HttpStatus.UNAUTHORIZED);
    }

    @Transactional
    public void logout(String refreshToken) {
        String email = tokenProvider.getUsernameFromToken(refreshToken);
        deleteRefreshToken(refreshToken, email);
        log.info("User logged out: {}", email);
    }

    private void storeRefreshToken(String refreshToken, String email) {
        String key = REFRESH_TOKEN_PREFIX + email;
        redisTemplate.opsForValue().set(key, refreshToken, 7, TimeUnit.DAYS);
    }

    private boolean isRefreshTokenValid(String refreshToken, String email) {
        String key = REFRESH_TOKEN_PREFIX + email;
        String storedToken = (String) redisTemplate.opsForValue().get(key);
        return refreshToken.equals(storedToken);
    }

    private void deleteRefreshToken(String refreshToken, String email) {
        String key = REFRESH_TOKEN_PREFIX + email;
        redisTemplate.delete(key);
    }
}

