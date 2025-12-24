package com.ntu.loadbalancer.backend.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * JPA Entity for Server Registry
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 */
@Entity
@Table(name = "server_registry")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ServerEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "server_id")
    private Integer serverId;

    @Column(name = "server_name", unique = true, nullable = false, length = 100)
    private String serverName;

    @Column(name = "endpoint", nullable = false)
    private String endpoint;

    @Column(name = "container_id", length = 100)
    private String containerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private ServerStatus status = ServerStatus.UNKNOWN;

    @Column(name = "load_percent")
    private Double loadPercent = 0.0;

    @Column(name = "cpu_usage")
    private Double cpuUsage = 0.0;

    @Column(name = "memory_usage")
    private Double memoryUsage = 0.0;

    @Column(name = "max_connections")
    private Integer maxConnections = 100;

    @Column(name = "active_connections")
    private Integer activeConnections = 0;

    @Column(name = "total_requests")
    private Long totalRequests = 0L;

    @Column(name = "failed_requests")
    private Long failedRequests = 0L;

    @Column(name = "last_health_check")
    private LocalDateTime lastHealthCheck;

    @Column(name = "registered_at", updatable = false)
    private LocalDateTime registeredAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        registeredAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum ServerStatus {
        HEALTHY, UNHEALTHY, UNKNOWN
    }

    /**
     * Calculate failure rate percentage
     */
    public double getFailureRate() {
        if (totalRequests == 0) return 0.0;
        return (failedRequests.doubleValue() / totalRequests.doubleValue()) * 100.0;
    }

    /**
     * Increment request counters
     */
    public void incrementRequests(boolean success) {
        totalRequests++;
        if (!success) {
            failedRequests++;
        }
    }
}
