-- Cloud Load Balancer - MySQL Database Initialization
-- This script runs automatically when MySQL container starts

CREATE DATABASE IF NOT EXISTS loadbalancer_db;
USE loadbalancer_db;

-- Users table
CREATE TABLE IF NOT EXISTS users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(512) NOT NULL,
    role ENUM('STANDARD', 'ADMIN') DEFAULT 'STANDARD',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Files metadata table
CREATE TABLE IF NOT EXISTS files (
    file_id INT PRIMARY KEY AUTO_INCREMENT,
    filename VARCHAR(255) NOT NULL,
    owner_id INT NOT NULL,
    original_size BIGINT NOT NULL,
    chunks_count INT NOT NULL,
    encryption_key VARCHAR(512) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_modified TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_deleted BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (owner_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_owner (owner_id),
    INDEX idx_filename (filename)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- File chunks table
CREATE TABLE IF NOT EXISTS file_chunks (
    chunk_id INT PRIMARY KEY AUTO_INCREMENT,
    file_id INT NOT NULL,
    chunk_index INT NOT NULL,
    chunk_size INT NOT NULL,
    crc32_checksum VARCHAR(8) NOT NULL,
    container_id VARCHAR(255) NOT NULL,
    storage_path VARCHAR(512) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (file_id) REFERENCES files(file_id) ON DELETE CASCADE,
    UNIQUE KEY unique_file_chunk (file_id, chunk_index),
    INDEX idx_file_id (file_id),
    INDEX idx_container (container_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- File permissions table
CREATE TABLE IF NOT EXISTS file_permissions (
    permission_id INT PRIMARY KEY AUTO_INCREMENT,
    file_id INT NOT NULL,
    user_id INT NOT NULL,
    can_read BOOLEAN DEFAULT FALSE,
    can_write BOOLEAN DEFAULT FALSE,
    granted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    granted_by INT,
    FOREIGN KEY (file_id) REFERENCES files(file_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (granted_by) REFERENCES users(user_id) ON DELETE SET NULL,
    UNIQUE KEY unique_file_user (file_id, user_id),
    INDEX idx_user_permissions (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Activity logs table
CREATE TABLE IF NOT EXISTS activity_logs (
    log_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT,
    action_type VARCHAR(50) NOT NULL,
    action_description TEXT,
    entity_type VARCHAR(50),
    entity_id INT,
    ip_address VARCHAR(45),
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE SET NULL,
    INDEX idx_user_logs (user_id),
    INDEX idx_timestamp (timestamp),
    INDEX idx_action_type (action_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Container health status table
CREATE TABLE IF NOT EXISTS container_health (
    container_id VARCHAR(255) PRIMARY KEY,
    container_name VARCHAR(255) NOT NULL,
    status ENUM('HEALTHY', 'UNHEALTHY', 'STARTING', 'STOPPED') DEFAULT 'STARTING',
    last_health_check TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    cpu_usage DECIMAL(5,2),
    memory_usage DECIMAL(5,2),
    storage_used BIGINT,
    storage_available BIGINT,
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Load balancer statistics table
CREATE TABLE IF NOT EXISTS load_balancer_stats (
    stat_id INT PRIMARY KEY AUTO_INCREMENT,
    container_id VARCHAR(255) NOT NULL,
    requests_handled INT DEFAULT 0,
    avg_response_time DECIMAL(10,2),
    last_request_time TIMESTAMP,
    recorded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (container_id) REFERENCES container_health(container_id) ON DELETE CASCADE,
    INDEX idx_container_stats (container_id),
    INDEX idx_recorded_at (recorded_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Database synchronization tracking
CREATE TABLE IF NOT EXISTS sync_log (
    sync_id INT PRIMARY KEY AUTO_INCREMENT,
    table_name VARCHAR(100) NOT NULL,
    operation VARCHAR(20) NOT NULL,
    record_id INT,
    sync_status ENUM('PENDING', 'SUCCESS', 'FAILED') DEFAULT 'PENDING',
    error_message TEXT,
    attempted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP NULL,
    INDEX idx_sync_status (sync_status),
    INDEX idx_table_name (table_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Insert default admin user
-- Password: admin (hashed with BCrypt)
INSERT INTO users (username, password_hash, role) 
VALUES ('admin', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5GyYzpLHJ3uyW', 'ADMIN')
ON DUPLICATE KEY UPDATE username = username;

-- Grant privileges
GRANT ALL PRIVILEGES ON loadbalancer_db.* TO 'loadbalancer_user'@'%';
FLUSH PRIVILEGES;
