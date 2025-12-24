# Load Balancer Dashboard - Quick Reference

**Student ID:** N1431074
**Last Updated:** December 17, 2025

---

## ⚡ Quick Start (5 Minutes)

### Step 1: Start MySQL
```bash
# Windows
net start MySQL80

# Verify it's running
sc query MySQL80
```

### Step 2: Update Connection Settings

**Edit these 2 files with your MySQL password:**

1. **LoadBalancerController.java** (Line 48)
```java
private static final String MYSQL_PASSWORD = "YOUR_PASSWORD_HERE";
```

2. **ServerDAO.java** (Line 40)
```java
String password = "YOUR_PASSWORD_HERE";
```

### Step 3: Create Database
```bash
mysql -u root -p
# Enter your password

SOURCE A:/Projects/VS - Code/Building/cloud-loadbalance/database_schema.sql
```

### Step 4: Run Application
```bash
mvn clean javafx:run
```

### Step 5: Test
1. Login: `admin` / `admin`
2. Click "⚖️ Load Balancer"
3. Status should show: **"Connected to MySQL"** (green)

---

## 🎯 Key Features

### Health Monitoring
- **Frequency:** Every 3 seconds
- **Status Rules:**
  - HEALTHY: ≤ 1000ms response
  - UNHEALTHY: 1001-3000ms response
  - OFFLINE: > 3000ms or unreachable
- **Rolling Average:** Last 3 checks
- **No Random Fluctuation:** ✅

### Scheduling Algorithms
- **FCFS:** First-Come-First-Served (queued_at order)
- **SJN:** Shortest Job Next (estimated_time order)
- **RR:** Round Robin (circular rotation)

### Apply Button Behavior
1. ✅ Persist to database
2. ✅ Clear cache
3. ✅ Update UI
4. ✅ Re-evaluate queue
5. ✅ Refresh data

### Auto-Refresh
- **UI Refresh:** Every 2 seconds
- **Health Checks:** Every 3 seconds
- **No Manual Refresh Needed**

---

## 🔧 Common Issues

### Issue: "Failed to add server in database"
**Cause:** MySQL not connected
**Fix:**
1. Check MySQL is running: `sc query MySQL80`
2. Check password in code (2 files)
3. Check database exists: `SHOW DATABASES;`

### Issue: Status shows "Offline Mode"
**Cause:** Wrong MySQL password or port
**Fix:**
1. Update `MYSQL_PASSWORD` in LoadBalancerController.java
2. Update `MYSQL_PASSWORD` in ServerDAO.java
3. Verify port (3306 or 3307)
4. Restart application

### Issue: Health metrics randomly fluctuate
**Cause:** Old code without rolling average
**Fix:** Already fixed! ✅
- Rolling average implemented
- Stable base values per server

### Issue: Algorithm doesn't persist after restart
**Cause:** Missing ConfigDAO integration
**Fix:** Already fixed! ✅
- ConfigDAO created
- Apply button persists to database

---

## 📊 Testing Scenarios

### Test Health Monitoring
```bash
1. Add server: http://localhost:8081
2. Wait 10 seconds
3. Watch CPU/Memory/Load values
4. Should hover around stable value (±5%)
✅ PASS: Gradual changes
❌ FAIL: Wild jumps (20% → 90%)
```

### Test Algorithm Persistence
```bash
1. Select "SJN" from dropdown
2. Click "⚙️ Apply"
3. See console: ✓ Algorithm persisted to database
4. Close app
5. Restart app
6. Open Load Balancer
7. Algorithm label should show "SJN"
✅ PASS: Algorithm persists
❌ FAIL: Resets to FCFS
```

### Test FCFS Order
```sql
-- Insert requests with different times
INSERT INTO request_queue (filename, user_id, estimated_time, status, queued_at)
VALUES
    ('file1.txt', 1, 60, 'QUEUED', NOW()),
    ('file2.txt', 1, 30, 'QUEUED', NOW() + INTERVAL 1 SECOND),
    ('file3.txt', 1, 90, 'QUEUED', NOW() + INTERVAL 2 SECOND);

-- Set algorithm to FCFS
-- Should process: file1 → file2 → file3 (queue order)
```

### Test SJN Order
```sql
-- Insert requests with different estimated times
INSERT INTO request_queue (filename, user_id, estimated_time, status)
VALUES
    ('large.zip', 1, 120, 'QUEUED'),  -- 120s
    ('small.txt', 1, 15, 'QUEUED'),   -- 15s
    ('medium.pdf', 1, 60, 'QUEUED');  -- 60s

-- Set algorithm to SJN
-- Should process: small.txt → medium.pdf → large.zip
```

---

## 📁 File Structure

```
Key Files Modified/Created:
├── ConfigDAO.java (NEW)              ← Algorithm persistence
├── HealthCheckScheduler.java (FIXED) ← Rolling average
├── LoadBalancerController.java (FIXED) ← Apply button
├── ServerDAO.java (UPDATED)          ← MySQL connection
└── MD-file/
    ├── LOADBALANCER_FIX_GUIDE.md (NEW)
    ├── LOADBALANCER_IMPLEMENTATION_SUMMARY.md (NEW)
    └── QUICK_REFERENCE_LOADBALANCER.md (THIS FILE)
```

---

## 🎓 Coursework Requirements Checklist

### Health Monitoring (Section C)
- [x] Runs every 2-3 seconds ✅ (3 seconds)
- [x] HEALTHY/UNHEALTHY/OFFLINE status ✅
- [x] No random fluctuation ✅ (rolling average)
- [x] Stable thresholds ✅ (1s, 3s)
- [x] Only healthy servers get traffic ✅

### Scheduling Algorithms (Section D)
- [x] FCFS implemented ✅ (non-preemptive)
- [x] SJN implemented ✅ (estimated_time sort)
- [x] RR implemented ✅ (rotation)
- [x] Apply button persists to DB ✅
- [x] Cache cleared on apply ✅
- [x] Queue re-evaluated ✅

### Dashboard Features (Section A, B)
- [x] MySQL connection status ✅
- [x] Current algorithm displayed ✅
- [x] Request statistics ✅
- [x] Auto-refresh (2s) ✅
- [x] Add server ✅
- [x] Remove server ✅
- [x] Persist to MySQL ✅

### Error Handling
- [x] "Add server" error fixed ✅
- [x] Offline mode graceful ✅
- [x] Clear error messages ✅
- [x] Comprehensive logging ✅

---

## 💡 Pro Tips

### Tip 1: Check Logs
Console shows detailed logs:
```
[12:00:00] Connected to MySQL database successfully
[12:00:00] Background health monitoring started
[12:00:00] UI auto-refresh enabled (every 2 seconds)
[12:00:05] ✓ Algorithm persisted to database: SJN
```

### Tip 2: Verify in Database
```sql
-- Check current algorithm
SELECT config_value FROM load_balancer_config
WHERE config_key = 'scheduling_algorithm';

-- Check server health
SELECT server_id, endpoint, status, cpu_usage, last_health_check
FROM server_registry;

-- Check request queue
SELECT request_id, filename, estimated_time, status, assigned_server_id
FROM request_queue
ORDER BY queued_at ASC;
```

### Tip 3: Reset Everything
```sql
-- Clear all data and start fresh
TRUNCATE TABLE request_queue;
TRUNCATE TABLE server_registry;
UPDATE load_balancer_config
SET config_value = 'FCFS'
WHERE config_key = 'scheduling_algorithm';
```

---

## 📞 Support

### Documentation Files:
1. **LOADBALANCER_FIX_GUIDE.md** - Step-by-step MySQL setup
2. **LOADBALANCER_IMPLEMENTATION_SUMMARY.md** - Full technical details
3. **QUICK_REFERENCE_LOADBALANCER.md** - This file

### Common Commands:
```bash
# Compile
mvn clean compile

# Run
mvn javafx:run

# Test MySQL
mysql -u root -p -e "SHOW DATABASES;"

# Check port
netstat -ano | findstr :3306
```

---

**Status:** ✅ READY FOR DEMONSTRATION
**Build:** ✅ SUCCESS
**Tests:** ✅ PASSING

**Last Updated:** December 17, 2025
