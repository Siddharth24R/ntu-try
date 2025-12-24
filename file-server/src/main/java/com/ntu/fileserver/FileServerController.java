package com.ntu.fileserver;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

/**
 * File Server REST Controller
 * Handles file chunk upload, download, and management
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 */
@RestController
@RequiredArgsConstructor
@Slf4j
public class FileServerController {

    private final FileStorageService storageService;

    @Value("${spring.application.name:file-server}")
    private String serverName;

    /**
     * Health check endpoint
     *
     * GET /health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        FileStorageService.StorageStats stats = storageService.getStats();

        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "serverName", serverName,
                "storage", Map.of(
                        "usedPercent", stats.usedPercent(),
                        "fileCount", stats.fileCount()
                )
        ));
    }

    /**
     * Upload a file chunk
     *
     * POST /api/chunks/upload
     */
    @PostMapping("/api/chunks/upload")
    public ResponseEntity<Map<String, Object>> uploadChunk(
            @RequestParam("file") MultipartFile file,
            @RequestParam("chunkId") String chunkId) {

        try {
            log.info("Uploading chunk: {} ({} bytes)", chunkId, file.getSize());

            String filename = storageService.storeChunk(file, chunkId);

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "message", "Chunk uploaded successfully",
                    "chunkId", chunkId,
                    "filename", filename,
                    "size", file.getSize()
            ));

        } catch (IOException e) {
            log.error("Failed to upload chunk: {}", chunkId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "error", "Failed to upload chunk",
                    "details", e.getMessage()
            ));
        }
    }

    /**
     * Download a file chunk
     *
     * GET /api/chunks/{filename}
     */
    @GetMapping("/api/chunks/{filename}")
    public ResponseEntity<byte[]> downloadChunk(@PathVariable String filename) {
        try {
            log.info("Downloading chunk: {}", filename);

            byte[] data = storageService.retrieveChunk(filename);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", filename);
            headers.setContentLength(data.length);

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(data);

        } catch (IOException e) {
            log.error("Failed to download chunk: {}", filename, e);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Delete a file chunk
     *
     * DELETE /api/chunks/{filename}
     */
    @DeleteMapping("/api/chunks/{filename}")
    public ResponseEntity<Map<String, Object>> deleteChunk(@PathVariable String filename) {
        try {
            log.info("Deleting chunk: {}", filename);

            boolean deleted = storageService.deleteChunk(filename);

            if (deleted) {
                return ResponseEntity.ok(Map.of(
                        "message", "Chunk deleted successfully",
                        "filename", filename
                ));
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                        "error", "Chunk not found",
                        "filename", filename
                ));
            }

        } catch (IOException e) {
            log.error("Failed to delete chunk: {}", filename, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "error", "Failed to delete chunk",
                    "details", e.getMessage()
            ));
        }
    }

    /**
     * Get storage statistics
     *
     * GET /api/stats
     */
    @GetMapping("/api/stats")
    public ResponseEntity<FileStorageService.StorageStats> getStats() {
        log.debug("Retrieving storage statistics");
        FileStorageService.StorageStats stats = storageService.getStats();
        return ResponseEntity.ok(stats);
    }

    /**
     * Get server info
     *
     * GET /api/info
     */
    @GetMapping("/api/info")
    public ResponseEntity<Map<String, Object>> getInfo() {
        FileStorageService.StorageStats stats = storageService.getStats();

        return ResponseEntity.ok(Map.of(
                "serverName", serverName,
                "status", "RUNNING",
                "storage", stats
        ));
    }
}
