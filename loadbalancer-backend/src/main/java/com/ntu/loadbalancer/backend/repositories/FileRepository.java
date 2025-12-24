package com.ntu.loadbalancer.backend.repositories;

import com.ntu.loadbalancer.backend.models.FileEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA Repository for Files
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 */
@Repository
public interface FileRepository extends JpaRepository<FileEntity, Integer> {

    List<FileEntity> findByOwnerId(Integer ownerId);

    List<FileEntity> findByUserId(Integer userId);

    List<FileEntity> findByFolderId(Integer folderId);

    List<FileEntity> findByOwnerIdAndFolderId(Integer ownerId, Integer folderId);

    List<FileEntity> findByOwnerIdAndFolderIdIsNull(Integer ownerId);

    @Query("SELECT f FROM FileEntity f WHERE f.lastSync IS NULL OR f.lastSync < f.updatedAt")
    List<FileEntity> findUnsyncedFiles();

    @Query("SELECT SUM(f.fileSize) FROM FileEntity f WHERE f.ownerId = :ownerId")
    Long getTotalSizeByOwner(Integer ownerId);

    @Query("SELECT COUNT(f) FROM FileEntity f WHERE f.ownerId = :ownerId")
    Long countFilesByOwner(Integer ownerId);
}
