package com.ntu.loadbalancer.database;

import com.ntu.loadbalancer.models.File;
import com.ntu.loadbalancer.models.SharedFileInfo;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * FileDAO - Data Access Object for File operations
 * 
 * MODIFIED: Now handles filepath instead of content
 * This class handles ALL database operations for files
 * Following the same pattern as UserDAO.java
 * 
 * RESPONSIBILITIES:
 * - Create files in database (Requirement #3)
 * - Read files from database
 * - Update file metadata (Requirement #3)
 * - Delete files (Requirement #3)
 * - Manage file permissions / sharing (Requirement #4)
 * 
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 */
public class FileDAO {

    private Connection connection;

    // ============================================
    // CONSTRUCTOR
    // ============================================

    /**
     * Constructor - accepts database connection
     * 
     * @param connection - SQLite database connection from SQLiteManager
     */
    public FileDAO(Connection connection) {
        this.connection = connection;
    }

    // ============================================
    // CREATE FILE (INSERT)
    // ============================================

    /**
     * Create a new file in the database
     * MODIFIED: Now stores filepath instead of content
     * 
     * This satisfies Requirement #3 (File Management - Create)
     * 
     * @param file - File object to create (must have filename, ownerId, filepath)
     * @return File object with generated fileId, or null if creation failed
     */
    public File createFile(File file) {
        String sql = "INSERT INTO files (filename, owner_id, filepath, file_size, created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // Set parameters
            pstmt.setString(1, file.getFilename());
            pstmt.setInt(2, file.getOwnerId());
            pstmt.setString(3, file.getFilepath()); // Changed from content to filepath
            pstmt.setLong(4, file.getFileSize()); // Changed to long
            pstmt.setTimestamp(5, file.getCreatedAt());
            pstmt.setTimestamp(6, file.getUpdatedAt());

            // Execute insert
            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                // Get the generated file_id
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int fileId = generatedKeys.getInt(1);
                        file.setFileId(fileId);
                        System.out.println("✅ File created: " + file.getFilename() + " (ID: " + fileId + ")");
                        return file;
                    }
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error creating file: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    // ============================================
    // READ FILE BY ID
    // ============================================

    /**
     * Get a file by its ID
     * 
     * @param fileId - The ID of the file to retrieve
     * @return File object if found, null otherwise
     */
    public File getFileById(int fileId) {
        String sql = "SELECT * FROM files WHERE file_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, fileId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractFileFromResultSet(rs);
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error getting file by ID: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    // ============================================
    // READ FILES BY OWNER
    // ============================================

    /**
     * Get all files owned by a specific user WITH owner username and shared user info
     *
     * @param ownerId - The user ID of the file owner
     * @return List of files owned by the user
     */
    public List<File> getFilesByOwner(int ownerId) {
        List<File> files = new ArrayList<>();
        String sql = "SELECT f.*, u.username as owner_username " +
                     "FROM files f " +
                     "INNER JOIN users_cache u ON f.owner_id = u.user_id " +
                     "WHERE f.owner_id = ? " +
                     "ORDER BY f.updated_at DESC";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, ownerId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    File file = extractFileFromResultSet(rs);
                    file.setOwnerUsername(rs.getString("owner_username"));

                    // Get shared user info for this file
                    String sharedWith = getSharedUsersString(file.getFileId());
                    file.setSharedWith(sharedWith);

                    files.add(file);
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error getting files by owner: " + e.getMessage());
            e.printStackTrace();
        }

        return files;
    }

    // ============================================
    // READ ALL FILES (ADMIN FUNCTION)
    // ============================================

    /**
     * Get all files in the system (admin function) WITH owner usernames and shared info
     *
     * @return List of all files
     */
    public List<File> getAllFiles() {
        List<File> files = new ArrayList<>();
        String sql = "SELECT f.*, u.username as owner_username " +
                     "FROM files f " +
                     "INNER JOIN users_cache u ON f.owner_id = u.user_id " +
                     "ORDER BY f.updated_at DESC";

        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                File file = extractFileFromResultSet(rs);
                file.setOwnerUsername(rs.getString("owner_username"));

                // Get shared user info for this file
                String sharedWith = getSharedUsersString(file.getFileId());
                file.setSharedWith(sharedWith);

                files.add(file);
            }

        } catch (SQLException e) {
            System.err.println("❌ Error getting all files: " + e.getMessage());
            e.printStackTrace();
        }

        return files;
    }

    // ============================================
    // UPDATE FILE METADATA
    // ============================================

    /**
     * Update file metadata (filename)
     * MODIFIED: Removed content update since files are now stored on disk
     * 
     * This satisfies Requirement #3 (File Management - Update)
     * 
     * @param fileId      - The ID of the file to update
     * @param newFilename - The new filename
     * @return true if update successful, false otherwise
     */
    public boolean updateFileMetadata(int fileId, String newFilename) {
        String sql = "UPDATE files SET filename = ?, updated_at = ? WHERE file_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, newFilename);
            pstmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            pstmt.setInt(3, fileId);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                System.out.println("✅ File metadata updated: ID " + fileId);
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error updating file: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    // ============================================
    // DELETE FILE
    // ============================================

    /**
     * Delete a file from the database
     * 
     * This satisfies Requirement #3 (File Management - Delete)
     * Note: Foreign key CASCADE will automatically delete related permissions
     * 
     * @param fileId - The ID of the file to delete
     * @return true if deletion successful, false otherwise
     */
    public boolean deleteFile(int fileId) {
        String sql = "DELETE FROM files WHERE file_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, fileId);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                System.out.println("✅ File deleted: ID " + fileId);
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error deleting file: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    // ============================================
    // SHARE FILE (ADD PERMISSIONS)
    // ============================================

    /**
     * Share a file with another user by granting permissions
     * 
     * This satisfies Requirement #4 (File Sharing)
     * 
     * @param fileId   - The ID of the file to share
     * @param userId   - The ID of the user to share with
     * @param canRead  - Whether the user can read the file
     * @param canWrite - Whether the user can write/edit the file
     * @return true if sharing successful, false otherwise
     */
    public boolean shareFile(int fileId, int userId, boolean canRead, boolean canWrite) {
        // Use INSERT OR REPLACE to handle case where permission already exists
        String sql = "INSERT OR REPLACE INTO file_permissions (file_id, user_id, can_read, can_write, granted_at) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, fileId);
            pstmt.setInt(2, userId);
            pstmt.setBoolean(3, canRead);
            pstmt.setBoolean(4, canWrite);
            pstmt.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                System.out.println("✅ File shared: File ID " + fileId + " with User ID " + userId);
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error sharing file: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    // ============================================
    // GET SHARED FILES (FILES SHARED WITH USER)
    // ============================================

    /**
     * Get all files that have been shared with a specific user
     * Returns SharedFileInfo objects with permission details
     *
     * Used for "Shared With Me" tab
     *
     * @param userId - The ID of the user
     * @return List of SharedFileInfo with permissions
     */
    public List<SharedFileInfo> getSharedFilesWithPermissions(int userId) {
        List<SharedFileInfo> sharedFiles = new ArrayList<>();

        // JOIN query to get files with owner username and permissions
        String sql = "SELECT f.*, u.username as owner_username, " +
                     "fp.can_read, fp.can_write " +
                     "FROM files f " +
                     "INNER JOIN file_permissions fp ON f.file_id = fp.file_id " +
                     "INNER JOIN users_cache u ON f.owner_id = u.user_id " +
                     "WHERE fp.user_id = ? " +
                     "ORDER BY f.updated_at DESC";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    SharedFileInfo sharedFile = new SharedFileInfo(
                        rs.getInt("file_id"),
                        rs.getString("filename"),
                        rs.getString("owner_username"),
                        rs.getString("filepath"),
                        rs.getLong("file_size"),
                        rs.getTimestamp("created_at"),
                        rs.getTimestamp("updated_at"),
                        rs.getBoolean("can_read"),
                        rs.getBoolean("can_write")
                    );
                    sharedFiles.add(sharedFile);
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error getting shared files: " + e.getMessage());
            e.printStackTrace();
        }

        return sharedFiles;
    }

    /**
     * Get all files that have been shared with a specific user (OLD VERSION)
     *
     * @param userId - The ID of the user
     * @return List of files shared with the user
     */
    public List<File> getSharedFiles(int userId) {
        List<File> files = new ArrayList<>();

        // JOIN query to get files where user has permissions
        String sql = "SELECT f.* FROM files f " +
                "INNER JOIN file_permissions fp ON f.file_id = fp.file_id " +
                "WHERE fp.user_id = ? " +
                "ORDER BY f.updated_at DESC";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    files.add(extractFileFromResultSet(rs));
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error getting shared files: " + e.getMessage());
            e.printStackTrace();
        }

        return files;
    }

    // ============================================
    // CHECK PERMISSIONS
    // ============================================

    /**
     * Check if a user has permission to access a file
     * 
     * A user has permission if they are:
     * 1. The owner of the file (implicit full access), OR
     * 2. Have explicit permission granted in file_permissions table
     * 
     * @param fileId       - The ID of the file
     * @param userId       - The ID of the user
     * @param requireWrite - If true, checks for write permission; if false, checks
     *                     for read permission
     * @return true if user has the required permission, false otherwise
     */
    public boolean hasPermission(int fileId, int userId, boolean requireWrite) {
        // First check if user is the owner
        String ownerCheckSql = "SELECT owner_id FROM files WHERE file_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(ownerCheckSql)) {
            pstmt.setInt(1, fileId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int ownerId = rs.getInt("owner_id");
                    if (ownerId == userId) {
                        // Owner has full access
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error checking file owner: " + e.getMessage());
            e.printStackTrace();
            return false;
        }

        // Check explicit permissions in file_permissions table
        String permissionCheckSql = "SELECT can_read, can_write FROM file_permissions " +
                "WHERE file_id = ? AND user_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(permissionCheckSql)) {
            pstmt.setInt(1, fileId);
            pstmt.setInt(2, userId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    boolean canRead = rs.getBoolean("can_read");
                    boolean canWrite = rs.getBoolean("can_write");

                    if (requireWrite) {
                        return canWrite;
                    } else {
                        return canRead;
                    }
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error checking permissions: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    // ============================================
    // GET PERMISSIONS FOR A FILE
    // ============================================

    /**
     * Get permission details for a specific file and user
     * Returns a map-like object with canRead and canWrite flags
     *
     * @param fileId - The ID of the file
     * @param userId - The ID of the user
     * @return SharedFileInfo with permission details, or null if no permission exists
     */
    public SharedFileInfo getFilePermissions(int fileId, int userId) {
        String sql = "SELECT f.*, u.username as owner_username, " +
                     "fp.can_read, fp.can_write " +
                     "FROM files f " +
                     "LEFT JOIN file_permissions fp ON f.file_id = fp.file_id AND fp.user_id = ? " +
                     "INNER JOIN users_cache u ON f.owner_id = u.user_id " +
                     "WHERE f.file_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setInt(2, fileId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    // Check if user is owner
                    int ownerId = rs.getInt("owner_id");
                    if (ownerId == userId) {
                        // Owner has full permissions
                        return new SharedFileInfo(
                            rs.getInt("file_id"),
                            rs.getString("filename"),
                            rs.getString("owner_username"),
                            rs.getString("filepath"),
                            rs.getLong("file_size"),
                            rs.getTimestamp("created_at"),
                            rs.getTimestamp("updated_at"),
                            true,  // Owner can read
                            true   // Owner can write
                        );
                    }

                    // Check explicit permissions
                    boolean canRead = rs.getBoolean("can_read");
                    boolean canWrite = rs.getBoolean("can_write");

                    return new SharedFileInfo(
                        rs.getInt("file_id"),
                        rs.getString("filename"),
                        rs.getString("owner_username"),
                        rs.getString("filepath"),
                        rs.getLong("file_size"),
                        rs.getTimestamp("created_at"),
                        rs.getTimestamp("updated_at"),
                        canRead,
                        canWrite
                    );
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error getting file permissions: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    // ============================================
    // HELPER METHODS
    // ============================================

    /**
     * Get a formatted string of users who have access to a file
     * Format: "username1(read), username2(write), username3(read+write)"
     *
     * @param fileId - The ID of the file
     * @return Formatted string of shared users, or empty string if no shares
     */
    private String getSharedUsersString(int fileId) {
        StringBuilder sharedUsers = new StringBuilder();

        String sql = "SELECT u.username, fp.can_read, fp.can_write " +
                     "FROM file_permissions fp " +
                     "INNER JOIN users_cache u ON fp.user_id = u.user_id " +
                     "WHERE fp.file_id = ? " +
                     "ORDER BY u.username";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, fileId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    if (sharedUsers.length() > 0) {
                        sharedUsers.append(", ");
                    }

                    String username = rs.getString("username");
                    boolean canRead = rs.getBoolean("can_read");
                    boolean canWrite = rs.getBoolean("can_write");

                    sharedUsers.append(username).append("(");

                    if (canRead && canWrite) {
                        sharedUsers.append("read+write");
                    } else if (canRead) {
                        sharedUsers.append("read");
                    } else if (canWrite) {
                        sharedUsers.append("write");
                    }

                    sharedUsers.append(")");
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error getting shared users: " + e.getMessage());
        }

        return sharedUsers.toString();
    }

    /**
     * Check if user has permission for a file
     *
     * @param fileId - File ID
     * @param userId - User ID
     * @param requireWrite - If true, check for write permission; if false, check for read permission
     * @return true if user has permission, false otherwise
     */
    public boolean hasFilePermission(int fileId, int userId, boolean requireWrite) {
        String sql = "SELECT can_read, can_write FROM file_permissions WHERE file_id = ? AND user_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, fileId);
            pstmt.setInt(2, userId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    boolean canRead = rs.getBoolean("can_read");
                    boolean canWrite = rs.getBoolean("can_write");

                    if (requireWrite) {
                        return canWrite;
                    } else {
                        return canRead;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error checking file permission: " + e.getMessage());
        }

        return false;
    }

    /**
     * Helper method to extract a File object from a ResultSet
     * MODIFIED: Now reads filepath instead of content
     *
     * @param rs - ResultSet positioned at a row containing file data
     * @return File object created from the ResultSet data
     * @throws SQLException if database access error occurs
     */
    private File extractFileFromResultSet(ResultSet rs) throws SQLException {
        int fileId = rs.getInt("file_id");
        String filename = rs.getString("filename");
        int ownerId = rs.getInt("owner_id");
        String filepath = rs.getString("filepath"); // Changed from content
        long fileSize = rs.getLong("file_size"); // Changed to long
        Timestamp createdAt = rs.getTimestamp("created_at");
        Timestamp updatedAt = rs.getTimestamp("updated_at");

        // BUG FIX: Load folder_id from database
        Integer folderId = null;
        int folderIdValue = rs.getInt("folder_id");
        if (!rs.wasNull()) {
            folderId = folderIdValue;
        }

        // Use the new constructor
        File file = new File(
                fileId,
                filename,
                ownerId,
                filepath,
                fileSize,
                createdAt,
                updatedAt);

        // Set folder_id
        file.setFolderId(folderId);

        return file;
    }
}