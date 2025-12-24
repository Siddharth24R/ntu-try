package com.ntu.loadbalancer.models;

import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * File entity representing a user file in the system
 * MODIFIED to support actual file uploads (not just text)
 * 
 * Student ID: N1431074
 * Module: SOFT40051 - Advanced Software Engineering
 */
public class File {
    private int fileId;
    private String filename;
    private int ownerId;
    private Integer folderId; // NEW: Which folder this file is in (null = root)
    private String ownerUsername; // NEW: For display in table
    private String filepath; // NEW: Path to actual file on disk
    private String content; // DEPRECATED: Keep for backwards compatibility
    private long fileSize;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private String sharedWith; // NEW: Display shared users in "Shared With" column

    // Default constructor
    public File() {
    }

    // Constructor for new file upload
    public File(String filename, int ownerId, String filepath, long fileSize) {
        this.filename = filename;
        this.ownerId = ownerId;
        this.filepath = filepath;
        this.fileSize = fileSize;
        this.createdAt = Timestamp.valueOf(LocalDateTime.now());
        this.updatedAt = Timestamp.valueOf(LocalDateTime.now());
    }

    // Constructor for existing file (from database)
    public File(int fileId, String filename, int ownerId, String filepath,
            long fileSize, Timestamp createdAt, Timestamp updatedAt) {
        this.fileId = fileId;
        this.filename = filename;
        this.ownerId = ownerId;
        this.filepath = filepath;
        this.fileSize = fileSize;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters
    public int getFileId() {
        return fileId;
    }

    public String getFilename() {
        return filename;
    }

    public int getOwnerId() {
        return ownerId;
    }

    public String getOwnerUsername() {
        return ownerUsername;
    }

    public String getFilepath() {
        return filepath;
    }

    public String getContent() {
        return content;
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

    public String getSharedWith() {
        return sharedWith != null ? sharedWith : "";
    }

    public Integer getFolderId() {
        return folderId;
    }

    // Setters
    public void setFileId(int fileId) {
        this.fileId = fileId;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public void setOwnerUsername(String ownerUsername) {
        this.ownerUsername = ownerUsername;
    }

    public void setFilepath(String filepath) {
        this.filepath = filepath;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public void setSharedWith(String sharedWith) {
        this.sharedWith = sharedWith;
    }

    public void setFolderId(Integer folderId) {
        this.folderId = folderId;
    }

    // Helper method for formatted file size display
    public String getFormattedSize() {
        if (fileSize < 1024)
            return fileSize + " B";
        if (fileSize < 1024 * 1024)
            return String.format("%.2f KB", fileSize / 1024.0);
        return String.format("%.2f MB", fileSize / (1024.0 * 1024.0));
    }

    @Override
    public String toString() {
        return "File{" +
                "fileId=" + fileId +
                ", filename='" + filename + '\'' +
                ", ownerId=" + ownerId +
                ", filepath='" + filepath + '\'' +
                ", fileSize=" + fileSize +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}