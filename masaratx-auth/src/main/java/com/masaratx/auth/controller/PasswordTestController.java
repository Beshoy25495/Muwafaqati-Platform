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
@RequestMapping("/api/auth/test")
@RequiredArgsConstructor
public class PasswordTestController {

    private final PasswordEncoder passwordEncoder;

    @GetMapping("/generate-hash")
    public ResponseEntity<Map<String, String>> generateHash(@RequestParam(defaultValue = "password123") String password) {
        String hash = passwordEncoder.encode(password);
        boolean matches = passwordEncoder.matches(password, hash);
        
        Map<String, String> result = new HashMap<>();
        result.put("password", password);
        result.put("hash", hash);
        result.put("verified", String.valueOf(matches));
        result.put("sql", "UPDATE users SET password_hash = '" + hash + "' WHERE username = 'superadmin';");
        
        log.info("Generated hash for password '{}': {}", password, hash);
        log.info("Hash verification: {}", matches);
        
        return ResponseEntity.ok(result);
    }

    @PostMapping("/verify-hash")
    public ResponseEntity<Map<String, Object>> verifyHash(@RequestBody Map<String, String> request) {
        String password = request.get("password");
        String hash = request.get("hash");
        
        boolean matches = passwordEncoder.matches(password, hash);
        
        Map<String, Object> result = new HashMap<>();
        result.put("password", password);
        result.put("hash", hash);
        result.put("matches", matches);
        result.put("hashLength", hash != null ? hash.length() : 0);
        result.put("hashFormat", hash != null && hash.startsWith("$2") ? "Valid BCrypt" : "Invalid");
        
        log.info("Verifying password '{}' against hash: {}", password, matches);
        
        return ResponseEntity.ok(result);
    }
}

