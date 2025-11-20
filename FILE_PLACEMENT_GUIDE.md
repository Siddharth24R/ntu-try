# 📁 Visual File Placement Guide

## Your Current Folder Structure (From Screenshots)

```
A:\New Volume (A:)\Projects\VS - Code\Building\cloud-loadbalance\
├── docker/          (exists ✓)
├── src/             (exists ✓)
│   └── main/        (exists ✓)
│       └── java/    (exists ✓)
│           └── test/  (exists ✓)
├── jsx              (you have this)
├── pom              (you have this)
└── README           (you have this)
```

---

## WHERE TO PUT EACH FILE - EXACT PATHS

### 1️⃣ pom.xml
```
FROM: Downloaded from outputs
TO:   A:\New Volume (A:)\Projects\VS - Code\Building\cloud-loadbalance\pom.xml

⚠️ IMPORTANT: This goes in the ROOT folder, NOT inside src/
```

**Visual:**
```
cloud-loadbalance/
├── pom.xml  ← PUT IT HERE (same level as 'src' folder)
├── docker/
└── src/
```

---

### 2️⃣ Main.java
```
FROM: Downloaded from outputs  
TO:   A:\New Volume (A:)\Projects\VS - Code\Building\cloud-loadbalance\src\main\java\com\ntu\loadbalancer\Main.java
```

**Steps:**
1. Create folders: `src\main\java\com\ntu\loadbalancer\`
2. Copy `Main.java` into the `loadbalancer` folder

**Visual:**
```
src/
└── main/
    └── java/
        └── com/              ← Create this
            └── ntu/          ← Create this
                └── loadbalancer/  ← Create this
                    └── Main.java  ← PUT IT HERE
```

---

### 3️⃣ User.java
```
FROM: Downloaded from outputs
TO:   A:\New Volume (A:)\Projects\VS - Code\Building\cloud-loadbalance\src\main\java\com\ntu\loadbalancer\models\User.java
```

**Steps:**
1. Create folder: `src\main\java\com\ntu\loadbalancer\models\`
2. Copy `User.java` into the `models` folder

**Visual:**
```
src/main/java/com/ntu/loadbalancer/
├── Main.java
└── models/           ← Create this folder
    └── User.java     ← PUT IT HERE
```

---

### 4️⃣ PasswordUtil.java
```
FROM: Downloaded from outputs
TO:   A:\New Volume (A:)\Projects\VS - Code\Building\cloud-loadbalance\src\main\java\com\ntu\loadbalancer\security\PasswordUtil.java
```

**Steps:**
1. Create folder: `src\main\java\com\ntu\loadbalancer\security\`
2. Copy `PasswordUtil.java` into the `security` folder

**Visual:**
```
src/main/java/com/ntu/loadbalancer/
├── Main.java
├── models/
└── security/         ← Create this folder
    └── PasswordUtil.java  ← PUT IT HERE
```

---

### 5️⃣ SQLiteManager.java
```
FROM: Downloaded from outputs
TO:   A:\New Volume (A:)\Projects\VS - Code\Building\cloud-loadbalance\src\main\java\com\ntu\loadbalancer\database\SQLiteManager.java
```

**Steps:**
1. Create folder: `src\main\java\com\ntu\loadbalancer\database\`
2. Copy `SQLiteManager.java` into the `database` folder

**Visual:**
```
src/main/java/com/ntu/loadbalancer/
├── Main.java
├── models/
├── security/
└── database/         ← Create this folder
    └── SQLiteManager.java  ← PUT IT HERE
```

---

### 6️⃣ LoginController.java
```
FROM: Downloaded from outputs
TO:   A:\New Volume (A:)\Projects\VS - Code\Building\cloud-loadbalance\src\main\java\com\ntu\loadbalancer\controllers\LoginController.java
```

**Steps:**
1. Create folder: `src\main\java\com\ntu\loadbalancer\controllers\`
2. Copy `LoginController.java` into the `controllers` folder

**Visual:**
```
src/main/java/com/ntu/loadbalancer/
├── Main.java
├── models/
├── security/
├── database/
└── controllers/      ← Create this folder
    └── LoginController.java  ← PUT IT HERE
```

---

### 7️⃣ login.fxml
```
FROM: Downloaded from outputs
TO:   A:\New Volume (A:)\Projects\VS - Code\Building\cloud-loadbalance\src\main\resources\fxml\login.fxml
```

**Steps:**
1. Create folders: `src\main\resources\fxml\`
2. Copy `login.fxml` into the `fxml` folder

**Visual:**
```
src/main/
├── java/
│   └── com/ntu/loadbalancer/...
└── resources/        ← Create this folder
    └── fxml/         ← Create this folder
        └── login.fxml  ← PUT IT HERE
```

---

## FINAL COMPLETE STRUCTURE

After copying all files, your structure should look **EXACTLY** like this:

```
cloud-loadbalance/
├── pom.xml                          ✓ FILE
├── jsx                              (your file)
├── pom                              (your file)
├── README                           (your file)
├── docker/
│   ├── containers/                  (empty for now)
│   └── (other files later)
└── src/
    ├── main/
    │   ├── java/
    │   │   └── com/
    │   │       └── ntu/
    │   │           └── loadbalancer/
    │   │               ├── Main.java                    ✓ FILE
    │   │               ├── models/
    │   │               │   └── User.java                ✓ FILE
    │   │               ├── security/
    │   │               │   └── PasswordUtil.java        ✓ FILE
    │   │               ├── database/
    │   │               │   └── SQLiteManager.java       ✓ FILE
    │   │               └── controllers/
    │   │                   └── LoginController.java     ✓ FILE
    │   └── resources/
    │       └── fxml/
    │           └── login.fxml                          ✓ FILE
    └── test/
        └── java/
            └── (test files later)
```

---

## 🎯 QUICK COPY COMMANDS (Windows)

If you want to use Command Prompt, here are the commands:

```batch
cd "A:\New Volume (A:)\Projects\VS - Code\Building\cloud-loadbalance"

rem Create all folders
mkdir src\main\java\com\ntu\loadbalancer\models
mkdir src\main\java\com\ntu\loadbalancer\security
mkdir src\main\java\com\ntu\loadbalancer\database
mkdir src\main\java\com\ntu\loadbalancer\controllers
mkdir src\main\resources\fxml

rem Now copy your downloaded files to these locations
rem (You'll need to do this manually or adjust paths)
```

---

## ✅ HOW TO VERIFY

After copying all files, open Command Prompt and run:

```batch
cd "A:\New Volume (A:)\Projects\VS - Code\Building\cloud-loadbalance"
dir /s /b *.java
```

You should see:
```
....\src\main\java\com\ntu\loadbalancer\Main.java
....\src\main\java\com\ntu\loadbalancer\models\User.java
....\src\main\java\com\ntu\loadbalancer\security\PasswordUtil.java
....\src\main\java\com\ntu\loadbalancer\database\SQLiteManager.java
....\src\main\java\com\ntu\loadbalancer\controllers\LoginController.java
```

---

## 🎨 Visual Tree (Copy This Structure)

```
📁 cloud-loadbalance (ROOT)
│
├── 📄 pom.xml
│
├── 📁 docker
│   └── 📁 containers
│
└── 📁 src
    ├── 📁 main
    │   ├── 📁 java
    │   │   └── 📁 com
    │   │       └── 📁 ntu
    │   │           └── 📁 loadbalancer
    │   │               ├── 📄 Main.java
    │   │               │
    │   │               ├── 📁 models
    │   │               │   └── 📄 User.java
    │   │               │
    │   │               ├── 📁 security
    │   │               │   └── 📄 PasswordUtil.java
    │   │               │
    │   │               ├── 📁 database
    │   │               │   └── 📄 SQLiteManager.java
    │   │               │
    │   │               └── 📁 controllers
    │   │                   └── 📄 LoginController.java
    │   │
    │   └── 📁 resources
    │       └── 📁 fxml
    │           └── 📄 login.fxml
    │
    └── 📁 test
        └── 📁 java
```

---

## 🚨 COMMON MISTAKES TO AVOID

### ❌ WRONG: Putting pom.xml inside src/
```
src/
├── pom.xml  ← WRONG!
└── main/
```

### ✅ CORRECT: pom.xml at root level
```
cloud-loadbalance/
├── pom.xml  ← CORRECT!
└── src/
```

---

### ❌ WRONG: Putting .java files in src/main/java/
```
src/main/java/
├── Main.java  ← WRONG!
└── User.java  ← WRONG!
```

### ✅ CORRECT: Full package path
```
src/main/java/com/ntu/loadbalancer/
├── Main.java  ← CORRECT!
└── models/
    └── User.java  ← CORRECT!
```

---

### ❌ WRONG: Putting login.fxml in java folder
```
src/main/java/com/ntu/loadbalancer/
└── login.fxml  ← WRONG!
```

### ✅ CORRECT: Put it in resources/fxml/
```
src/main/resources/fxml/
└── login.fxml  ← CORRECT!
```

---

## 📝 SUMMARY CHECKLIST

Before running Maven:

- [ ] pom.xml is at ROOT (same level as src/)
- [ ] Main.java is in `src/main/java/com/ntu/loadbalancer/`
- [ ] User.java is in `src/main/java/com/ntu/loadbalancer/models/`
- [ ] PasswordUtil.java is in `src/main/java/com/ntu/loadbalancer/security/`
- [ ] SQLiteManager.java is in `src/main/java/com/ntu/loadbalancer/database/`
- [ ] LoginController.java is in `src/main/java/com/ntu/loadbalancer/controllers/`
- [ ] login.fxml is in `src/main/resources/fxml/`

If ALL checkboxes are ticked, run:
```
mvn clean compile
```

Good luck! 🚀
