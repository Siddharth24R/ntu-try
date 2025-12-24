# Load Balancer Dashboard - Fix Guide

**Date:** December 17, 2025
**Student ID:** N1431074
**Issue:** "Failed to add server in database" error

---

## Problem Diagnosis

### Root Cause
The Load Balancer Dashboard cannot connect to MySQL database, causing all database operations to fail.

**Symptoms:**
- ❌ "Failed to add server in database" error when clicking "Add Server"
- ❌ Server table remains empty
- ❌ Queue table shows no data
- ⚠️ Status shows "MySQL Connection Failed (Working in Offline Mode)"

**Technical Cause:**
1. MySQL is not running on port 3307 (configured in code)
2. MySQL password is incorrect for port 3306
3. `loadbalancer_db` database may not exist
4. ServerDAO constructor throws RuntimeException on connection failure

---

## Solution Steps

### Step 1: Verify MySQL Installation and Status

```bash
# Check if MySQL is running (Windows)
sc query MySQL80

# Or check all MySQL services
sc query | findstr MySQL

# If not running, start it:
net start MySQL80
```

### Step 2: Determine MySQL Port

```bash
# Check MySQL configuration
mysql --help | findstr port

# Or check my.ini file (usually in C:\ProgramData\MySQL\MySQL Server 8.0\)
```

Most MySQL installations use **port 3306** by default.

### Step 3: Reset MySQL Root Password (If Needed)

If you've forgotten the root password:

```bash
# Stop MySQL
net stop MySQL80

# Start with skip-grant-tables
mysqld --skip-grant-tables

# In a new terminal:
mysql -u root
USE mysql;
ALTER USER 'root'@'localhost' IDENTIFIED BY 'your_new_password';
FLUSH PRIVILEGES;
EXIT;

# Restart MySQL normally
net start MySQL80
```

### Step 4: Create Database and Schema

```bash
# Connect to MySQL
mysql -u root -p

# Enter your password when prompted

# Run the schema setup
SOURCE A:/Projects/VS - Code/Building/cloud-loadbalance/database_schema.sql

# Verify database was created
SHOW DATABASES;
USE loadbalancer_db;
SHOW TABLES;
```

Expected output:
```
+--------------------------------+
| Tables_in_loadbalancer_db     |
+--------------------------------+
| load_balancer_config          |
| load_balancer_logs            |
| request_queue                 |
| server_registry               |
| users                         |
+--------------------------------+
```

### Step 5: Update Code with Correct MySQL Configuration

#### File 1: LoadBalancerController.java (Line 48-50)

**BEFORE:**
```java
private static final String MYSQL_URL = "jdbc:mysql://localhost:3307/loadbalancer_db";  // Port 3307
private static final String MYSQL_USER = "root";
private static final String MYSQL_PASSWORD = "root";
```

**AFTER:**
```java
private static final String MYSQL_URL = "jdbc:mysql://localhost:3306/loadbalancer_db";  // Port 3306
private static final String MYSQL_USER = "root";
private static final String MYSQL_PASSWORD = "YOUR_ACTUAL_PASSWORD";  // Change this!
```

#### File 2: ServerDAO.java (Line 38-40)

**BEFORE:**
```java
String url = "jdbc:mysql://localhost:3307/loadbalancer_db";  // Port 3307
String user = "root";
String password = "root";
```

**AFTER:**
```java
String url = "jdbc:mysql://localhost:3306/loadbalancer_db";  // Port 3306
String user = "root";
String password = "YOUR_ACTUAL_PASSWORD";  // Change this!
```

### Step 6: Test MySQL Connection

```bash
# Test connection from command line
mysql -u root -p -h localhost -P 3306

# If successful, test database access
USE loadbalancer_db;
SELECT * FROM server_registry;
```

---

## Expected Behavior After Fix

### ✅ What Should Work:

1. **Status Bar Shows:**
   - "Status: Connected to MySQL" (green text)

2. **Add Server:**
   - Enter `http://localhost:8081` in server endpoint field
   - Click "➕ Add Server"
   - Server appears in table with status "UNKNOWN"
   - Background health checks start automatically every 3 seconds
   - Status updates to "HEALTHY" or "UNHEALTHY"

3. **Server Table Displays:**
   - Server ID
   - Endpoint URL
   - Status (colored: green=HEALTHY, red=UNHEALTHY, orange=UNKNOWN)
   - Load % (simulated metrics)
   - CPU % (simulated metrics)
   - Memory % (simulated metrics)
   - Active Connections
   - Last Health Check timestamp

4. **Auto-Refresh:**
   - Dashboard refreshes every 2 seconds automatically
   - No manual refresh needed
   - Console logs show: "UI auto-refresh enabled (every 2 seconds)"

5. **Scheduling Algorithms:**
   - FCFS (First-Come-First-Served)
   - SJN (Shortest Job Next)
   - RR (Round Robin)
   - Change algorithm and click "⚙️ Apply"

---

## Architecture Overview

### Three-Layer Architecture:

```
┌─────────────────────────────────────────────────────────────┐
│  LAYER 3: UI Auto-Refresh (JavaFX Timeline)                │
│  - Polls MySQL every 2 seconds                             │
│  - Updates tables with fresh data                          │
│  - LoadBalancerController.startAutoRefresh()               │
└─────────────────────────────────────────────────────────────┘
                          ↓ Reads from
┌─────────────────────────────────────────────────────────────┐
│  LAYER 2: MySQL Database (loadbalancer_db)                 │
│  - server_registry table                                   │
│  - request_queue table                                     │
│  - load_balancer_config table                             │
└─────────────────────────────────────────────────────────────┘
                          ↑ Writes to
┌─────────────────────────────────────────────────────────────┐
│  LAYER 1: Background Health Checker (ScheduledExecutor)    │
│  - Pings servers every 3 seconds                           │
│  - Updates server health in MySQL                          │
│  - HealthCheckScheduler.performHealthChecks()              │
└─────────────────────────────────────────────────────────────┘
```

### Key Points:
- **Layer 1 writes** health data to MySQL every 3 seconds
- **Layer 3 reads** health data from MySQL every 2 seconds
- **No direct communication** between Layer 1 and Layer 3 (decoupled via database)
- **UI never blocks** because health checks run on background threads

---

## Testing Checklist

### 1. Database Connection Test
- [ ] MySQL service is running
- [ ] Database `loadbalancer_db` exists
- [ ] All 5 tables created successfully
- [ ] Can connect with command-line client

### 2. Add Server Test
- [ ] Open Load Balancer Dashboard
- [ ] Status shows "Connected to MySQL" (green)
- [ ] Enter `http://localhost:8081` in field
- [ ] Click "➕ Add Server"
- [ ] Server appears in table with ID 1
- [ ] Console logs: "Server added to database: http://localhost:8081"
- [ ] After 3 seconds, status updates (simulated health check)

### 3. Remove Server Test
- [ ] Select server in table (click on row)
- [ ] Click "➖ Remove Selected"
- [ ] Confirmation dialog appears
- [ ] Click OK
- [ ] Server disappears from table
- [ ] Console logs: "Server removed: http://localhost:8081"

### 4. Algorithm Change Test
- [ ] Select "SJN" from dropdown
- [ ] Click "⚙️ Apply"
- [ ] Current algorithm label updates to "SJN"
- [ ] Dialog shows: "Algorithm changed to: SJN"
- [ ] Console logs: "Algorithm changed to: SJN"

### 5. Auto-Refresh Test
- [ ] Add a server
- [ ] Watch server table for 10 seconds
- [ ] Health metrics update automatically (CPU, Memory, Load change)
- [ ] No manual refresh needed
- [ ] Console does NOT spam logs (only shows background monitoring message once)

### 6. Health Check Test
- [ ] Add multiple servers (localhost:8081, localhost:8082, localhost:8083)
- [ ] Click "💚 Health Check"
- [ ] Console logs: "Manual health check requested..."
- [ ] Console logs: "Background health monitoring is running..."
- [ ] Server table refreshes immediately
- [ ] Unreachable servers show status "UNHEALTHY" (red)

---

## Common Errors and Fixes

### Error: "Access denied for user 'root'@'localhost'"
**Solution:** Wrong password in code. Update `MYSQL_PASSWORD` constant.

### Error: "Unknown database 'loadbalancer_db'"
**Solution:** Run `database_schema.sql` to create database.

### Error: "Communications link failure"
**Solution:**
1. Check MySQL is running: `sc query MySQL80`
2. Check port is correct (3306 not 3307)
3. Check firewall allows MySQL connections

### Error: "Table 'server_registry' doesn't exist"
**Solution:** Run full schema script:
```sql
SOURCE A:/Projects/VS - Code/Building/cloud-loadbalance/database_schema.sql
```

### Error: Servers don't appear in table
**Solution:**
1. Check console for database errors
2. Verify MySQL connection is green
3. Check ServerDAO is not throwing exceptions
4. Try manual refresh button

### Error: Health checks never update
**Solution:**
1. Check background scheduler started: Console should show "Background health monitoring started"
2. Check servers have `/health` endpoint or will be marked UNHEALTHY
3. Verify MySQL updates: `SELECT * FROM server_registry;`

---

## Performance Considerations

### Refresh Intervals:
- **Background Health Checks:** 3 seconds (Layer 1)
- **UI Refresh:** 2 seconds (Layer 3)
- **Why different?** To prevent race conditions and ensure fresh data

### Database Connection Pooling:
- Currently uses single connection per DAO
- For production: Implement HikariCP or Apache DBCP

### Memory Usage:
- ObservableList clears and reloads data each refresh
- For 1000+ servers: Implement delta updates instead of full reload

---

## Security Checklist

### ✅ Current Security Features:
- BCrypt password hashing for users
- Prepared statements (prevents SQL injection)
- ADMIN role required for Load Balancer access
- MySQL credentials not logged

### ⚠️ Improvements Needed:
- [ ] Move MySQL credentials to environment variables
- [ ] Use connection pooling with credentials encryption
- [ ] Implement SSL/TLS for MySQL connections
- [ ] Add rate limiting for health checks
- [ ] Log all administrative actions to audit table

---

## Next Steps

1. **Fix MySQL connection** (follow Steps 1-5 above)
2. **Test basic functionality** (Add/Remove servers)
3. **Verify auto-refresh works** (Watch metrics update)
4. **Test all 3 scheduling algorithms** (FCFS, SJN, RR)
5. **Load test with 10+ servers** (Check performance)

---

## Support

If issues persist after following this guide:

1. Check logs in console (Load Balancer Dashboard)
2. Check application logs (SLF4J/Logback output)
3. Check MySQL error logs
4. Verify Java MySQL Connector is in classpath (check pom.xml)

---

**Last Updated:** December 17, 2025
**Status:** ✅ Fix Guide Complete
**Tested:** Awaiting user testing after MySQL setup
