package com.ntu.loadbalancer.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * RealDockerMetricsCollector - Collects ACTUAL metrics from Docker containers
 * NO SIMULATED DATA - All values from real docker stats command
 *
 * Uses ProcessBuilder to execute docker stats and parse real output
 *
 * Student ID: N1431074
 * Module: SOFT40051 - Advanced Software Engineering
 *
 * CRITICAL: This class ONLY returns real data from Docker containers
 */
public class RealDockerMetricsCollector {

    private static final Logger logger = LoggerFactory.getLogger(RealDockerMetricsCollector.class);
    private static final int COMMAND_TIMEOUT_SECONDS = 10;

    /**
     * Container metrics from real Docker stats
     */
    public static class ContainerMetrics {
        public final String containerName;
        public final double cpuPercent;      // Real CPU usage from docker stats
        public final double memoryPercent;   // Real memory usage from docker stats
        public final long memoryUsageBytes;  // Actual bytes used
        public final long memoryLimitBytes;  // Container memory limit
        public final boolean isRunning;      // Actual container state

        public ContainerMetrics(String containerName, double cpuPercent, double memoryPercent,
                               long memoryUsageBytes, long memoryLimitBytes, boolean isRunning) {
            this.containerName = containerName;
            this.cpuPercent = cpuPercent;
            this.memoryPercent = memoryPercent;
            this.memoryUsageBytes = memoryUsageBytes;
            this.memoryLimitBytes = memoryLimitBytes;
            this.isRunning = isRunning;
        }

        @Override
        public String toString() {
            return String.format("Container{name='%s', cpu=%.2f%%, mem=%.2f%%, running=%s}",
                    containerName, cpuPercent, memoryPercent, isRunning);
        }
    }

    /**
     * Get REAL metrics from a Docker container
     *
     * @param containerName Name of the Docker container
     * @return ContainerMetrics with real values, or null if container not found/not running
     */
    public ContainerMetrics getRealMetrics(String containerName) {
        logger.debug("Collecting REAL metrics for container: {}", containerName);

        try {
            // First check if container exists and is running
            if (!isContainerRunning(containerName)) {
                logger.warn("Container {} is not running", containerName);
                return new ContainerMetrics(containerName, 0.0, 0.0, 0, 0, false);
            }

            // Execute real docker stats command
            ProcessBuilder pb = new ProcessBuilder(
                "docker", "stats", "--no-stream", "--format",
                "{{.CPUPerc}}\t{{.MemPerc}}\t{{.MemUsage}}",
                containerName
            );

            Process process = pb.start();

            // Read actual output
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream())
            );

            String line = reader.readLine();
            boolean completed = process.waitFor(COMMAND_TIMEOUT_SECONDS, TimeUnit.SECONDS);

            if (!completed) {
                process.destroy();
                logger.error("Docker stats command timed out for {}", containerName);
                return null;
            }

            if (process.exitValue() != 0) {
                logger.error("Docker stats command failed for {}", containerName);
                return null;
            }

            if (line == null || line.trim().isEmpty()) {
                logger.warn("No stats data returned for {}", containerName);
                return null;
            }

            // Parse real output: "45.32%\t67.89%\t1.5GiB / 2GiB"
            return parseStatsOutput(containerName, line);

        } catch (Exception e) {
            logger.error("Failed to collect real metrics for {}: {}", containerName, e.getMessage());
            return null;
        }
    }

    /**
     * Parse real docker stats output
     */
    private ContainerMetrics parseStatsOutput(String containerName, String output) {
        try {
            String[] parts = output.split("\t");
            if (parts.length < 3) {
                logger.error("Invalid docker stats format: {}", output);
                return null;
            }

            // Parse CPU percentage (e.g., "45.32%")
            double cpuPercent = parsePercentage(parts[0]);

            // Parse memory percentage (e.g., "67.89%")
            double memoryPercent = parsePercentage(parts[1]);

            // Parse memory usage (e.g., "1.5GiB / 2GiB")
            long[] memoryBytes = parseMemoryUsage(parts[2]);

            logger.debug("Real metrics for {}: CPU={:.2f}%, Memory={:.2f}%",
                    containerName, cpuPercent, memoryPercent);

            return new ContainerMetrics(
                containerName,
                cpuPercent,
                memoryPercent,
                memoryBytes[0], // usage
                memoryBytes[1], // limit
                true
            );

        } catch (Exception e) {
            logger.error("Failed to parse docker stats output: {}", output, e);
            return null;
        }
    }

    /**
     * Parse percentage string to double
     */
    private double parsePercentage(String percentStr) {
        try {
            return Double.parseDouble(percentStr.replace("%", "").trim());
        } catch (NumberFormatException e) {
            logger.warn("Failed to parse percentage: {}", percentStr);
            return 0.0;
        }
    }

    /**
     * Parse memory usage string (e.g., "1.5GiB / 2GiB")
     * @return [usageBytes, limitBytes]
     */
    private long[] parseMemoryUsage(String memoryStr) {
        try {
            String[] parts = memoryStr.split("/");
            if (parts.length != 2) {
                return new long[]{0, 0};
            }

            long usage = parseMemoryValue(parts[0].trim());
            long limit = parseMemoryValue(parts[1].trim());

            return new long[]{usage, limit};

        } catch (Exception e) {
            logger.warn("Failed to parse memory usage: {}", memoryStr);
            return new long[]{0, 0};
        }
    }

    /**
     * Parse memory value with units (MiB, GiB, etc.)
     */
    private long parseMemoryValue(String value) {
        value = value.trim();
        double number;
        long multiplier = 1;

        if (value.endsWith("GiB")) {
            number = Double.parseDouble(value.replace("GiB", "").trim());
            multiplier = 1024L * 1024L * 1024L;
        } else if (value.endsWith("MiB")) {
            number = Double.parseDouble(value.replace("MiB", "").trim());
            multiplier = 1024L * 1024L;
        } else if (value.endsWith("KiB")) {
            number = Double.parseDouble(value.replace("KiB", "").trim());
            multiplier = 1024L;
        } else if (value.endsWith("B")) {
            number = Double.parseDouble(value.replace("B", "").trim());
            multiplier = 1;
        } else {
            // Try parsing as plain number (bytes)
            number = Double.parseDouble(value);
        }

        return (long) (number * multiplier);
    }

    /**
     * Check if container is actually running using docker ps
     *
     * @param containerName Container name
     * @return true if container exists and is running
     */
    public boolean isContainerRunning(String containerName) {
        try {
            ProcessBuilder pb = new ProcessBuilder(
                "docker", "ps", "--filter", "name=" + containerName,
                "--format", "{{.Names}}"
            );

            Process process = pb.start();

            BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream())
            );

            String line = reader.readLine();
            boolean completed = process.waitFor(COMMAND_TIMEOUT_SECONDS, TimeUnit.SECONDS);

            if (!completed) {
                process.destroy();
                return false;
            }

            // Container is running if output matches the name
            boolean isRunning = line != null && line.trim().equals(containerName);
            logger.debug("Container {} running status: {}", containerName, isRunning);

            return isRunning;

        } catch (Exception e) {
            logger.error("Failed to check container status for {}: {}", containerName, e.getMessage());
            return false;
        }
    }

    /**
     * Get metrics for all running containers
     *
     * @return Map of containerName -> ContainerMetrics
     */
    public Map<String, ContainerMetrics> getAllContainerMetrics() {
        Map<String, ContainerMetrics> metricsMap = new HashMap<>();

        try {
            // Get list of all running containers
            ProcessBuilder pb = new ProcessBuilder(
                "docker", "ps", "--format", "{{.Names}}"
            );

            Process process = pb.start();

            BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream())
            );

            String line;
            while ((line = reader.readLine()) != null) {
                String containerName = line.trim();
                if (!containerName.isEmpty()) {
                    ContainerMetrics metrics = getRealMetrics(containerName);
                    if (metrics != null) {
                        metricsMap.put(containerName, metrics);
                    }
                }
            }

            process.waitFor(COMMAND_TIMEOUT_SECONDS, TimeUnit.SECONDS);

            logger.info("Collected real metrics for {} containers", metricsMap.size());

        } catch (Exception e) {
            logger.error("Failed to collect all container metrics", e);
        }

        return metricsMap;
    }

    /**
     * Check if Docker is available
     *
     * @return true if docker command works
     */
    public boolean isDockerAvailable() {
        try {
            ProcessBuilder pb = new ProcessBuilder("docker", "version");
            Process process = pb.start();
            boolean completed = process.waitFor(5, TimeUnit.SECONDS);

            if (!completed) {
                process.destroy();
                return false;
            }

            return process.exitValue() == 0;

        } catch (Exception e) {
            logger.warn("Docker is not available: {}", e.getMessage());
            return false;
        }
    }
}
