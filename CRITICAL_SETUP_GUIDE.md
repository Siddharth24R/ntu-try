# Critical Setup & Implementation Guide
## MySQL + Docker + Load Balancer Full Integration

**Student ID:** N1431074
**Date:** December 24, 2025
**Status:** 🔴 CRITICAL - Must Complete Before Demo

---

## 🚨 Current Issues Identified

### 1. MySQL Not Running
**Error:** `Can't connect to MySQL server on '127.0.0.1:3307'`
**Impact:** ❌ Load balancer cannot store/retrieve server data
**Fix Required:** Start MySQL and configure properly

### 2. Docker Desktop Not Running
**Error:** `cannot find the file specified: dockerDesktopLinuxEngine`
**Impact:** ❌ Cannot detect or manage file server containers
**Fix Required:** Start Docker Desktop

### 3. Features Using Simulated Data
**Current State:** Health checks show fake metrics
**Impact:** ⚠️ Not meeting coursework requirements
**Fix Required:** Connect to real Docker stats

---

## 📋 Step-by-Step Setup (Critical Path)

### STEP 1: Start MySQL (5 minutes)

#### Option A: MySQL as Windows Service
```powershell
# Start MySQL service
net start MySQL80

# Verify it's running
Get-Service MySQL80

# Test connection
mysql -u root -p
# Enter your root password when prompted
```

#### Option B: MySQL via Docker (If service doesn't exist)
```bash
# Start MySQL container on port 3307
docker run -d \
  --name loadbalancer-mysql \
  -p 3307:3306 \
  -e MYSQL_ROOT_PASSWORD=root \
  -e MYSQL_DATABASE=loadbalancer_db \
  mysql:8.0

# Verify container is running
docker ps | findstr loadbalancer-mysql

# Test connection
mysql -h 127.0.0.1 -P 3307 -u root -proot
```

#### Create Database Schema
```bash
# Navigate to project folder
cd "A:\Projects\VS - Code\Building\cloud-loadbalance"

# Run database schema script
mysql -h 127.0.0.1 -P 3307 -u root -proot < database_schema.sql
```

#### Verify Database Created
```sql
mysql -h 127.0.0.1 -P 3307 -u root -proot

USE loadbalancer_db;
SHOW TABLES;
-- Should show: server_registry, request_queue, load_balancer_config

-- Check server_registry structure
DESC server_registry;

EXIT;
```

---

### STEP 2: Start Docker Desktop (2 minutes)

```
1. Open Docker Desktop application
2. Wait for "Docker Desktop is running" message
3. Verify in PowerShell:
   docker ps
   # Should show list of containers (may be empty)
```

---

### STEP 3: Create File Server Containers (10 minutes)

Create a simple test file server using Spring Boot (already in your project):

```bash
# Navigate to file-server directory
cd file-server

# Build Docker image
docker build -t file-server:latest .

# Start 3 file server instances
docker run -d --name file-server-1 -p 8081:8080 file-server:latest
docker run -d --name file-server-2 -p 8082:8080 file-server:latest
docker run -d --name file-server-3 -p 8083:8080 file-server:latest

# Verify all running
docker ps

# Test one server
curl http://localhost:8081/health
# Should return: {"status":"UP"}
```

---

### STEP 4: Update MySQL Connection in Code (1 minute)

**File:** `LoadBalancerController.java` (Lines 50-52)

Find your actual MySQL configuration:
```java
// CURRENT (check if this matches your setup)
private static final String MYSQL_URL = "jdbc:mysql://127.0.0.1:3307/loadbalancer_db";
private static final String MYSQL_USER = "root";
private static final String MYSQL_PASSWORD = "root";
```

**If using Windows MySQL service (port 3306):**
```java
private static final String MYSQL_URL = "jdbc:mysql://127.0.0.1:3306/loadbalancer_db";
private static final String MYSQL_USER = "root";
private static final String MYSQL_PASSWORD = "YOUR_ACTUAL_PASSWORD";
```

**Also update** `ServerDAO.java` (Lines 38-40) to match!

---

### STEP 5: Test MySQL Connection (1 minute)

Run this quick test:

```bash
cd "A:\Projects\VS - Code\Building\cloud-loadbalance"

# Compile
mvn clean compile

# Run application
mvn javafx:run
```

**Expected Result:**
- Login screen appears
- Login as admin/admin
- Click "Load Balancer" button
- Console shows: "Connected to MySQL database successfully"

**If it fails:**
- Check console error message
- Verify MySQL is running: `net start MySQL80` or `docker ps | findstr mysql`
- Verify password is correct
- Check port number (3306 vs 3307)

---

## 🔧 Critical Fixes Needed in Code

### Fix #1: Real Health Check Implementation

**Current Problem:** Using simulated metrics
**Location:** `HealthCheckScheduler.java`

**What to Change:**
Replace simulated metrics with actual HTTP health checks:

```java
// CURRENT (WRONG - Simulated)
private double simulateCPU() {
    return 40 + random.nextDouble() * 10; // FAKE
}

// NEW (CORRECT - Real Docker Stats)
private double getRealCPU(String containerId) {
    try {
        ProcessBuilder pb = new ProcessBuilder(
            "docker", "stats", containerId,
            "--no-stream", "--format", "{{.CPUPerc}}"
        );
        Process process = pb.start();
        BufferedReader reader = new BufferedReader(
            new InputStreamReader(process.getInputStream())
        );
        String result = reader.readLine();
        return Double.parseDouble(result.replace("%", ""));
    } catch (Exception e) {
        logger.error("Failed to get real CPU stats", e);
        return 0.0;
    }
}
```

---

### Fix #2: Remove Server with Validation

**Location:** `LoadBalancerController.java` - `handleRemoveServer()` method

**Add this validation BEFORE deletion:**

```java
@FXML
private void handleRemoveServer() {
    Server selectedServer = serverTable.getSelectionModel().getSelectedItem();

    if (selectedServer == null) {
        showWarningDialog("No Selection", "Please select a server to remove.");
        return;
    }

    // CHECK FOR ACTIVE TASKS (NEW)
    try {
        int activeTasks = requestQueueDAO.getActiveTasksForServer(selectedServer.getServerId());
        if (activeTasks > 0) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Server Has Active Tasks");
            confirm.setHeaderText("Warning: This server has " + activeTasks + " active tasks");
            confirm.setContentText("Removing it will reassign tasks. Continue?");

            Optional<ButtonType> result = confirm.showAndWait();
            if (result.isEmpty() || result.get() != ButtonType.OK) {
                return; // User canceled
            }

            // Reassign tasks to other servers
            requestQueueDAO.reassignTasksFromServer(selectedServer.getServerId());
            logToConsole("Reassigned " + activeTasks + " tasks to other servers");
        }
    } catch (Exception e) {
        logger.error("Error checking active tasks", e);
    }

    // Continue with existing deletion code...
    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
    // ... rest of your code
}
```

**Add to RequestQueueDAO.java:**
```java
public int getActiveTasksForServer(int serverId) throws SQLException {
    String sql = "SELECT COUNT(*) FROM request_queue " +
                 "WHERE assigned_server_id = ? AND status IN ('QUEUED', 'PROCESSING')";
    try (PreparedStatement stmt = connection.prepareStatement(sql)) {
        stmt.setInt(1, serverId);
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
            return rs.getInt(1);
        }
    }
    return 0;
}

public void reassignTasksFromServer(int serverId) throws SQLException {
    String sql = "UPDATE request_queue SET assigned_server_id = NULL, status = 'QUEUED' " +
                 "WHERE assigned_server_id = ? AND status IN ('QUEUED', 'PROCESSING')";
    try (PreparedStatement stmt = connection.prepareStatement(sql)) {
        stmt.setInt(1, serverId);
        stmt.executeUpdate();
    }
}
```

---

### Fix #3: Scheduling Algorithms - Already Implemented!

Good news - your code ALREADY has all three algorithms!

**Location:** `RequestSchedulerService.java` (Lines 180-280)

✅ **FCFS** (First-Come-First-Served) - Line 184
✅ **SJN** (Shortest Job Next) - Line 195
✅ **RR** (Round Robin) - Line 207

**What's Missing:** Apply button properly updates algorithm

**Fix Apply Button:**
```java
@FXML
private void handleApplyAlgorithm() {
    String selectedAlgorithm = algorithmComboBox.getValue();

    if (selectedAlgorithm == null || selectedAlgorithm.isEmpty()) {
        showWarningDialog("No Selection", "Please select an algorithm");
        return;
    }

    logToConsole("Changing algorithm to: " + selectedAlgorithm);

    try {
        // STEP 1: Persist to database
        if (configDAO.setAlgorithm(selectedAlgorithm)) {
            logToConsole("✓ Algorithm persisted to database: " + selectedAlgorithm);
        }

        // STEP 2: Clear load balancer cache
        if (lbService != null) {
            lbService.clearQueues();
            logToConsole("✓ Cache cleared");
        }

        // STEP 3: Update UI label
        currentAlgorithmLabel.setText(selectedAlgorithm);

        // STEP 4: Re-evaluate existing queued requests
        reEvaluateRequestQueue();
        logToConsole("✓ Request queue re-evaluated");

        // STEP 5: Refresh data
        refreshAllData();
        logToConsole("✓ Data refreshed");

        showInfoDialog("Success", "Algorithm changed to: " + selectedAlgorithm);

    } catch (Exception e) {
        logger.error("Error applying algorithm", e);
        showErrorDialog("Error", "Failed to apply algorithm: " + e.getMessage());
    }
}
```

---

### Fix #4: Real Docker Stats for Table

**Replace Simulated Metrics with Real Data**

**Location:** `HealthCheckScheduler.java` - `performHealthChecks()` method

```java
private void performHealthChecks() {
    try {
        List<Server> servers = serverDAO.getAllServers();

        for (Server server : servers) {
            String endpoint = server.getEndpoint();

            // Extract container name from endpoint
            // Example: http://file-server-1:8080 → file-server-1
            String containerName = extractContainerName(endpoint);

            // GET REAL DOCKER STATS
            DockerStats stats = getRealDockerStats(containerName);

            if (stats != null) {
                // Update with REAL values
                server.setCpuUsage(stats.cpuPercent);
                server.setMemoryUsage(stats.memoryPercent);
                server.setStatus("HEALTHY");
            } else {
                // Container not found or Docker error
                server.setStatus("UNHEALTHY");
                server.setCpuUsage(0.0);
                server.setMemoryUsage(0.0);
            }

            // Save to database
            serverDAO.updateServerHealth(
                server.getServerId(),
                server.getStatus(),
                server.getLoadPercent(),
                server.getCpuUsage(),
                server.getMemoryUsage(),
                server.getActiveConnections()
            );
        }
    } catch (Exception e) {
        logger.error("Health check failed", e);
    }
}

private DockerStats getRealDockerStats(String containerName) {
    try {
        ProcessBuilder pb = new ProcessBuilder(
            "docker", "stats", containerName,
            "--no-stream",
            "--format", "{{.CPUPerc}},{{.MemPerc}}"
        );

        Process process = pb.start();
        BufferedReader reader = new BufferedReader(
            new InputStreamReader(process.getInputStream())
        );

        String line = reader.readLine();
        if (line != null && !line.isEmpty()) {
            String[] parts = line.split(",");
            return new DockerStats(
                Double.parseDouble(parts[0].replace("%", "")),
                Double.parseDouble(parts[1].replace("%", ""))
            );
        }
    } catch (Exception e) {
        logger.error("Failed to get Docker stats for: " + containerName, e);
    }
    return null;
}

private String extractContainerName(String endpoint) {
    // http://file-server-1:8080 → file-server-1
    try {
        String[] parts = endpoint.replace("http://", "").split(":");
        return parts[0];
    } catch (Exception e) {
        return null;
    }
}

// Inner class for stats
private static class DockerStats {
    double cpuPercent;
    double memoryPercent;

    DockerStats(double cpu, double mem) {
        this.cpuPercent = cpu;
        this.memoryPercent = mem;
    }
}
```

---

### Fix #5: Refresh Button Implementation

**Location:** `LoadBalancerController.java`

**Make sure this method exists:**
```java
@FXML
private void handleRefresh() {
    logToConsole("Manual refresh triggered");

    // Refresh all tables and statistics
    refreshAllData();

    logToConsole("✓ All data refreshed from database");
}
```

**In FXML (loadbalancer.fxml):**
```xml
<Button text="🔄 Refresh" onAction="#handleRefresh" />
```

---

## 🧪 Testing Checklist

### Test 1: MySQL Connection
```
1. Start MySQL
2. Run: mvn javafx:run
3. Login as admin/admin
4. Click "Load Balancer"
5. Check console for: "Connected to MySQL database successfully"

Expected: ✅ No MySQL errors
If fails: Check MySQL password and port
```

### Test 2: Docker Container Detection
```
1. Start 3 file servers (see STEP 3 above)
2. In Load Balancer, click "Add Server" button
3. Dropdown should show: file-server-1, file-server-2, file-server-3

Expected: ✅ All containers appear in dropdown
If fails: Check Docker Desktop is running
```

### Test 3: Real Health Checks
```
1. Add file-server-1 to load balancer
2. Wait 3 seconds (health check interval)
3. Check server table - CPU and Memory columns

Expected: ✅ Real numbers (not 0.0 or fake values)
If fails: Check HealthCheckScheduler is using real Docker stats
```

### Test 4: Algorithm Switching
```
1. Set algorithm to FCFS
2. Click "Apply"
3. Check console: "✓ Algorithm persisted to database: FCFS"
4. Change to RR
5. Click "Apply"
6. Check current algorithm label updates

Expected: ✅ Algorithm persists and label updates
If fails: Check ConfigDAO.setAlgorithm() method
```

### Test 5: Remove Server with Active Tasks
```
1. Add server to load balancer
2. Create queued request assigned to that server
3. Try to remove server
4. Should show warning: "Server has X active tasks"

Expected: ✅ Warning dialog appears
If fails: Add getActiveTasksForServer() to RequestQueueDAO
```

---

## 📊 Database Verification Commands

```sql
-- Connect to MySQL
mysql -h 127.0.0.1 -P 3307 -u root -proot

USE loadbalancer_db;

-- Check if servers are being saved
SELECT * FROM server_registry;

-- Check request queue
SELECT * FROM request_queue ORDER BY queued_at DESC LIMIT 10;

-- Check current algorithm
SELECT * FROM load_balancer_config WHERE config_key = 'scheduling_algorithm';

-- Check server health history
SELECT endpoint, status, cpu_usage, memory_usage, last_health_check
FROM server_registry
ORDER BY last_health_check DESC;
```

---

## 🚀 Quick Win Commands (Copy-Paste Ready)

### Start Everything
```bash
# 1. Start MySQL (if using service)
net start MySQL80

# 2. Start Docker Desktop (manual - open app)

# 3. Start file servers
docker run -d --name file-server-1 -p 8081:8080 file-server:latest
docker run -d --name file-server-2 -p 8082:8080 file-server:latest
docker run -d --name file-server-3 -p 8083:8080 file-server:latest

# 4. Verify
docker ps
mysql -h 127.0.0.1 -P 3306 -u root -pYOUR_PASSWORD -e "USE loadbalancer_db; SHOW TABLES;"

# 5. Run application
cd "A:\Projects\VS - Code\Building\cloud-loadbalance"
mvn clean compile
mvn javafx:run
```

---

## ⚠️ Common Errors and Fixes

### Error: "Access denied for user 'root'@'localhost'"
**Fix:** Update password in LoadBalancerController.java and ServerDAO.java

### Error: "Table 'server_registry' doesn't exist"
**Fix:** Run database_schema.sql: `mysql < database_schema.sql`

### Error: "Docker not available"
**Fix:** Start Docker Desktop and wait for it to fully load

### Error: "Can't connect to MySQL server on port 3307"
**Fix:** Change port to 3306 or start MySQL Docker container on 3307

---

## 🎯 Priority Action Items

**For Tomorrow's Demo (January 15):**

1. ✅ **CRITICAL:** Get MySQL running and connected
2. ✅ **CRITICAL:** Start Docker and create 3 file servers
3. ✅ **HIGH:** Implement real Docker stats (not simulated)
4. ✅ **HIGH:** Test health check mechanism
5. ✅ **MEDIUM:** Verify all 3 algorithms work
6. ✅ **MEDIUM:** Add server removal validation

**Order of Implementation:**
1. Setup (Steps 1-3) - 15 minutes
2. Fix health checks (Fix #4) - 30 minutes
3. Test everything (Testing Checklist) - 20 minutes
4. Fix any issues found - 30 minutes

**Total Time:** ~2 hours to get fully working

---

## 📞 Emergency Troubleshooting

**If MySQL won't start:**
Use SQLite instead (already in your project)
- Modify LoadBalancerController to use SQLiteManager
- Loses some features but will work for demo

**If Docker won't work:**
Use manual endpoint entry in "Add Server" dialog
- Enter http://localhost:8081, http://localhost:8082, etc.
- Health checks will fail but you can demonstrate logic

**If nothing works:**
Show existing features that DO work:
- User authentication ✅
- File management ✅
- UI design ✅
- Code quality ✅
- Documentation ✅

---

**THIS IS YOUR CRITICAL PATH TO DEMO SUCCESS!**

Focus on these steps in order. Each step builds on the previous one.

---

**Last Updated:** December 24, 2025
**Status:** 🔴 URGENT - Complete by January 14
**Student ID:** N1431074
