package com.ntu.loadbalancer.database;

import com.ntu.loadbalancer.models.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;

/**
 * Data Access Object for User operations
 * Provides a clean interface to user-related database operations
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 */
public class UserDAO {

    private static final Logger logger = LoggerFactory.getLogger(UserDAO.class);
    private final SQLiteManager dbManager;

    /**
     * Constructor
     */
    public UserDAO() {
        this.dbManager = SQLiteManager.getInstance();
    }

    /**
     * Update user password by user ID
     *
     * @param userId User ID
     * @param newPasswordHash New password hash (BCrypt)
     * @return true if successful, false otherwise
     */
    public boolean updatePassword(int userId, String newPasswordHash) {
        try {
            logger.info("Updating password for user ID: {}", userId);
            return dbManager.updatePassword(userId, newPasswordHash);
        } catch (SQLException e) {
            logger.error("Failed to update password for user ID: {}", userId, e);
            return false;
        }
    }

    /**
     * Update user password by username
     *
     * @param username Username
     * @param newPasswordHash New password hash (BCrypt)
     * @return true if successful, false otherwise
     */
    public boolean updatePasswordByUsername(String username, String newPasswordHash) {
        try {
            logger.info("Updating password for user: {}", username);
            return dbManager.updatePasswordByUsername(username, newPasswordHash);
        } catch (SQLException e) {
            logger.error("Failed to update password for user: {}", username, e);
            return false;
        }
    }

    /**
     * Get all users
     *
     * @return List of all users
     */
    public List<User> getAllUsers() {
        try {
            return dbManager.getAllUsers();
        } catch (SQLException e) {
            logger.error("Failed to get all users", e);
            return List.of();
        }
    }

    /**
     * Get user by username
     *
     * @param username Username
     * @return User object or null if not found
     */
    public User getUserByUsername(String username) {
        try {
            return dbManager.getUserByUsername(username);
        } catch (SQLException e) {
            logger.error("Failed to get user by username: {}", username, e);
            return null;
        }
    }

    /**
     * Get user by ID
     *
     * @param userId User ID
     * @return User object or null if not found
     */
    public User getUserById(int userId) {
        try {
            return dbManager.getUserById(userId);
        } catch (SQLException e) {
            logger.error("Failed to get user by ID: {}", userId, e);
            return null;
        }
    }

    /**
     * Delete user by ID
     *
     * @param userId User ID
     * @return true if successful, false otherwise
     */
    public boolean deleteUser(int userId) {
        try {
            return dbManager.deleteUser(userId);
        } catch (SQLException e) {
            logger.error("Failed to delete user ID: {}", userId, e);
            return false;
        }
    }

    /**
     * Promote user to ADMIN role
     *
     * @param userId User ID
     * @return true if successful, false otherwise
     */
    public boolean promoteToAdmin(int userId) {
        try {
            return dbManager.promoteToAdmin(userId);
        } catch (SQLException e) {
            logger.error("Failed to promote user ID: {}", userId, e);
            return false;
        }
    }

    /**
     * Demote user to STANDARD role
     *
     * @param userId User ID
     * @return true if successful, false otherwise
     */
    public boolean demoteToStandard(int userId) {
        try {
            return dbManager.demoteToStandard(userId);
        } catch (SQLException e) {
            logger.error("Failed to demote user ID: {}", userId, e);
            return false;
        }
    }
}
