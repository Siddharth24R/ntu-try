package com.ntu.loadbalancer.backend.services;

import com.ntu.loadbalancer.backend.models.FileChunkEntity;
import com.ntu.loadbalancer.backend.models.FileEntity;
import com.ntu.loadbalancer.backend.repositories.FileChunkRepository;
import com.ntu.loadbalancer.backend.repositories.FileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * File Chunking Service
 * Splits files into 1MB chunks, encrypts them, and calculates CRC32 checksums
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 *
 * Features:
 * - Configurable chunk size (default 1MB)
 * - AES encryption per chunk
 * - CRC32 validation per chunk
 * - Database persistence
 * - File reassembly with validation
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class FileChunkService {

    private final FileChunkRepository chunkRepository;
    private final FileRepository fileRepository;
    private final EncryptionService encryptionService;
    private final CRC32ValidationService crc32Service;

    @Value("${loadbalancer.file-chunking.chunk-size-bytes:1048576}")
    private int chunkSize; // Default 1MB

    /**
     * Chunk, encrypt, and store a file
     *
     * @param fileId File ID
     * @param fileData Raw file data
     * @return List of created chunks
     */
    @Transactional
    public List<FileChunkEntity> chunkAndEncryptFile(Integer fileId, byte[] fileData) {
        log.info("Chunking file ID {} ({} bytes) with chunk size {} bytes",
                fileId, fileData.length, chunkSize);

        FileEntity file = fileRepository.findById(fileId)
                .orElseThrow(() -> new RuntimeException("File not found: " + fileId));

        List<FileChunkEntity> chunks = new ArrayList<>();
        int offset = 0;
        int chunkNumber = 0;

        while (offset < fileData.length) {
            // Extract chunk
            int length = Math.min(chunkSize, fileData.length - offset);
            byte[] chunkData = Arrays.copyOfRange(fileData, offset, offset + length);

            // Calculate CRC32 BEFORE encryption
            long crc32 = crc32Service.calculateCRC32(chunkData);

            // Encrypt chunk
            byte[] encryptedData = encryptionService.encrypt(chunkData);

            // Create chunk entity
            FileChunkEntity chunk = new FileChunkEntity();
            chunk.setFileId(fileId);
            chunk.setChunkNumber(chunkNumber);
            chunk.setChunkData(encryptedData);
            chunk.setChunkSize(length);
            chunk.setCrc32Checksum(crc32);
            chunk.setEncrypted(true);

            chunks.add(chunkRepository.save(chunk));

            log.debug("Created chunk {} for file {} (size: {}, CRC32: {})",
                    chunkNumber, fileId, length, crc32);

            chunkNumber++;
            offset += length;
        }

        // Update file metadata
        file.setChunkCount(chunks.size());
        fileRepository.save(file);

        log.info("Successfully chunked file {} into {} chunks", fileId, chunks.size());
        return chunks;
    }

    /**
     * Reassemble, decrypt, and validate a file
     *
     * @param fileId File ID
     * @return Reassembled file data
     */
    @Transactional(readOnly = true)
    public byte[] reassembleFile(Integer fileId) {
        log.info("Reassembling file ID {}", fileId);

        // Get all chunks in order
        List<FileChunkEntity> chunks = chunkRepository.findByFileIdOrderByChunkNumberAsc(fileId);

        if (chunks.isEmpty()) {
            throw new RuntimeException("No chunks found for file ID: " + fileId);
        }

        log.debug("Found {} chunks for file {}", chunks.size(), fileId);

        ByteArrayOutputStream output = new ByteArrayOutputStream();

        for (FileChunkEntity chunk : chunks) {
            // Decrypt chunk
            byte[] decryptedData = encryptionService.decrypt(chunk.getChunkData());

            // Validate CRC32
            boolean isValid = crc32Service.validate(decryptedData, chunk.getCrc32Checksum());
            if (!isValid) {
                throw new RuntimeException(
                        String.format("CRC32 validation failed for chunk %d of file %d",
                                chunk.getChunkNumber(), fileId)
                );
            }

            // Append to output
            output.write(decryptedData, 0, chunk.getChunkSize());

            log.trace("Reassembled chunk {} ({} bytes)",
                    chunk.getChunkNumber(), chunk.getChunkSize());
        }

        byte[] reassembledData = output.toByteArray();
        log.info("Successfully reassembled file {} ({} bytes from {} chunks)",
                fileId, reassembledData.length, chunks.size());

        return reassembledData;
    }

    /**
     * Delete all chunks for a file
     *
     * @param fileId File ID
     */
    @Transactional
    public void deleteChunks(Integer fileId) {
        log.info("Deleting all chunks for file ID {}", fileId);
        chunkRepository.deleteByFileId(fileId);
    }

    /**
     * Get chunk statistics
     *
     * @param fileId File ID
     * @return ChunkStatistics
     */
    public ChunkStatistics getChunkStatistics(Integer fileId) {
        List<FileChunkEntity> chunks = chunkRepository.findByFileIdOrderByChunkNumberAsc(fileId);

        long totalSize = chunks.stream().mapToLong(FileChunkEntity::getChunkSize).sum();
        long totalEncryptedSize = chunks.stream()
                .mapToLong(c -> c.getChunkData().length)
                .sum();

        return new ChunkStatistics(
                chunks.size(),
                totalSize,
                totalEncryptedSize,
                chunks.stream().allMatch(FileChunkEntity::getEncrypted)
        );
    }

    /**
     * Chunk statistics record
     */
    public record ChunkStatistics(
            int chunkCount,
            long totalOriginalSize,
            long totalEncryptedSize,
            boolean allEncrypted
    ) {
        public double compressionRatio() {
            if (totalOriginalSize == 0) return 0.0;
            return (double) totalEncryptedSize / totalOriginalSize;
        }

        @Override
        public String toString() {
            return String.format("Chunks: %d, Original: %d bytes, Encrypted: %d bytes, Ratio: %.2f",
                    chunkCount, totalOriginalSize, totalEncryptedSize, compressionRatio());
        }
    }
}
