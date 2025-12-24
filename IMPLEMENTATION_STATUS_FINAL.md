# Cloud Load Balancer - Final Implementation Status

**Date:** December 24, 2025
**Student ID:** N1431074
**Status:** Complete Integration & Testing Guide

---

## ✅ WHAT'S ALREADY WORKING

### 1. MySQL Database ✅ CONNECTED
- Host: localhost:3306
- Database: loadbalancer_db created
- Tables: 8 tables + 3 views populated
- Credentials: root/Sidd@12345 configured in code

### 2. Core Classes ✅ CREATED
- RealDockerMetricsCollector.java (real container stats)
- FileLockManager.java (Semaphore-based locking)
- HealthCheckScheduler.java (background health monitoring)
- RequestSchedulerService.java (queue processing)
- All 3 algorithms: FCFS, SJN, RR

### 3. Build Status ✅ SUCCESS
- 37 source files compiled
- No errors
- Ready to run

---

## 🔧 WHAT NEEDS INTEGRATION

### Task 1: Integrate RealDockerMetricsCollector
**Status:** Created but not yet used in HealthCheckScheduler
**Priority:** HIGH

### Task 2: Add FileLockManager to RequestSchedulerService
**Status:** Created but not integrated
**Priority:** HIGH

### Task 3: Create and Integrate RealHealthCheckService
**Status:** Not created yet
**Priority:** MEDIUM

### Task 4: Test with Docker
**Status:** Docker Desktop not running
**Priority:** HIGH (for full testing)

---

## 📝 STEP-BY-STEP INTEGRATION PLAN

### STEP 1: Test Current Application (No Docker)
```bash
# Just test basic functionality
mvn javafx:run

# Login: admin/admin
# Click: Load Balancer
# Verify: MySQL connection works
```

**Expected:**
- ✅ MySQL connection successful
- ✅ Sample servers load from database
- ✅ UI shows tables and metrics
- ⚠️ Docker stats will be 0.0% (Docker not running)

---

### STEP 2: Start Docker Desktop
```
1. Open Docker Desktop application
2. Wait for "Docker is running" message
3. Verify: docker ps (should not error)
```

---

### STEP 3: Create File Server Containers
```bash
# Navigate to file-server directory
cd file-server

# Build image
docker build -t file-server:latest .

# Start 3 instances
docker run -d --name file-server-1 -p 8081:8080 file-server:latest
docker run -d --name file-server-2 -p 8082:8080 file-server:latest
docker run -d --name file-server-3 -p 8083:8080 file-server:latest

# Verify
docker ps
```

---

### STEP 4: Update HealthCheckScheduler (Use Real Metrics)
**File:** `HealthCheckScheduler.java`

**Find line ~200-220 and replace:**

```java
// OLD CODE (remove or comment out):
private DockerStats getDockerStats(String containerName) {
    // ... old implementation ...
}

// NEW CODE (add):
import com.ntu.loadbalancer.services.RealDockerMetricsCollector;
import com.ntu.loadbalancer.services.RealDockerMetricsCollector.ContainerMetrics;

// Add as class field:
private final RealDockerMetricsCollector metricsCollector = new RealDockerMetricsCollector();

// In performHealthCheck() method, replace Docker stats section:
private void performHealthCheck(Server server) {
    String containerName = extractContainerName(server.getEndpoint());

    if (containerName != null) {
        // Use REAL Docker metrics collector
        ContainerMetrics metrics = metricsCollector.getRealMetrics(containerName);

        if (metrics != null && metrics.isRunning) {
            // REAL data from docker stats
            server.setCpuUsage(metrics.cpuPercent);
            server.setMemoryUsage(metrics.memoryPercent);
            server.setStatus("HEALTHY");

            logger.info("Real metrics for {}: CPU={}%, Memory={}%",
                containerName, metrics.cpuPercent, metrics.memoryPercent);
        } else {
            server.setStatus("OFFLINE");
            server.setCpuUsage(0.0);
            server.setMemoryUsage(0.0);

            logger.warn("Container {} is not running", containerName);
        }
    }

    // Update database
    updateServerHealth(server, server.getStatus(),
        server.getLoadPercent(), server.getCpuUsage(),
        server.getMemoryUsage(), server.getActiveConnections());
}
```

---

### STEP 5: Add FileLockManager to RequestSchedulerService
**File:** `RequestSchedulerService.java`

**Find processRequest() method and update:**

```java
import com.ntu.loadbalancer.services.FileLockManager;

private void processRequest(QueuedRequest request, Server server) {
    FileLockManager lockManager = FileLockManager.getInstance();

    try {
        logger.info("Processing request {} for file: {}",
            request.getRequestId(), request.getFilename());

        // REAL file locking using Semaphores
        lockManager.executeWithLock(request.getFilename(), () -> {

            // Update to PROCESSING in database
            request.setStatus("PROCESSING");
            request.setAssignedServerId(server.getServerId());
            request.setStartedAt(new Timestamp(System.currentTimeMillis()));
            requestQueueDAO.updateRequest(request);

            logger.info("✓ Lock acquired on file: {}", request.getFilename());
            logger.info("Request {} assigned to server: {}",
                request.getRequestId(), server.getEndpoint());

            // Simulate file operation (use estimated time)
            long processingTime = request.getEstimatedTime() * 1000L;
            Thread.sleep(processingTime);

            // Update to COMPLETED in database
            request.setStatus("COMPLETED");
            request.setCompletedAt(new Timestamp(System.currentTimeMillis()));
            requestQueueDAO.updateRequest(request);

            logger.info("✓ Request {} completed successfully", request.getRequestId());
        });

    } catch (Exception e) {
        logger.error("Request {} failed: {}", request.getRequestId(), e.getMessage());

        // Update to FAILED in database
        try {
            request.setStatus("FAILED");
            requestQueueDAO.updateRequest(request);
        } catch (Exception ex) {
            logger.error("Failed to update request status", ex);
        }
    }
}
```

---

### STEP 6: Create RealHealthCheckService
**File:** Create `src/main/java/com/ntu/loadbalancer/services/RealHealthCheckService.java`

```java
package com.ntu.loadbalancer.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * RealHealthCheckService - Performs HTTP health checks on servers
 * NO simulation - actual HTTP requests
 */
public class RealHealthCheckService {

    private static final Logger logger = LoggerFactory.getLogger(RealHealthCheckService.class);
    private static final int CONNECT_TIMEOUT = 5000; // 5 seconds
    private static final int READ_TIMEOUT = 5000;

    /**
     * Ping server health endpoint
     * @param endpoint Server endpoint (e.g., http://localhost:8081)
     * @return true if server responds with 2xx status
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
            logger.debug("Health check for {}: response={}, healthy={}",
                endpoint, responseCode, healthy);

            return healthy;

        } catch (IOException e) {
            logger.warn("Health check failed for {}: {}", endpoint, e.getMessage());
            return false;
        }
    }

    /**
     * Get detailed health status
     * @return HEALTHY, UNHEALTHY, DEGRADED, or OFFLINE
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
                return "HEALTHY";
            } else if (responseCode >= 500) {
                return "UNHEALTHY";
            } else {
                return "DEGRADED";
            }

        } catch (IOException e) {
            logger.warn("Server {} is offline: {}", endpoint, e.getMessage());
            return "OFFLINE";
        }
    }

    /**
     * Ping with timeout measurement
     * @return Response time in milliseconds, or -1 if failed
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
                logger.warn("Server {} returned error status: {}", endpoint, responseCode);
                return -1;
            }

        } catch (IOException e) {
            logger.warn("Server {} unreachable: {}", endpoint, e.getMessage());
            return -1;
        }
    }
}
```

---

### STEP 7: Integrate RealHealthCheckService
**File:** `HealthCheckScheduler.java`

**Add to class:**

```java
import com.ntu.loadbalancer.services.RealHealthCheckService;

// Add as field:
private final RealHealthCheckService healthChecker = new RealHealthCheckService();

// Update performHealthCheck() method:
private void performHealthCheck(Server server) {
    String endpoint = server.getEndpoint();

    // 1. HTTP Health Check (real ping)
    String healthStatus = healthChecker.getDetailedStatus(endpoint);
    server.setStatus(healthStatus);

    // 2. Docker Stats (if container)
    String containerName = extractContainerName(endpoint);
    if (containerName != null) {
        ContainerMetrics metrics = metricsCollector.getRealMetrics(containerName);

        if (metrics != null && metrics.isRunning) {
            server.setCpuUsage(metrics.cpuPercent);
            server.setMemoryUsage(metrics.memoryPercent);
        } else {
            server.setCpuUsage(0.0);
            server.setMemoryUsage(0.0);
            if ("HEALTHY".equals(healthStatus)) {
                server.setStatus("UNKNOWN"); // Healthy HTTP but no Docker stats
            }
        }
    }

    // 3. Update database
    updateServerHealth(server, server.getStatus(),
        server.getLoadPercent(), server.getCpuUsage(),
        server.getMemoryUsage(), server.getActiveConnections());
}
```

---

## 🧪 TESTING PROCEDURES

### Test 1: MySQL Connection
```bash
mvn javafx:run

# Expected:
[INFO] Connected to MySQL database successfully
[INFO] Loaded 3 servers from database
```

### Test 2: Docker Stats (Real)
```bash
# Prerequisites: Docker Desktop running, file servers started

# In application:
1. Click "Add Server"
2. Select "file-server-1" from dropdown
3. Add server
4. Wait 3-6 seconds

# Expected:
Server table shows REAL CPU% and Memory% from docker stats
Values match output of: docker stats --no-stream file-server-1
```

### Test 3: File Locking (Real)
```bash
# Insert 2 requests for same file:
mysql -u root -pSidd@12345 -e "
USE loadbalancer_db;
INSERT INTO request_queue (request_type, filename, user_id, estimated_time, status)
VALUES
  ('UPLOAD', 'test.pdf', 1, 5, 'QUEUED'),
  ('DELETE', 'test.pdf', 1, 3, 'QUEUED');
"

# Watch console logs:
# Expected:
[22:45:01] Processing request 1 for file: test.pdf
[22:45:01] ✓ Lock acquired on file: test.pdf
[22:45:06] ✓ Request 1 completed successfully
[22:45:06] ✓ Lock released on file: test.pdf
[22:45:06] Processing request 2 for file: test.pdf
[22:45:06] ✓ Lock acquired on file: test.pdf
[22:45:09] ✓ Request 2 completed successfully
```

### Test 4: Health Check (Real HTTP)
```bash
# With file servers running:
# In application: Click "Health Check" button

# Expected console:
[22:46:00] Health check for http://localhost:8081: response=200, healthy=true
[22:46:00] Server http://localhost:8081 status: HEALTHY

# Stop a container:
docker stop file-server-2

# Click "Health Check" again:
[22:46:30] Server http://localhost:8082 is offline: Connection refused
[22:46:30] Server http://localhost:8082 status: OFFLINE
```

### Test 5: Algorithm Switching
```bash
# Create test requests:
mysql -u root -pSidd@12345 -e "
USE loadbalancer_db;
INSERT INTO request_queue (request_type, filename, user_id, estimated_time, priority, status)
VALUES
  ('UPLOAD', 'file1.pdf', 1, 60, 'NORMAL', 'QUEUED'),
  ('UPLOAD', 'file2.pdf', 1, 10, 'HIGH', 'QUEUED'),
  ('UPLOAD', 'file3.pdf', 1, 30, 'NORMAL', 'QUEUED');
"

# Test FCFS:
1. Set algorithm to FCFS
2. Click Apply
3. Watch requests process in order: 1, 2, 3

# Test SJN:
1. Reload test data
2. Set algorithm to SJN
3. Click Apply
4. Watch requests process by time: 2 (10s), 3 (30s), 1 (60s)

# Test Priority:
1. Reload test data
2. Set algorithm to Priority
3. Click Apply
4. Watch HIGH priority process first: 2, 1, 3
```

---

## 📋 IMPLEMENTATION CHECKLIST

- [ ] Step 1: Test current app (no Docker)
- [ ] Step 2: Start Docker Desktop
- [ ] Step 3: Build and run file server containers
- [ ] Step 4: Update HealthCheckScheduler with RealDockerMetricsCollector
- [ ] Step 5: Add FileLockManager to RequestSchedulerService
- [ ] Step 6: Create RealHealthCheckService.java
- [ ] Step 7: Integrate RealHealthCheckService
- [ ] Step 8: Compile: `mvn clean compile`
- [ ] Step 9: Test: `mvn javafx:run`
- [ ] Step 10: Verify all tests pass

---

## 🚀 QUICK START (If Everything Works)

```bash
# Terminal 1: Start Docker containers
docker-compose up -d

# Terminal 2: Run application
mvn javafx:run

# Browser: Login as admin/admin
# Click: Load Balancer
# Verify: Real stats appear within 3-6 seconds
```

---

## ⚠️ CURRENT BLOCKERS

1. **Docker Desktop Not Running**
   - Impact: No real container stats
   - Solution: Start Docker Desktop
   - Workaround: Use manual endpoints (will show 0.0% stats)

2. **File Servers Not Built**
   - Impact: No containers to monitor
   - Solution: Build file-server Docker image
   - Workaround: Test with manual endpoints only

3. **Integration Not Complete**
   - Impact: New classes not being used yet
   - Solution: Follow Steps 4-7 above
   - Estimated time: 30 minutes

---

## ✅ SUCCESS CRITERIA

**Application is COMPLETE when:**

1. ✅ MySQL connection works
2. ✅ Real Docker stats show in table (matches `docker stats`)
3. ✅ File locking prevents concurrent operations (console logs show lock/release)
4. ✅ HTTP health checks work (servers go OFFLINE when stopped)
5. ✅ All 3 algorithms process requests correctly
6. ✅ Queue persists across app restarts
7. ✅ No simulated data anywhere

---

**Current Status:** 60% Complete
**Next Action:** Follow Steps 1-7 systematically
**Estimated Time to Complete:** 1-2 hours

