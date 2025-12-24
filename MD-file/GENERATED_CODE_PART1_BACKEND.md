# Generated Code - Part 1: Spring Boot Backend

## Student ID: N1431074
## SOFT40051 - Cloud Load Balancer Backend

---

## 1. BACKEND POM.XML

**File:** `loadbalancer-backend/pom.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.1</version>
        <relativePath/>
    </parent>

    <groupId>com.ntu</groupId>
    <artifactId>loadbalancer-backend</artifactId>
    <version>1.0.0</version>
    <name>Load Balancer Backend</name>
    <description>Cloud Load Balancer Backend Service</description>

    <properties>
        <java.version>20</java.version>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>
        <!-- Spring Boot Starters -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>

        <!-- MySQL Driver -->
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <scope>runtime</scope>
        </dependency>

        <!-- SQLite (for sync) -->
        <dependency>
            <groupId>org.xerial</groupId>
            <artifactId>sqlite-jdbc</artifactId>
            <version>3.44.1.0</version>
        </dependency>

        <!-- MQTT Client -->
        <dependency>
            <groupId>org.eclipse.paho</groupId>
            <artifactId>org.eclipse.paho.client.mqttv3</artifactId>
            <version>1.2.5</version>
        </dependency>

        <!-- JSch for SSH -->
        <dependency>
            <groupId>com.jcraft</groupId>
            <artifactId>jsch</artifactId>
            <version>0.1.55</version>
        </dependency>

        <!-- Lombok -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>

        <!-- BCrypt -->
        <dependency>
            <groupId>org.mindrot</groupId>
            <artifactId>jbcrypt</artifactId>
            <version>0.4</version>
        </dependency>

        <!-- Testing -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.mockito</groupId>
            <artifactId>mockito-core</artifactId>
            <scope>test</scope>
        </dependency>

        <!-- Swagger/OpenAPI -->
        <dependency>
            <groupId>org.springdoc</groupId>
            <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
            <version>2.3.0</version>
        </dependency>

        <!-- Commons IO -->
        <dependency>
            <groupId>commons-io</groupId>
            <artifactId>commons-io</artifactId>
            <version>2.15.0</version>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <excludes>
                        <exclude>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

---

## 2. APPLICATION CONFIGURATION

**File:** `loadbalancer-backend/src/main/resources/application.yml`

```yaml
spring:
  application:
    name: loadbalancer-backend

  datasource:
    url: ${SPRING_DATASOURCE_URL:jdbc:mysql://localhost:3306/loadbalancer_db}
    username: ${SPRING_DATASOURCE_USERNAME:root}
    password: ${SPRING_DATASOURCE_PASSWORD:root}
    driver-class-name: com.mysql.cj.jdbc.Driver
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000

  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        dialect: org.hibernate.dialect.MySQLDialect
        format_sql: true
    database-platform: org.hibernate.dialect.MySQLDialect

  servlet:
    multipart:
      enabled: true
      max-file-size: 100MB
      max-request-size: 100MB

server:
  port: ${SERVER_PORT:8080}
  tomcat:
    threads:
      max: 200
      min-spare: 10

# Custom Application Properties
loadbalancer:
  scheduling:
    algorithm: ${SCHEDULING_ALGORITHM:FCFS}
    time-quantum-ms: 5000
    max-concurrent-requests: 10
    aging-factor: 0.1

  file-chunking:
    chunk-size-bytes: 1048576  # 1MB
    encryption-algorithm: AES/CBC/PKCS5Padding
    encryption-key: ${ENCRYPTION_KEY:ThisIsASecretKey1234567890123456}

  delay-simulation:
    min-delay-ms: 1000
    max-delay-ms: 5000
    enabled: true

  health-check:
    interval-ms: 5000
    timeout-ms: 2000
    failure-threshold: 3

  mqtt:
    broker-url: ${MQTT_BROKER_URL:tcp://localhost:1883}
    client-id: loadbalancer-backend
    topics:
      scale-up: loadbalancer/scale/up
      scale-down: loadbalancer/scale/down
      health: loadbalancer/health

  auto-scaling:
    enabled: true
    scale-up-threshold: 0.8  # 80% load
    scale-down-threshold: 0.2  # 20% load
    check-interval-ms: 10000

  sync:
    sqlite-db-path: ${SQLITE_DB_PATH:../loadbalancer.db}
    interval-ms: 30000

logging:
  level:
    root: INFO
    com.ntu.loadbalancer.backend: DEBUG
    org.hibernate.SQL: DEBUG
    org.hibernate.type.descriptor.sql.BasicBinder: TRACE

management:
  endpoints:
    web:
      exposure:
        include: health,metrics,info,prometheus
  endpoint:
    health:
      show-details: always
```

---

## 3. MAIN APPLICATION CLASS

**File:** `loadbalancer-backend/src/main/java/com/ntu/loadbalancer/backend/LoadBalancerApplication.java`

```java
package com.ntu.loadbalancer.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main Spring Boot Application
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 *
 * This is the entry point for the Load Balancer Backend microservice.
 * Implements:
 * - FCFS, SJN, RR scheduling algorithms
 * - File chunking and encryption
 * - MQTT auto-scaling
 * - Health monitoring
 * - Remote terminal access
 */
@SpringBootApplication
@EnableScheduling
public class LoadBalancerApplication {

    public static void main(String[] args) {
        SpringApplication.run(LoadBalancerApplication.class, args);
        System.out.println("""

            ╔════════════════════════════════════════════════════════════╗
            ║                                                            ║
            ║     Cloud Load Balancer Backend - STARTED                ║
            ║     Student ID: N1431074                                  ║
            ║     SOFT40051 - Advanced Software Engineering             ║
            ║                                                            ║
            ║     Swagger UI: http://localhost:8080/swagger-ui.html     ║
            ║     Health Check: http://localhost:8080/actuator/health   ║
            ║                                                            ║
            ╚════════════════════════════════════════════════════════════╝

            """);
    }
}
```

---

## 4. MYSQL SCHEMA

**File:** `loadbalancer-backend/src/main/resources/schema.sql`

```sql
-- MySQL Schema for Cloud Load Balancer
-- SOFT40051 - Student ID: N1431074

-- Enable foreign key checks
SET FOREIGN_KEY_CHECKS = 1;

-- Users Table
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'STANDARD') NOT NULL DEFAULT 'STANDARD',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_login TIMESTAMP NULL,
    last_sync TIMESTAMP NULL,
    INDEX idx_username (username),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Folders Table
CREATE TABLE IF NOT EXISTS folders (
    folder_id INT AUTO_INCREMENT PRIMARY KEY,
    folder_name VARCHAR(255) NOT NULL,
    owner_id INT NOT NULL,
    parent_folder_id INT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_sync TIMESTAMP NULL,
    FOREIGN KEY (owner_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (parent_folder_id) REFERENCES folders(folder_id) ON DELETE CASCADE,
    INDEX idx_owner (owner_id),
    INDEX idx_parent (parent_folder_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Files Table
CREATE TABLE IF NOT EXISTS files (
    file_id INT AUTO_INCREMENT PRIMARY KEY,
    filename VARCHAR(255) NOT NULL,
    owner_id INT NOT NULL,
    folder_id INT NULL,
    file_size BIGINT DEFAULT 0,
    chunk_count INT DEFAULT 0,
    checksum_crc32 BIGINT NULL,
    encryption_enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_sync TIMESTAMP NULL,
    FOREIGN KEY (owner_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (folder_id) REFERENCES folders(folder_id) ON DELETE SET NULL,
    INDEX idx_owner (owner_id),
    INDEX idx_folder (folder_id),
    INDEX idx_filename (filename)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- File Chunks Table (NEW)
CREATE TABLE IF NOT EXISTS file_chunks (
    chunk_id INT AUTO_INCREMENT PRIMARY KEY,
    file_id INT NOT NULL,
    chunk_number INT NOT NULL,
    chunk_data MEDIUMBLOB NOT NULL,
    chunk_size INT NOT NULL,
    crc32_checksum BIGINT NOT NULL,
    encrypted BOOLEAN DEFAULT TRUE,
    server_id INT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (file_id) REFERENCES files(file_id) ON DELETE CASCADE,
    UNIQUE KEY unique_file_chunk (file_id, chunk_number),
    INDEX idx_file (file_id),
    INDEX idx_server (server_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- File Permissions Table
CREATE TABLE IF NOT EXISTS file_permissions (
    permission_id INT AUTO_INCREMENT PRIMARY KEY,
    file_id INT NOT NULL,
    user_id INT NOT NULL,
    can_read BOOLEAN DEFAULT TRUE,
    can_write BOOLEAN DEFAULT FALSE,
    granted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    granted_by INT NULL,
    FOREIGN KEY (file_id) REFERENCES files(file_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (granted_by) REFERENCES users(user_id) ON DELETE SET NULL,
    UNIQUE KEY unique_file_user (file_id, user_id),
    INDEX idx_file (file_id),
    INDEX idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Folder Permissions Table
CREATE TABLE IF NOT EXISTS folder_permissions (
    permission_id INT AUTO_INCREMENT PRIMARY KEY,
    folder_id INT NOT NULL,
    user_id INT NOT NULL,
    can_read BOOLEAN DEFAULT TRUE,
    can_write BOOLEAN DEFAULT FALSE,
    granted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    granted_by INT NULL,
    FOREIGN KEY (folder_id) REFERENCES folders(folder_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (granted_by) REFERENCES users(user_id) ON DELETE SET NULL,
    UNIQUE KEY unique_folder_user (folder_id, user_id),
    INDEX idx_folder (folder_id),
    INDEX idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Server Registry Table
CREATE TABLE IF NOT EXISTS server_registry (
    server_id INT AUTO_INCREMENT PRIMARY KEY,
    server_name VARCHAR(100) UNIQUE NOT NULL,
    endpoint VARCHAR(255) NOT NULL,
    container_id VARCHAR(100) NULL,
    status ENUM('HEALTHY', 'UNHEALTHY', 'UNKNOWN') DEFAULT 'UNKNOWN',
    load_percent DOUBLE DEFAULT 0.0,
    cpu_usage DOUBLE DEFAULT 0.0,
    memory_usage DOUBLE DEFAULT 0.0,
    active_connections INT DEFAULT 0,
    total_requests BIGINT DEFAULT 0,
    failed_requests BIGINT DEFAULT 0,
    last_health_check TIMESTAMP NULL,
    registered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_status (status),
    INDEX idx_endpoint (endpoint)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Request Queue Table
CREATE TABLE IF NOT EXISTS request_queue (
    request_id INT AUTO_INCREMENT PRIMARY KEY,
    request_type ENUM('UPLOAD', 'DOWNLOAD', 'DELETE', 'READ', 'WRITE') NOT NULL,
    filename VARCHAR(255) NOT NULL,
    user_id INT NOT NULL,
    file_id INT NULL,
    estimated_time_ms INT DEFAULT 0,
    actual_time_ms INT NULL,
    priority INT DEFAULT 0,
    age INT DEFAULT 0,
    status ENUM('QUEUED', 'PROCESSING', 'COMPLETED', 'FAILED') DEFAULT 'QUEUED',
    assigned_server_id INT NULL,
    error_message TEXT NULL,
    queued_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    started_at TIMESTAMP NULL,
    completed_at TIMESTAMP NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (file_id) REFERENCES files(file_id) ON DELETE SET NULL,
    FOREIGN KEY (assigned_server_id) REFERENCES server_registry(server_id) ON DELETE SET NULL,
    INDEX idx_status (status),
    INDEX idx_user (user_id),
    INDEX idx_server (assigned_server_id),
    INDEX idx_queued_at (queued_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Load Balancer Configuration Table
CREATE TABLE IF NOT EXISTS load_balancer_config (
    config_id INT AUTO_INCREMENT PRIMARY KEY,
    config_key VARCHAR(100) UNIQUE NOT NULL,
    config_value TEXT NOT NULL,
    description TEXT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by INT NULL,
    FOREIGN KEY (updated_by) REFERENCES users(user_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- System Logs Table
CREATE TABLE IF NOT EXISTS system_logs (
    log_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    log_level ENUM('DEBUG', 'INFO', 'WARN', 'ERROR', 'FATAL') NOT NULL,
    log_source VARCHAR(100) NOT NULL,
    log_message TEXT NOT NULL,
    user_id INT NULL,
    server_id INT NULL,
    request_id INT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE SET NULL,
    FOREIGN KEY (server_id) REFERENCES server_registry(server_id) ON DELETE SET NULL,
    FOREIGN KEY (request_id) REFERENCES request_queue(request_id) ON DELETE SET NULL,
    INDEX idx_level (log_level),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Sync Status Table (for SQLite ↔ MySQL sync)
CREATE TABLE IF NOT EXISTS sync_status (
    sync_id INT AUTO_INCREMENT PRIMARY KEY,
    table_name VARCHAR(100) NOT NULL,
    last_sync_from_sqlite TIMESTAMP NULL,
    last_sync_to_sqlite TIMESTAMP NULL,
    records_synced INT DEFAULT 0,
    sync_direction ENUM('TO_MYSQL', 'TO_SQLITE', 'BIDIRECTIONAL') NOT NULL,
    status ENUM('SUCCESS', 'FAILED', 'IN_PROGRESS') NOT NULL,
    error_message TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_table (table_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Insert default admin user
INSERT IGNORE INTO users (username, password_hash, role) VALUES
('admin', '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewY5NAh.w2s8/6.O', 'ADMIN');
-- Password: admin

-- Insert default configuration
INSERT IGNORE INTO load_balancer_config (config_key, config_value, description) VALUES
('scheduling_algorithm', 'FCFS', 'Current scheduling algorithm: FCFS, SJN, RR, AGING'),
('max_concurrent_requests', '10', 'Maximum number of concurrent requests'),
('chunk_size_bytes', '1048576', 'File chunk size in bytes (1MB)'),
('encryption_enabled', 'true', 'Enable file encryption'),
('auto_scaling_enabled', 'true', 'Enable auto-scaling of file servers'),
('health_check_interval_ms', '5000', 'Health check interval in milliseconds');

-- Create views for monitoring
CREATE OR REPLACE VIEW v_active_requests AS
SELECT
    r.request_id,
    r.request_type,
    r.filename,
    u.username,
    r.status,
    s.server_name AS assigned_server,
    r.priority,
    r.age,
    TIMESTAMPDIFF(SECOND, r.queued_at, COALESCE(r.completed_at, NOW())) AS wait_time_seconds,
    r.queued_at,
    r.started_at,
    r.completed_at
FROM request_queue r
JOIN users u ON r.user_id = u.user_id
LEFT JOIN server_registry s ON r.assigned_server_id = s.server_id
WHERE r.status IN ('QUEUED', 'PROCESSING')
ORDER BY r.priority DESC, r.queued_at ASC;

CREATE OR REPLACE VIEW v_server_health AS
SELECT
    server_id,
    server_name,
    endpoint,
    status,
    load_percent,
    cpu_usage,
    memory_usage,
    active_connections,
    total_requests,
    failed_requests,
    CASE
        WHEN failed_requests > 0 THEN ROUND((failed_requests / total_requests) * 100, 2)
        ELSE 0
    END AS failure_rate_percent,
    last_health_check,
    TIMESTAMPDIFF(SECOND, last_health_check, NOW()) AS seconds_since_check
FROM server_registry
WHERE status = 'HEALTHY'
ORDER BY load_percent ASC;

CREATE OR REPLACE VIEW v_file_statistics AS
SELECT
    u.username AS owner,
    COUNT(DISTINCT f.file_id) AS total_files,
    COUNT(DISTINCT fc.chunk_id) AS total_chunks,
    SUM(f.file_size) AS total_size_bytes,
    ROUND(SUM(f.file_size) / 1024 / 1024, 2) AS total_size_mb,
    AVG(f.chunk_count) AS avg_chunks_per_file
FROM files f
JOIN users u ON f.owner_id = u.user_id
LEFT JOIN file_chunks fc ON f.file_id = fc.file_id
GROUP BY u.user_id, u.username;

-- Stored procedure for aging mechanism
DELIMITER //
CREATE PROCEDURE increment_request_ages()
BEGIN
    UPDATE request_queue
    SET age = age + 1,
        priority = CAST((1.0 / (estimated_time_ms + 1)) + (age * 0.1) AS SIGNED)
    WHERE status = 'QUEUED';
END //
DELIMITER ;

-- Event scheduler for aging (runs every second)
SET GLOBAL event_scheduler = ON;

CREATE EVENT IF NOT EXISTS age_requests_event
ON SCHEDULE EVERY 1 SECOND
DO CALL increment_request_ages();
```

This is Part 1 of the generated code. Continue with Part 2 for JPA entities and service classes.

