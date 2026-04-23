-- ============================================
-- Online Voting System - Database Schema
-- MySQL Database Setup
-- ============================================

-- Create database
CREATE DATABASE IF NOT EXISTS voting_system;
USE voting_system;

-- ============================================
-- Users Table (voters, admins, candidates)
-- ============================================
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,          -- Stored as SHA-256 hash
    full_name VARCHAR(100) NOT NULL,
    role ENUM('voter', 'admin', 'candidate') NOT NULL DEFAULT 'voter',
    has_voted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- Candidates Table
-- ============================================
CREATE TABLE IF NOT EXISTS candidates (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,                             -- Links to users table if candidate is also a user
    name VARCHAR(100) NOT NULL,
    party VARCHAR(100) NOT NULL,
    description TEXT,
    photo_url VARCHAR(255) DEFAULT '/voting-system/css/default-avatar.png',
    vote_count INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- Votes Table (UNIQUE constraint on user_id prevents duplicate voting)
-- ============================================
CREATE TABLE IF NOT EXISTS votes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    candidate_id INT NOT NULL,
    voted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ip_address VARCHAR(45),                  -- Track IP for fraud detection
    UNIQUE KEY unique_vote (user_id),        -- Each user can vote only ONCE
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (candidate_id) REFERENCES candidates(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- Activity Logs Table (for fraud detection)
-- ============================================
CREATE TABLE IF NOT EXISTS activity_logs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    action VARCHAR(100) NOT NULL,            -- e.g., 'LOGIN', 'VOTE_ATTEMPT', 'DUPLICATE_VOTE_ATTEMPT'
    details TEXT,                             -- Additional details about the action
    ip_address VARCHAR(45),
    severity ENUM('INFO', 'WARNING', 'CRITICAL') NOT NULL DEFAULT 'INFO',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- Sample Data
-- ============================================

-- Admin user (password: admin123 -> SHA-256 hash)
INSERT INTO users (username, email, password, full_name, role) VALUES
('admin', 'admin@votingsystem.com', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'System Administrator', 'admin');

-- Candidate users (password: candidate123 -> SHA-256 hash)
INSERT INTO users (username, email, password, full_name, role) VALUES
('rahul_sharma', 'rahul@votingsystem.com', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 'Rahul Sharma', 'candidate'),
('priya_patel', 'priya@votingsystem.com', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 'Priya Patel', 'candidate'),
('amit_kumar', 'amit@votingsystem.com', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 'Amit Kumar', 'candidate'),
('sneha_reddy', 'sneha@votingsystem.com', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 'Sneha Reddy', 'candidate');

-- Sample voter (password: voter123 -> SHA-256 hash)
INSERT INTO users (username, email, password, full_name, role) VALUES
('john_voter', 'john@example.com', '2c5c2a37a6b3622e44ef00efbbbac4001a74f20f20d527a41e61dd1e3b004b68', 'John Doe', 'voter');

-- Candidates
INSERT INTO candidates (user_id, name, party, description) VALUES
(2, 'Rahul Sharma', 'Student Progressive Alliance', 'Experienced leader focused on improving campus facilities and student welfare programs.'),
(3, 'Priya Patel', 'Innovation Party', 'Tech-savvy candidate promoting digital learning and smart campus initiatives.'),
(4, 'Amit Kumar', 'Unity Front', 'Dedicated to building inclusive community and promoting cultural diversity on campus.'),
(5, 'Sneha Reddy', 'Green Campus Movement', 'Environmental activist pushing for sustainable practices and green infrastructure.');

-- ============================================
-- Indexes for performance
-- ============================================
CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_votes_candidate ON votes(candidate_id);
CREATE INDEX idx_logs_severity ON activity_logs(severity);
CREATE INDEX idx_logs_user ON activity_logs(user_id);
CREATE INDEX idx_logs_action ON activity_logs(action);
