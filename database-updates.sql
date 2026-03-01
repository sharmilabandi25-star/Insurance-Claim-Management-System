-- Update user_db.users table to add claim_limit and used_amount columns
USE user_db;

ALTER TABLE users 
ADD COLUMN claim_limit DOUBLE DEFAULT 0.0,
ADD COLUMN used_amount DOUBLE DEFAULT 0.0;

-- Update existing users with claim limits based on their grade
UPDATE users SET claim_limit = 100000.0 WHERE grade = 'C1';
UPDATE users SET claim_limit = 200000.0 WHERE grade = 'C2';
UPDATE users SET claim_limit = 300000.0 WHERE grade = 'C3';
UPDATE users SET claim_limit = 500000.0 WHERE grade = 'C4';

-- Set default claim_limit for users without grade
UPDATE users SET claim_limit = 100000.0 WHERE grade IS NULL OR grade = '';

-- Initialize used_amount to 0 for all users
UPDATE users SET used_amount = 0.0 WHERE used_amount IS NULL;

-- Display updated table structure
DESCRIBE users;

-- Display all users with their limits
SELECT username, email, grade, claim_limit, used_amount, (claim_limit - used_amount) as remaining_amount FROM users;



CREATE DATABASE IF NOT EXISTS user_db;
CREATE DATABASE IF NOT EXISTS claim_db;

-- ============================================
-- USER DATABASE SETUP
-- ============================================
USE user_db;

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Insert sample users
INSERT INTO users (username, password, role) VALUES
('customer', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a', 'ROLE_CUSTOMER'),
('officer', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a', 'ROLE_OFFICER'),
('admin', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a', 'ROLE_ADMIN')
ON DUPLICATE KEY UPDATE username=username;
INSERT INTO users (username, password, role) 
VALUES ('customer', '$2a$10$8ZhCkKXvXQMZvvvXvXvXvOXvXvXvXvXvXvXvXvXvXvXvXvXvXvXvXu', 'ROLE_CUSTOMER');
select *from users;
-- Insert Officer user  
-- Password: officer123 (BCrypt encoded)
INSERT INTO users (username, password, role) 
VALUES ('officer', '$2a$10$9ZhCkKXvXQMZvvvXvXvXvOXvXvXvXvXvXvXvXvXvXvXvXvXvXvXvXu', 'ROLE_OFFICER');

-- Verify users inserted
SELECT * FROM users;
-- ============================================
-- CLAIM DATABASE SETUP
-- ============================================
USE claim_db;

SELECT * FROM claims;
-- Claims table
CREATE TABLE IF NOT EXISTS claims (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    policy_number VARCHAR(50) NOT NULL,
    username VARCHAR(50) NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    reason VARCHAR(255) NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    submitted_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    approved_by VARCHAR(50),
    approval_date TIMESTAMP NULL,
    remarks VARCHAR(500),
    INDEX idx_username (username),
    INDEX idx_policy_number (policy_number),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Insert sample claims
INSERT INTO claims (policy_number, username, amount, reason, status) VALUES
('POL001', 'customer', 5000.00, 'Medical Emergency', 'PENDING'),
('POL002', 'customer', 3000.00, 'Vehicle Accident', 'APPROVED'),
('POL003', 'customer', 7500.00, 'Home Damage', 'REJECTED')
ON DUPLICATE KEY UPDATE policy_number=policy_number;

-- ============================================
-- VERIFICATION QUERIES
-- ============================================

-- Verify user_db
USE user_db;
SELECT 'USER DATABASE' as 'Database', COUNT(*) as 'User Count' FROM users;

-- Verify claim_db
USE claim_db;
SELECT 'CLAIM DATABASE' as 'Database', COUNT(*) as 'Claim Count' FROM claims;

-- ============================================
-- GRANT PERMISSIONS (if needed)
-- ============================================
-- GRANT ALL PRIVILEGES ON user_db.* TO 'root'@'localhost';
-- GRANT ALL PRIVILEGES ON claim_db.* TO 'root'@'localhost';
-- FLUSH PRIVILEGES;


-- Update user_db.users table
USE user_db;

ALTER TABLE users 
ADD COLUMN claim_limit DOUBLE DEFAULT 0.0,
ADD COLUMN used_amount DOUBLE DEFAULT 0.0;

-- Set claim limits based on grade
UPDATE users SET claim_limit = 100000.0 WHERE grade = 'C1';
UPDATE users SET claim_limit = 200000.0 WHERE grade = 'C2';
UPDATE users SET claim_limit = 300000.0 WHERE grade = 'C3';
UPDATE users SET claim_limit = 500000.0 WHERE grade = 'C4';
UPDATE users SET claim_limit = 100000.0 WHERE grade IS NULL OR grade = '';
UPDATE users SET used_amount = 0.0 WHERE used_amount IS NULL;



USE user_db;

-- First, check current table structure
DESCRIBE users;

-- Add grade column if it doesn't exist
ALTER TABLE users ADD COLUMN grade VARCHAR(10);

-- Add claim_limit and used_amount columns
ALTER TABLE users 
ADD COLUMN claim_limit DOUBLE DEFAULT 0.0,
ADD COLUMN used_amount DOUBLE DEFAULT 0.0;

-- Set claim limits based on grade
UPDATE users SET claim_limit = 100000.0 WHERE grade = 'C1';
UPDATE users SET claim_limit = 200000.0 WHERE grade = 'C2';
UPDATE users SET claim_limit = 300000.0 WHERE grade = 'C3';
UPDATE users SET claim_limit = 500000.0 WHERE grade = 'C4';

-- Set default for users without grade
UPDATE users SET grade = 'C1', claim_limit = 100000.0 WHERE grade IS NULL OR grade = '';
UPDATE users SET used_amount = 0.0 WHERE used_amount IS NULL;

-- Verify the changes
SELECT username, email, grade, claim_limit, used_amount, (claim_limit - used_amount) as remaining_amount FROM users;
ALTER TABLE users 
ADD COLUMN email VARCHAR(100);
SET SQL_SAFE_UPDATES = 0;


SELECT username, email, grade, claim_limit, used_amount, bank_details FROM users WHERE username = 'janaki';
DESCRIBE user_db.users;


-- Update ram user with proper grade and details
UPDATE users SET 
  grade = 'C2', 
  claim_limit = 200000.0,
  email = 'ram@example.com',
  bank_details = 'Bank Account Details'
WHERE username = 'ram';
ALTER TABLE users 
ADD COLUMN bank_details VARCHAR(255);
-- Verify
SELECT username, email, grade, claim_limit, used_amount, bank_details FROM users WHERE username = 'ram';

