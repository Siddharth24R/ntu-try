package com.ntu.loadbalancer.services;

import com.ntu.loadbalancer.database.FileDAO;
import com.ntu.loadbalancer.models.File;
import com.ntu.loadbalancer.models.User;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

/**
 * FileService - Handles file upload/download operations
 * Separates file I/O from database operations
 * 
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 */
public class FileService {

    private FileDAO fileDAO;
    private static final String STORAGE_PATH = "storage/files/";

    public FileService(FileDAO fileDAO) {
        this.fileDAO = fileDAO;
        initializeStorage();
    }

    /**
     * Initialize storage directory
     */
    private void initializeStorage() {
        try {
            Path storagePath = Paths.get(STORAGE_PATH);
            if (!Files.exists(storagePath)) {
                Files.createDirectories(storagePath);
                System.out.println("✅ Storage directory created: " + STORAGE_PATH);
            }
        } catch (IOException e) {
            System.err.println("❌ Failed to create storage directory: " + e.getMessage());
        }
    }

    /**
     * Upload a file
     */
    public File uploadFile(java.io.File sourceFile, User currentUser) throws IOException {
        // Create unique filename to avoid conflicts
        String uniqueFilename = System.currentTimeMillis() + "_" + sourceFile.getName();
        Path destinationPath = Paths.get(STORAGE_PATH + uniqueFilename);

        // Copy file to storage
        Files.copy(sourceFile.toPath(), destinationPath, StandardCopyOption.REPLACE_EXISTING);

        // Create file record
        File file = new File(
                sourceFile.getName(),
                currentUser.getId(),
                destinationPath.toString(),
                sourceFile.length());

        // Save to database
        return fileDAO.createFile(file);
    }

    /**
     * Download a file
     */
    public void downloadFile(File file, java.io.File destinationFile) throws IOException {
        Path sourcePath = Paths.get(file.getFilepath());

        if (!Files.exists(sourcePath)) {
            throw new IOException("File not found: " + file.getFilepath());
        }

        Files.copy(sourcePath, destinationFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    /**
     * Delete a file
     */
    public boolean deleteFile(int fileId) {
        try {
            File file = fileDAO.getFileById(fileId);
            if (file != null) {
                // Delete physical file
                Path filePath = Paths.get(file.getFilepath());
                Files.deleteIfExists(filePath);

                // Delete database record
                return fileDAO.deleteFile(fileId);
            }
        } catch (IOException e) {
            System.err.println("❌ Error deleting physical file: " + e.getMessage());
        }
        return false;
    }

    /**
     * Get user's files
     */
    public List<File> getUserFiles(int userId) {
        return fileDAO.getFilesByOwner(userId);
    }

    /**
     * Get all files (admin)
     */
    public List<File> getAllFiles() {
        return fileDAO.getAllFiles();
    }

    /**
     * Get file by ID
     */
    public File getFileById(int fileId) {
        return fileDAO.getFileById(fileId);
    }

    /**
     * Share file
     */
    public boolean shareFile(int fileId, int userId, boolean canRead, boolean canWrite) {
        return fileDAO.shareFile(fileId, userId, canRead, canWrite);
    }

    /**
     * Get shared files
     */
    public List<File> getSharedFiles(int userId) {
        return fileDAO.getSharedFiles(userId);
    }

    /**
     * Check permission
     */
    public boolean hasPermission(int fileId, int userId, boolean requireWrite) {
        return fileDAO.hasPermission(fileId, userId, requireWrite);
    }
}