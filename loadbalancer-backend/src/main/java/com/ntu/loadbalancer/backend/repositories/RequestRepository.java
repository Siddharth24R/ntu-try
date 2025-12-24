package com.ntu.loadbalancer.backend.repositories;

import com.ntu.loadbalancer.backend.models.RequestEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Spring Data JPA Repository for Request Queue
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 */
@Repository
public interface RequestRepository extends JpaRepository<RequestEntity, Integer> {

    List<RequestEntity> findByStatus(RequestEntity.RequestStatus status);

    List<RequestEntity> findByUserId(Integer userId);

    List<RequestEntity> findByAssignedServerId(Integer serverId);

    @Query("SELECT r FROM RequestEntity r WHERE r.status = 'QUEUED' ORDER BY r.queuedAt ASC")
    List<RequestEntity> findQueuedRequestsFCFS();

    @Query("SELECT r FROM RequestEntity r WHERE r.status = 'QUEUED' ORDER BY r.estimatedTimeMs ASC")
    List<RequestEntity> findQueuedRequestsSJN();

    @Query("SELECT r FROM RequestEntity r WHERE r.status = 'QUEUED' ORDER BY r.priority DESC, r.age DESC")
    List<RequestEntity> findQueuedRequestsByPriority();

    @Query("SELECT COUNT(r) FROM RequestEntity r WHERE r.status = 'QUEUED'")
    Long countQueuedRequests();

    @Query("SELECT COUNT(r) FROM RequestEntity r WHERE r.status = 'PROCESSING'")
    Long countProcessingRequests();

    @Query("SELECT r FROM RequestEntity r WHERE r.status = 'PROCESSING' AND r.startedAt < :threshold")
    List<RequestEntity> findStuckRequests(LocalDateTime threshold);

    @Modifying
    @Query("UPDATE RequestEntity r SET r.age = r.age + 1, r.priority = CAST((1.0 / (r.estimatedTimeMs + 1)) + (r.age * :agingFactor) AS int) WHERE r.status = 'QUEUED'")
    void incrementAges(double agingFactor);

    @Query("SELECT AVG(r.actualTimeMs) FROM RequestEntity r WHERE r.status = 'COMPLETED' AND r.actualTimeMs IS NOT NULL")
    Double getAverageProcessingTime();

    Long countByStatus(RequestEntity.RequestStatus status);
}
