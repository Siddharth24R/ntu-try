package com.ntu.loadbalancer.backend.controllers;

import com.ntu.loadbalancer.backend.models.FileChunkEntity;
import com.ntu.loadbalancer.backend.models.FileEntity;
import com.ntu.loadbalancer.backend.repositories.FileRepository;
import com.ntu.loadbalancer.backend.services.FileChunkService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * File Chunk REST Controller
 * Handles file upload, download, chunking, encryption, and validation
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 *
 * Endpoints:
 * - POST /api/files/upload - Upload and chunk file
 * - GET /api/files/{id}/download - Download and reassemble file
 * - GET /api/files/{id}/chunks - Get chunk metadata
 * - GET /api/files/{id}/stats - Get chunk statistics
 * - DELETE /api/files/{id} - Delete file and chunks
 */
@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
@Slf4j
public class FileChunkController {

    private final FileChunkService fileChunkService;
    private final FileRepository fileRepository;

    /**
     * Upload a file, chunk it, encrypt, and store
     *
     * POST /api/files/upload
     *
     * Request: multipart/form-data
     * - file: File to upload
     * - userId: User ID
     * - folderId: Folder ID (optional)
     *
     * Response:
     * {
     *   "message": "File uploaded successfully",
     *   "fileId": 123,
     *   "fileName": "document.pdf",
     *   "fileSize": 5242880,
     *   "chunkCount": 5
     * }
     */
    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("userId") Integer userId,
            @RequestParam(value = "folderId", required = false) Integer folderId) {

        try {
            log.info("Uploading file: {} ({} bytes) for user {}",
                    file.getOriginalFilename(), file.getSize(), userId);

            // Create file entity
            FileEntity fileEntity = new FileEntity();
            fileEntity.setFileName(file.getOriginalFilename());
            fileEntity.setFileSize(file.getSize());
            fileEntity.setFileType(file.getContentType());
            fileEntity.setUserId(userId);
            fileEntity.setFolderId(folderId);
            fileEntity.setEncrypted(true);

            FileEntity savedFile = fileRepository.save(fileEntity);

            // Chunk and encrypt file
            byte[] fileData = file.getBytes();
            List<FileChunkEntity> chunks = fileChunkService.chunkAndEncryptFile(
                    savedFile.getFileId(),
                    fileData
            );

            log.info("File {} uploaded successfully - {} chunks created",
                    savedFile.getFileId(), chunks.size());

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "message", "File uploaded successfully",
                    "fileId", savedFile.getFileId(),
                    "fileName", savedFile.getFileName(),
                    "fileSize", savedFile.getFileSize(),
                    "chunkCount", chunks.size()
            ));

        } catch (IOException e) {
            log.error("Failed to read uploaded file", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "error", "Failed to read uploaded file",
                    "details", e.getMessage()
            ));

        } catch (Exception e) {
            log.error("Failed to upload file", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "error", "Failed to upload file",
                    "details", e.getMessage()
            ));
        }
    }

    /**
     * Download a file (reassemble chunks, decrypt, validate)
     *
     * GET /api/files/{id}/download
     *
     * Response: Binary file data
     */
    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> downloadFile(@PathVariable Integer id) {
        try {
            log.info("Downloading file ID: {}", id);

            // Get file metadata
            Optional<FileEntity> fileOpt = fileRepository.findById(id);

            if (fileOpt.isEmpty()) {
                log.warn("File not found: {}", id);
                return ResponseEntity.notFound().build();
            }

            FileEntity file = fileOpt.get();

            // Reassemble, decrypt, and validate
            byte[] fileData = fileChunkService.reassembleFile(id);

            log.info("File {} downloaded successfully ({} bytes)",
                    id, fileData.length);

            // Set headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(
                    file.getFileType() != null ? file.getFileType() : "application/octet-stream"
            ));
            headers.setContentDispositionFormData("attachment", file.getFileName());
            headers.setContentLength(fileData.length);

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(fileData);

        } catch (Exception e) {
            log.error("Failed to download file {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get chunk metadata for a file
     *
     * GET /api/files/{id}/chunks
     *
     * Response:
     * [
     *   {
     *     "chunkId": 1,
     *     "chunkNumber": 0,
     *     "chunkSize": 1048576,
     *     "crc32Checksum": 123456789,
     *     "encrypted": true
     *   },
     *   ...
     * ]
     */
    @GetMapping("/{id}/chunks")
    public ResponseEntity<Map<String, Object>> getChunkMetadata(@PathVariable Integer id) {
        try {
            log.debug("Retrieving chunk metadata for file ID: {}", id);

            Optional<FileEntity> fileOpt = fileRepository.findById(id);

            if (fileOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                        "error", "File not found",
                        "fileId", id
                ));
            }

            FileEntity file = fileOpt.get();

            return ResponseEntity.ok(Map.of(
                    "fileId", file.getFileId(),
                    "fileName", file.getFileName(),
                    "chunkCount", file.getChunkCount() != null ? file.getChunkCount() : 0
            ));

        } catch (Exception e) {
            log.error("Failed to get chunk metadata for file {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "error", "Failed to retrieve chunk metadata",
                    "details", e.getMessage()
            ));
        }
    }

    /**
     * Get chunk statistics for a file
     *
     * GET /api/files/{id}/stats
     *
     * Response:
     * {
     *   "chunkCount": 5,
     *   "totalOriginalSize": 5242880,
     *   "totalEncryptedSize": 5242896,
     *   "allEncrypted": true,
     *   "compressionRatio": 1.000003
     * }
     */
    @GetMapping("/{id}/stats")
    public ResponseEntity<FileChunkService.ChunkStatistics> getChunkStatistics(@PathVariable Integer id) {
        try {
            log.debug("Retrieving chunk statistics for file ID: {}", id);

            FileChunkService.ChunkStatistics stats = fileChunkService.getChunkStatistics(id);

            return ResponseEntity.ok(stats);

        } catch (Exception e) {
            log.error("Failed to get chunk statistics for file {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Delete a file and all its chunks
     *
     * DELETE /api/files/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteFile(@PathVariable Integer id) {
        try {
            log.info("Deleting file ID: {}", id);

            Optional<FileEntity> fileOpt = fileRepository.findById(id);

            if (fileOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                        "error", "File not found",
                        "fileId", id
                ));
            }

            // Delete chunks first
            fileChunkService.deleteChunks(id);

            // Delete file metadata
            fileRepository.deleteById(id);

            log.info("File {} deleted successfully", id);

            return ResponseEntity.ok(Map.of(
                    "message", "File deleted successfully",
                    "fileId", id
            ));

        } catch (Exception e) {
            log.error("Failed to delete file {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "error", "Failed to delete file",
                    "details", e.getMessage()
            ));
        }
    }

    /**
     * List all files for a user
     *
     * GET /api/files/user/{userId}
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<FileEntity>> getUserFiles(@PathVariable Integer userId) {
        log.debug("Retrieving files for user ID: {}", userId);
        List<FileEntity> files = fileRepository.findByUserId(userId);
        return ResponseEntity.ok(files);
    }

    /**
     * List all files in a folder
     *
     * GET /api/files/folder/{folderId}
     */
    @GetMapping("/folder/{folderId}")
    public ResponseEntity<List<FileEntity>> getFolderFiles(@PathVariable Integer folderId) {
        log.debug("Retrieving files for folder ID: {}", folderId);
        List<FileEntity> files = fileRepository.findByFolderId(folderId);
        return ResponseEntity.ok(files);
    }
}
