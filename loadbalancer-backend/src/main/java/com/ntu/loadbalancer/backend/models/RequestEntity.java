package com.ntu.loadbalancer.backend.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * JPA Entity for Request Queue
 * Supports FCFS, SJN, RR, and Aging scheduling
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 */
@Entity
@Table(name = "request_queue")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RequestEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "request_id")
    private Integer requestId;

    @Enumerated(EnumType.STRING)
    @Column(name = "request_type", nullable = false)
    private RequestType requestType;

    @Column(name = "filename", nullable = false)
    private String filename;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "file_id")
    private Integer fileId;

    @Column(name = "estimated_time_ms")
    private Integer estimatedTimeMs = 0;

    @Column(name = "actual_time_ms")
    private Integer actualTimeMs;

    @Column(name = "priority")
    private Integer priority = 0;

    @Column(name = "age")
    private Integer age = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private RequestStatus status = RequestStatus.QUEUED;

    @Column(name = "assigned_server_id")
    private Integer assignedServerId;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "queued_at", updatable = false)
    private LocalDateTime queuedAt;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @PrePersist
    protected void onCreate() {
        queuedAt = LocalDateTime.now();
    }

    public enum RequestType {
        UPLOAD, DOWNLOAD, DELETE, READ, WRITE
    }

    public enum RequestStatus {
        QUEUED, PROCESSING, COMPLETED, FAILED
    }

    /**
     * Calculate dynamic priority for aging mechanism
     * Priority = (1 / estimatedTime) + (age * agingFactor)
     */
    public double calculateDynamicPriority(double agingFactor) {
        double timePriority = estimatedTimeMs > 0 ? (1.0 / estimatedTimeMs) : 1.0;
        return timePriority + (age * agingFactor);
    }

    /**
     * Mark request as started
     */
    public void markStarted(Integer serverId) {
        this.status = RequestStatus.PROCESSING;
        this.assignedServerId = serverId;
        this.startedAt = LocalDateTime.now();
    }

    /**
     * Mark request as completed
     */
    public void markCompleted() {
        this.status = RequestStatus.COMPLETED;
        this.completedAt = LocalDateTime.now();
        if (startedAt != null) {
            this.actualTimeMs = (int) java.time.Duration.between(startedAt, completedAt).toMillis();
        }
    }

    /**
     * Mark request as failed
     */
    public void markFailed(String error) {
        this.status = RequestStatus.FAILED;
        this.errorMessage = error;
        this.completedAt = LocalDateTime.now();
    }
}
