package com.masaratx.auth.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/auth/hash")
@RequiredArgsConstructor
public class HashGeneratorController {

    private final PasswordEncoder passwordEncoder;

    @GetMapping("/generate")
    public ResponseEntity<Map<String, String>> generateHash(@RequestParam(defaultValue = "password123") String password) {
        try {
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
        } catch (Exception e) {
            log.error("Error generating hash", e);
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<Map<String, Object>> verifyHash(@RequestBody Map<String, String> request) {
        try {
            String password = request.get("password");
            String hash = request.get("hash");
            
            boolean matches = passwordEncoder.matches(password, hash);
            
            Map<String, Object> result = new HashMap<>();
            result.put("password", password);
            result.put("hash", hash);
            result.put("matches", matches);
            result.put("hashLength", hash != null ? hash.length() : 0);
            result.put("hashFormat", hash != null && hash.startsWith("$2") ? "Valid BCrypt" : "Invalid");
            
            log.info("Verification: password '{}' matches hash: {}", password, matches);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error verifying hash", e);
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }
}

