package com.ntu.loadbalancer.database;

import com.ntu.loadbalancer.models.Folder;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * FolderDAO - Data Access Object for Folder operations
 * Handles all database operations for folders
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 */
public class FolderDAO {

    private Connection connection;

    public FolderDAO(Connection connection) {
        this.connection = connection;
    }

    /**
     * Create a new folder
     * @param folder Folder to create
     * @return Created folder with generated ID, or null if failed
     */
    public Folder createFolder(Folder folder) {
        String sql = "INSERT INTO folders (folder_name, owner_id, parent_folder_id, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, folder.getFolderName());
            pstmt.setInt(2, folder.getOwnerId());
            if (folder.getParentFolderId() != null) {
                pstmt.setInt(3, folder.getParentFolderId());
            } else {
                pstmt.setNull(3, Types.INTEGER);
            }
            pstmt.setTimestamp(4, folder.getCreatedAt());
            pstmt.setTimestamp(5, folder.getUpdatedAt());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int folderId = generatedKeys.getInt(1);
                        folder.setFolderId(folderId);
                        System.out.println("✅ Folder created: " + folder.getFolderName() + " (ID: " + folderId + ")");
                        return folder;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error creating folder: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Get folder by ID
     */
    public Folder getFolderById(int folderId) {
        String sql = "SELECT f.*, u.username as owner_username " +
                     "FROM folders f " +
                     "INNER JOIN users_cache u ON f.owner_id = u.user_id " +
                     "WHERE f.folder_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, folderId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractFolderFromResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error getting folder by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Get all folders owned by a user WITH owner username and shared info
     * @param ownerId Owner user ID
     * @param parentFolderId Parent folder ID (null for root folders)
     * @return List of folders
     */
    public List<Folder> getFoldersByOwner(int ownerId, Integer parentFolderId) {
        List<Folder> folders = new ArrayList<>();
        String sql;

        if (parentFolderId == null) {
            sql = "SELECT f.*, u.username as owner_username " +
                  "FROM folders f " +
                  "INNER JOIN users_cache u ON f.owner_id = u.user_id " +
                  "WHERE f.owner_id = ? AND f.parent_folder_id IS NULL " +
                  "ORDER BY f.folder_name ASC";
        } else {
            sql = "SELECT f.*, u.username as owner_username " +
                  "FROM folders f " +
                  "INNER JOIN users_cache u ON f.owner_id = u.user_id " +
                  "WHERE f.owner_id = ? AND f.parent_folder_id = ? " +
                  "ORDER BY f.folder_name ASC";
        }

        System.out.println("🔍 getFoldersByOwner: ownerId=" + ownerId + ", parentFolderId=" + parentFolderId);

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, ownerId);
            if (parentFolderId != null) {
                pstmt.setInt(2, parentFolderId);
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                int count = 0;
                while (rs.next()) {
                    Folder folder = extractFolderFromResultSet(rs);
                    folder.setOwnerUsername(rs.getString("owner_username"));

                    // Get shared user info
                    String sharedWith = getSharedUsersString(folder.getFolderId());
                    folder.setSharedWith(sharedWith);

                    // Get counts
                    folder.setFileCount(getFileCountInFolder(folder.getFolderId()));
                    folder.setSubfolderCount(getSubfolderCount(folder.getFolderId()));

                    folders.add(folder);
                    count++;
                }
                System.out.println("✅ Found " + count + " folders for owner " + ownerId + " (parent: " + parentFolderId + ")");
            }
        } catch (SQLException e) {
            System.err.println("❌ Error getting folders by owner: " + e.getMessage());
            e.printStackTrace();
        }
        return folders;
    }

    /**
     * Get ALL folders owned by a user (regardless of parent) - for move operations
     * @param ownerId Owner user ID
     * @return List of all folders owned by user
     */
    public List<Folder> getAllFoldersByOwner(int ownerId) {
        List<Folder> folders = new ArrayList<>();
        String sql = "SELECT f.*, u.username as owner_username " +
                  "FROM folders f " +
                  "INNER JOIN users_cache u ON f.owner_id = u.user_id " +
                  "WHERE f.owner_id = ? " +
                  "ORDER BY f.folder_name ASC";

        System.out.println("🔍 getAllFoldersByOwner: ownerId=" + ownerId);

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, ownerId);

            try (ResultSet rs = pstmt.executeQuery()) {
                int count = 0;
                while (rs.next()) {
                    Folder folder = extractFolderFromResultSet(rs);
                    folder.setOwnerUsername(rs.getString("owner_username"));

                    // Get shared user info
                    String sharedWith = getSharedUsersString(folder.getFolderId());
                    folder.setSharedWith(sharedWith);

                    // Get counts
                    folder.setFileCount(getFileCountInFolder(folder.getFolderId()));
                    folder.setSubfolderCount(getSubfolderCount(folder.getFolderId()));

                    folders.add(folder);
                    count++;
                }
                System.out.println("✅ Found " + count + " total folders for owner " + ownerId);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error getting all folders by owner: " + e.getMessage());
            e.printStackTrace();
        }
        return folders;
    }

    /**
     * Get all folders (admin function)
     */
    public List<Folder> getAllFolders(Integer parentFolderId) {
        List<Folder> folders = new ArrayList<>();
        String sql;

        if (parentFolderId == null) {
            sql = "SELECT f.*, u.username as owner_username " +
                  "FROM folders f " +
                  "INNER JOIN users_cache u ON f.owner_id = u.user_id " +
                  "WHERE f.parent_folder_id IS NULL " +
                  "ORDER BY f.folder_name ASC";
        } else {
            sql = "SELECT f.*, u.username as owner_username " +
                  "FROM folders f " +
                  "INNER JOIN users_cache u ON f.owner_id = u.user_id " +
                  "WHERE f.parent_folder_id = ? " +
                  "ORDER BY f.folder_name ASC";
        }

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            if (parentFolderId != null) {
                pstmt.setInt(1, parentFolderId);
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Folder folder = extractFolderFromResultSet(rs);
                    folder.setOwnerUsername(rs.getString("owner_username"));

                    // Get shared user info
                    String sharedWith = getSharedUsersString(folder.getFolderId());
                    folder.setSharedWith(sharedWith);

                    // Get counts
                    folder.setFileCount(getFileCountInFolder(folder.getFolderId()));
                    folder.setSubfolderCount(getSubfolderCount(folder.getFolderId()));

                    folders.add(folder);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error getting all folders: " + e.getMessage());
            e.printStackTrace();
        }
        return folders;
    }

    /**
     * Update folder metadata (rename)
     */
    public boolean updateFolderMetadata(int folderId, String newFolderName) {
        String sql = "UPDATE folders SET folder_name = ?, updated_at = ? WHERE folder_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, newFolderName);
            pstmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            pstmt.setInt(3, folderId);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("✅ Folder renamed: ID " + folderId);
                return true;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error updating folder: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Delete folder (and all contents recursively)
     */
    public boolean deleteFolder(int folderId) {
        String sql = "DELETE FROM folders WHERE folder_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, folderId);
            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                System.out.println("✅ Folder deleted: ID " + folderId);
                return true;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error deleting folder: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Share folder with user
     */
    public boolean shareFolder(int folderId, int userId, boolean canRead, boolean canWrite) {
        String sql = "INSERT OR REPLACE INTO folder_permissions (folder_id, user_id, can_read, can_write, granted_at) " +
                     "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, folderId);
            pstmt.setInt(2, userId);
            pstmt.setBoolean(3, canRead);
            pstmt.setBoolean(4, canWrite);
            pstmt.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("✅ Folder shared: Folder ID " + folderId + " with User ID " + userId);
                return true;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error sharing folder: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Check folder permissions
     */
    public boolean hasFolderPermission(int folderId, int userId, boolean requireWrite) {
        // Check if user is owner
        String ownerCheckSql = "SELECT owner_id FROM folders WHERE folder_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(ownerCheckSql)) {
            pstmt.setInt(1, folderId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int ownerId = rs.getInt("owner_id");
                    if (ownerId == userId) {
                        return true;  // Owner has full access
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error checking folder owner: " + e.getMessage());
            return false;
        }

        // Check explicit permissions
        String permissionCheckSql = "SELECT can_read, can_write FROM folder_permissions " +
                                    "WHERE folder_id = ? AND user_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(permissionCheckSql)) {
            pstmt.setInt(1, folderId);
            pstmt.setInt(2, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    boolean canRead = rs.getBoolean("can_read");
                    boolean canWrite = rs.getBoolean("can_write");
                    return requireWrite ? canWrite : canRead;
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error checking folder permissions: " + e.getMessage());
        }
        return false;
    }

    /**
     * Get folders shared with a specific user
     * @param userId User ID to get shared folders for
     * @param parentFolderId Parent folder ID (null for root folders)
     * @return List of folders shared with the user
     */
    public List<Folder> getSharedFolders(int userId, Integer parentFolderId) {
        List<Folder> folders = new ArrayList<>();
        String sql;

        if (parentFolderId == null) {
            sql = "SELECT f.*, u.username as owner_username, fp.can_read, fp.can_write " +
                  "FROM folders f " +
                  "INNER JOIN folder_permissions fp ON f.folder_id = fp.folder_id " +
                  "INNER JOIN users_cache u ON f.owner_id = u.user_id " +
                  "WHERE fp.user_id = ? AND f.owner_id != ? AND f.parent_folder_id IS NULL " +
                  "ORDER BY f.folder_name ASC";
        } else {
            sql = "SELECT f.*, u.username as owner_username, fp.can_read, fp.can_write " +
                  "FROM folders f " +
                  "INNER JOIN folder_permissions fp ON f.folder_id = fp.folder_id " +
                  "INNER JOIN users_cache u ON f.owner_id = u.user_id " +
                  "WHERE fp.user_id = ? AND f.owner_id != ? AND f.parent_folder_id = ? " +
                  "ORDER BY f.folder_name ASC";
        }

        System.out.println("🔍 getSharedFolders: userId=" + userId + ", parentFolderId=" + parentFolderId);

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setInt(2, userId); // Exclude owned folders
            if (parentFolderId != null) {
                pstmt.setInt(3, parentFolderId);
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                int count = 0;
                while (rs.next()) {
                    Folder folder = extractFolderFromResultSet(rs);
                    folder.setOwnerUsername(rs.getString("owner_username"));

                    // Build permission string
                    boolean canRead = rs.getBoolean("can_read");
                    boolean canWrite = rs.getBoolean("can_write");
                    String permStr = "";
                    if (canRead && canWrite) {
                        permStr = " (Read+Write)";
                    } else if (canRead) {
                        permStr = " (Read)";
                    } else if (canWrite) {
                        permStr = " (Write)";
                    }

                    // Mark as shared by appending permission to sharedWith
                    folder.setSharedWith("Shared by " + folder.getOwnerUsername() + permStr);

                    // Get counts
                    folder.setFileCount(getFileCountInFolder(folder.getFolderId()));
                    folder.setSubfolderCount(getSubfolderCount(folder.getFolderId()));

                    folders.add(folder);
                    count++;
                }
                System.out.println("✅ Found " + count + " shared folders for user " + userId + " (parent: " + parentFolderId + ")");
            }
        } catch (SQLException e) {
            System.err.println("❌ Error getting shared folders: " + e.getMessage());
            e.printStackTrace();
        }
        return folders;
    }

    // ============================================
    // HELPER METHODS
    // ============================================

    /**
     * Get shared users string for a folder
     */
    private String getSharedUsersString(int folderId) {
        StringBuilder sharedUsers = new StringBuilder();
        String sql = "SELECT u.username, fp.can_read, fp.can_write " +
                     "FROM folder_permissions fp " +
                     "INNER JOIN users_cache u ON fp.user_id = u.user_id " +
                     "WHERE fp.folder_id = ? " +
                     "ORDER BY u.username";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, folderId);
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
     * Get count of files in folder
     */
    private int getFileCountInFolder(int folderId) {
        String sql = "SELECT COUNT(*) as count FROM files WHERE folder_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, folderId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("count");
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error getting file count: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Get count of subfolders
     */
    private int getSubfolderCount(int folderId) {
        String sql = "SELECT COUNT(*) as count FROM folders WHERE parent_folder_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, folderId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("count");
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error getting subfolder count: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Extract Folder from ResultSet
     */
    private Folder extractFolderFromResultSet(ResultSet rs) throws SQLException {
        int folderId = rs.getInt("folder_id");
        String folderName = rs.getString("folder_name");
        int ownerId = rs.getInt("owner_id");

        // Handle nullable parent_folder_id properly for SQLite
        Integer parentFolderId = null;
        int parentId = rs.getInt("parent_folder_id");
        if (!rs.wasNull()) {
            parentFolderId = parentId;
        }

        Timestamp createdAt = rs.getTimestamp("created_at");
        Timestamp updatedAt = rs.getTimestamp("updated_at");

        return new Folder(folderId, folderName, ownerId, parentFolderId, createdAt, updatedAt);
    }
}
