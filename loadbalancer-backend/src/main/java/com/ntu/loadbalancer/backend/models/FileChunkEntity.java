package com.ntu.loadbalancer.backend.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * JPA Entity for File Chunks
 * Stores encrypted file chunks with CRC32 checksums
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 */
@Entity
@Table(name = "file_chunks",
       uniqueConstraints = @UniqueConstraint(columnNames = {"file_id", "chunk_number"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileChunkEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "chunk_id")
    private Integer chunkId;

    @Column(name = "file_id", nullable = false)
    private Integer fileId;

    @Column(name = "chunk_number", nullable = false)
    private Integer chunkNumber;

    @Lob
    @Column(name = "chunk_data", nullable = false, columnDefinition = "MEDIUMBLOB")
    private byte[] chunkData;

    @Column(name = "chunk_size", nullable = false)
    private Integer chunkSize;

    @Column(name = "crc32_checksum", nullable = false)
    private Long crc32Checksum;

    @Column(name = "encrypted")
    private Boolean encrypted = true;

    @Column(name = "server_id")
    private Integer serverId;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
