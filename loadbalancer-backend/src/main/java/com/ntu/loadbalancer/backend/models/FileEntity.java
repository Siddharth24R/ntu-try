package com.ntu.loadbalancer.backend.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * JPA Entity for Files
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 */
@Entity
@Table(name = "files")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "file_id")
    private Integer fileId;

    @Column(name = "filename", nullable = false)
    private String fileName;

    @Column(name = "file_type")
    private String fileType;

    @Column(name = "owner_id", nullable = false)
    private Integer ownerId;

    @Column(name = "user_id")
    private Integer userId;

    @Column(name = "folder_id")
    private Integer folderId;

    @Column(name = "file_size")
    private Long fileSize = 0L;

    @Column(name = "chunk_count")
    private Integer chunkCount = 0;

    @Column(name = "checksum_crc32")
    private Long checksumCrc32;

    @Column(name = "encryption_enabled")
    private Boolean encrypted = true;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "last_sync")
    private LocalDateTime lastSync;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
