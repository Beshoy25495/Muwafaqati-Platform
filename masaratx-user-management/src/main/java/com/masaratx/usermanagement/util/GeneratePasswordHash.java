package com.masaratx.usermanagement.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Utility to generate BCrypt password hash for "password123"
 * Run this to get the correct hash to update in the database
 */
public class GeneratePasswordHash {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String password = "password123";
        
        // Generate hash
        String hash = encoder.encode(password);
        
        System.out.println("Password: " + password);
        System.out.println("Generated BCrypt Hash: " + hash);
        System.out.println("Hash length: " + hash.length());
        
        // Verify it works
        boolean matches = encoder.matches(password, hash);
        System.out.println("Verification: Hash matches password = " + matches);
        
        System.out.println("\n=== SQL UPDATE STATEMENT ===");
        System.out.println("UPDATE users SET password_hash = '" + hash + "' WHERE username = 'superadmin';");
        System.out.println("\nOr update all demo users:");
        System.out.println("UPDATE users SET password_hash = '" + hash + "' WHERE username IN ('superadmin', 'admin', 'itadmin', 'hrmanager', 'financemanager', 'opsmanager', 'approver1', 'approver2', 'requester1', 'requester2');");
    }
}

