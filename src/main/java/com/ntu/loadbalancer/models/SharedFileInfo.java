package com.ntu.loadbalancer.models;

import java.sql.Timestamp;

/**
 * SharedFileInfo - Represents a file shared with the current user
 * Contains file information plus permission details
 *
 * Used in the "Shared With Me" tab to display:
 * - File details
 * - Owner username
 * - Permission level (Read, Write, or Read+Write)
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 */
public class SharedFileInfo {
    private int fileId;
    private String filename;
    private String ownerUsername;
    private String filepath;
    private long fileSize;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private boolean canRead;
    private boolean canWrite;

    // Constructor
    public SharedFileInfo(int fileId, String filename, String ownerUsername,
                         String filepath, long fileSize,
                         Timestamp createdAt, Timestamp updatedAt,
                         boolean canRead, boolean canWrite) {
        this.fileId = fileId;
        this.filename = filename;
        this.ownerUsername = ownerUsername;
        this.filepath = filepath;
        this.fileSize = fileSize;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.canRead = canRead;
        this.canWrite = canWrite;
    }

    // Getters
    public int getFileId() {
        return fileId;
    }

    public String getFilename() {
        return filename;
    }

    public String getOwnerUsername() {
        return ownerUsername;
    }

    public String getFilepath() {
        return filepath;
    }

    public long getFileSize() {
        return fileSize;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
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

    /**
     * Get permission level as readable string for table display
     * @return "Read", "Write", or "Read+Write"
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
     * @return Formatted size string (e.g., "2.4 MB")
     */
    public String getFormattedSize() {
        if (fileSize < 1024)
            return fileSize + " B";
        if (fileSize < 1024 * 1024)
            return String.format("%.2f KB", fileSize / 1024.0);
        return String.format("%.2f MB", fileSize / (1024.0 * 1024.0));
    }

    /**
     * Check if user can view/open the file
     * @return true if user has Read or Read+Write permission
     */
    public boolean canView() {
        return canRead;
    }

    /**
     * Check if user can upload new version
     * @return true if user has Write or Read+Write permission
     */
    public boolean canUpload() {
        return canWrite;
    }

    /**
     * Check if user can rename the file
     * @return true if user has Read+Write permission
     */
    public boolean canRename() {
        return canRead && canWrite;
    }

    @Override
    public String toString() {
        return "SharedFileInfo{" +
                "fileId=" + fileId +
                ", filename='" + filename + '\'' +
                ", ownerUsername='" + ownerUsername + '\'' +
                ", permission='" + getPermissionLevel() + '\'' +
                ", fileSize=" + fileSize +
                '}';
    }
}
