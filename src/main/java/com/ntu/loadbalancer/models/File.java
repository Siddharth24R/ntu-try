package com.ntu.loadbalancer.models;
import java.sql.Timestamp;
/**
 * File entity representing a user file in the system
 * Student ID: N1431074
 * Module: SOFT40051 - Advanced Software Engineering
 */
public class File {
    private int fileId;
    private String filename;
    private int ownerId;
    private String content;
    private long fileSize;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    // Default constructor
    public File() {}
    // Constructor for new file (no ID yet)
    public File(String filename, int ownerId, String content) {
        this.filename = filename;
        this.ownerId = ownerId;
        this.content = content;
        this.fileSize = content != null ? content.length() : 0;
    }
    // Constructor for existing file (from database)
    public File(int fileId, String filename, int ownerId, String content, 
                long fileSize, Timestamp createdAt, Timestamp updatedAt) {
        this.fileId = fileId;
        this.filename = filename;
        this.ownerId = ownerId;
        this.content = content;
        this.fileSize = fileSize;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
    // Getters
    public int getFileId() { return fileId; }
    public String getFilename() { return filename; }
    public int getOwnerId() { return ownerId; }
    public String getContent() { return content; }
    public long getFileSize() { return fileSize; }
    public Timestamp getCreatedAt() { return createdAt; }
    public Timestamp getUpdatedAt() { return updatedAt; }
    // Setters
    public void setFileId(int fileId) { this.fileId = fileId; }
    public void setFilename(String filename) { this.filename = filename; }
    public void setContent(String content) { 
        this.content = content;
        this.fileSize = content != null ? content.length() : 0;
    }
    public void setFileSize(long fileSize) { this.fileSize = fileSize; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
    @Override
    public String toString() {
        return "File{" +
                "fileId=" + fileId +
                ", filename='" + filename + '\'' +
                ", ownerId=" + ownerId +
                ", fileSize=" + fileSize +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
