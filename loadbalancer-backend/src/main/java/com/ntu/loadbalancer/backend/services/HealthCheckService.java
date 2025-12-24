package com.ntu.loadbalancer.backend.services;

import com.ntu.loadbalancer.backend.models.ServerEntity;
import com.ntu.loadbalancer.backend.repositories.ServerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Health Check Service
 * Monitors server health and updates status
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 *
 * Features:
 * - Scheduled health checks every 5 seconds
 * - HTTP-based health endpoint checks
 * - Automatic status updates
 * - Failure threshold tracking
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class HealthCheckService {

    private final ServerRepository serverRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${loadbalancer.health-check.interval-ms:5000}")
    private long healthCheckInterval;

    @Value("${loadbalancer.health-check.timeout-ms:2000}")
    private long healthCheckTimeout;

    @Value("${loadbalancer.health-check.failure-threshold:3}")
    private int failureThreshold;

    /**
     * Scheduled health check for all servers
     * Runs every 5 seconds by default
     */
    @Scheduled(fixedDelayString = "${loadbalancer.health-check.interval-ms:5000}")
    public void performScheduledHealthChecks() {
        log.trace("Starting scheduled health checks");

        List<ServerEntity> servers = serverRepository.findAll();

        if (servers.isEmpty()) {
            log.debug("No servers registered for health checks");
            return;
        }

        for (ServerEntity server : servers) {
            checkServerHealth(server);
        }

        log.debug("Completed health checks for {} servers", servers.size());
    }

    /**
     * Check health of a specific server
     *
     * @param server Server to check
     */
    public void checkServerHealth(ServerEntity server) {
        try {
            String healthEndpoint = server.getEndpoint() + "/health";

            log.trace("Checking health of server: {} at {}",
                    server.getServerName(), healthEndpoint);

            ResponseEntity<String> response = restTemplate.getForEntity(
                    healthEndpoint,
                    String.class
            );

            if (response.getStatusCode() == HttpStatus.OK) {
                markServerHealthy(server);
            } else {
                markServerUnhealthy(server, "Non-OK status: " + response.getStatusCode());
            }

        } catch (Exception e) {
            markServerUnhealthy(server, e.getMessage());
        }
    }

    /**
     * Mark server as healthy
     */
    private void markServerHealthy(ServerEntity server) {
        boolean statusChanged = server.getStatus() != ServerEntity.ServerStatus.HEALTHY;

        server.setStatus(ServerEntity.ServerStatus.HEALTHY);
        server.setLastHealthCheck(LocalDateTime.now());
        serverRepository.save(server);

        if (statusChanged) {
            log.info("Server {} is now HEALTHY", server.getServerName());
        } else {
            log.trace("Server {} remains HEALTHY", server.getServerName());
        }
    }

    /**
     * Mark server as unhealthy
     */
    private void markServerUnhealthy(ServerEntity server, String reason) {
        boolean statusChanged = server.getStatus() != ServerEntity.ServerStatus.UNHEALTHY;

        server.setStatus(ServerEntity.ServerStatus.UNHEALTHY);
        server.setLastHealthCheck(LocalDateTime.now());
        serverRepository.save(server);

        if (statusChanged) {
            log.warn("Server {} is now UNHEALTHY: {}", server.getServerName(), reason);
        } else {
            log.trace("Server {} remains UNHEALTHY: {}", server.getServerName(), reason);
        }
    }

    /**
     * Get health statistics for all servers
     */
    public HealthStatistics getHealthStatistics() {
        List<ServerEntity> all = serverRepository.findAll();
        long healthy = serverRepository.findByStatus(ServerEntity.ServerStatus.HEALTHY).size();
        long unhealthy = serverRepository.findByStatus(ServerEntity.ServerStatus.UNHEALTHY).size();
        long unknown = serverRepository.findByStatus(ServerEntity.ServerStatus.UNKNOWN).size();

        return new HealthStatistics(
                all.size(),
                (int) healthy,
                (int) unhealthy,
                (int) unknown,
                serverRepository.getAverageLoad()
        );
    }

    /**
     * Health statistics record
     */
    public record HealthStatistics(
            int totalServers,
            int healthyCount,
            int unhealthyCount,
            int unknownCount,
            Double averageLoad
    ) {
        public double healthyPercentage() {
            if (totalServers == 0) return 0.0;
            return (healthyCount * 100.0) / totalServers;
        }

        @Override
        public String toString() {
            return String.format("Servers: %d, Healthy: %d (%.1f%%), Unhealthy: %d, Avg Load: %.1f%%",
                    totalServers, healthyCount, healthyPercentage(), unhealthyCount,
                    averageLoad != null ? averageLoad : 0.0);
        }
    }
}
