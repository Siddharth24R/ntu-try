package com.ntu.loadbalancer.backend.controllers;

import com.ntu.loadbalancer.backend.services.DelaySimulatorService;
import com.ntu.loadbalancer.backend.services.EncryptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Health Check REST Controller
 * Provides health status and service information
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 *
 * Endpoints:
 * - GET /health - Basic health check
 * - GET /api/health/status - Detailed health status
 * - GET /api/health/config - Service configuration
 */
@RestController
@RequiredArgsConstructor
@Slf4j
public class HealthController {

    private final DelaySimulatorService delaySimulator;
    private final EncryptionService encryptionService;

    @Value("${spring.application.name:Load Balancer Backend}")
    private String applicationName;

    @Value("${loadbalancer.scheduling.algorithm:FCFS}")
    private String defaultAlgorithm;

    @Value("${loadbalancer.scheduling.max-concurrent-requests:10}")
    private int maxConcurrentRequests;

    /**
     * Basic health check endpoint
     *
     * GET /health
     *
     * Response:
     * {
     *   "status": "UP"
     * }
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }

    /**
     * Detailed health status
     *
     * GET /api/health/status
     *
     * Response:
     * {
     *   "application": "Load Balancer Backend",
     *   "status": "UP",
     *   "timestamp": "2025-01-15T10:30:45",
     *   "services": {
     *     "delaySimulator": "ENABLED",
     *     "encryption": "ENABLED"
     *   }
     * }
     */
    @GetMapping("/api/health/status")
    public ResponseEntity<Map<String, Object>> detailedHealth() {
        log.debug("Health check requested");

        Map<String, String> serviceStatus = Map.of(
                "delaySimulator", delaySimulator.isEnabled() ? "ENABLED" : "DISABLED",
                "encryption", encryptionService.isEncryptionEnabled() ? "ENABLED" : "DISABLED"
        );

        return ResponseEntity.ok(Map.of(
                "application", applicationName,
                "status", "UP",
                "timestamp", LocalDateTime.now().toString(),
                "services", serviceStatus
        ));
    }

    /**
     * Service configuration details
     *
     * GET /api/health/config
     *
     * Response:
     * {
     *   "scheduling": {
     *     "defaultAlgorithm": "FCFS",
     *     "maxConcurrentRequests": 10
     *   },
     *   "delaySimulation": {
     *     "enabled": true,
     *     "minDelayMs": 1000,
     *     "maxDelayMs": 5000
     *   }
     * }
     */
    @GetMapping("/api/health/config")
    public ResponseEntity<Map<String, Object>> getConfiguration() {
        log.debug("Configuration requested");

        Map<String, Object> schedulingConfig = Map.of(
                "defaultAlgorithm", defaultAlgorithm,
                "maxConcurrentRequests", maxConcurrentRequests
        );

        DelaySimulatorService.DelayConfig delayConfig = delaySimulator.getConfig();

        Map<String, Object> delaySimulationConfig = Map.of(
                "enabled", delayConfig.enabled(),
                "minDelayMs", delayConfig.minDelayMs(),
                "maxDelayMs", delayConfig.maxDelayMs()
        );

        return ResponseEntity.ok(Map.of(
                "scheduling", schedulingConfig,
                "delaySimulation", delaySimulationConfig
        ));
    }

    /**
     * Readiness check
     *
     * GET /api/health/ready
     */
    @GetMapping("/api/health/ready")
    public ResponseEntity<Map<String, String>> readiness() {
        // Check if all critical services are ready
        boolean ready = encryptionService.isEncryptionEnabled();

        if (ready) {
            return ResponseEntity.ok(Map.of(
                    "status", "READY",
                    "message", "All services initialized"
            ));
        } else {
            return ResponseEntity.status(503).body(Map.of(
                    "status", "NOT_READY",
                    "message", "Services still initializing"
            ));
        }
    }

    /**
     * Liveness check
     *
     * GET /api/health/live
     */
    @GetMapping("/api/health/live")
    public ResponseEntity<Map<String, String>> liveness() {
        return ResponseEntity.ok(Map.of(
                "status", "ALIVE",
                "timestamp", LocalDateTime.now().toString()
        ));
    }
}
