package com.ntu.loadbalancer.database;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;

/**
 * Data Access Object for Load Balancer Configuration
 * Handles database interactions for load_balancer_config table
 *
 * CRITICAL: This DAO persists scheduling algorithm to MySQL
 * Ensures algorithm changes survive application restarts
 *
 * Student ID: N1431074
 * Module: SOFT40051 - Advanced Software Engineering
 */
public class ConfigDAO {

    private static final Logger logger = LoggerFactory.getLogger(ConfigDAO.class);
    private final Connection connection;

    /**
     * Constructor with database connection
     * @param connection Database connection (MySQL)
     */
    public ConfigDAO(Connection connection) {
        this.connection = connection;
    }

    /**
     * Get configuration value by key
     * @param key Configuration key
     * @return Configuration value or null if not found
     */
    public String getConfig(String key) {
        String query = "SELECT config_value FROM load_balancer_config WHERE config_key = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, key);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String value = rs.getString("config_value");
                    logger.debug("Retrieved config: {} = {}", key, value);
                    return value;
                }
            }

        } catch (SQLException e) {
            logger.error("Error retrieving config: {}", key, e);
        }

        return null;
    }

    /**
     * Set configuration value
     * Updates if exists, inserts if new
     *
     * @param key Configuration key
     * @param value Configuration value
     * @param updatedBy User ID who updated (optional, can be null)
     * @return true if successful, false otherwise
     */
    public boolean setConfig(String key, String value, Integer updatedBy) {
        // Use INSERT ... ON DUPLICATE KEY UPDATE for MySQL
        String query = "INSERT INTO load_balancer_config (config_key, config_value, updated_by) " +
                      "VALUES (?, ?, ?) " +
                      "ON DUPLICATE KEY UPDATE config_value = ?, updated_by = ?, updated_at = CURRENT_TIMESTAMP";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, key);
            pstmt.setString(2, value);
            if (updatedBy != null) {
                pstmt.setInt(3, updatedBy);
            } else {
                pstmt.setNull(3, Types.INTEGER);
            }
            pstmt.setString(4, value);
            if (updatedBy != null) {
                pstmt.setInt(5, updatedBy);
            } else {
                pstmt.setNull(5, Types.INTEGER);
            }

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                logger.info("Config updated: {} = {} (by user: {})", key, value, updatedBy);
                return true;
            }

        } catch (SQLException e) {
            logger.error("Error setting config: {} = {}", key, value, e);
        }

        return false;
    }

    /**
     * Get current scheduling algorithm
     * @return Algorithm name (FCFS, SJN, RR) or default "FCFS"
     */
    public String getCurrentAlgorithm() {
        String algorithm = getConfig("scheduling_algorithm");
        return algorithm != null ? algorithm : "FCFS"; // Default to FCFS
    }

    /**
     * Set scheduling algorithm
     * CRITICAL: Persists algorithm to database
     *
     * @param algorithm Algorithm name (FCFS, SJN, RR)
     * @param userId User ID who changed the algorithm
     * @return true if successful, false otherwise
     */
    public boolean setAlgorithm(String algorithm, Integer userId) {
        // Validate algorithm
        if (!isValidAlgorithm(algorithm)) {
            logger.error("Invalid algorithm: {}", algorithm);
            return false;
        }

        boolean success = setConfig("scheduling_algorithm", algorithm.toUpperCase(), userId);

        if (success) {
            logger.info("Scheduling algorithm changed to: {} by user: {}", algorithm, userId);
        }

        return success;
    }

    /**
     * Validate algorithm name
     * @param algorithm Algorithm to validate
     * @return true if valid, false otherwise
     */
    private boolean isValidAlgorithm(String algorithm) {
        if (algorithm == null) {
            return false;
        }

        String upper = algorithm.toUpperCase();
        return upper.equals("FCFS") || upper.equals("SJN") || upper.equals("RR");
    }

    /**
     * Get max connections per server
     * @return Max connections or default 100
     */
    public int getMaxConnectionsPerServer() {
        String value = getConfig("max_connections_per_server");
        try {
            return value != null ? Integer.parseInt(value) : 100;
        } catch (NumberFormatException e) {
            logger.warn("Invalid max_connections_per_server value: {}, using default 100", value);
            return 100;
        }
    }

    /**
     * Get health check interval in seconds
     * @return Health check interval or default 30
     */
    public int getHealthCheckInterval() {
        String value = getConfig("health_check_interval");
        try {
            return value != null ? Integer.parseInt(value) : 30;
        } catch (NumberFormatException e) {
            logger.warn("Invalid health_check_interval value: {}, using default 30", value);
            return 30;
        }
    }

    /**
     * Get request timeout in seconds
     * @return Request timeout or default 300
     */
    public int getRequestTimeout() {
        String value = getConfig("request_timeout");
        try {
            return value != null ? Integer.parseInt(value) : 300;
        } catch (NumberFormatException e) {
            logger.warn("Invalid request_timeout value: {}, using default 300", value);
            return 300;
        }
    }

    /**
     * Check if auto-scaling is enabled
     * @return true if enabled, false otherwise
     */
    public boolean isAutoScaleEnabled() {
        String value = getConfig("auto_scale_enabled");
        return "true".equalsIgnoreCase(value);
    }

    /**
     * Set auto-scaling enabled/disabled
     * @param enabled Enable or disable
     * @param userId User ID who changed the setting
     * @return true if successful, false otherwise
     */
    public boolean setAutoScaleEnabled(boolean enabled, Integer userId) {
        return setConfig("auto_scale_enabled", String.valueOf(enabled), userId);
    }
}
