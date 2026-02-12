package com.masaratx.auth.service;

import com.masaratx.auth.service.client.UserManagementClient;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomUserDetailsService implements UserDetailsService {

    private final UserManagementClient userManagementClient;

    @Override
    public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
        try {
            log.info("Loading user by username/email: {}", usernameOrEmail);
            log.info("Calling user-management service: getUserByEmailOrUser({})", usernameOrEmail);
            
            var response = userManagementClient.getUserByEmailOrUser(usernameOrEmail);
            
            log.info("Received response from user-management service - Success: {}, Data is null: {}", 
                    response != null && response.isSuccess(), 
                    response == null || response.getData() == null);

            if (response == null || !response.isSuccess() || response.getData() == null) {
                log.error("UserInfo is null or response failed for username/email: {} - Response: {}", 
                        usernameOrEmail, response);
                throw new UsernameNotFoundException("User not found with username/email: " + usernameOrEmail);
            }
            
            var userInfo = response.getData();

            if (userInfo.getPasswordHash() == null || userInfo.getPasswordHash().isEmpty()) {
                log.error("Password hash is null or empty for username/email: {}", usernameOrEmail);
                throw new UsernameNotFoundException("User password not found for username/email: " + usernameOrEmail);
            }

            String passwordHash = userInfo.getPasswordHash();
            // Trim password hash to avoid any whitespace issues
            if (passwordHash != null) {
                passwordHash = passwordHash.trim();
                // Verify hash format (BCrypt hashes should be 60 chars and start with $2a$, $2b$, or $2y$)
                if (passwordHash.length() != 60 || !passwordHash.startsWith("$2")) {
                    log.error("Invalid password hash format! Length: {}, Starts with: {}", 
                            passwordHash.length(), 
                            passwordHash.length() > 5 ? passwordHash.substring(0, 5) : "too short");
                }
            }
            
            log.info("User found - ID: {}, Email: {}, Username: {}, Password hash length: {}, Hash format valid: {}",
                    userInfo.getId(), userInfo.getEmail(), userInfo.getUsername(),
                    passwordHash != null ? passwordHash.length() : 0,
                    passwordHash != null && passwordHash.length() == 60 && passwordHash.startsWith("$2"));
            
            // Log hash for debugging (first 30 chars)
            if (passwordHash != null) {
                log.info("Password hash (first 30 chars): {}", 
                        passwordHash.length() > 30 ? passwordHash.substring(0, 30) : passwordHash);
                log.info("Password hash (last 10 chars): {}", 
                        passwordHash.length() > 10 ? passwordHash.substring(passwordHash.length() - 10) : passwordHash);
            }

            // Parse comma-separated roles and create authorities
            String[] roles = userInfo.getRoles() != null && !userInfo.getRoles().isEmpty()
                    ? userInfo.getRoles().split(",")
                    : new String[]{"USER"};

            String[] authorities = java.util.Arrays.stream(roles)
                    .map(role -> "ROLE_" + role.trim())
                    .toArray(String[]::new);

            log.debug("User roles: {}, Authorities: {}", java.util.Arrays.toString(roles), java.util.Arrays.toString(authorities));

            // Use the usernameOrEmail that was passed in to maintain consistency with authentication
            // This ensures that when user logs in with username or email, the UserDetails username matches
            UserDetails userDetails = User.builder()
                    .username(usernameOrEmail) // Use the original identifier, not the email
                    .password(passwordHash) // Password hash for authentication (trimmed)
                    .authorities(authorities)
                    .accountExpired(false)
                    .accountLocked(false)
                    .credentialsExpired(false)
                    .disabled(false) // Make sure account is enabled
                    .build();

            log.debug("UserDetails created successfully for username/email: {}", usernameOrEmail);
            return userDetails;
        } catch (FeignException.NotFound e) {
            log.error("User not found via Feign (404) for username/email: {} - Response body: {}", 
                    usernameOrEmail, e.contentUTF8());
            throw new UsernameNotFoundException("User not found with username/email: " + usernameOrEmail);
        } catch (FeignException e) {
            log.error("Feign error loading user for username/email: {} - Status: {}, Message: {}, Response: {}",
                    usernameOrEmail, e.status(), e.getMessage(), 
                    e.contentUTF8() != null ? e.contentUTF8() : "No response body");
            throw new UsernameNotFoundException("Error connecting to user service: " + e.getMessage() + " (Status: " + e.status() + ")");
        } catch (UsernameNotFoundException e) {
            log.error("UsernameNotFoundException for username/email: {} - {}", usernameOrEmail, e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error loading user for username/email: {} - Error type: {}, Message: {}", 
                    usernameOrEmail, e.getClass().getName(), e.getMessage(), e);
            throw new UsernameNotFoundException("User not found with username/email: " + usernameOrEmail + ". Error: " + e.getMessage());
        }
    }
}

