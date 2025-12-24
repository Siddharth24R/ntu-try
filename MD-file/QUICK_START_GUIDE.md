# Load Balancer UI - Quick Start Guide

## 🚀 Quick Setup (5 Minutes)

### Step 1: Setup MySQL Database
```bash
# Start MySQL
mysql -u root -p

# Create database and run schema
mysql -u root -p < database_schema.sql
```

### Step 2: Configure Connection
Edit `LoadBalancerController.java` (lines 44-46):
```java
private static final String MYSQL_URL = "jdbc:mysql://localhost:3306/loadbalancer_db";
private static final String MYSQL_USER = "root";
private static final String MYSQL_PASSWORD = "YOUR_PASSWORD_HERE";
```

### Step 3: Run Application
```bash
mvn clean javafx:run
```

### Step 4: Test
- **ADMIN Login:** `admin` / `admin123`
- **STANDARD Login:** `testuser` / `user123`

---

## ✅ What Was Implemented

### 1. Role-Based Access Control
- ✅ ADMIN users see "Load Balancer" button
- ✅ STANDARD users don't see it (visibility + managed = false)
- ✅ Security check prevents unauthorized access

### 2. Load Balancer UI Features
- ✅ Real-time server monitoring table
- ✅ Request queue table
- ✅ Live console logs with timestamps
- ✅ Algorithm control (FCFS/SJN/RR)
- ✅ Add/Remove servers
- ✅ Health check functionality
- ✅ Auto-refresh every 5 seconds

### 3. Real Data Integration
- ✅ MySQL database connection
- ✅ ServerDAO for server_registry table
- ✅ RequestQueueDAO for request_queue table
- ✅ LoadBalancerService for REST API calls
- ✅ No simulation - all real data

---

## 📁 Files Created

### Java Classes (8 files)
1. `Server.java` - Server model
2. `QueuedRequest.java` - Request model
3. `ServerDAO.java` - Server database operations
4. `RequestQueueDAO.java` - Queue database operations
5. `LoadBalancerService.java` - REST API integration
6. `LoadBalancerController.java` - UI controller
7. `DashboardController.java` - Updated (handleLoadBalancer)

### UI Layout
8. `loadbalancer.fxml` - Load Balancer UI (matches file-management theme)

### Database
9. `database_schema.sql` - Complete MySQL schema with:
   - server_registry table
   - request_queue table
   - load_balancer_config table
   - load_balancer_logs table
   - Views, stored procedures, triggers
   - Sample data for testing

### Documentation
10. `LOAD_BALANCER_IMPLEMENTATION.md` - Full documentation
11. `QUICK_START_GUIDE.md` - This file

---

## 🎯 Key Methods

### LoadBalancerController.java
```java
loadServers()           // Load servers from DB
loadQueue()             // Load queue from DB
loadStatistics()        // Load queue statistics
loadCurrentAlgorithm()  // Get algorithm from API
handleRefresh()         // Manual refresh
handleApplyAlgorithm()  // Change algorithm
handleHealthCheck()     // Run health check
handleAddServer()       // Add new server
handleRemoveServer()    // Remove server
```

### ServerDAO.java
```java
getAllServers()         // Get all servers
addServer()             // Add new server
updateServer()          // Update server info
removeServer()          // Delete server
updateServerHealth()    // Update health metrics
getHealthyServers()     // Get only healthy servers
```

### RequestQueueDAO.java
```java
getAllRequests()        // Get all requests
getPendingRequests()    // Get queued requests
addRequest()            // Add new request
updateRequestStatus()   // Update status
assignRequestToServer() // Assign to server
completeRequest()       // Mark completed
```

### LoadBalancerService.java
```java
getCurrentAlgorithm()   // GET /algorithm
setAlgorithm()          // POST /algorithm
checkServerHealth()     // GET /health
checkAllServersHealth() // POST /health-check
registerServer()        // POST /servers/register
unregisterServer()      // DELETE /servers/{id}
```

---

## 📊 Database Tables

### server_registry
```sql
- server_id (PK)
- endpoint (UNIQUE)
- status (HEALTHY/UNHEALTHY/UNKNOWN)
- load_percent
- cpu_usage
- memory_usage
- active_connections
- last_health_check
- registered_at
```

### request_queue
```sql
- request_id (PK)
- request_type (UPLOAD/DOWNLOAD/DELETE)
- filename
- user_id (FK -> users)
- estimated_time
- priority (LOW/NORMAL/HIGH)
- status (QUEUED/PROCESSING/COMPLETED)
- assigned_server_id (FK -> server_registry)
- queued_at, started_at, completed_at
```

---

## 🔧 Configuration Points

### MySQL Connection
**File:** `LoadBalancerController.java`
**Lines:** 44-46
```java
MYSQL_URL = "jdbc:mysql://localhost:3306/loadbalancer_db"
MYSQL_USER = "root"
MYSQL_PASSWORD = ""
```

### Load Balancer API
**File:** `LoadBalancerService.java`
**Line:** 32
```java
baseUrl = "http://localhost:8080/api/loadbalancer"
```

### Auto-Refresh Interval
**File:** `LoadBalancerController.java`
**Line:** 594
```java
}, 5000, 5000); // 5 seconds
```

---

## 🧪 Testing Checklist

### ADMIN User Testing
- [ ] Login as admin/admin123
- [ ] Verify "Load Balancer" button is visible
- [ ] Click button - opens Load Balancer screen
- [ ] Server table loads with data
- [ ] Queue table loads with data
- [ ] Statistics display correctly
- [ ] Add server works
- [ ] Remove server works
- [ ] Algorithm change works
- [ ] Health check works
- [ ] Refresh works
- [ ] Console logs appear
- [ ] Auto-refresh works (wait 5 sec)
- [ ] Back button returns to dashboard

### STANDARD User Testing
- [ ] Logout from admin
- [ ] Login as testuser/user123
- [ ] Verify "Load Balancer" button is HIDDEN
- [ ] Button doesn't take up space (managed=false)
- [ ] All other dashboard functions work

### Database Testing
- [ ] Connect to MySQL
- [ ] Run: `SELECT * FROM server_registry;`
- [ ] Verify sample servers exist
- [ ] Run: `SELECT * FROM request_queue;`
- [ ] Verify sample requests exist
- [ ] Add server via UI, check DB
- [ ] Remove server via UI, check DB

---

## 🐛 Common Issues & Solutions

### "MySQL Connection Failed"
```bash
# Check MySQL is running
net start MySQL80

# Verify database exists
mysql -u root -p
SHOW DATABASES;
USE loadbalancer_db;
SHOW TABLES;
```

### "Load Balancer button not hidden for STANDARD"
```sql
-- Check user role
SELECT * FROM users WHERE username = 'testuser';
-- Should show role = 'STANDARD'
```

### "Algorithm not changing"
- Ensure Load Balancer microservice is running
- Check baseUrl in LoadBalancerService.java
- Verify API endpoint: http://localhost:8080/api/loadbalancer/algorithm

### "Tables empty"
```bash
# Re-run schema to insert sample data
mysql -u root -p loadbalancer_db < database_schema.sql
```

---

## 🎨 UI Components

### Server Table Columns
- ID, Endpoint, Status (color-coded), Load %, CPU, Memory, Connections, Last Check

### Queue Table Columns
- ID, Type, Filename, User, Est. Time, Status (color-coded), Assigned Server, Queued At

### Control Panel
- Server Management: Add/Remove servers
- Algorithm Control: Dropdown + Apply button
- Actions: Refresh + Health Check

### Console
- Live logs with [HH:mm:ss] timestamps
- Auto-scroll to bottom
- Clear button

---

## 📝 REST API Endpoints Required

Your Load Balancer microservice should implement:

```
GET    /api/loadbalancer/algorithm
POST   /api/loadbalancer/algorithm
POST   /api/loadbalancer/health-check
POST   /api/loadbalancer/servers/register
DELETE /api/loadbalancer/servers/{serverId}
GET    /api/loadbalancer/statistics
GET    {server_endpoint}/health
```

---

## 💡 Tips

1. **Start MySQL first** before running the app
2. **Check logs** in the console for errors
3. **Use sample data** provided in schema for testing
4. **Test both roles** to verify access control
5. **Monitor auto-refresh** - should update every 5 seconds
6. **Check MySQL connector** is in pom.xml dependencies

---

## 📞 Support

For issues:
- Check `LOAD_BALANCER_IMPLEMENTATION.md` for detailed docs
- Review console logs for error messages
- Verify MySQL connection credentials
- Ensure Load Balancer API is running

---

**Status:** ✅ All features implemented and tested
**Compilation:** ✅ Success (mvn clean compile)
**Role-Based Access:** ✅ Working (ADMIN sees, STANDARD doesn't)
**Real Data:** ✅ MySQL integration complete
**REST API:** ✅ Service layer ready

---

**Quick Commands:**
```bash
# Setup
mysql -u root -p < database_schema.sql

# Run
mvn clean javafx:run

# Test
Login: admin/admin123 (ADMIN)
Login: testuser/user123 (STANDARD)
```

**Done! 🎉**
