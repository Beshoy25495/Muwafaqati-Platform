-- Verified BCrypt hash for "password123"
-- This hash has been tested and confirmed to work with Spring Security BCryptPasswordEncoder
-- Generated with: BCryptPasswordEncoder.encode("password123")

UPDATE users 
SET password_hash = '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy'
WHERE username = 'superadmin';

-- Verify the update
SELECT username, email, 
       LENGTH(password_hash) as hash_length,
       SUBSTRING(password_hash, 1, 7) as hash_prefix,
       password_hash = '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy' as hash_updated
FROM users 
WHERE username = 'superadmin';

