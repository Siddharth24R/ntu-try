package com.ntu.loadbalancer.backend.services;

import com.ntu.loadbalancer.backend.models.ServerEntity;
import com.ntu.loadbalancer.backend.repositories.RequestRepository;
import com.ntu.loadbalancer.backend.repositories.ServerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Auto-Scaling Service
 * Monitors load and triggers scaling events via MQTT
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 *
 * Features:
 * - Monitors queue size and server load
 * - Triggers scale-up when load is high
 * - Triggers scale-down when load is low
 * - Publishes scaling events to MQTT
 * - Configurable thresholds
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AutoScalingService {

    private final ServerRepository serverRepository;
    private final RequestRepository requestRepository;
    private final MQTTService mqttService;

    @Value("${autoscaling.enabled:false}")
    private boolean enabled;

    @Value("${autoscaling.queue-threshold-high:20}")
    private int queueThresholdHigh;

    @Value("${autoscaling.queue-threshold-low:5}")
    private int queueThresholdLow;

    @Value("${autoscaling.load-threshold-high:80.0}")
    private double loadThresholdHigh;

    @Value("${autoscaling.load-threshold-low:20.0}")
    private double loadThresholdLow;

    @Value("${autoscaling.min-servers:2}")
    private int minServers;

    @Value("${autoscaling.max-servers:10}")
    private int maxServers;

    private boolean recentlyScaled = false;

    /**
     * Check scaling conditions periodically
     */
    @Scheduled(fixedDelayString = "${autoscaling.check-interval-ms:10000}")
    public void checkScalingConditions() {
        if (!enabled) {
            return;
        }

        log.debug("Checking auto-scaling conditions");

        // Get current metrics
        Long queuedCount = requestRepository.countQueuedRequests();
        Double avgLoad = serverRepository.getAverageLoad();
        List<ServerEntity> healthyServers = serverRepository.findHealthyServersOrderedByLoad();

        int currentServerCount = healthyServers.size();
        long queueSize = queuedCount != null ? queuedCount : 0;
        double averageLoad = avgLoad != null ? avgLoad : 0.0;

        log.debug("Current metrics - Servers: {}, Queue: {}, Avg Load: {}%",
                currentServerCount, queueSize, averageLoad);

        // Determine scaling action
        if (shouldScaleUp(queueSize, averageLoad, currentServerCount)) {
            triggerScaleUp(queueSize, averageLoad);
        } else if (shouldScaleDown(queueSize, averageLoad, currentServerCount)) {
            triggerScaleDown(queueSize, averageLoad);
        }

        // Reset recently scaled flag after cooldown
        if (recentlyScaled) {
            recentlyScaled = false;
        }
    }

    /**
     * Check if scale-up is needed
     */
    private boolean shouldScaleUp(long queueSize, double avgLoad, int currentServers) {
        if (recentlyScaled || currentServers >= maxServers) {
            return false;
        }

        // Scale up if queue is too long OR average load is too high
        boolean highQueue = queueSize > queueThresholdHigh;
        boolean highLoad = avgLoad > loadThresholdHigh;

        return highQueue || highLoad;
    }

    /**
     * Check if scale-down is needed
     */
    private boolean shouldScaleDown(long queueSize, double avgLoad, int currentServers) {
        if (recentlyScaled || currentServers <= minServers) {
            return false;
        }

        // Scale down only if BOTH queue is small AND load is low
        boolean lowQueue = queueSize < queueThresholdLow;
        boolean lowLoad = avgLoad < loadThresholdLow;

        return lowQueue && lowLoad;
    }

    /**
     * Trigger scale-up event
     */
    private void triggerScaleUp(long queueSize, double avgLoad) {
        String reason = String.format("Queue: %d (threshold: %d), Load: %.1f%% (threshold: %.1f%%)",
                queueSize, queueThresholdHigh, avgLoad, loadThresholdHigh);

        log.info("Triggering SCALE_UP - {}", reason);

        mqttService.publishScalingEvent("SCALE_UP", reason);

        recentlyScaled = true;
    }

    /**
     * Trigger scale-down event
     */
    private void triggerScaleDown(long queueSize, double avgLoad) {
        String reason = String.format("Queue: %d (threshold: %d), Load: %.1f%% (threshold: %.1f%%)",
                queueSize, queueThresholdLow, avgLoad, loadThresholdLow);

        log.info("Triggering SCALE_DOWN - {}", reason);

        mqttService.publishScalingEvent("SCALE_DOWN", reason);

        recentlyScaled = true;
    }

    /**
     * Get current auto-scaling configuration
     */
    public AutoScalingConfig getConfig() {
        return new AutoScalingConfig(
                enabled,
                queueThresholdHigh,
                queueThresholdLow,
                loadThresholdHigh,
                loadThresholdLow,
                minServers,
                maxServers
        );
    }

    /**
     * Auto-scaling configuration record
     */
    public record AutoScalingConfig(
            boolean enabled,
            int queueThresholdHigh,
            int queueThresholdLow,
            double loadThresholdHigh,
            double loadThresholdLow,
            int minServers,
            int maxServers
    ) {
        @Override
        public String toString() {
            if (!enabled) return "Auto-scaling: DISABLED";
            return String.format("Auto-scaling: Queue [%d-%d], Load [%.1f%%-%.1f%%], Servers [%d-%d]",
                    queueThresholdLow, queueThresholdHigh,
                    loadThresholdLow, loadThresholdHigh,
                    minServers, maxServers);
        }
    }
}
