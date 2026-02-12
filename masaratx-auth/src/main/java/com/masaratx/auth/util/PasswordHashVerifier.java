package com.masaratx.auth.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Utility class to verify and generate BCrypt password hashes
 * Use this to verify if a password hash matches a given password
 */
public class PasswordHashVerifier {
    
    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    
    /**
     * Verify if a password matches a hash
     */
    public static boolean verify(String password, String hash) {
        return encoder.matches(password, hash);
    }
    
    /**
     * Generate a new hash for a password
     */
    public static String generateHash(String password) {
        return encoder.encode(password);
    }
    
    /**
     * Main method for testing - run this to verify/generate hashes
     */
    public static void main(String[] args) {
        String password = "password123";
        String existingHash = "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy";
        
        System.out.println("Testing password: " + password);
        System.out.println("Existing hash: " + existingHash);
        System.out.println("Hash matches password: " + verify(password, existingHash));
        
        if (!verify(password, existingHash)) {
            System.out.println("\nGenerating new hash for 'password123':");
            String newHash = generateHash(password);
            System.out.println("New hash: " + newHash);
            System.out.println("New hash matches password: " + verify(password, newHash));
        }
    }
}

