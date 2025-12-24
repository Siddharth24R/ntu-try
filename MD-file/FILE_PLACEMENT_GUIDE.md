# 📁 SOFT40051 Cloud Load Balancer - File Structure Guide

**Current Project Location**: `A:\Projects\VS - Code\Building\cloud-loadbalance\`

---

## ✅ CURRENT WORKING STRUCTURE

Your project structure **RIGHT NOW** (November 23, 2025):

```
A:\Projects\VS - Code\Building\cloud-loadbalance\
├── pom.xml                                        ✅ EXISTS
├── loadbalancer.db                                ✅ EXISTS (created after first run)
├── cleanup-db.ps1                                 ✅ EXISTS (database utility)
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── ntu/
│   │   │           └── loadbalancer/
│   │   │               ├── Main.java                          ✅ EXISTS
│   │   │               │
│   │   │               ├── models/
│   │   │               │   ├── User.java                      ✅ EXISTS
│   │   │               │   └── Role.java                      ✅ EXISTS
│   │   │               │
│   │   │               ├── security/
│   │   │               │   └── PasswordUtil.java              ✅ EXISTS
│   │   │               │
│   │   │               ├── database/
│   │   │               │   └── SQLiteManager.java             ✅ EXISTS
│   │   │               │
│   │   │               ├── controllers/
│   │   │               │   ├── LoginController.java           ✅ EXISTS
│   │   │               │   └── DashboardController.java       ✅ EXISTS
│   │   │               │
│   │   │               └── utils/
│   │   │                   └── DatabaseUtil.java              ✅ EXISTS
│   │   │
│   │   └── resources/
│   │       ├── fxml/
│   │       │   ├── login.fxml                                ✅ EXISTS
│   │       │   └── dashboard.fxml                            ✅ EXISTS
│   │       │
│   │       └── logback.xml                                   ✅ EXISTS (logging config)
│   │
│   └── test/
│       └── java/
│           └── com/
│               └── ntu/
│                   └── loadbalancer/
│                       └── (tests will go here)               ❌ TO CREATE
│
├── target/                                        ✅ EXISTS (Maven build output)
└── docker/                                        ✅ EXISTS (empty for now)
```

---

## 🔴 FILES TO CREATE THIS WEEK

### 1. User Management UI (Week 1 - Priority 1)

#### UserManagementController.java
```
Location: src/main/java/com/ntu/loadbalancer/controllers/UserManagementController.java
Purpose:  Handle user CRUD operations UI
Size:     ~200-300 lines
```

#### user-management.fxml
```
Location: src/main/resources/fxml/user-management.fxml
Purpose:  User management screen layout
Size:     ~150-200 lines
```

---

### 2. Unit Tests (Week 1 - Priority 2)

#### Test Directory Structure
```
src/test/java/com/ntu/loadbalancer/
├── security/
│   └── PasswordUtilTest.java          ❌ TO CREATE (5+ tests)
├── database/
│   └── SQLiteManagerTest.java         ❌ TO CREATE (10+ tests)
└── models/
    └── UserTest.java                   ❌ TO CREATE (5+ tests)
```

---

## 📋 WEEK-BY-WEEK FILE CREATION PLAN

### Week 1 (Nov 23-30) - Foundation
**To Create**:
```
src/main/java/com/ntu/loadbalancer/controllers/
└── UserManagementController.java

src/main/resources/fxml/
└── user-management.fxml

src/test/java/com/ntu/loadbalancer/
├── security/PasswordUtilTest.java
├── database/SQLiteManagerTest.java
└── models/UserTest.java
```

---

### Week 2-3 (Dec 1-14) - File Management
**To Create**:
```
src/main/java/com/ntu/loadbalancer/models/
└── File.java

src/main/java/com/ntu/loadbalancer/managers/
└── FileManager.java

src/main/java/com/ntu/loadbalancer/controllers/
└── FileManagementController.java

src/main/resources/fxml/
└── file-management.fxml

src/test/java/com/ntu/loadbalancer/managers/
└── FileManagerTest.java

files/                                 (create in project root)
└── (user uploaded files go here)
```

---

### Week 4 (Dec 15-21) - MySQL Database
**To Create**:
```
src/main/java/com/ntu/loadbalancer/database/
├── MySQLManager.java
└── DatabaseSyncManager.java

docker/
└── docker-compose.yml

src/test/java/com/ntu/loadbalancer/database/
├── MySQLManagerTest.java
└── DatabaseSyncManagerTest.java
```

---

### Week 5 (Dec 22-28) - Encryption
**To Create**:
```
src/main/java/com/ntu/loadbalancer/security/
├── EncryptionUtil.java
└── ChunkManager.java

src/test/java/com/ntu/loadbalancer/security/
├── EncryptionUtilTest.java
└── ChunkManagerTest.java
```

---

### Week 6 (Dec 29 - Jan 4) - Load Balancer
**To Create**:
```
src/main/java/com/ntu/loadbalancer/loadbalancer/
├── LoadBalancer.java
├── SchedulingAlgorithm.java
└── RequestQueue.java

src/main/java/com/ntu/loadbalancer/docker/
├── HostManager.java
└── ContainerManager.java

src/test/java/com/ntu/loadbalancer/loadbalancer/
└── LoadBalancerTest.java

docker/
└── (additional container configs)
```

---

### Week 7 (Jan 5-11) - Polish
**To Create**:
```
src/main/java/com/ntu/loadbalancer/terminal/
└── TerminalEmulator.java

src/main/java/com/ntu/loadbalancer/controllers/
└── TerminalController.java

src/main/resources/fxml/
└── terminal.fxml

src/test/java/
└── (integration tests)

README.md                              (project documentation)
```

---

### Week 8 (Jan 12-15) - Submission
**To Create**:
```
Presentation.pptx                      (max 6 pages)
Presentation.pdf                       (export from PowerPoint)
GenAI_Acknowledgement.pdf             (completed form)

dist/
└── loadbalancer.jar                  (executable JAR)
```

---

## 🎯 HOW TO CREATE NEW FILES

### For Java Files (Controllers, Models, etc.)

1. **In VS Code**:
```
Right-click on folder → New File → Enter name
```

2. **Via Command Line**:
```powershell
cd "A:\Projects\VS - Code\Building\cloud-loadbalance"

# Create file
New-Item -Path "src\main\java\com\ntu\loadbalancer\controllers\UserManagementController.java" -ItemType File

# Create folder + file
New-Item -Path "src\test\java\com\ntu\loadbalancer\security\" -ItemType Directory -Force
New-Item -Path "src\test\java\com\ntu\loadbalancer\security\PasswordUtilTest.java" -ItemType File
```

### For FXML Files

```powershell
New-Item -Path "src\main\resources\fxml\user-management.fxml" -ItemType File
```

### For Test Files

```powershell
# Create test directory structure
New-Item -Path "src\test\java\com\ntu\loadbalancer\security\" -ItemType Directory -Force
New-Item -Path "src\test\java\com\ntu\loadbalancer\database\" -ItemType Directory -Force
New-Item -Path "src\test\java\com\ntu\loadbalancer\models\" -ItemType Directory -Force

# Create test files
New-Item -Path "src\test\java\com\ntu\loadbalancer\security\PasswordUtilTest.java" -ItemType File
New-Item -Path "src\test\java\com\ntu\loadbalancer\database\SQLiteManagerTest.java" -ItemType File
New-Item -Path "src\test\java\com\ntu\loadbalancer\models\UserTest.java" -ItemType File
```

---

## 📂 FOLDER NAMING CONVENTIONS

### Java Packages (folders under src/main/java/com/ntu/loadbalancer/)
```
models/          - Data models (User, File, Role)
controllers/     - JavaFX controllers (UI logic)
database/        - Database managers (SQLite, MySQL)
security/        - Security utilities (encryption, passwords)
managers/        - Business logic managers (FileManager, etc.)
loadbalancer/    - Load balancing logic
docker/          - Docker/container management
terminal/        - Terminal emulation
utils/           - General utilities
```

### Resources (folders under src/main/resources/)
```
fxml/            - JavaFX layout files
css/             - Stylesheets (if needed)
images/          - Icons and images
config/          - Configuration files
```

### Test Files (folders under src/test/java/)
```
Mirror the main/java structure:
src/test/java/com/ntu/loadbalancer/
├── security/PasswordUtilTest.java
├── database/SQLiteManagerTest.java
└── models/UserTest.java
```

---

## ✅ VERIFICATION COMMANDS

### Check All Java Files Exist
```powershell
cd "A:\Projects\VS - Code\Building\cloud-loadbalance"
Get-ChildItem -Path "src\main\java" -Recurse -Filter "*.java" | Select-Object FullName
```

### Check All FXML Files Exist
```powershell
Get-ChildItem -Path "src\main\resources\fxml" -Recurse -Filter "*.fxml" | Select-Object FullName
```

### Check Test Files Exist
```powershell
Get-ChildItem -Path "src\test\java" -Recurse -Filter "*Test.java" | Select-Object FullName
```

### Verify Project Compiles
```powershell
mvn clean compile
```

### Run All Tests
```powershell
mvn test
```

---

## 🚨 COMMON FILE LOCATION MISTAKES

### ❌ WRONG: Test files in main/
```
src/main/java/com/ntu/loadbalancer/
└── PasswordUtilTest.java  ← WRONG!
```

### ✅ CORRECT: Test files in test/
```
src/test/java/com/ntu/loadbalancer/security/
└── PasswordUtilTest.java  ← CORRECT!
```

---

### ❌ WRONG: FXML in java folder
```
src/main/java/com/ntu/loadbalancer/controllers/
└── user-management.fxml  ← WRONG!
```

### ✅ CORRECT: FXML in resources
```
src/main/resources/fxml/
└── user-management.fxml  ← CORRECT!
```

---

### ❌ WRONG: Managers in controllers/
```
src/main/java/com/ntu/loadbalancer/controllers/
└── FileManager.java  ← WRONG!
```

### ✅ CORRECT: Managers in separate folder
```
src/main/java/com/ntu/loadbalancer/managers/
└── FileManager.java  ← CORRECT!
```

---

## 📊 FILE COUNT TARGET

**By Submission (Jan 15, 2026)**:

| Type | Current | Target | Status |
|------|---------|--------|--------|
| Java Files | 8 | 20-25 | 32% |
| FXML Files | 2 | 5-7 | 40% |
| Test Files | 0 | 15-20 | 0% |
| Config Files | 2 | 4-5 | 50% |

---

## 🎯 THIS WEEK'S FILE CREATION TASKS

### Priority 1: User Management (TODAY)
```
□ UserManagementController.java
□ user-management.fxml
```

### Priority 2: Unit Tests (THIS WEEKEND)
```
□ PasswordUtilTest.java
□ SQLiteManagerTest.java
□ UserTest.java
```

### Priority 3: Documentation
```
□ README.md (project overview)
```

---

## 💾 BACKUP STRATEGY

### Daily Backups
```powershell
# Commit to Git daily
git add .
git commit -m "Daily progress: [what you did]"
git push origin main
```

### Weekly Backups
```powershell
# Create ZIP backup
Compress-Archive -Path "A:\Projects\VS - Code\Building\cloud-loadbalance\*" -DestinationPath "A:\Backups\loadbalancer-backup-$(Get-Date -Format 'yyyy-MM-dd').zip"
```

---

## ✅ READY TO START?

**Next Commands to Run**:

```powershell
# Navigate to project
cd "A:\Projects\VS - Code\Building\cloud-loadbalance"

# Create test directory structure
New-Item -Path "src\test\java\com\ntu\loadbalancer\security\" -ItemType Directory -Force
New-Item -Path "src\test\java\com\ntu\loadbalancer\database\" -ItemType Directory -Force
New-Item -Path "src\test\java\com\ntu\loadbalancer\models\" -ItemType Directory -Force

# Verify current structure
tree /F /A src

# Compile current project
mvn clean compile

# Run application
mvn javafx:run
```

**Everything working? ✅ Let's start building User Management UI!**

🚀 **Current Status**: Authentication Complete  
🎯 **Next Goal**: User Management UI + 20 Unit Tests  
⏰ **Deadline**: 53 days remaining
