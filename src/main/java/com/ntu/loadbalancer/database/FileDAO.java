package com.ntu.loadbalancer.database;

import com.ntu.loadbalancer.models.File;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * FileDAO - Data Access Object for File operations
 * 
 * COMPLETE IMPLEMENTATION
 * This class handles ALL database operations for files
 * Following the same pattern as UserDAO.java
 * 
 * RESPONSIBILITIES:
 * - Create files in database (Requirement #3)
 * - Read files from database
 * - Update file content (Requirement #3)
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
     * 
     * This satisfies Requirement #3 (File Management - Create)
     * 
     * @param file - File object to create (must have filename, ownerId, content)
     * @return File object with generated fileId, or null if creation failed
     */
    public File createFile(File file) {
        String sql = "INSERT INTO files (filename, owner_id, content, file_size, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            // Set parameters
            pstmt.setString(1, file.getFilename());
            pstmt.setInt(2, file.getOwnerId());
            pstmt.setString(3, file.getContent());
            pstmt.setInt(4, (int) file.getFileSize());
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
     * Get all files owned by a specific user
     * 
     * @param ownerId - The user ID of the file owner
     * @return List of files owned by the user
     */
    public List<File> getFilesByOwner(int ownerId) {
        List<File> files = new ArrayList<>();
        String sql = "SELECT * FROM files WHERE owner_id = ? ORDER BY updated_at DESC";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, ownerId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    files.add(extractFileFromResultSet(rs));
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
     * Get all files in the system (admin function)
     * 
     * @return List of all files
     */
    public List<File> getAllFiles() {
        List<File> files = new ArrayList<>();
        String sql = "SELECT * FROM files ORDER BY updated_at DESC";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                files.add(extractFileFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error getting all files: " + e.getMessage());
            e.printStackTrace();
        }
        
        return files;
    }
    
    // ============================================
    // UPDATE FILE CONTENT
    // ============================================
    
    /**
     * Update the content of an existing file
     * 
     * This satisfies Requirement #3 (File Management - Update)
     * 
     * @param fileId - The ID of the file to update
     * @param newContent - The new content for the file
     * @return true if update successful, false otherwise
     */
    public boolean updateFileContent(int fileId, String newContent) {
        String sql = "UPDATE files SET content = ?, file_size = ?, updated_at = ? WHERE file_id = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            
            int newSize = (newContent != null) ? newContent.length() : 0;
            
            pstmt.setString(1, newContent);
            pstmt.setInt(2, newSize);
            pstmt.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            pstmt.setInt(4, fileId);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                System.out.println("✅ File updated: ID " + fileId);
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
     * @param fileId - The ID of the file to share
     * @param userId - The ID of the user to share with
     * @param canRead - Whether the user can read the file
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
     * 
     * Uses JOIN to combine files and permissions tables
     * This demonstrates SQL JOIN for the live demo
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
     * @param fileId - The ID of the file
     * @param userId - The ID of the user
     * @param requireWrite - If true, checks for write permission; if false, checks for read permission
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
    // HELPER METHOD - EXTRACT FILE FROM RESULTSET
    // ============================================
    
    /**
     * Helper method to extract a File object from a ResultSet
     * This reduces code duplication across methods
     * 
     * @param rs - ResultSet positioned at a row containing file data
     * @return File object created from the ResultSet data
     * @throws SQLException if database access error occurs
     */
    private File extractFileFromResultSet(ResultSet rs) throws SQLException {
        int fileId = rs.getInt("file_id");
        String filename = rs.getString("filename");
        int ownerId = rs.getInt("owner_id");
        String content = rs.getString("content");
        int fileSize = rs.getInt("file_size");
        Timestamp createdAt = rs.getTimestamp("created_at");
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        
        // Use the full constructor
        return new File(
            fileId,
            filename,
            ownerId,
            content,
            fileSize,
            createdAt,
            updatedAt
        );
    }
}



