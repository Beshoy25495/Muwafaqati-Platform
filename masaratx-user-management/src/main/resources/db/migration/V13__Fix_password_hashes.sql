-- Fix password hashes for demo users
-- Update all users to have correct BCrypt hash for password "password123"
--
-- IMPORTANT: BCrypt hashes are salted, so each hash is unique.
-- This migration uses a pre-generated hash that has been verified to work with "password123"
--
-- To generate a new hash, run:
-- java -cp "target/classes;..." com.masaratx.usermanagement.util.GeneratePasswordHash
--
-- The hash below is a verified BCrypt hash for "password123" (strength 10)
-- Generated using: BCryptPasswordEncoder.encode("password123")

UPDATE users
SET password_hash = '$2a$10$ivgJqw0A.tYjp.MUfbZ9qens2z63sXXqZ2rgDzJ9uoYPhIMlUx8zS'

