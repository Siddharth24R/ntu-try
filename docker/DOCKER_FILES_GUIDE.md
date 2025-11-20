# Docker Files Installation Guide

## 📦 Files You Need to Download

I've created 3 Docker configuration files for you:

1. **[docker-compose.yml](computer:///mnt/user-data/outputs/docker-compose.yml)** - Main Docker orchestration file
2. **[init.sql](computer:///mnt/user-data/outputs/init.sql)** - MySQL database initialization
3. **[mosquitto.conf](computer:///mnt/user-data/outputs/mosquitto.conf)** - MQTT broker configuration

---

## 📍 Where to Put Each File

### File Locations (EXACT PATHS):

```
cloud-loadbalance/
└── docker/
    ├── docker-compose.yml        ← File 1: Put HERE (in docker/ root)
    ├── mysql/
    │   └── init.sql              ← File 2: Put HERE (inside mysql/)
    └── mosquitto/
        └── mosquitto.conf        ← File 3: Put HERE (inside mosquitto/)
```

---

## 🎯 Step-by-Step Installation

### Step 1: Download All 3 Files

Click each link above and save the files to your Downloads folder.

### Step 2: Create Folders (If Not Already Created)

Open Command Prompt:

```bash
cd "A:\New Volume (A:)\Projects\VS - Code\Building\cloud-loadbalance\docker"

mkdir mysql
mkdir mosquitto
mkdir containers
```

### Step 3: Copy Files to Correct Locations

#### Copy docker-compose.yml
```
FROM: Downloads\docker-compose.yml
TO:   A:\New Volume (A:)\Projects\VS - Code\Building\cloud-loadbalance\docker\docker-compose.yml
```

**In File Explorer:**
1. Open Downloads folder
2. Find `docker-compose.yml`
3. Copy it
4. Navigate to `A:\New Volume (A:)\Projects\VS - Code\Building\cloud-loadbalance\docker\`
5. Paste it here (root of docker folder)

#### Copy init.sql
```
FROM: Downloads\init.sql
TO:   A:\New Volume (A:)\Projects\VS - Code\Building\cloud-loadbalance\docker\mysql\init.sql
```

**In File Explorer:**
1. Open Downloads folder
2. Find `init.sql`
3. Copy it
4. Navigate to `A:\New Volume (A:)\Projects\VS - Code\Building\cloud-loadbalance\docker\mysql\`
5. Paste it here (inside mysql folder)

#### Copy mosquitto.conf
```
FROM: Downloads\mosquitto.conf
TO:   A:\New Volume (A:)\Projects\VS - Code\Building\cloud-loadbalance\docker\mosquitto\mosquitto.conf
```

**In File Explorer:**
1. Open Downloads folder
2. Find `mosquitto.conf`
3. Copy it
4. Navigate to `A:\New Volume (A:)\Projects\VS - Code\Building\cloud-loadbalance\docker\mosquitto\`
5. Paste it here (inside mosquitto folder)

---

## ✅ Verify Your Structure

After copying all files, your `docker/` folder should look like this:

```
docker/
├── docker-compose.yml           ✓ CHECK THIS
├── containers/
├── mysql/
│   └── init.sql                 ✓ CHECK THIS
└── mosquitto/
    └── mosquitto.conf           ✓ CHECK THIS
```

**Verify in Command Prompt:**
```bash
cd "A:\New Volume (A:)\Projects\VS - Code\Building\cloud-loadbalance\docker"
dir /s /b
```

You should see all 3 files listed.

---

## 🚀 Testing Docker Setup (Optional - For Later)

### Prerequisites:
1. Install Docker Desktop from: https://www.docker.com/products/docker-desktop/
2. Make sure Docker is running

### Start All Containers:
```bash
cd "A:\New Volume (A:)\Projects\VS - Code\Building\cloud-loadbalance\docker"
docker-compose up -d
```

### Check Status:
```bash
docker-compose ps
```

You should see:
- ✅ loadbalancer_mysql (running)
- ✅ loadbalancer_mqtt (running)
- ✅ loadbalancer_fileserver1-4 (running)
- ✅ loadbalancer_jenkins (running)

### Stop All Containers:
```bash
docker-compose down
```

---

## 📋 What Each File Does

### 1. docker-compose.yml
**Purpose:** Orchestrates all Docker containers

**Contains:**
- MySQL database container
- MQTT broker container
- 4 file server containers
- Jenkins CI/CD container

**When to use:** Week 9-10 when you need MySQL and MQTT

### 2. init.sql
**Purpose:** Initializes MySQL database with tables

**Contains:**
- User tables
- File metadata tables
- Permission tables
- Activity logs
- Health monitoring tables

**When to use:** Runs automatically when MySQL container starts

### 3. mosquitto.conf
**Purpose:** Configures MQTT broker

**Contains:**
- Port settings (1883 for MQTT, 9001 for WebSockets)
- Authentication settings (disabled for dev)
- Logging configuration
- Message size limits

**When to use:** Week 9-10 when implementing dynamic scaling

---

## ⚠️ Important Notes

### 1. When Do You Actually Need These?

**NOT NOW!** These are for **Week 9-10** of your implementation.

**Current Priority:**
1. ✅ Get Java application working
2. ✅ Test login/register
3. ✅ Understand the code

**Later Priority (Week 9-10):**
1. Set up Docker containers
2. Connect Java app to MySQL
3. Implement MQTT communication

### 2. Security Warning

The default passwords in these files are for **DEVELOPMENT ONLY**:
- MySQL root password: `root_password_123`
- MySQL user password: `loadbalancer_pass`

**For production/demo, change these!**

### 3. System Requirements

To run Docker containers, you need:
- Windows 10/11 Pro, Enterprise, or Education
- OR Windows 10/11 Home with WSL 2
- At least 4GB RAM available
- Docker Desktop installed

---

## 🔧 Troubleshooting

### Problem: "docker-compose: command not found"
**Solution:** Install Docker Desktop and restart your terminal

### Problem: "Cannot connect to Docker daemon"
**Solution:** Make sure Docker Desktop is running

### Problem: "Port 3306 already in use"
**Solution:** 
- Stop any local MySQL instances
- OR change port in docker-compose.yml

### Problem: Files have wrong line endings
**Solution:** 
- Open file in VS Code
- Click "CRLF" or "LF" in bottom right
- Change to "LF" (for mosquitto.conf)
- Save file

---

## 📚 Additional Resources

For detailed Docker usage, see:
- **[DOCKER_SETUP.md](computer:///mnt/user-data/outputs/DOCKER_SETUP.md)** - Complete Docker guide
- **[ARCHITECTURE_GUIDE.md](computer:///mnt/user-data/outputs/ARCHITECTURE_GUIDE.md)** - System architecture

---

## ✅ Checklist

After copying files:

- [ ] `docker-compose.yml` is in `docker/` root folder
- [ ] `init.sql` is in `docker/mysql/` folder
- [ ] `mosquitto.conf` is in `docker/mosquitto/` folder
- [ ] All files downloaded successfully
- [ ] No "invalid file name" errors

---

## 🎯 What's Next?

**If you've copied all Docker files:**
✅ Great! You're prepared for Week 9-10.

**Now go back to getting your Java app working!**

1. Navigate back to project root
2. Run `mvn clean compile`
3. Run `mvn javafx:run`
4. Test login functionality

**Docker comes later!**

---

Good luck! 🚀
