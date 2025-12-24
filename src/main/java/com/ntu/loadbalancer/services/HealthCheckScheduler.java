package com.ntu.loadbalancer.services;

import com.ntu.loadbalancer.database.ServerDAO;
import com.ntu.loadbalancer.models.Server;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.HttpURLConnection;
import java.net.URL;
import java.sql.Timestamp;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * HealthCheckScheduler - Background health monitoring service
 *
 * ARCHITECTURE: LAYER 1 - Background Scheduler
 *
 * Purpose:
 * - Runs independently in background (NOT on JavaFX thread)
 * - Pings servers every 2-3 seconds
 * - Updates MySQL with health status
 * - Never blocks UI
 * - Uses ROLLING AVERAGE for stable health metrics
 * - Prevents random fluctuation using threshold-based status changes
 *
 * Design Pattern: Singleton with ScheduledExecutorService
 *
 * CRITICAL: This service writes to MySQL. UI reads from MySQL.
 * This ensures separation of concerns and prevents UI freezing.
 *
 * Student ID: N1431074
 * Module: SOFT40051 - Advanced Software Engineering
 */
public class HealthCheckScheduler {

    private static final Logger logger = LoggerFactory.getLogger(HealthCheckScheduler.class);
    private static HealthCheckScheduler instance;

    private final ScheduledExecutorService scheduler;
    private final ServerDAO serverDAO;
    private final Random random = new Random();

    // Configuration
    private static final int INITIAL_DELAY_SECONDS = 2;
    private static final int CHECK_INTERVAL_SECONDS = 3;
    private static final int HTTP_TIMEOUT_MS = 2000; // 2 seconds per health check
    private static final int ROLLING_AVERAGE_WINDOW = 3; // Last 3 checks
    private static final int HEALTHY_THRESHOLD_MS = 1000; // 1 second = HEALTHY
    private static final int UNHEALTHY_THRESHOLD_MS = 3000; // 3 seconds = UNHEALTHY

    // Rolling average storage: serverId -> List of response times
    private final Map<Integer, LinkedList<Long>> responseTimeHistory = new ConcurrentHashMap<>();
    private final Map<Integer, LinkedList<Double>> cpuHistory = new ConcurrentHashMap<>();
    private final Map<Integer, LinkedList<Double>> memoryHistory = new ConcurrentHashMap<>();
    private final Map<Integer, LinkedList<Double>> loadHistory = new ConcurrentHashMap<>();

    // Retry counters and rolling state to prevent rapid fluctuation
    private final Map<Integer, Integer> consecutiveFailures = new ConcurrentHashMap<>();
    private final Map<Integer, Integer> consecutiveSuccesses = new ConcurrentHashMap<>();
    private final Map<Integer, String> lastKnownStatus = new ConcurrentHashMap<>();
    private static final int FAILURES_THRESHOLD = 3; // 3 consecutive failures = UNHEALTHY/OFFLINE
    private static final int RECOVERY_THRESHOLD = 3; // 3 consecutive successes = HEALTHY

    private boolean isRunning = false;

    /**
     * Inner class to hold Docker container stats
     */
    private static class DockerStats {
        double cpuPercent;
        double memoryPercent;

        DockerStats(double cpuPercent, double memoryPercent) {
            this.cpuPercent = cpuPercent;
            this.memoryPercent = memoryPercent;
        }
    }

    /**
     * Private constructor for singleton
     */
    private HealthCheckScheduler() {
        this.scheduler = Executors.newScheduledThreadPool(1);
        this.serverDAO = new ServerDAO();
        logger.info("HealthCheckScheduler initialized");
    }

    /**
     * Get singleton instance
     */
    public static synchronized HealthCheckScheduler getInstance() {
        if (instance == null) {
            instance = new HealthCheckScheduler();
        }
        return instance;
    }

    /**
     * Start periodic health checks
     * Runs every 3 seconds in background
     */
    public void start() {
        if (isRunning) {
            logger.warn("Health check scheduler is already running");
            return;
        }

        logger.info("Starting health check scheduler (interval: {}s)", CHECK_INTERVAL_SECONDS);

        scheduler.scheduleAtFixedRate(
            this::performHealthChecks,
            INITIAL_DELAY_SECONDS,
            CHECK_INTERVAL_SECONDS,
            TimeUnit.SECONDS
        );

        isRunning = true;
        logger.info("Health check scheduler started successfully");
    }

    /**
     * Stop health check scheduler and reset singleton instance
     */
    public void stop() {
        if (!isRunning) {
            return;
        }

        logger.info("Stopping health check scheduler...");
        scheduler.shutdown();

        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
            isRunning = false;
            // Reset singleton instance so it can be recreated next time
            instance = null;
            logger.info("Health check scheduler stopped and reset");
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
            logger.error("Health check scheduler interrupted during shutdown", e);
        }
    }

    /**
     * Perform health checks on all registered servers
     * CRITICAL: Runs on background thread, NOT JavaFX thread
     */
    private void performHealthChecks() {
        try {
            logger.debug("Starting health check cycle...");

            // Get all servers from database
            List<Server> servers = serverDAO.getAllServers();

            if (servers.isEmpty()) {
                logger.debug("No servers to check");
                return;
            }

            logger.debug("Checking health of {} servers", servers.size());

            for (Server server : servers) {
                try {
                    checkServerHealth(server);
                } catch (Exception e) {
                    logger.error("Failed to check health of server {}: {}",
                        server.getServerId(), e.getMessage());
                    // Mark server as UNHEALTHY if check fails
                    updateServerHealth(server, "UNHEALTHY", 0.0, 0.0, 0.0, 0);
                }
            }

            logger.debug("Health check cycle completed");

        } catch (Exception e) {
            logger.error("Error during health check cycle", e);
        }
    }

    /**
     * Check health of individual server
     * Uses rolling average for stable metrics + retry counters for stability
     *
     * @param server Server to check
     */
    private void checkServerHealth(Server server) {
        logger.debug("Checking server: {} ({})", server.getServerId(), server.getEndpoint());

        try {
            int serverId = server.getServerId();

            // Ping server endpoint and measure response time
            long startTime = System.currentTimeMillis();
            boolean isReachable = pingServer(server.getEndpoint());
            long responseTime = System.currentTimeMillis() - startTime;

            if (isReachable) {
                // Server responded - collect metrics
                // Try to get real Docker stats if it's a container, otherwise simulate
                DockerStats dockerStats = getDockerStats(server.getEndpoint());
                double currentCpu = dockerStats != null ? dockerStats.cpuPercent : simulateStableCpuUsage(serverId);
                double currentMemory = dockerStats != null ? dockerStats.memoryPercent : simulateStableMemoryUsage(serverId);
                double currentLoad = simulateStableLoadPercent(serverId);
                int activeConnections = simulateActiveConnections();

                // Add to history
                addToHistory(responseTimeHistory, serverId, responseTime);
                addToHistory(cpuHistory, serverId, currentCpu);
                addToHistory(memoryHistory, serverId, currentMemory);
                addToHistory(loadHistory, serverId, currentLoad);

                // Calculate rolling averages
                double avgResponseTime = calculateAverage(responseTimeHistory.get(serverId));
                double avgCpu = calculateAverage(cpuHistory.get(serverId));
                double avgMemory = calculateAverage(memoryHistory.get(serverId));
                double avgLoad = calculateAverage(loadHistory.get(serverId));

                // Determine potential status based on response time
                String potentialStatus = determineHealthStatus(avgResponseTime);

                // Reset failure counter and increment success counter
                consecutiveFailures.put(serverId, 0);
                int successes = consecutiveSuccesses.getOrDefault(serverId, 0) + 1;
                consecutiveSuccesses.put(serverId, successes);

                // Get last known status (default to UNKNOWN)
                String currentStatus = lastKnownStatus.getOrDefault(serverId, "UNKNOWN");

                // Determine final status with hysteresis (prevents rapid fluctuation)
                String finalStatus = determineStatusWithHysteresis(serverId, currentStatus, potentialStatus, successes, 0);

                // Update status and metrics
                updateServerHealth(server, finalStatus, avgLoad, avgCpu, avgMemory, activeConnections);
                lastKnownStatus.put(serverId, finalStatus);

                logger.debug("Server {} is {} - Response: {}ms (avg: {:.0f}ms), CPU: {:.1f}%, Memory: {:.1f}%, Load: {:.1f}% [Successes: {}]",
                    server.getServerId(), finalStatus, responseTime, avgResponseTime, avgCpu, avgMemory, avgLoad, successes);

            } else {
                // Server is unreachable - increment failure counter
                int failures = consecutiveFailures.getOrDefault(serverId, 0) + 1;
                consecutiveFailures.put(serverId, failures);
                consecutiveSuccesses.put(serverId, 0); // Reset success counter

                // Get last known status
                String currentStatus = lastKnownStatus.getOrDefault(serverId, "HEALTHY");

                // Determine final status with hysteresis
                String finalStatus = determineStatusWithHysteresis(serverId, currentStatus, "OFFLINE", 0, failures);

                // Update status
                if (failures >= FAILURES_THRESHOLD) {
                    // Only clear history after confirmed offline
                    clearHistory(serverId);
                    updateServerHealth(server, finalStatus, 0.0, 0.0, 0.0, 0);
                    logger.warn("Server {} is {} - unreachable [Failures: {}]", server.getServerId(), finalStatus, failures);
                } else {
                    // Keep last known metrics but warn
                    logger.debug("Server {} unreachable (failure {}/{}) - maintaining status {}",
                        server.getServerId(), failures, FAILURES_THRESHOLD, currentStatus);
                }

                lastKnownStatus.put(serverId, finalStatus);
            }

        } catch (Exception e) {
            logger.error("Health check failed for server {}: {}", server.getServerId(), e.getMessage());
            int failures = consecutiveFailures.getOrDefault(server.getServerId(), 0) + 1;
            consecutiveFailures.put(server.getServerId(), failures);

            if (failures >= FAILURES_THRESHOLD) {
                updateServerHealth(server, "UNKNOWN", 0.0, 0.0, 0.0, 0);
                lastKnownStatus.put(server.getServerId(), "UNKNOWN");
            }
        }
    }

    /**
     * Ping server endpoint to check availability
     *
     * @param endpoint Server endpoint URL
     * @return true if server responds, false otherwise
     */
    private boolean pingServer(String endpoint) {
        try {
            // Check if it's a Docker container name (no http/https prefix)
            if (!endpoint.startsWith("http://") && !endpoint.startsWith("https://")) {
                // This is a Docker container name - check if container is running
                return checkDockerContainerHealth(endpoint);
            } else {
                // HTTP/HTTPS endpoint - use traditional ping
                URL url = new URL(endpoint + "/health"); // Health check endpoint
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(HTTP_TIMEOUT_MS);
                connection.setReadTimeout(HTTP_TIMEOUT_MS);

                int responseCode = connection.getResponseCode();
                connection.disconnect();

                // Consider 2xx and 3xx as healthy
                return responseCode >= 200 && responseCode < 400;
            }

        } catch (Exception e) {
            // Server is unreachable
            logger.debug("Ping failed for {}: {}", endpoint, e.getMessage());
            return false;
        }
    }

    /**
     * Check Docker container health using docker inspect command
     *
     * @param containerName Docker container name
     * @return true if container is running, false otherwise
     */
    private boolean checkDockerContainerHealth(String containerName) {
        try {
            ProcessBuilder pb = new ProcessBuilder(
                "docker", "inspect", "-f", "{{.State.Running}}", containerName
            );
            Process process = pb.start();

            java.io.BufferedReader reader = new java.io.BufferedReader(
                new java.io.InputStreamReader(process.getInputStream())
            );

            String result = reader.readLine();
            process.waitFor();

            boolean isRunning = "true".equalsIgnoreCase(result);
            logger.debug("Docker container {} is {}", containerName, isRunning ? "RUNNING" : "STOPPED");

            return isRunning;

        } catch (Exception e) {
            logger.warn("Failed to check Docker container {}: {}", containerName, e.getMessage());
            return false;
        }
    }

    /**
     * Get Docker container CPU and memory stats using docker stats command
     *
     * @param containerName Docker container name
     * @return DockerStats object with CPU and memory percentages, or null if failed
     */
    private DockerStats getDockerStats(String containerName) {
        // Only get stats for Docker containers (not HTTP endpoints)
        if (containerName.startsWith("http://") || containerName.startsWith("https://")) {
            return null;
        }

        try {
            ProcessBuilder pb = new ProcessBuilder(
                "docker", "stats", "--no-stream", "--format",
                "{{.CPUPerc}}\t{{.MemPerc}}", containerName
            );
            Process process = pb.start();

            java.io.BufferedReader reader = new java.io.BufferedReader(
                new java.io.InputStreamReader(process.getInputStream())
            );

            String result = reader.readLine();
            process.waitFor();

            if (result != null && !result.isEmpty()) {
                String[] parts = result.split("\t");
                if (parts.length == 2) {
                    // Parse percentages (remove % sign)
                    double cpu = parsePercentage(parts[0]);
                    double memory = parsePercentage(parts[1]);

                    logger.debug("Docker stats for {}: CPU={}%, Memory={}%", containerName, cpu, memory);
                    return new DockerStats(cpu, memory);
                }
            }

        } catch (Exception e) {
            logger.debug("Failed to get Docker stats for {}: {}", containerName, e.getMessage());
        }

        return null;
    }

    /**
     * Parse percentage string to double (removes % sign)
     */
    private double parsePercentage(String percentStr) {
        try {
            return Double.parseDouble(percentStr.replace("%", "").trim());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    /**
     * Update server health in database
     *
     * @param server Server object
     * @param status Health status (HEALTHY, UNHEALTHY, UNKNOWN)
     * @param loadPercent Load percentage (0-100)
     * @param cpuUsage CPU usage (0-100)
     * @param memoryUsage Memory usage (0-100)
     * @param activeConnections Number of active connections
     */
    private void updateServerHealth(Server server, String status, double loadPercent,
                                   double cpuUsage, double memoryUsage, int activeConnections) {
        try {
            // Update server object
            server.setStatus(status);
            server.setLoadPercent(loadPercent);
            server.setCpuUsage(cpuUsage);
            server.setMemoryUsage(memoryUsage);
            server.setActiveConnections(activeConnections);
            server.setLastHealthCheck(new Timestamp(System.currentTimeMillis()));

            // Persist to database
            serverDAO.updateServerHealth(server);

            logger.trace("Updated health for server {}: {}", server.getServerId(), status);

        } catch (Exception e) {
            logger.error("Failed to update server health in database for server {}: {}",
                server.getServerId(), e.getMessage());
        }
    }

    // ========================================
    // ROLLING AVERAGE HELPER METHODS
    // ========================================

    /**
     * Add value to history with rolling window
     * @param historyMap History map
     * @param serverId Server ID
     * @param value Value to add
     */
    private <T extends Number> void addToHistory(Map<Integer, LinkedList<T>> historyMap, int serverId, T value) {
        historyMap.putIfAbsent(serverId, new LinkedList<>());
        LinkedList<T> history = historyMap.get(serverId);

        history.add(value);

        // Keep only last N values
        while (history.size() > ROLLING_AVERAGE_WINDOW) {
            history.removeFirst();
        }
    }

    /**
     * Calculate average from history
     * @param history List of values
     * @return Average value
     */
    private <T extends Number> double calculateAverage(List<T> history) {
        if (history == null || history.isEmpty()) {
            return 0.0;
        }

        double sum = 0.0;
        for (T value : history) {
            sum += value.doubleValue();
        }

        return sum / history.size();
    }

    /**
     * Determine health status based on average response time
     * @param avgResponseTime Average response time in milliseconds
     * @return Health status string
     */
    private String determineHealthStatus(double avgResponseTime) {
        if (avgResponseTime <= HEALTHY_THRESHOLD_MS) {
            return "HEALTHY";
        } else if (avgResponseTime <= UNHEALTHY_THRESHOLD_MS) {
            return "UNHEALTHY";
        } else {
            return "OFFLINE";
        }
    }

    /**
     * Determine status with hysteresis to prevent rapid fluctuation
     * Requires N consecutive checks before changing status
     *
     * @param serverId Server ID
     * @param currentStatus Current status
     * @param potentialStatus Potential new status based on latest check
     * @param consecutiveSuccesses Number of consecutive successful checks
     * @param consecutiveFailures Number of consecutive failed checks
     * @return Final status (may be same as current if threshold not reached)
     */
    private String determineStatusWithHysteresis(int serverId, String currentStatus,
                                                  String potentialStatus,
                                                  int consecutiveSuccesses,
                                                  int consecutiveFailures) {

        // If status hasn't changed, return as-is
        if (currentStatus.equals(potentialStatus)) {
            return currentStatus;
        }

        // Transition from unhealthy → healthy requires RECOVERY_THRESHOLD successes
        if (("UNHEALTHY".equals(currentStatus) || "OFFLINE".equals(currentStatus) || "UNKNOWN".equals(currentStatus))
            && "HEALTHY".equals(potentialStatus)) {

            if (consecutiveSuccesses >= RECOVERY_THRESHOLD) {
                logger.info("Server {} recovered: {} → HEALTHY (after {} consecutive successes)",
                    serverId, currentStatus, consecutiveSuccesses);
                return "HEALTHY";
            } else {
                // Not enough successes yet, maintain current status
                logger.debug("Server {} recovering: {} (success {}/{})",
                    serverId, currentStatus, consecutiveSuccesses, RECOVERY_THRESHOLD);
                return currentStatus;
            }
        }

        // Transition from healthy → unhealthy/offline requires FAILURES_THRESHOLD failures
        if ("HEALTHY".equals(currentStatus)
            && ("UNHEALTHY".equals(potentialStatus) || "OFFLINE".equals(potentialStatus))) {

            if (consecutiveFailures >= FAILURES_THRESHOLD) {
                logger.warn("Server {} degraded: HEALTHY → {} (after {} consecutive failures)",
                    serverId, potentialStatus, consecutiveFailures);
                return potentialStatus;
            } else {
                // Not enough failures yet, maintain HEALTHY
                logger.debug("Server {} experiencing issues: HEALTHY (failure {}/{})",
                    serverId, consecutiveFailures, FAILURES_THRESHOLD);
                return currentStatus;
            }
        }

        // For other transitions, apply immediately
        return potentialStatus;
    }

    /**
     * Clear history for a server (when server goes offline)
     * @param serverId Server ID
     */
    private void clearHistory(int serverId) {
        responseTimeHistory.remove(serverId);
        cpuHistory.remove(serverId);
        memoryHistory.remove(serverId);
        loadHistory.remove(serverId);
        consecutiveFailures.remove(serverId);
        consecutiveSuccesses.remove(serverId);
        lastKnownStatus.remove(serverId);
    }

    // ========================================
    // METRICS SIMULATION (Stable with variance)
    // (In production, replace with actual metrics collection)
    // ========================================

    // Base values per server for stable simulation
    private final Map<Integer, Double> baseCpuUsage = new ConcurrentHashMap<>();
    private final Map<Integer, Double> baseMemoryUsage = new ConcurrentHashMap<>();
    private final Map<Integer, Double> baseLoadPercent = new ConcurrentHashMap<>();

    /**
     * Simulate STABLE CPU usage (small variance around base value)
     * In production: Call actual system metrics API
     */
    private double simulateStableCpuUsage(int serverId) {
        // Initialize base value if not exists (40-70%)
        baseCpuUsage.putIfAbsent(serverId, 40 + (random.nextDouble() * 30));

        double baseValue = baseCpuUsage.get(serverId);
        double variance = (random.nextDouble() - 0.5) * 10; // ±5%

        return Math.max(20, Math.min(90, baseValue + variance));
    }

    /**
     * Simulate STABLE memory usage (small variance around base value)
     * In production: Call actual system metrics API
     */
    private double simulateStableMemoryUsage(int serverId) {
        // Initialize base value if not exists (50-70%)
        baseMemoryUsage.putIfAbsent(serverId, 50 + (random.nextDouble() * 20));

        double baseValue = baseMemoryUsage.get(serverId);
        double variance = (random.nextDouble() - 0.5) * 8; // ±4%

        return Math.max(30, Math.min(85, baseValue + variance));
    }

    /**
     * Simulate STABLE load percentage (small variance around base value)
     * In production: Calculate from request queue
     */
    private double simulateStableLoadPercent(int serverId) {
        // Initialize base value if not exists (30-60%)
        baseLoadPercent.putIfAbsent(serverId, 30 + (random.nextDouble() * 30));

        double baseValue = baseLoadPercent.get(serverId);
        double variance = (random.nextDouble() - 0.5) * 12; // ±6%

        return Math.max(10, Math.min(95, baseValue + variance));
    }

    /**
     * Simulate active connections (0-50)
     * In production: Query actual connection count
     */
    private int simulateActiveConnections() {
        return random.nextInt(51); // 0-50
    }

    /**
     * Check if scheduler is running
     */
    public boolean isRunning() {
        return isRunning;
    }

    /**
     * Get check interval in seconds
     */
    public int getCheckIntervalSeconds() {
        return CHECK_INTERVAL_SECONDS;
    }
}
