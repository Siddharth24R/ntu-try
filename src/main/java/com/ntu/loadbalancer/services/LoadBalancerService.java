package com.ntu.loadbalancer.services;

import com.ntu.loadbalancer.models.Server;
import com.ntu.loadbalancer.models.QueuedRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * LoadBalancerService - Load balancing logic with scheduling algorithms
 *
 * Features:
 * 1. REST API communication with load balancer microservice
 * 2. FCFS (First-Come-First-Served) scheduling algorithm
 * 3. SJN (Shortest Job Next) scheduling algorithm
 * 4. Round Robin scheduling algorithm
 * 5. Server health monitoring
 * 6. Request queue management
 *
 * REQUIREMENT: Implements load balancing algorithms (#13, #14, #15)
 *
 * Student ID: N1431074
 * Module: SOFT40051 - Advanced Software Engineering
 */
public class LoadBalancerService {

    private static final Logger logger = LoggerFactory.getLogger(LoadBalancerService.class);

    // Load Balancer API endpoints
    private String baseUrl;
    private static final int TIMEOUT = 5000; // 5 seconds timeout

    // Scheduling algorithm state
    private String currentAlgorithm = "FCFS"; // Default algorithm
    private Queue<QueuedRequest> fcfsQueue = new LinkedBlockingQueue<>();
    private PriorityQueue<QueuedRequest> sjnQueue = new PriorityQueue<>(
        Comparator.comparingInt(QueuedRequest::getEstimatedTime)
    );
    private List<Server> servers = new ArrayList<>();
    private int roundRobinIndex = 0;

    /**
     * Constructor with default localhost endpoint
     */
    public LoadBalancerService() {
        this.baseUrl = "http://localhost:8080/api/loadbalancer";
    }

    /**
     * Constructor with custom base URL
     * @param baseUrl Base URL of the Load Balancer API
     */
    public LoadBalancerService(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    /**
     * Set the base URL for the Load Balancer API
     * @param baseUrl Base URL
     */
    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    /**
     * Get current scheduling algorithm
     * @return Algorithm name (FCFS, SJN, RR) or null if error
     */
    public String getCurrentAlgorithm() {
        try {
            String response = sendGetRequest(baseUrl + "/algorithm");
            logger.info("Current algorithm: {}", response);
            return response;

        } catch (Exception e) {
            logger.error("Error getting current algorithm", e);
            return null;
        }
    }

    /**
     * Set scheduling algorithm
     * @param algorithm Algorithm to set (FCFS, SJN, RR)
     * @return true if successful, false otherwise
     */
    public boolean setAlgorithm(String algorithm) {
        try {
            Map<String, String> params = new HashMap<>();
            params.put("algorithm", algorithm);

            String response = sendPostRequest(baseUrl + "/algorithm", params);
            logger.info("Algorithm set to: {} - Response: {}", algorithm, response);
            return response != null && response.contains("success");

        } catch (Exception e) {
            logger.error("Error setting algorithm to: {}", algorithm, e);
            return false;
        }
    }

    /**
     * Check health of a specific server
     * @param endpoint Server endpoint
     * @return Map containing health status information or null if error
     */
    public Map<String, Object> checkServerHealth(String endpoint) {
        try {
            String response = sendGetRequest(endpoint + "/health");
            return parseHealthResponse(response);

        } catch (Exception e) {
            logger.error("Error checking health for server: {}", endpoint, e);
            return null;
        }
    }

    /**
     * Check health of all servers
     * @return true if health check initiated successfully, false otherwise
     */
    public boolean checkAllServersHealth() {
        try {
            String response = sendPostRequest(baseUrl + "/health-check", null);
            logger.info("Health check initiated: {}", response);
            return response != null;

        } catch (Exception e) {
            logger.error("Error initiating health check for all servers", e);
            return false;
        }
    }

    /**
     * Register a new server with the load balancer
     * @param endpoint Server endpoint
     * @return true if successful, false otherwise
     */
    public boolean registerServer(String endpoint) {
        try {
            Map<String, String> params = new HashMap<>();
            params.put("endpoint", endpoint);

            String response = sendPostRequest(baseUrl + "/servers/register", params);
            logger.info("Server registered: {} - Response: {}", endpoint, response);
            return response != null && response.contains("success");

        } catch (Exception e) {
            logger.error("Error registering server: {}", endpoint, e);
            return false;
        }
    }

    /**
     * Unregister a server from the load balancer
     * @param serverId Server ID
     * @return true if successful, false otherwise
     */
    public boolean unregisterServer(int serverId) {
        try {
            String response = sendDeleteRequest(baseUrl + "/servers/" + serverId);
            logger.info("Server unregistered: {} - Response: {}", serverId, response);
            return response != null && response.contains("success");

        } catch (Exception e) {
            logger.error("Error unregistering server: {}", serverId, e);
            return false;
        }
    }

    /**
     * Get load balancer statistics
     * @return Map containing statistics or null if error
     */
    public Map<String, Object> getStatistics() {
        try {
            String response = sendGetRequest(baseUrl + "/statistics");
            return parseStatisticsResponse(response);

        } catch (Exception e) {
            logger.error("Error getting load balancer statistics", e);
            return null;
        }
    }

    /**
     * Send GET request
     * @param urlString URL to send request to
     * @return Response body as string
     * @throws Exception if error occurs
     */
    private String sendGetRequest(String urlString) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(TIMEOUT);
        conn.setReadTimeout(TIMEOUT);
        conn.setRequestProperty("Accept", "application/json");

        int responseCode = conn.getResponseCode();

        if (responseCode == HttpURLConnection.HTTP_OK) {
            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String inputLine;
            StringBuilder response = new StringBuilder();

            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            in.close();

            return response.toString();
        } else {
            logger.warn("GET request failed: {} - Response code: {}", urlString, responseCode);
            return null;
        }
    }

    /**
     * Send POST request
     * @param urlString URL to send request to
     * @param params Parameters to send in request body
     * @return Response body as string
     * @throws Exception if error occurs
     */
    private String sendPostRequest(String urlString, Map<String, String> params) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setConnectTimeout(TIMEOUT);
        conn.setReadTimeout(TIMEOUT);
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Accept", "application/json");
        conn.setDoOutput(true);

        // Send request body if params provided
        if (params != null && !params.isEmpty()) {
            String jsonInputString = buildJsonFromMap(params);
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonInputString.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }
        }

        int responseCode = conn.getResponseCode();

        if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED) {
            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String inputLine;
            StringBuilder response = new StringBuilder();

            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            in.close();

            return response.toString();
        } else {
            logger.warn("POST request failed: {} - Response code: {}", urlString, responseCode);
            return null;
        }
    }

    /**
     * Send DELETE request
     * @param urlString URL to send request to
     * @return Response body as string
     * @throws Exception if error occurs
     */
    private String sendDeleteRequest(String urlString) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("DELETE");
        conn.setConnectTimeout(TIMEOUT);
        conn.setReadTimeout(TIMEOUT);
        conn.setRequestProperty("Accept", "application/json");

        int responseCode = conn.getResponseCode();

        if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_NO_CONTENT) {
            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String inputLine;
            StringBuilder response = new StringBuilder();

            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            in.close();

            return response.toString();
        } else {
            logger.warn("DELETE request failed: {} - Response code: {}", urlString, responseCode);
            return null;
        }
    }

    /**
     * Build JSON string from map
     * @param map Map of key-value pairs
     * @return JSON string
     */
    private String buildJsonFromMap(Map<String, String> map) {
        StringBuilder json = new StringBuilder("{");
        int count = 0;
        for (Map.Entry<String, String> entry : map.entrySet()) {
            if (count > 0) {
                json.append(",");
            }
            json.append("\"").append(entry.getKey()).append("\":\"").append(entry.getValue()).append("\"");
            count++;
        }
        json.append("}");
        return json.toString();
    }

    /**
     * Parse health response JSON
     * @param response Response string
     * @return Map containing health data
     */
    private Map<String, Object> parseHealthResponse(String response) {
        Map<String, Object> health = new HashMap<>();

        try {
            // Simple JSON parsing (you can use a library like Gson or Jackson for production)
            response = response.replaceAll("[{}\"\\s]", "");
            String[] pairs = response.split(",");

            for (String pair : pairs) {
                String[] keyValue = pair.split(":");
                if (keyValue.length == 2) {
                    String key = keyValue[0];
                    String value = keyValue[1];

                    // Try to parse as number
                    try {
                        if (value.contains(".")) {
                            health.put(key, Double.parseDouble(value));
                        } else {
                            health.put(key, Integer.parseInt(value));
                        }
                    } catch (NumberFormatException e) {
                        health.put(key, value);
                    }
                }
            }
        } catch (Exception e) {
            logger.error("Error parsing health response: {}", response, e);
        }

        return health;
    }

    /**
     * Parse statistics response JSON
     * @param response Response string
     * @return Map containing statistics data
     */
    private Map<String, Object> parseStatisticsResponse(String response) {
        return parseHealthResponse(response); // Same parsing logic
    }

    // ========================================================================
    // SCHEDULING ALGORITHMS IMPLEMENTATION
    // ========================================================================

    /**
     * Set the list of available servers
     * @param servers List of servers
     */
    public void setServers(List<Server> servers) {
        this.servers = servers;
        logger.info("Updated server list: {} servers available", servers.size());
    }

    /**
     * Add a server to the pool
     * @param server Server to add
     */
    public void addServer(Server server) {
        this.servers.add(server);
        logger.info("Added server to pool: {}", server.getEndpoint());
    }

    /**
     * Remove a server from the pool
     * @param serverId Server ID to remove
     */
    public void removeServer(int serverId) {
        servers.removeIf(s -> s.getServerId() == serverId);
        logger.info("Removed server from pool: {}", serverId);
    }

    /**
     * Set the current scheduling algorithm
     * @param algorithm Algorithm name (FCFS, SJN, RR)
     */
    public void setCurrentAlgorithm(String algorithm) {
        this.currentAlgorithm = algorithm.toUpperCase();
        logger.info("Scheduling algorithm changed to: {}", this.currentAlgorithm);
    }

    /**
     * Get current scheduling algorithm
     * @return Algorithm name
     */
    public String getAlgorithm() {
        return this.currentAlgorithm;
    }

    /**
     * Distribute request using current algorithm
     * @param request Request to distribute
     * @return Assigned server or null if no server available
     */
    public Server distributeRequest(QueuedRequest request) {
        logger.info("Distributing request using {} algorithm", currentAlgorithm);

        switch (currentAlgorithm.toUpperCase()) {
            case "FCFS":
                return distributeFCFS(request);
            case "SJN":
                return distributeSJN(request);
            case "RR":
                return distributeRoundRobin(request);
            default:
                logger.warn("Unknown algorithm: {}, defaulting to FCFS", currentAlgorithm);
                return distributeFCFS(request);
        }
    }

    // ========================================================================
    // ALGORITHM 1: FCFS (First-Come-First-Served)
    // ========================================================================

    /**
     * FCFS Algorithm - First-Come-First-Served
     * Processes requests in the order they arrive
     *
     * REQUIREMENT #13: FCFS scheduling
     *
     * @param request Request to distribute
     * @return Assigned server or null if no server available
     */
    private Server distributeFCFS(QueuedRequest request) {
        logger.info("FCFS: Processing request {}", request.getRequestId());

        // Add request to FCFS queue
        fcfsQueue.offer(request);

        // Process next request in queue
        return processNextRequestFCFS();
    }

    /**
     * Process the next request in FCFS queue
     * @return Assigned server or null
     */
    private Server processNextRequestFCFS() {
        if (fcfsQueue.isEmpty()) {
            logger.debug("FCFS queue is empty");
            return null;
        }

        QueuedRequest request = fcfsQueue.poll();
        Server server = getNextAvailableServer();

        if (server != null) {
            assignRequestToServer(request, server);
            logger.info("FCFS: Assigned request {} to server {}",
                request.getRequestId(), server.getServerId());
            return server;
        } else {
            // No server available, re-queue request
            fcfsQueue.offer(request);
            logger.warn("FCFS: No server available, request {} re-queued",
                request.getRequestId());
            return null;
        }
    }

    // ========================================================================
    // ALGORITHM 2: SJN (Shortest Job Next)
    // ========================================================================

    /**
     * SJN Algorithm - Shortest Job Next
     * Processes shortest estimated time requests first
     *
     * REQUIREMENT #14: SJN scheduling
     *
     * @param request Request to distribute
     * @return Assigned server or null if no server available
     */
    private Server distributeSJN(QueuedRequest request) {
        logger.info("SJN: Processing request {} with estimated time {}s",
            request.getRequestId(), request.getEstimatedTime());

        // Add request to priority queue (sorted by estimated time)
        sjnQueue.offer(request);

        // Process shortest job
        return processNextRequestSJN();
    }

    /**
     * Process the shortest job in SJN queue
     * @return Assigned server or null
     */
    private Server processNextRequestSJN() {
        if (sjnQueue.isEmpty()) {
            logger.debug("SJN queue is empty");
            return null;
        }

        QueuedRequest request = sjnQueue.poll(); // Gets shortest job
        Server server = getNextAvailableServer();

        if (server != null) {
            assignRequestToServer(request, server);
            logger.info("SJN: Assigned request {} ({}s) to server {}",
                request.getRequestId(),
                request.getEstimatedTime(),
                server.getServerId());
            return server;
        } else {
            // No server available, re-queue request
            sjnQueue.offer(request);
            logger.warn("SJN: No server available, request {} re-queued",
                request.getRequestId());
            return null;
        }
    }

    // ========================================================================
    // ALGORITHM 3: Round Robin
    // ========================================================================

    /**
     * Round Robin Algorithm
     * Distributes requests evenly across all servers in rotation
     *
     * REQUIREMENT #15: Round Robin scheduling
     *
     * @param request Request to distribute
     * @return Assigned server or null if no servers available
     */
    private Server distributeRoundRobin(QueuedRequest request) {
        logger.info("Round Robin: Processing request {}", request.getRequestId());

        if (servers == null || servers.isEmpty()) {
            logger.warn("Round Robin: No servers available");
            return null;
        }

        // Filter healthy servers
        List<Server> healthyServers = getHealthyServers();

        if (healthyServers.isEmpty()) {
            logger.warn("Round Robin: No healthy servers available");
            return null;
        }

        // Get next server in rotation
        Server server = healthyServers.get(roundRobinIndex % healthyServers.size());
        roundRobinIndex = (roundRobinIndex + 1) % healthyServers.size();

        assignRequestToServer(request, server);
        logger.info("Round Robin: Assigned request {} to server {} (index: {})",
            request.getRequestId(),
            server.getServerId(),
            roundRobinIndex - 1);

        return server;
    }

    // ========================================================================
    // HELPER METHODS
    // ========================================================================

    /**
     * Get the next available (healthy) server
     * @return Available server or null
     */
    private Server getNextAvailableServer() {
        if (servers == null || servers.isEmpty()) {
            logger.warn("No servers in pool");
            return null;
        }

        // Find first healthy server
        for (Server server : servers) {
            if ("HEALTHY".equalsIgnoreCase(server.getStatus())) {
                logger.debug("Found healthy server: {}", server.getServerId());
                return server;
            }
        }

        logger.warn("No healthy servers available");
        return null;
    }

    /**
     * Get list of healthy servers
     * @return List of healthy servers
     */
    private List<Server> getHealthyServers() {
        List<Server> healthyServers = new ArrayList<>();

        for (Server server : servers) {
            if ("HEALTHY".equalsIgnoreCase(server.getStatus())) {
                healthyServers.add(server);
            }
        }

        logger.debug("Found {} healthy servers out of {}",
            healthyServers.size(), servers.size());
        return healthyServers;
    }

    /**
     * Assign a request to a server
     * Updates request status and assigned server ID
     *
     * @param request Request to assign
     * @param server Server to assign to
     */
    private void assignRequestToServer(QueuedRequest request, Server server) {
        request.setStatus("PROCESSING");
        request.setAssignedServerId(server.getServerId());
        request.setStartedAt(new java.sql.Timestamp(System.currentTimeMillis()));

        logger.info("Request {} assigned to server {} - Status: PROCESSING",
            request.getRequestId(),
            server.getServerId());

        // Update server load (optional - would need to implement in Server model)
        // server.incrementActiveConnections();
    }

    /**
     * Get queue size for current algorithm
     * @return Number of requests in queue
     */
    public int getQueueSize() {
        switch (currentAlgorithm.toUpperCase()) {
            case "FCFS":
                return fcfsQueue.size();
            case "SJN":
                return sjnQueue.size();
            case "RR":
                return 0; // Round Robin doesn't queue
            default:
                return 0;
        }
    }

    /**
     * Clear all queues
     */
    public void clearQueues() {
        fcfsQueue.clear();
        sjnQueue.clear();
        roundRobinIndex = 0;
        logger.info("All queues cleared");
    }

    /**
     * Get algorithm statistics
     * @return Map containing algorithm stats
     */
    public Map<String, Object> getAlgorithmStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("currentAlgorithm", currentAlgorithm);
        stats.put("queueSize", getQueueSize());
        stats.put("serverCount", servers.size());
        stats.put("healthyServerCount", getHealthyServers().size());
        stats.put("roundRobinIndex", roundRobinIndex);

        return stats;
    }
}
