package com.ntu.loadbalancer.backend.repositories;

import com.ntu.loadbalancer.backend.models.FileChunkEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA Repository for File Chunks
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 */
@Repository
public interface FileChunkRepository extends JpaRepository<FileChunkEntity, Integer> {

    List<FileChunkEntity> findByFileIdOrderByChunkNumberAsc(Integer fileId);

    List<FileChunkEntity> findByServerId(Integer serverId);

    @Query("SELECT COUNT(c) FROM FileChunkEntity c WHERE c.fileId = :fileId")
    Integer countChunksByFileId(Integer fileId);

    @Query("SELECT c FROM FileChunkEntity c WHERE c.fileId = :fileId AND c.chunkNumber = :chunkNumber")
    FileChunkEntity findByFileIdAndChunkNumber(Integer fileId, Integer chunkNumber);

    void deleteByFileId(Integer fileId);
}
