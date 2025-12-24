package com.ntu.loadbalancer.backend.services;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Random;

/**
 * Delay Simulator Service
 * Simulates network/processing delays (1-5 seconds)
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 *
 * Features:
 * - Configurable delay range
 * - Random delay generation
 * - Can be disabled for testing
 */
@Service
@Slf4j
public class DelaySimulatorService {

    private final Random random = new Random();

    @Value("${loadbalancer.delay-simulation.min-delay-ms:1000}")
    private int minDelayMs;

    @Value("${loadbalancer.delay-simulation.max-delay-ms:5000}")
    private int maxDelayMs;

    @Value("${loadbalancer.delay-simulation.enabled:true}")
    private boolean enabled;

    /**
     * Simulate network delay
     * Blocks thread for random time between min and max delay
     */
    public void simulateNetworkDelay() {
        if (!enabled) {
            log.trace("Delay simulation disabled, skipping");
            return;
        }

        int delay = calculateRandomDelay();

        try {
            log.debug("Simulating network delay of {} ms", delay);
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Delay simulation interrupted", e);
        }
    }

    /**
     * Simulate processing delay with custom message
     *
     * @param operation Operation name for logging
     */
    public void simulateProcessingDelay(String operation) {
        if (!enabled) {
            return;
        }

        int delay = calculateRandomDelay();

        try {
            log.info("Simulating processing delay for '{}': {} ms", operation, delay);
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Processing delay for '{}' interrupted", operation, e);
        }
    }

    /**
     * Get a random delay without blocking
     *
     * @return Delay in milliseconds
     */
    public int getRandomDelay() {
        return calculateRandomDelay();
    }

    /**
     * Calculate random delay within configured range
     */
    private int calculateRandomDelay() {
        int range = maxDelayMs - minDelayMs;
        return minDelayMs + random.nextInt(range + 1);
    }

    /**
     * Check if delay simulation is enabled
     */
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Get configuration info
     */
    public DelayConfig getConfig() {
        return new DelayConfig(enabled, minDelayMs, maxDelayMs);
    }

    /**
     * Delay configuration record
     */
    public record DelayConfig(
            boolean enabled,
            int minDelayMs,
            int maxDelayMs
    ) {
        @Override
        public String toString() {
            if (!enabled) return "Delay simulation: DISABLED";
            return String.format("Delay simulation: %d-%d ms", minDelayMs, maxDelayMs);
        }
    }
}
