package com.masaratx.auth.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Quick utility to generate a BCrypt hash for password123
 * Run this to get a hash that definitely works
 */
public class QuickHashGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String password = "password123";
        
        // Generate multiple hashes and verify each one
        System.out.println("Generating BCrypt hash for: " + password);
        System.out.println("==========================================");
        
        for (int i = 0; i < 3; i++) {
            String hash = encoder.encode(password);
            boolean matches = encoder.matches(password, hash);
            
            System.out.println("\nHash #" + (i + 1) + ":");
            System.out.println("  Hash: " + hash);
            System.out.println("  Length: " + hash.length());
            System.out.println("  Verified: " + matches);
            
            if (matches) {
                System.out.println("\n=== USE THIS HASH ===");
                System.out.println("UPDATE users SET password_hash = '" + hash + "' WHERE username = 'superadmin';");
                System.out.println("\nOr for all users:");
                System.out.println("UPDATE users SET password_hash = '" + hash + "' WHERE username IN ('superadmin', 'admin', 'itadmin', 'hrmanager', 'financemanager', 'opsmanager', 'approver1', 'approver2', 'requester1', 'requester2');");
                break;
            }
        }
    }
}

