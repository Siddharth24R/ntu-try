package com.ntu.loadbalancer.models;

import java.sql.Timestamp;

/**
 * FileItem - Unified representation of both Files and Folders for UI display
 * This allows both files and folders to be shown in the same table/list view
 *
 * Google Drive / OneDrive style - treats folders and files similarly
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 */
public class FileItem {
    private int id;
    private String name;
    private String type;  // "FILE" or "FOLDER"
    private String size;  // Formatted size string
    private String owner;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private String sharedWith;
    private int ownerId;
    private Integer parentFolderId;  // Only for files - which folder they're in

    // Original objects
    private File file;
    private Folder folder;

    // Constructor for File
    public FileItem(File file) {
        this.file = file;
        this.id = file.getFileId();
        this.name = file.getFilename();
        this.type = "FILE";
        this.size = file.getFormattedSize();
        this.owner = file.getOwnerUsername();
        this.createdAt = file.getCreatedAt();
        this.updatedAt = file.getUpdatedAt();
        this.sharedWith = file.getSharedWith();
        this.ownerId = file.getOwnerId();
    }

    // Constructor for Folder
    public FileItem(Folder folder) {
        this.folder = folder;
        this.id = folder.getFolderId();
        this.name = folder.getFolderName();
        this.type = "FOLDER";
        this.size = folder.getFormattedSize();
        this.owner = folder.getOwnerUsername();
        this.createdAt = folder.getCreatedAt();
        this.updatedAt = folder.getUpdatedAt();
        this.sharedWith = folder.getSharedWith();
        this.ownerId = folder.getOwnerId();
        this.parentFolderId = folder.getParentFolderId();
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public String getSize() {
        return size;
    }

    public String getOwner() {
        return owner;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public String getSharedWith() {
        return sharedWith;
    }

    public int getOwnerId() {
        return ownerId;
    }

    public Integer getParentFolderId() {
        return parentFolderId;
    }

    // Type checks
    public boolean isFile() {
        return "FILE".equals(type);
    }

    public boolean isFolder() {
        return "FOLDER".equals(type);
    }

    // Get original objects
    public File getFile() {
        return file;
    }

    public Folder getFolder() {
        return folder;
    }

    /**
     * Get icon for display
     * @return Emoji icon representing file or folder
     */
    public String getIcon() {
        if (isFolder()) {
            return "📁";
        } else {
            // Determine icon based on file extension
            String extension = getFileExtension(name);
            return switch (extension) {
                case "pdf" -> "📄";
                case "doc", "docx" -> "📝";
                case "xls", "xlsx", "csv" -> "📊";
                case "ppt", "pptx" -> "📽";
                case "jpg", "jpeg", "png", "gif", "bmp", "webp" -> "🖼";
                case "mp4", "avi", "mkv", "mov" -> "🎥";
                case "mp3", "wav", "flac", "aac" -> "🎵";
                case "zip", "rar", "7z", "tar", "gz" -> "📦";
                case "txt" -> "📃";
                default -> "📄";
            };
        }
    }

    /**
     * Get formatted created date
     */
    public String getFormattedCreatedAt() {
        return createdAt != null ?
            createdAt.toString().substring(0, 16).replace("T", " ") : "";
    }

    /**
     * Get formatted updated date
     */
    public String getFormattedUpdatedAt() {
        return updatedAt != null ?
            updatedAt.toString().substring(0, 16).replace("T", " ") : "";
    }

    /**
     * Helper: Get file extension
     */
    private String getFileExtension(String filename) {
        if (filename == null) return "";
        int lastDot = filename.lastIndexOf('.');
        if (lastDot > 0 && lastDot < filename.length() - 1) {
            return filename.substring(lastDot + 1).toLowerCase();
        }
        return "";
    }

    @Override
    public String toString() {
        return "FileItem{" +
                "type='" + type + '\'' +
                ", name='" + name + '\'' +
                ", size='" + size + '\'' +
                '}';
    }
}
