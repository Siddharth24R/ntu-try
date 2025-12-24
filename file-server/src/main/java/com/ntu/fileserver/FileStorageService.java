package com.ntu.fileserver;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * File Storage Service
 * Handles file chunk storage and retrieval
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 */
@Service
@Slf4j
public class FileStorageService {

    @Value("${storage.path:/storage}")
    private String storagePath;

    @Value("${storage.max-size-gb:10}")
    private long maxSizeGb;

    private Path storageLocation;

    /**
     * Initialize storage directory
     */
    @PostConstruct
    public void init() {
        try {
            storageLocation = Paths.get(storagePath).toAbsolutePath().normalize();
            Files.createDirectories(storageLocation);
            log.info("File storage initialized at: {}", storageLocation);
        } catch (IOException e) {
            log.error("Failed to create storage directory", e);
            throw new RuntimeException("Could not create storage directory", e);
        }
    }

    /**
     * Store a file chunk
     *
     * @param file File chunk to store
     * @param chunkId Chunk identifier
     * @return Stored file path
     */
    public String storeChunk(MultipartFile file, String chunkId) throws IOException {
        if (file.isEmpty()) {
            throw new IOException("Cannot store empty file");
        }

        // Generate unique filename
        String filename = chunkId + "_" + UUID.randomUUID();
        Path targetLocation = storageLocation.resolve(filename);

        // Check storage capacity
        if (!hasCapacity(file.getSize())) {
            throw new IOException("Insufficient storage capacity");
        }

        // Copy file
        Files.copy(file.getInputStream(), targetLocation);

        log.info("Stored chunk: {} ({} bytes)", filename, file.getSize());
        return filename;
    }

    /**
     * Retrieve a file chunk
     *
     * @param filename File name to retrieve
     * @return File bytes
     */
    public byte[] retrieveChunk(String filename) throws IOException {
        Path filePath = storageLocation.resolve(filename).normalize();

        if (!filePath.startsWith(storageLocation)) {
            throw new IOException("Invalid file path");
        }

        if (!Files.exists(filePath)) {
            throw new IOException("File not found: " + filename);
        }

        byte[] data = Files.readAllBytes(filePath);
        log.debug("Retrieved chunk: {} ({} bytes)", filename, data.length);
        return data;
    }

    /**
     * Delete a file chunk
     *
     * @param filename File name to delete
     * @return true if deleted successfully
     */
    public boolean deleteChunk(String filename) throws IOException {
        Path filePath = storageLocation.resolve(filename).normalize();

        if (!filePath.startsWith(storageLocation)) {
            throw new IOException("Invalid file path");
        }

        boolean deleted = Files.deleteIfExists(filePath);
        if (deleted) {
            log.info("Deleted chunk: {}", filename);
        }
        return deleted;
    }

    /**
     * Check if server has capacity for new file
     *
     * @param fileSize Size in bytes
     * @return true if capacity available
     */
    private boolean hasCapacity(long fileSize) {
        try {
            long usedSpace = FileUtils.sizeOfDirectory(storageLocation.toFile());
            long maxSpace = maxSizeGb * 1024 * 1024 * 1024; // Convert GB to bytes
            return (usedSpace + fileSize) < maxSpace;
        } catch (Exception e) {
            log.warn("Error checking capacity", e);
            return true; // Allow by default
        }
    }

    /**
     * Get storage statistics
     *
     * @return StorageStats
     */
    public StorageStats getStats() {
        try {
            File storageDir = storageLocation.toFile();
            long usedBytes = FileUtils.sizeOfDirectory(storageDir);
            long maxBytes = maxSizeGb * 1024 * 1024 * 1024;
            long freeBytes = maxBytes - usedBytes;
            double usedPercent = (usedBytes * 100.0) / maxBytes;

            return new StorageStats(
                    usedBytes,
                    freeBytes,
                    maxBytes,
                    usedPercent,
                    storageDir.listFiles() != null ? storageDir.listFiles().length : 0
            );
        } catch (Exception e) {
            log.error("Error calculating storage stats", e);
            return new StorageStats(0, 0, 0, 0.0, 0);
        }
    }

    /**
     * Storage statistics record
     */
    public record StorageStats(
            long usedBytes,
            long freeBytes,
            long maxBytes,
            double usedPercent,
            int fileCount
    ) {
    }
}
