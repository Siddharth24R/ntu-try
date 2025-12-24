package com.ntu.loadbalancer.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * RealHealthCheckService - Performs REAL HTTP health checks on file servers
 * NO simulation - actual HTTP requests to server endpoints
 *
 * Student ID: N1431074
 * Module: SOFT40051 - Advanced Software Engineering
 *
 * CRITICAL: This class performs real HTTP requests
 * Health status is based on actual server responses
 */
public class RealHealthCheckService {

    private static final Logger logger = LoggerFactory.getLogger(RealHealthCheckService.class);
    private static final int CONNECT_TIMEOUT = 5000; // 5 seconds
    private static final int READ_TIMEOUT = 5000;    // 5 seconds

    /**
     * Ping server health endpoint with HTTP GET request
     *
     * @param endpoint Server endpoint (e.g., http://localhost:8081)
     * @return true if server responds with 2xx status code
     */
    public boolean pingServer(String endpoint) {
        try {
            URL url = new URL(endpoint + "/health");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(CONNECT_TIMEOUT);
            conn.setReadTimeout(READ_TIMEOUT);

            int responseCode = conn.getResponseCode();
            conn.disconnect();

            boolean healthy = responseCode >= 200 && responseCode < 300;
            logger.debug("Health check for {}: HTTP {}, healthy={}",
                    endpoint, responseCode, healthy);

            return healthy;

        } catch (IOException e) {
            logger.warn("Health check failed for {}: {}", endpoint, e.getMessage());
            return false;
        }
    }

    /**
     * Get detailed health status based on HTTP response
     *
     * @param endpoint Server endpoint
     * @return HEALTHY (2xx), UNHEALTHY (5xx), DEGRADED (4xx), or OFFLINE (no response)
     */
    public String getDetailedStatus(String endpoint) {
        try {
            URL url = new URL(endpoint + "/health");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(CONNECT_TIMEOUT);
            conn.setReadTimeout(READ_TIMEOUT);

            int responseCode = conn.getResponseCode();
            conn.disconnect();

            if (responseCode >= 200 && responseCode < 300) {
                logger.debug("Server {} is HEALTHY (HTTP {})", endpoint, responseCode);
                return "HEALTHY";
            } else if (responseCode >= 500) {
                logger.warn("Server {} is UNHEALTHY (HTTP {})", endpoint, responseCode);
                return "UNHEALTHY";
            } else {
                logger.warn("Server {} is DEGRADED (HTTP {})", endpoint, responseCode);
                return "DEGRADED";
            }

        } catch (IOException e) {
            logger.warn("Server {} is OFFLINE: {}", endpoint, e.getMessage());
            return "OFFLINE";
        }
    }

    /**
     * Ping server and measure response time
     *
     * @param endpoint Server endpoint
     * @return Response time in milliseconds, or -1 if server is unreachable
     */
    public long pingWithTiming(String endpoint) {
        long startTime = System.currentTimeMillis();

        try {
            URL url = new URL(endpoint + "/health");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(CONNECT_TIMEOUT);
            conn.setReadTimeout(READ_TIMEOUT);

            int responseCode = conn.getResponseCode();
            conn.disconnect();

            long responseTime = System.currentTimeMillis() - startTime;

            if (responseCode >= 200 && responseCode < 300) {
                logger.debug("Server {} responded in {}ms", endpoint, responseTime);
                return responseTime;
            } else {
                logger.warn("Server {} returned HTTP {} in {}ms",
                        endpoint, responseCode, responseTime);
                return -1;
            }

        } catch (IOException e) {
            long failTime = System.currentTimeMillis() - startTime;
            logger.warn("Server {} unreachable after {}ms: {}",
                    endpoint, failTime, e.getMessage());
            return -1;
        }
    }

    /**
     * Check if server is reachable (any HTTP response)
     *
     * @param endpoint Server endpoint
     * @return true if any response received, false if connection fails
     */
    public boolean isReachable(String endpoint) {
        try {
            URL url = new URL(endpoint + "/health");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("HEAD"); // Faster than GET
            conn.setConnectTimeout(CONNECT_TIMEOUT);
            conn.setReadTimeout(READ_TIMEOUT);

            conn.getResponseCode(); // Just try to connect
            conn.disconnect();

            return true;

        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Perform comprehensive health check
     *
     * @return HealthCheckResult with detailed information
     */
    public HealthCheckResult performFullCheck(String endpoint) {
        long startTime = System.currentTimeMillis();

        try {
            URL url = new URL(endpoint + "/health");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(CONNECT_TIMEOUT);
            conn.setReadTimeout(READ_TIMEOUT);

            int responseCode = conn.getResponseCode();
            String responseMessage = conn.getResponseMessage();
            long responseTime = System.currentTimeMillis() - startTime;

            conn.disconnect();

            String status;
            if (responseCode >= 200 && responseCode < 300) {
                status = "HEALTHY";
            } else if (responseCode >= 500) {
                status = "UNHEALTHY";
            } else if (responseCode >= 400) {
                status = "DEGRADED";
            } else {
                status = "UNKNOWN";
            }

            return new HealthCheckResult(
                    endpoint,
                    true,  // reachable
                    status,
                    responseCode,
                    responseMessage,
                    responseTime
            );

        } catch (IOException e) {
            long failTime = System.currentTimeMillis() - startTime;

            return new HealthCheckResult(
                    endpoint,
                    false, // not reachable
                    "OFFLINE",
                    -1,
                    e.getMessage(),
                    failTime
            );
        }
    }

    /**
     * Result of a comprehensive health check
     */
    public static class HealthCheckResult {
        public final String endpoint;
        public final boolean reachable;
        public final String status;
        public final int httpCode;
        public final String message;
        public final long responseTime;

        public HealthCheckResult(String endpoint, boolean reachable, String status,
                                int httpCode, String message, long responseTime) {
            this.endpoint = endpoint;
            this.reachable = reachable;
            this.status = status;
            this.httpCode = httpCode;
            this.message = message;
            this.responseTime = responseTime;
        }

        @Override
        public String toString() {
            return String.format("HealthCheck[%s, status=%s, http=%d, time=%dms, reachable=%s]",
                    endpoint, status, httpCode, responseTime, reachable);
        }

        public boolean isHealthy() {
            return "HEALTHY".equals(status);
        }
    }
}
