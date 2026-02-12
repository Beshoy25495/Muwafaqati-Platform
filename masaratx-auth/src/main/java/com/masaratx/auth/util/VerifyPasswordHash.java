package com.masaratx.auth.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Utility to verify if the password hash in the database matches "password123"
 * Run this to check if the hash needs to be updated
 */
public class VerifyPasswordHash {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        String password = "password123";
        String hashFromDB = "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy";
        
        System.out.println("Testing password: " + password);
        System.out.println("Hash from DB: " + hashFromDB);
        System.out.println("Hash length: " + hashFromDB.length());
        
        boolean matches = encoder.matches(password, hashFromDB);
        System.out.println("Password matches hash: " + matches);
        
        if (!matches) {
            System.out.println("\n=== HASH DOES NOT MATCH PASSWORD ===");
            System.out.println("Generating new hash for 'password123':");
            String newHash = encoder.encode(password);
            System.out.println("New hash: " + newHash);
            System.out.println("\nUpdate the database with this SQL:");
            System.out.println("UPDATE users SET password_hash = '" + newHash + "' WHERE username = 'superadmin';");
        } else {
            System.out.println("\n=== HASH IS CORRECT ===");
        }
    }
}

