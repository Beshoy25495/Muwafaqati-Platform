package com.masaratx.auth.controller;

import com.masaratx.auth.dto.LoginRequest;
import com.masaratx.auth.dto.LoginResponse;
import com.masaratx.auth.dto.RefreshTokenRequest;
import com.masaratx.auth.dto.RegisterRequest;
import com.masaratx.auth.dto.RegisterResponse;
import com.masaratx.auth.service.AuthService;
import com.masaratx.common.dto.BaseResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public ResponseEntity<BaseResponse<RegisterResponse>> register(@Valid @RequestBody RegisterRequest request) {
        log.info("Registration request received");
        RegisterResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.success("Company registered successfully", response));
    }

    @PostMapping("/login")
    public ResponseEntity<BaseResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        log.info("Login request received for username/email: {}", request.getUsernameOrEmail());
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(BaseResponse.success("Login successful", response));
    }

    @PostMapping("/refresh")
    public ResponseEntity<BaseResponse<LoginResponse>> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        log.info("Refresh token request received");
        LoginResponse response = authService.refreshToken(request);
        return ResponseEntity.ok(BaseResponse.success("Token refreshed successfully", response));
    }

    @GetMapping("/generate-hash")
    public ResponseEntity<Map<String, String>> generateHash(@RequestParam(defaultValue = "password123") String password) {
        log.info("Generating hash for password: {}", password);
        String hash = passwordEncoder.encode(password);
        boolean matches = passwordEncoder.matches(password, hash);
        
        Map<String, String> result = new HashMap<>();
        result.put("password", password);
        result.put("hash", hash);
        result.put("verified", String.valueOf(matches));
        result.put("sql", "UPDATE users SET password_hash = '" + hash + "' WHERE username = 'superadmin';");
        
        log.info("Generated hash: {} (verified: {})", hash, matches);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/logout")
    public ResponseEntity<BaseResponse<Void>> logout(@RequestHeader("Authorization") String authHeader) {
        log.info("Logout request received");
        String refreshToken = authHeader.replace("Bearer ", "");
        authService.logout(refreshToken);
        return ResponseEntity.ok(BaseResponse.success("Logout successful", null));
    }
}

