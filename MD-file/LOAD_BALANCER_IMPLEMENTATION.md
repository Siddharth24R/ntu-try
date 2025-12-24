# Load Balancer UI Implementation Guide

**Student ID:** N1431074
**Module:** SOFT40051 - Advanced Software Engineering
**Date:** December 8, 2025

---

## Overview

This document provides a complete guide for the Load Balancer Management UI implementation. The system provides real-time monitoring and control of file servers with role-based access control (ADMIN only).

---

## Features Implemented

### 1. Role-Based Access Control ✅
- **ADMIN users:** Can see and access the "Load Balancer" button
- **STANDARD users:** Button is completely hidden (visibility + managed = false)
- Security check in DashboardController prevents unauthorized access

### 2. Load Balancer Management UI ✅
- Real-time server monitoring
- Request queue management
- Live console logs
- Scheduling algorithm control (FCFS / SJN / RR)
- Health check monitoring

### 3. Real Data Integration ✅
- Connects to MySQL database for persistent storage
- Fetches live server data from `server_registry` table
- Fetches queued requests from `request_queue` table
- REST API integration with Load Balancer microservice
- Auto-refresh every 5 seconds

---

## Files Created

### Models
1. **`Server.java`** - Represents file server data
   - Location: `src/main/java/com/ntu/loadbalancer/models/Server.java`
   - Fields: serverId, endpoint, status, loadPercent, cpuUsage, memoryUsage, activeConnections, timestamps

2. **`QueuedRequest.java`** - Represents queued requests
   - Location: `src/main/java/com/ntu/loadbalancer/models/QueuedRequest.java`
   - Fields: requestId, requestType, filename, userId, estimatedTime, priority, status, assignedServer, timestamps

### Database Access Objects (DAOs)
3. **`ServerDAO.java`** - Database operations for servers
   - Location: `src/main/java/com/ntu/loadbalancer/database/ServerDAO.java`
   - Methods: getAllServers(), getServerById(), addServer(), updateServer(), removeServer(), getHealthyServers()

4. **`RequestQueueDAO.java`** - Database operations for request queue
   - Location: `src/main/java/com/ntu/loadbalancer/database/RequestQueueDAO.java`
   - Methods: getAllRequests(), getPendingRequests(), addRequest(), updateRequestStatus(), assignRequestToServer()

### Services
5. **`LoadBalancerService.java`** - REST API integration
   - Location: `src/main/java/com/ntu/loadbalancer/services/LoadBalancerService.java`
   - Methods: getCurrentAlgorithm(), setAlgorithm(), checkServerHealth(), registerServer(), unregisterServer()

### Controllers
6. **`LoadBalancerController.java`** - Main UI controller
   - Location: `src/main/java/com/ntu/loadbalancer/controllers/LoadBalancerController.java`
   - Features: Real-time monitoring, algorithm switching, server management, health checks

### UI Layout
7. **`loadbalancer.fxml`** - JavaFX UI layout
   - Location: `src/main/resources/fxml/loadbalancer.fxml`
   - Matches existing file-management UI theme
   - Responsive tables, control panels, live console

### Database Schema
8. **`database_schema.sql`** - Complete MySQL schema
   - Location: `database_schema.sql`
   - Tables: users, server_registry, request_queue, load_balancer_config, load_balancer_logs
   - Views, stored procedures, triggers included

### Updated Files
9. **`DashboardController.java`** - Updated to open Load Balancer screen
   - Location: `src/main/java/com/ntu/loadbalancer/controllers/DashboardController.java`
   - Line 162-188: handleLoadBalancer() method updated

---

## Database Setup

### Step 1: Install MySQL
Ensure MySQL Server is installed and running on your machine.

### Step 2: Create Database
Run the provided SQL schema:

```bash
mysql -u root -p < database_schema.sql
```

Or manually:

```sql
CREATE DATABASE loadbalancer_db;
USE loadbalancer_db;
-- Then run the contents of database_schema.sql
```

### Step 3: Configure Connection
Update the MySQL connection details in `LoadBalancerController.java` (lines 44-46):

```java
private static final String MYSQL_URL = "jdbc:mysql://localhost:3306/loadbalancer_db";
private static final String MYSQL_USER = "root";
private static final String MYSQL_PASSWORD = "your_password_here";
```

### Step 4: Add MySQL Connector Dependency
Ensure `pom.xml` includes MySQL connector (should already be present):

```xml
<dependency>
    <groupId>mysql</groupId>
    <artifactId>mysql-connector-java</artifactId>
    <version>8.0.33</version>
</dependency>
```

---

## Database Schema Details

### Table: `server_registry`
Stores file server information:

```sql
CREATE TABLE server_registry (
    server_id INT AUTO_INCREMENT PRIMARY KEY,
    endpoint VARCHAR(255) UNIQUE NOT NULL,
    status VARCHAR(20) DEFAULT 'UNKNOWN',
    load_percent DOUBLE DEFAULT 0.0,
    cpu_usage DOUBLE DEFAULT 0.0,
    memory_usage DOUBLE DEFAULT 0.0,
    active_connections INT DEFAULT 0,
    last_health_check TIMESTAMP NULL DEFAULT NULL,
    registered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### Table: `request_queue`
Stores pending and processed requests:

```sql
CREATE TABLE request_queue (
    request_id INT AUTO_INCREMENT PRIMARY KEY,
    request_type VARCHAR(50) NOT NULL,
    filename VARCHAR(255) NOT NULL,
    user_id INT NOT NULL,
    estimated_time INT DEFAULT 0,
    priority VARCHAR(20) DEFAULT 'NORMAL',
    status VARCHAR(20) DEFAULT 'QUEUED',
    assigned_server_id INT NULL DEFAULT NULL,
    queued_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    started_at TIMESTAMP NULL DEFAULT NULL,
    completed_at TIMESTAMP NULL DEFAULT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (assigned_server_id) REFERENCES server_registry(server_id)
);
```

---

## Load Balancer Microservice API

The UI integrates with a Load Balancer REST API. Configure the base URL in `LoadBalancerService.java`:

```java
private String baseUrl = "http://localhost:8080/api/loadbalancer";
```

### Required API Endpoints

1. **GET `/api/loadbalancer/algorithm`**
   - Returns current scheduling algorithm (FCFS, SJN, RR)

2. **POST `/api/loadbalancer/algorithm`**
   - Body: `{"algorithm": "FCFS"}`
   - Sets scheduling algorithm

3. **POST `/api/loadbalancer/health-check`**
   - Initiates health check for all servers

4. **POST `/api/loadbalancer/servers/register`**
   - Body: `{"endpoint": "http://server:port"}`
   - Registers a new server

5. **DELETE `/api/loadbalancer/servers/{serverId}`**
   - Unregisters a server

6. **GET `/api/loadbalancer/statistics`**
   - Returns load balancer statistics

7. **GET `{server_endpoint}/health`**
   - Returns health status from individual server
   - Response: `{"status": "HEALTHY", "cpu": 45.5, "memory": 60.2}`

---

## How to Use

### For ADMIN Users

#### 1. Access Load Balancer
- Login as ADMIN user (e.g., username: `admin`, password: `admin123`)
- Click the "⚖️ Load Balancer" button on the Dashboard
- Load Balancer Management screen opens

#### 2. View Servers
- Server table shows all registered file servers
- Columns: ID, Endpoint, Status, Load %, CPU, Memory, Connections, Last Health Check
- Status color-coded: GREEN (Healthy), RED (Unhealthy), ORANGE (Unknown)

#### 3. Add Server
- Enter server endpoint in the text field (e.g., `http://localhost:8081`)
- Click "➕ Add Server"
- Server is added to database and registered with load balancer

#### 4. Remove Server
- Select a server from the table
- Click "➖ Remove Selected"
- Confirm removal
- Server is unregistered and removed from database

#### 5. Change Algorithm
- Select algorithm from dropdown: FCFS, SJN, or RR
- Click "⚙️ Apply"
- Algorithm is updated via REST API call

#### 6. Run Health Check
- Click "💚 Health Check"
- Initiates health check for all servers
- Server statuses refresh after 2 seconds

#### 7. Monitor Queue
- Request Queue table shows all pending and processing requests
- Columns: ID, Type, Filename, User, Est. Time, Status, Assigned Server, Queued At
- Auto-refreshes every 5 seconds

#### 8. View Console Logs
- Console shows real-time logs with timestamps
- Click "🗑️ Clear" to clear console

#### 9. Refresh Data
- Click "🔄 Refresh" to manually refresh all data

#### 10. Return to Dashboard
- Click "← Back" to return to Dashboard

### For STANDARD Users
- The "Load Balancer" button is **completely hidden**
- No access to Load Balancer functionality
- If they somehow access it, security check blocks them

---

## Testing the Implementation

### Step 1: Compile the Project
```bash
mvn clean compile
```

### Step 2: Run the Application
```bash
mvn javafx:run
```

### Step 3: Test Role-Based Access

**Test 1: ADMIN Access**
1. Login as `admin` / `admin123`
2. Verify "Load Balancer" button is visible
3. Click button - should open Load Balancer screen
4. Verify all features work

**Test 2: STANDARD User Blocked**
1. Logout
2. Login as `testuser` / `user123`
3. Verify "Load Balancer" button is NOT visible
4. Button should not take up space (managed=false)

### Step 4: Test Database Integration

**Test Server Management:**
1. Add server: `http://localhost:8081`
2. Check MySQL: `SELECT * FROM server_registry;`
3. Verify server appears in table
4. Remove server and verify deletion

**Test Queue Display:**
1. Check MySQL: `SELECT * FROM request_queue;`
2. Verify requests appear in UI table
3. Test auto-refresh (wait 5 seconds, data updates)

### Step 5: Test REST API Integration

**Test Algorithm Switch:**
1. Select "SJN" from dropdown
2. Click "Apply"
3. Verify currentAlgorithmLabel updates
4. Check console for success message

**Test Health Check:**
1. Click "Health Check"
2. Verify console shows "Running health check..."
3. Wait 2 seconds
4. Verify server data refreshes

---

## Configuration Options

### MySQL Connection
File: `LoadBalancerController.java` (lines 44-46)
```java
private static final String MYSQL_URL = "jdbc:mysql://localhost:3306/loadbalancer_db";
private static final String MYSQL_USER = "root";
private static final String MYSQL_PASSWORD = "";
```

### Load Balancer API URL
File: `LoadBalancerService.java` (line 32)
```java
private String baseUrl = "http://localhost:8080/api/loadbalancer";
```

### Auto-Refresh Interval
File: `LoadBalancerController.java` (line 594)
```java
}, 5000, 5000); // Refresh every 5 seconds (5000ms)
```

### Request Timeout
File: `LoadBalancerService.java` (line 36)
```java
private static final int TIMEOUT = 5000; // 5 seconds
```

---

## Troubleshooting

### Issue: "MySQL Connection Failed"
**Solution:**
1. Verify MySQL server is running
2. Check database exists: `SHOW DATABASES;`
3. Verify credentials are correct
4. Check firewall/network settings

### Issue: "Failed to open Load Balancer management"
**Solution:**
1. Check `loadbalancer.fxml` exists in `src/main/resources/fxml/`
2. Verify FXML controller is correctly set
3. Check Maven build was successful

### Issue: "Algorithm not updating"
**Solution:**
1. Verify Load Balancer microservice is running
2. Check API endpoint URL is correct
3. Check network connectivity
4. Review console logs for errors

### Issue: "Servers/Queue not loading"
**Solution:**
1. Verify MySQL connection is successful
2. Check tables exist: `SHOW TABLES;`
3. Check data exists: `SELECT * FROM server_registry;`
4. Review console logs for SQL errors

### Issue: "Button visible for STANDARD users"
**Solution:**
1. Check user role in database: `SELECT * FROM users WHERE username = 'testuser';`
2. Verify DashboardController updateUI() method (lines 89-106)
3. Restart application after login

---

## Sample Data

The `database_schema.sql` includes sample data:

### Sample Servers
```sql
- http://localhost:8081 (HEALTHY, 45.5% load)
- http://localhost:8082 (HEALTHY, 67.2% load)
- http://localhost:8083 (UNKNOWN, 0% load)
```

### Sample Requests
```sql
- UPLOAD document.pdf (QUEUED)
- DOWNLOAD report.xlsx (PROCESSING on server 1)
- DELETE old_file.txt (QUEUED)
```

### Sample Users
```sql
- admin / admin123 (ADMIN)
- testuser / user123 (STANDARD)
```

---

## Architecture Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                      Dashboard (ADMIN)                      │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  ⚖️ Load Balancer Button (Visible for ADMIN only)   │  │
│  └──────────────────────────────────────────────────────┘  │
└───────────────────────┬─────────────────────────────────────┘
                        │
                        ▼
┌─────────────────────────────────────────────────────────────┐
│             LoadBalancerController.java                      │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  • Server Table (Real-time monitoring)             │   │
│  │  • Queue Table (Pending/Processing requests)        │   │
│  │  • Console Logs (Live activity feed)               │   │
│  │  • Algorithm Control (FCFS/SJN/RR)                  │   │
│  │  • Server Management (Add/Remove)                   │   │
│  └─────────────────────────────────────────────────────┘   │
└──────────┬────────────────────────────┬─────────────────────┘
           │                            │
           ▼                            ▼
┌──────────────────────┐    ┌──────────────────────────┐
│   ServerDAO.java     │    │ RequestQueueDAO.java     │
│                      │    │                          │
│  • getAllServers()   │    │  • getAllRequests()      │
│  • addServer()       │    │  • getPendingRequests()  │
│  • updateServer()    │    │  • updateRequestStatus() │
│  • removeServer()    │    │  • assignRequest()       │
└──────────┬───────────┘    └──────────┬───────────────┘
           │                           │
           ▼                           ▼
┌─────────────────────────────────────────────────────────────┐
│                    MySQL Database                           │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  • server_registry (Server info & health)          │   │
│  │  • request_queue (Pending/Processing requests)      │   │
│  │  • load_balancer_config (Algorithm settings)       │   │
│  │  • load_balancer_logs (Activity logs)              │   │
│  └─────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘

           LoadBalancerService.java
                     │
                     ▼
┌─────────────────────────────────────────────────────────────┐
│          Load Balancer REST API (Microservice)              │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  GET  /algorithm              → Get current algo    │   │
│  │  POST /algorithm              → Set algorithm       │   │
│  │  POST /health-check           → Run health check    │   │
│  │  POST /servers/register       → Register server     │   │
│  │  DELETE /servers/{id}         → Unregister server   │   │
│  └─────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
```

---

## Key Features Summary

✅ **Role-Based Access Control**
- ADMIN: Full access to Load Balancer
- STANDARD: Button completely hidden (visibility + managed = false)

✅ **Real Data Integration**
- MySQL database for persistence
- Real-time data from `server_registry` table
- Real-time queue from `request_queue` table
- No simulation - all data is live

✅ **Server Management**
- Add/Remove servers
- Real-time health monitoring
- Load, CPU, Memory metrics
- Active connections tracking

✅ **Request Queue Management**
- View all pending/processing requests
- Real-time status updates
- Auto-refresh every 5 seconds

✅ **Algorithm Control**
- Switch between FCFS, SJN, RR
- Real-time algorithm updates via REST API

✅ **Live Console Logs**
- Timestamped activity logs
- Success/Error messages
- Clear console functionality

✅ **Professional UI**
- Matches existing file-management theme
- Blue gradient header
- Color-coded status indicators
- Responsive tables
- Clean, modern design

---

## Next Steps

1. **Start MySQL Server**
   ```bash
   # Windows
   net start MySQL80

   # Linux
   sudo systemctl start mysql
   ```

2. **Create Database**
   ```bash
   mysql -u root -p < database_schema.sql
   ```

3. **Configure Credentials**
   - Update `LoadBalancerController.java` with your MySQL password
   - Update `LoadBalancerService.java` with your API endpoint

4. **Run Application**
   ```bash
   mvn clean javafx:run
   ```

5. **Test as ADMIN**
   - Login: `admin` / `admin123`
   - Click "Load Balancer" button
   - Verify all features work

6. **Test as STANDARD**
   - Login: `testuser` / `user123`
   - Verify button is hidden

---

## Contact

For questions or issues:
- Student ID: N1431074
- Module: SOFT40051 - Advanced Software Engineering
- Institution: Nottingham Trent University

---

**End of Documentation**
