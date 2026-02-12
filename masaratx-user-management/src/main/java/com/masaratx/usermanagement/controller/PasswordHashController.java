package com.masaratx.usermanagement.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/password")
@RequiredArgsConstructor
public class PasswordHashController {

    private final PasswordEncoder passwordEncoder;

    @GetMapping("/generate-hash")
    public ResponseEntity<Map<String, String>> generateHash(@RequestParam(defaultValue = "password123") String password) {
        log.info("Generating BCrypt hash for password: {}", password);
        
        String hash = passwordEncoder.encode(password);
        boolean matches = passwordEncoder.matches(password, hash);
        
        Map<String, String> result = new HashMap<>();
        result.put("password", password);
        result.put("hash", hash);
        result.put("verified", String.valueOf(matches));
        result.put("sql", "UPDATE users SET password_hash = '" + hash + "' WHERE username = 'superadmin';");
        result.put("sqlAll", "UPDATE users SET password_hash = '" + hash + "' WHERE username IN ('superadmin', 'admin', 'itadmin', 'hrmanager', 'financemanager', 'opsmanager', 'approver1', 'approver2', 'requester1', 'requester2');");
        
        log.info("Generated hash: {} (verified: {})", hash, matches);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/verify")
    public ResponseEntity<Map<String, Object>> verifyHash(@RequestBody Map<String, String> request) {
        String password = request.get("password");
        String hash = request.get("hash");
        
        boolean matches = passwordEncoder.matches(password, hash);
        
        Map<String, Object> result = new HashMap<>();
        result.put("password", password);
        result.put("hash", hash);
        result.put("matches", matches);
        
        return ResponseEntity.ok(result);
    }
}

