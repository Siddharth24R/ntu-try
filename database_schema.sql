-- ============================================
-- MySQL Database Schema for Load Balancer
-- ============================================
-- Student ID: N1431074
-- Module: SOFT40051 - Advanced Software Engineering
-- ============================================

-- Create database
CREATE DATABASE IF NOT EXISTS loadbalancer_db;
USE loadbalancer_db;

-- ============================================
-- Table: users
-- Stores user authentication and profile data
-- ============================================
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'STANDARD',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP NULL DEFAULT NULL,
    INDEX idx_username (username),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- Table: server_registry
-- Stores file server information and health status
-- ============================================
CREATE TABLE IF NOT EXISTS server_registry (
    server_id INT AUTO_INCREMENT PRIMARY KEY,
    endpoint VARCHAR(255) UNIQUE NOT NULL,
    status VARCHAR(20) DEFAULT 'UNKNOWN',
    load_percent DOUBLE DEFAULT 0.0,
    cpu_usage DOUBLE DEFAULT 0.0,
    memory_usage DOUBLE DEFAULT 0.0,
    active_connections INT DEFAULT 0,
    last_health_check TIMESTAMP NULL DEFAULT NULL,
    registered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_status (status),
    INDEX idx_load (load_percent),
    INDEX idx_endpoint (endpoint)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- Table: request_queue
-- Stores pending and processed file operation requests
-- ============================================
CREATE TABLE IF NOT EXISTS request_queue (
    request_id INT AUTO_INCREMENT PRIMARY KEY,
    request_type VARCHAR(50) NOT NULL,
    filename VARCHAR(255) NOT NULL,
    user_id INT NOT NULL,
    estimated_time INT DEFAULT 0,
    priority VARCHAR(20) DEFAULT 'NORMAL',
    status VARCHAR(20) DEFAULT 'QUEUED',
    assigned_server_id INT NULL DEFAULT NULL,
    queued_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    started_at TIMESTAMP NULL DEFAULT NULL,
    completed_at TIMESTAMP NULL DEFAULT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (assigned_server_id) REFERENCES server_registry(server_id) ON DELETE SET NULL,
    INDEX idx_status (status),
    INDEX idx_user_id (user_id),
    INDEX idx_priority (priority),
    INDEX idx_queued_at (queued_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- Table: load_balancer_config
-- Stores load balancer configuration settings
-- ============================================
CREATE TABLE IF NOT EXISTS load_balancer_config (
    config_id INT AUTO_INCREMENT PRIMARY KEY,
    config_key VARCHAR(50) UNIQUE NOT NULL,
    config_value VARCHAR(255) NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by INT NULL,
    FOREIGN KEY (updated_by) REFERENCES users(user_id) ON DELETE SET NULL,
    INDEX idx_config_key (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- Table: load_balancer_logs
-- Stores load balancer operation logs
-- ============================================
CREATE TABLE IF NOT EXISTS load_balancer_logs (
    log_id INT AUTO_INCREMENT PRIMARY KEY,
    log_level VARCHAR(20) NOT NULL,
    message TEXT NOT NULL,
    server_id INT NULL,
    request_id INT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (server_id) REFERENCES server_registry(server_id) ON DELETE SET NULL,
    FOREIGN KEY (request_id) REFERENCES request_queue(request_id) ON DELETE SET NULL,
    INDEX idx_log_level (log_level),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- Insert default configuration
-- ============================================
INSERT INTO load_balancer_config (config_key, config_value) VALUES
    ('scheduling_algorithm', 'FCFS'),
    ('max_connections_per_server', '100'),
    ('health_check_interval', '30'),
    ('request_timeout', '300'),
    ('auto_scale_enabled', 'false')
ON DUPLICATE KEY UPDATE config_value = VALUES(config_value);

-- ============================================
-- Insert sample admin user
-- ============================================
-- Password: admin123 (BCrypt hashed)
-- You should change this in production!
INSERT INTO users (username, password_hash, role) VALUES
    ('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN')
ON DUPLICATE KEY UPDATE username = VALUES(username);

-- Insert sample standard user
-- Password: user123 (BCrypt hashed)
INSERT INTO users (username, password_hash, role) VALUES
    ('testuser', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'STANDARD')
ON DUPLICATE KEY UPDATE username = VALUES(username);

-- ============================================
-- Insert sample servers for testing
-- ============================================
INSERT INTO server_registry (endpoint, status, load_percent, cpu_usage, memory_usage, active_connections, last_health_check) VALUES
    ('http://localhost:8081', 'HEALTHY', 45.5, 32.1, 58.3, 12, NOW()),
    ('http://localhost:8082', 'HEALTHY', 67.2, 55.8, 72.4, 23, NOW()),
    ('http://localhost:8083', 'UNKNOWN', 0.0, 0.0, 0.0, 0, NULL)
ON DUPLICATE KEY UPDATE endpoint = VALUES(endpoint);

-- ============================================
-- Insert sample requests for testing
-- ============================================
INSERT INTO request_queue (request_type, filename, user_id, estimated_time, priority, status, assigned_server_id, queued_at) VALUES
    ('UPLOAD', 'document.pdf', 1, 45, 'NORMAL', 'QUEUED', NULL, NOW()),
    ('DOWNLOAD', 'report.xlsx', 2, 30, 'HIGH', 'PROCESSING', 1, NOW()),
    ('DELETE', 'old_file.txt', 1, 5, 'LOW', 'QUEUED', NULL, NOW())
ON DUPLICATE KEY UPDATE request_type = VALUES(request_type);

-- ============================================
-- Views for reporting and monitoring
-- ============================================

-- View: Server health summary
CREATE OR REPLACE VIEW v_server_health AS
SELECT
    s.server_id,
    s.endpoint,
    s.status,
    s.load_percent,
    s.cpu_usage,
    s.memory_usage,
    s.active_connections,
    s.last_health_check,
    TIMESTAMPDIFF(SECOND, s.last_health_check, NOW()) as seconds_since_check,
    COUNT(rq.request_id) as assigned_requests
FROM server_registry s
LEFT JOIN request_queue rq ON s.server_id = rq.assigned_server_id AND rq.status = 'PROCESSING'
GROUP BY s.server_id;

-- View: Queue statistics
CREATE OR REPLACE VIEW v_queue_statistics AS
SELECT
    status,
    COUNT(*) as request_count,
    AVG(estimated_time) as avg_estimated_time,
    SUM(estimated_time) as total_estimated_time
FROM request_queue
GROUP BY status;

-- View: User activity summary
CREATE OR REPLACE VIEW v_user_activity AS
SELECT
    u.user_id,
    u.username,
    u.role,
    COUNT(rq.request_id) as total_requests,
    SUM(CASE WHEN rq.status = 'QUEUED' THEN 1 ELSE 0 END) as queued_requests,
    SUM(CASE WHEN rq.status = 'PROCESSING' THEN 1 ELSE 0 END) as processing_requests,
    SUM(CASE WHEN rq.status = 'COMPLETED' THEN 1 ELSE 0 END) as completed_requests
FROM users u
LEFT JOIN request_queue rq ON u.user_id = rq.user_id
GROUP BY u.user_id;

-- ============================================
-- Stored Procedures
-- ============================================

-- Procedure: Get next request for a server (FCFS algorithm)
DELIMITER //
CREATE PROCEDURE sp_get_next_request_fcfs()
BEGIN
    SELECT * FROM request_queue
    WHERE status = 'QUEUED'
    ORDER BY queued_at ASC
    LIMIT 1;
END //
DELIMITER ;

-- Procedure: Get next request for a server (SJN algorithm - Shortest Job Next)
DELIMITER //
CREATE PROCEDURE sp_get_next_request_sjn()
BEGIN
    SELECT * FROM request_queue
    WHERE status = 'QUEUED'
    ORDER BY estimated_time ASC, queued_at ASC
    LIMIT 1;
END //
DELIMITER ;

-- Procedure: Assign request to server
DELIMITER //
CREATE PROCEDURE sp_assign_request_to_server(
    IN p_request_id INT,
    IN p_server_id INT
)
BEGIN
    UPDATE request_queue
    SET assigned_server_id = p_server_id,
        status = 'PROCESSING',
        started_at = NOW()
    WHERE request_id = p_request_id;

    UPDATE server_registry
    SET active_connections = active_connections + 1
    WHERE server_id = p_server_id;
END //
DELIMITER ;

-- Procedure: Complete request
DELIMITER //
CREATE PROCEDURE sp_complete_request(
    IN p_request_id INT
)
BEGIN
    DECLARE v_server_id INT;

    SELECT assigned_server_id INTO v_server_id
    FROM request_queue
    WHERE request_id = p_request_id;

    UPDATE request_queue
    SET status = 'COMPLETED',
        completed_at = NOW()
    WHERE request_id = p_request_id;

    IF v_server_id IS NOT NULL THEN
        UPDATE server_registry
        SET active_connections = GREATEST(0, active_connections - 1)
        WHERE server_id = v_server_id;
    END IF;
END //
DELIMITER ;

-- Procedure: Update server health
DELIMITER //
CREATE PROCEDURE sp_update_server_health(
    IN p_server_id INT,
    IN p_status VARCHAR(20),
    IN p_load_percent DOUBLE,
    IN p_cpu_usage DOUBLE,
    IN p_memory_usage DOUBLE,
    IN p_active_connections INT
)
BEGIN
    UPDATE server_registry
    SET status = p_status,
        load_percent = p_load_percent,
        cpu_usage = p_cpu_usage,
        memory_usage = p_memory_usage,
        active_connections = p_active_connections,
        last_health_check = NOW()
    WHERE server_id = p_server_id;
END //
DELIMITER ;

-- ============================================
-- Triggers
-- ============================================

-- Trigger: Log server status changes
DELIMITER //
CREATE TRIGGER trg_server_status_change
AFTER UPDATE ON server_registry
FOR EACH ROW
BEGIN
    IF OLD.status != NEW.status THEN
        INSERT INTO load_balancer_logs (log_level, message, server_id)
        VALUES ('INFO', CONCAT('Server status changed from ', OLD.status, ' to ', NEW.status), NEW.server_id);
    END IF;
END //
DELIMITER ;

-- Trigger: Log request status changes
DELIMITER //
CREATE TRIGGER trg_request_status_change
AFTER UPDATE ON request_queue
FOR EACH ROW
BEGIN
    IF OLD.status != NEW.status THEN
        INSERT INTO load_balancer_logs (log_level, message, request_id)
        VALUES ('INFO', CONCAT('Request status changed from ', OLD.status, ' to ', NEW.status), NEW.request_id);
    END IF;
END //
DELIMITER ;

-- ============================================
-- Grant permissions (adjust as needed)
-- ============================================
-- GRANT ALL PRIVILEGES ON loadbalancer_db.* TO 'your_user'@'localhost';
-- FLUSH PRIVILEGES;

-- ============================================
-- End of schema
-- ============================================
