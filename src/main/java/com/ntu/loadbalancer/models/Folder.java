package com.ntu.loadbalancer.models;

import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * Folder entity representing a directory in the file system
 * Similar to File but represents folders/directories
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 */
public class Folder {
    private int folderId;
    private String folderName;
    private int ownerId;
    private String ownerUsername;
    private Integer parentFolderId;  // null = root folder
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private String sharedWith;  // Display shared users
    private int fileCount;  // Number of files in this folder
    private int subfolderCount;  // Number of subfolders

    // Default constructor
    public Folder() {
    }

    // Constructor for new folder creation
    public Folder(String folderName, int ownerId, Integer parentFolderId) {
        this.folderName = folderName;
        this.ownerId = ownerId;
        this.parentFolderId = parentFolderId;
        this.createdAt = Timestamp.valueOf(LocalDateTime.now());
        this.updatedAt = Timestamp.valueOf(LocalDateTime.now());
    }

    // Constructor for existing folder (from database)
    public Folder(int folderId, String folderName, int ownerId,
                  Integer parentFolderId, Timestamp createdAt, Timestamp updatedAt) {
        this.folderId = folderId;
        this.folderName = folderName;
        this.ownerId = ownerId;
        this.parentFolderId = parentFolderId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters
    public int getFolderId() {
        return folderId;
    }

    public String getFolderName() {
        return folderName;
    }

    public int getOwnerId() {
        return ownerId;
    }

    public String getOwnerUsername() {
        return ownerUsername;
    }

    public Integer getParentFolderId() {
        return parentFolderId;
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

    public int getFileCount() {
        return fileCount;
    }

    public int getSubfolderCount() {
        return subfolderCount;
    }

    /**
     * Check if this is a root folder
     */
    public boolean isRootFolder() {
        return parentFolderId == null;
    }

    // Setters
    public void setFolderId(int folderId) {
        this.folderId = folderId;
    }

    public void setFolderName(String folderName) {
        this.folderName = folderName;
    }

    public void setOwnerId(int ownerId) {
        this.ownerId = ownerId;
    }

    public void setOwnerUsername(String ownerUsername) {
        this.ownerUsername = ownerUsername;
    }

    public void setParentFolderId(Integer parentFolderId) {
        this.parentFolderId = parentFolderId;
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

    public void setFileCount(int fileCount) {
        this.fileCount = fileCount;
    }

    public void setSubfolderCount(int subfolderCount) {
        this.subfolderCount = subfolderCount;
    }

    /**
     * Get display size for UI (shows file count)
     */
    public String getFormattedSize() {
        return fileCount + " item" + (fileCount != 1 ? "s" : "");
    }

    @Override
    public String toString() {
        return "Folder{" +
                "folderId=" + folderId +
                ", folderName='" + folderName + '\'' +
                ", ownerId=" + ownerId +
                ", parentFolderId=" + parentFolderId +
                ", fileCount=" + fileCount +
                '}';
    }
}
