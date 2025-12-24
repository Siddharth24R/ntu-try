package com.ntu.loadbalancer.models;

import java.sql.Timestamp;

/**
 * SharedItemInfo - Represents a file OR folder shared with the current user
 * Unified model for displaying both files and folders in "Shared With Me" tab
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 */
public class SharedItemInfo {
    private int itemId;
    private String itemName;
    private String ownerUsername;
    private String filepath; // For files only
    private String itemType; // "File" or "Folder"
    private long fileSize; // 0 for folders
    private Timestamp updatedAt;
    private boolean canRead;
    private boolean canWrite;
    private boolean isFolder;

    // Constructor for shared FILE
    public SharedItemInfo(int fileId, String filename, String ownerUsername,
                         String filepath, long fileSize, Timestamp updatedAt,
                         boolean canRead, boolean canWrite) {
        this.itemId = fileId;
        this.itemName = filename;
        this.ownerUsername = ownerUsername;
        this.filepath = filepath;
        this.itemType = "File";
        this.fileSize = fileSize;
        this.updatedAt = updatedAt;
        this.canRead = canRead;
        this.canWrite = canWrite;
        this.isFolder = false;
    }

    // Constructor for shared FOLDER
    public SharedItemInfo(int folderId, String folderName, String ownerUsername,
                         Timestamp updatedAt, boolean canRead, boolean canWrite,
                         boolean isFolderFlag) {
        this.itemId = folderId;
        this.itemName = folderName;
        this.ownerUsername = ownerUsername;
        this.itemType = "Folder";
        this.fileSize = 0;
        this.updatedAt = updatedAt;
        this.canRead = canRead;
        this.canWrite = canWrite;
        this.isFolder = true;
    }

    // Getters
    public int getItemId() {
        return itemId;
    }

    public int getFileId() {
        return itemId; // For compatibility with SharedFileInfo
    }

    public String getFilename() {
        return itemName; // For compatibility with SharedFileInfo
    }

    public String getItemName() {
        return itemName;
    }

    public String getOwnerUsername() {
        return ownerUsername;
    }

    public String getFilepath() {
        return filepath;
    }

    public String getItemType() {
        return itemType;
    }

    public long getFileSize() {
        return fileSize;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public boolean isCanRead() {
        return canRead;
    }

    public boolean isCanWrite() {
        return canWrite;
    }

    public boolean isFolder() {
        return isFolder;
    }

    /**
     * Check if user can view/open the file
     */
    public boolean canView() {
        return canRead;
    }

    /**
     * Check if user can upload new version
     */
    public boolean canUpload() {
        return canWrite;
    }

    /**
     * Get icon for display
     */
    public String getIcon() {
        return isFolder ? "📁" : "📄";
    }

    /**
     * Get permission level as readable string for table display
     */
    public String getPermissionLevel() {
        if (canRead && canWrite) {
            return "Read+Write";
        } else if (canRead) {
            return "Read";
        } else if (canWrite) {
            return "Write";
        } else {
            return "None";
        }
    }

    /**
     * Get formatted file size for display
     */
    public String getFormattedSize() {
        if (isFolder) {
            return "-"; // Folders don't have size
        }
        if (fileSize < 1024)
            return fileSize + " B";
        if (fileSize < 1024 * 1024)
            return String.format("%.2f KB", fileSize / 1024.0);
        return String.format("%.2f MB", fileSize / (1024.0 * 1024.0));
    }

    @Override
    public String toString() {
        return "SharedItemInfo{" +
                "itemId=" + itemId +
                ", itemName='" + itemName + '\'' +
                ", ownerUsername='" + ownerUsername + '\'' +
                ", itemType='" + itemType + '\'' +
                ", permission='" + getPermissionLevel() + '\'' +
                '}';
    }
}
