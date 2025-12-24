package com.ntu.loadbalancer.database;

import com.ntu.loadbalancer.models.User;
import com.ntu.loadbalancer.models.Role;
import com.ntu.loadbalancer.security.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages SQLite database operations
 * Handles local caching and offline functionality
 * 
 * This satisfies requirements #1, #2, and #10 (Pass level)
 * 
 * UPDATED: Changed files table to use filepath instead of content
 */
public class SQLiteManager {

    private static final Logger logger = LoggerFactory.getLogger(SQLiteManager.class);
    private static final String DB_URL = "jdbc:sqlite:loadbalancer.db";

    private Connection connection;
    private static SQLiteManager instance;

    /**
     * Private constructor for singleton pattern
     */
    private SQLiteManager() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            initializeTables();
            createDefaultAdmin();
            logger.info("SQLite database initialized successfully");
        } catch (SQLException e) {
            logger.error("Failed to initialize SQLite database", e);
            throw new RuntimeException("Database initialization failed", e);
        }
    }

    /**
     * Get singleton instance of SQLiteManager
     * 
     * @return SQLiteManager instance
     */
    public static synchronized SQLiteManager getInstance() {
        if (instance == null) {
            instance = new SQLiteManager();
        }
        return instance;
    }

    /**
     * Get the database connection
     * Used by DAO classes (FileDAO, UserDAO) to interact with database
     * 
     * @return Connection object
     */
    public Connection getConnection() {
        return connection;
    }

    /**
     * Create database tables if they don't exist
     * MODIFIED: files table now uses filepath instead of content
     */
    private void initializeTables() throws SQLException {
        String createUsersTable = """
                    CREATE TABLE IF NOT EXISTS users_cache (
                        user_id INTEGER PRIMARY KEY AUTOINCREMENT,
                        username TEXT UNIQUE NOT NULL,
                        password_hash TEXT NOT NULL,
                        role TEXT NOT NULL,
                        last_sync TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )
                """;

        String createFilesTable = """
                    CREATE TABLE IF NOT EXISTS files_cache (
                        file_id INTEGER PRIMARY KEY AUTOINCREMENT,
                        filename TEXT NOT NULL,
                        owner_id INTEGER,
                        size INTEGER,
                        chunks_count INTEGER,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        last_modified TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        last_sync TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        FOREIGN KEY (owner_id) REFERENCES users_cache(user_id)
                    )
                """;

        String createPendingOpsTable = """
                    CREATE TABLE IF NOT EXISTS pending_operations (
                        operation_id INTEGER PRIMARY KEY AUTOINCREMENT,
                        operation_type TEXT NOT NULL,
                        entity_type TEXT NOT NULL,
                        entity_data TEXT NOT NULL,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )
                """;

        // MODIFIED: Changed content to filepath, added folder_id
        String createFilesTableNew = """
                    CREATE TABLE IF NOT EXISTS files (
                        file_id INTEGER PRIMARY KEY AUTOINCREMENT,
                        filename TEXT NOT NULL,
                        owner_id INTEGER NOT NULL,
                        folder_id INTEGER,
                        filepath TEXT NOT NULL,
                        file_size INTEGER DEFAULT 0,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        FOREIGN KEY (owner_id) REFERENCES users_cache(user_id) ON DELETE CASCADE,
                        FOREIGN KEY (folder_id) REFERENCES folders(folder_id) ON DELETE SET NULL
                    )
                """;

        // NEW: Folders table
        String createFoldersTable = """
                    CREATE TABLE IF NOT EXISTS folders (
                        folder_id INTEGER PRIMARY KEY AUTOINCREMENT,
                        folder_name TEXT NOT NULL,
                        owner_id INTEGER NOT NULL,
                        parent_folder_id INTEGER,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        FOREIGN KEY (owner_id) REFERENCES users_cache(user_id) ON DELETE CASCADE,
                        FOREIGN KEY (parent_folder_id) REFERENCES folders(folder_id) ON DELETE CASCADE
                    )
                """;

        // NEW: Folder permissions table
        String createFolderPermissionsTable = """
                    CREATE TABLE IF NOT EXISTS folder_permissions (
                        permission_id INTEGER PRIMARY KEY AUTOINCREMENT,
                        folder_id INTEGER NOT NULL,
                        user_id INTEGER NOT NULL,
                        can_read BOOLEAN DEFAULT 1,
                        can_write BOOLEAN DEFAULT 0,
                        granted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        FOREIGN KEY (folder_id) REFERENCES folders(folder_id) ON DELETE CASCADE,
                        FOREIGN KEY (user_id) REFERENCES users_cache(user_id) ON DELETE CASCADE,
                        UNIQUE(folder_id, user_id)
                    )
                """;

        String createFilePermissionsTable = """
                    CREATE TABLE IF NOT EXISTS file_permissions (
                        permission_id INTEGER PRIMARY KEY AUTOINCREMENT,
                        file_id INTEGER NOT NULL,
                        user_id INTEGER NOT NULL,
                        can_read BOOLEAN DEFAULT 1,
                        can_write BOOLEAN DEFAULT 0,
                        granted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        FOREIGN KEY (file_id) REFERENCES files(file_id) ON DELETE CASCADE,
                        FOREIGN KEY (user_id) REFERENCES users_cache(user_id) ON DELETE CASCADE,
                        UNIQUE(file_id, user_id)
                    )
                """;

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createUsersTable);
            stmt.execute(createFilesTable);
            stmt.execute(createPendingOpsTable);
            stmt.execute(createFoldersTable);  // Create folders table first
            stmt.execute(createFilesTableNew);
            stmt.execute(createFolderPermissionsTable);
            stmt.execute(createFilePermissionsTable);

            // MIGRATION: Add folder_id column to existing files table if it doesn't exist
            try {
                stmt.execute("ALTER TABLE files ADD COLUMN folder_id INTEGER");
                logger.info("✅ Migration: Added folder_id column to files table");
            } catch (SQLException e) {
                // Column already exists, ignore
                if (!e.getMessage().contains("duplicate column name")) {
                    logger.debug("folder_id column already exists in files table");
                }
            }

            logger.info("Database tables created successfully");
        }
    }

    /**
     * Create default admin account if it doesn't exist
     * Username: admin, Password: admin
     */
    private void createDefaultAdmin() throws SQLException {
        String checkAdmin = "SELECT COUNT(*) FROM users_cache WHERE username = 'admin'";

        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(checkAdmin)) {

            if (rs.getInt(1) == 0) {
                // No admin exists, create one
                createUser("admin", "admin", Role.ADMIN);
                logger.info("Default admin account created (username: admin, password: admin)");
            }
        }
    }

    /**
     * Create a new user
     * 
     * @param username User's username
     * @param password User's plain text password (will be hashed)
     * @param role     User's role (STANDARD or ADMIN)
     * @return The created User object
     * @throws SQLException if database operation fails
     */
    public User createUser(String username, String password, Role role)
            throws SQLException {

        String hashedPassword = PasswordUtil.hashPassword(password);
        String sql = """
                    INSERT INTO users_cache (username, password_hash, role)
                    VALUES (?, ?, ?)
                """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql,
                Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, username);
            pstmt.setString(2, hashedPassword);
            pstmt.setString(3, role.name());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating user failed, no rows affected");
            }

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int userId = generatedKeys.getInt(1);
                    logger.info("User created: {} (ID: {})", username, userId);

                    // Return properly constructed User
                    User user = new User(userId, username, hashedPassword, role);
                    user.setCreatedAt(LocalDateTime.now());
                    return user;
                }
            }
        }

        throw new SQLException("Creating user failed, no ID obtained");
    }

    /**
     * Register a new user (alias for createUser with STANDARD role)
     * Used by registration form
     * 
     * @param username User's username
     * @param password User's plain text password
     * @param email    User's email (currently unused, for future expansion)
     * @return The created User object, or null if username exists
     * @throws SQLException if database operation fails
     */
    public User registerUser(String username, String password, String email)
            throws SQLException {
        // Check if username already exists
        String checkSql = "SELECT COUNT(*) FROM users_cache WHERE username = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(checkSql)) {
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    logger.warn("Registration failed: Username '{}' already exists", username);
                    return null;
                }
            }
        }

        // Create new standard user
        return createUser(username, password, Role.STANDARD);
    }

    /**
     * Authenticate a user
     * 
     * @param username User's username
     * @param password User's plain text password
     * @return User object if authentication successful, null otherwise
     */
    public User authenticateUser(String username, String password) {
        String sql = "SELECT * FROM users_cache WHERE username = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, username);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");

                    if (PasswordUtil.verifyPassword(password, storedHash)) {
                        int userId = rs.getInt("user_id");
                        Role role = Role.valueOf(rs.getString("role"));

                        // Create User object
                        User user = new User(userId, username, storedHash, role);
                        user.setCreatedAt(LocalDateTime.now());
                        user.updateLastLogin();

                        logger.info("User authenticated successfully: {}", username);
                        return user;
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("Authentication error for user: {}", username, e);
        }

        logger.warn("Authentication failed for user: {}", username);
        return null;
    }

    /**
     * Get all users (admin function)
     * 
     * @return List of all users
     * @throws SQLException if database operation fails
     */
    public List<User> getAllUsers() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users_cache ORDER BY username";

        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int userId = rs.getInt("user_id");
                String username = rs.getString("username");
                String passwordHash = rs.getString("password_hash");
                Role role = Role.valueOf(rs.getString("role"));

                User user = new User(userId, username, passwordHash, role);
                users.add(user);
            }
        }

        return users;
    }

    /**
     * Get user by ID
     */
    public User getUserById(int userId) throws SQLException {
        String sql = "SELECT * FROM users_cache WHERE user_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String username = rs.getString("username");
                    String passwordHash = rs.getString("password_hash");
                    Role role = Role.valueOf(rs.getString("role"));

                    return new User(userId, username, passwordHash, role);
                }
            }
        }

        return null;
    }

    /**
     * Get user by username
     */
    public User getUserByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM users_cache WHERE username = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, username);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int userId = rs.getInt("user_id");
                    String passwordHash = rs.getString("password_hash");
                    Role role = Role.valueOf(rs.getString("role"));

                    return new User(userId, username, passwordHash, role);
                }
            }
        }

        return null;
    }

    /**
     * Delete a user by username
     * 
     * @param username Username of user to delete
     * @return true if deletion successful, false otherwise
     * @throws SQLException if database operation fails
     */
    public boolean deleteUserByUsername(String username) throws SQLException {
        String sql = "DELETE FROM users_cache WHERE username = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, username);
            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                logger.info("User deleted: {}", username);
                return true;
            }
        }

        return false;
    }

    /**
     * Delete a user by ID
     * 
     * @param userId ID of user to delete
     * @return true if deletion successful, false otherwise
     * @throws SQLException if database operation fails
     */
    public boolean deleteUser(int userId) throws SQLException {
        String sql = "DELETE FROM users_cache WHERE user_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                logger.info("User deleted: ID {}", userId);
                return true;
            }
        }

        return false;
    }

    /**
     * Update user's password
     * 
     * @param userId      ID of user
     * @param newPassword New plain text password
     * @return true if update successful, false otherwise
     * @throws SQLException if database operation fails
     */
    public boolean updatePassword(int userId, String newPassword) throws SQLException {
        String hashedPassword = PasswordUtil.hashPassword(newPassword);
        String sql = "UPDATE users_cache SET password_hash = ? WHERE user_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, hashedPassword);
            pstmt.setInt(2, userId);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                logger.info("Password updated for user ID: {}", userId);
                return true;
            }
        }

        return false;
    }

    /**
     * Update user's password by username
     * 
     * @param username    Username
     * @param newPassword New plain text password
     * @return true if update successful, false otherwise
     * @throws SQLException if database operation fails
     */
    public boolean updatePasswordByUsername(String username, String newPassword) throws SQLException {
        String hashedPassword = PasswordUtil.hashPassword(newPassword);
        String sql = "UPDATE users_cache SET password_hash = ? WHERE username = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, hashedPassword);
            pstmt.setString(2, username);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                logger.info("Password updated for user: {}", username);
                return true;
            }
        }

        return false;
    }

    /**
     * Promote user to admin
     * 
     * @param userId ID of user to promote
     * @return true if promotion successful, false otherwise
     * @throws SQLException if database operation fails
     */
    public boolean promoteToAdmin(int userId) throws SQLException {
        String sql = "UPDATE users_cache SET role = ? WHERE user_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, Role.ADMIN.name());
            pstmt.setInt(2, userId);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                logger.info("User promoted to admin: ID {}", userId);
                return true;
            }
        }

        return false;
    }

    /**
     * Demote admin to standard user
     * 
     * @param userId ID of user to demote
     * @return true if demotion successful, false otherwise
     * @throws SQLException if database operation fails
     */
    public boolean demoteToStandard(int userId) throws SQLException {
        String sql = "UPDATE users_cache SET role = ? WHERE user_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, Role.STANDARD.name());
            pstmt.setInt(2, userId);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                logger.info("User demoted to standard: ID {}", userId);
                return true;
            }
        }

        return false;
    }

    /**
     * Close database connection
     */
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                logger.info("SQLite database connection closed");
            }
        } catch (SQLException e) {
            logger.error("Error closing database connection", e);
        }
    }
} // <--- THIS CLOSING BRACE WAS MISSING!