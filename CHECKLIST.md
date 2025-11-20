# 📋 Step-by-Step Setup Checklist

## Files You Need to Download and Copy

I've created these files for you. Download them all from the outputs:

### ✅ Step 1: Download These Files

- [ ] `pom.xml`
- [ ] `Main.java`
- [ ] `User.java`
- [ ] `PasswordUtil.java`
- [ ] `SQLiteManager.java`
- [ ] `LoginController.java`
- [ ] `login.fxml`

---

## ✅ Step 2: Copy Files to Correct Locations

### 2.1 Copy pom.xml
- [ ] Copy `pom.xml` to: `A:\New Volume (A:)\Projects\VS - Code\Building\cloud-loadbalance\`
- [ ] It should be at the same level as your `src` folder

### 2.2 Copy Main.java
- [ ] Copy `Main.java` to: `src\main\java\com\ntu\loadbalancer\`
- [ ] Full path: `A:\New Volume (A:)\Projects\VS - Code\Building\cloud-loadbalance\src\main\java\com\ntu\loadbalancer\Main.java`

### 2.3 Copy User.java
- [ ] Create folder: `src\main\java\com\ntu\loadbalancer\models\`
- [ ] Copy `User.java` to: `src\main\java\com\ntu\loadbalancer\models\`

### 2.4 Copy PasswordUtil.java
- [ ] Create folder: `src\main\java\com\ntu\loadbalancer\security\`
- [ ] Copy `PasswordUtil.java` to: `src\main\java\com\ntu\loadbalancer\security\`

### 2.5 Copy SQLiteManager.java
- [ ] Create folder: `src\main\java\com\ntu\loadbalancer\database\`
- [ ] Copy `SQLiteManager.java` to: `src\main\java\com\ntu\loadbalancer\database\`

### 2.6 Copy LoginController.java
- [ ] Create folder: `src\main\java\com\ntu\loadbalancer\controllers\`
- [ ] Copy `LoginController.java` to: `src\main\java\com\ntu\loadbalancer\controllers\`

### 2.7 Copy login.fxml
- [ ] Create folder: `src\main\resources\fxml\`
- [ ] Copy `login.fxml` to: `src\main\resources\fxml\`

---

## ✅ Step 3: Verify File Structure

Your project should now look like this:

```
cloud-loadbalance/
├── pom.xml                                    ✓ CHECK
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── ntu/
│       │           └── loadbalancer/
│       │               ├── Main.java          ✓ CHECK
│       │               ├── models/
│       │               │   └── User.java      ✓ CHECK
│       │               ├── security/
│       │               │   └── PasswordUtil.java  ✓ CHECK
│       │               ├── database/
│       │               │   └── SQLiteManager.java  ✓ CHECK
│       │               └── controllers/
│       │                   └── LoginController.java  ✓ CHECK
│       └── resources/
│           └── fxml/
│               └── login.fxml                 ✓ CHECK
└── docker/
    └── (empty for now)
```

---

## ✅ Step 4: Compile and Test

### 4.1 Open Command Prompt/Terminal
- [ ] Navigate to your project folder:
```bash
cd "A:\New Volume (A:)\Projects\VS - Code\Building\cloud-loadbalance"
```

### 4.2 Compile the Project
- [ ] Run this command:
```bash
mvn clean compile
```

**Expected Output:**
```
[INFO] BUILD SUCCESS
```

❌ **If you see errors:**
- Check that all files are in correct locations
- Check that pom.xml is in the root folder
- Make sure no files are missing

### 4.3 Run the Application
- [ ] Run this command:
```bash
mvn javafx:run
```

**Expected Result:**
- A window should open
- You should see a dark blue login screen
- Title: "Cloud Load Balancer"
- Two fields: Username and Password
- Two buttons: Login and Register

---

## ✅ Step 5: Test Functionality

### 5.1 Test User Registration
- [ ] In the application, enter:
  - Username: `testuser`
  - Password: `testpass`
- [ ] Click **Register**
- [ ] You should see: "Registration successful! Please login."

### 5.2 Test User Login
- [ ] Enter:
  - Username: `testuser`
  - Password: `testpass`
- [ ] Click **Login**
- [ ] You should see: "Login successful! Welcome, testuser"

### 5.3 Test Default Admin
- [ ] Enter:
  - Username: `admin`
  - Password: `admin`
- [ ] Click **Login**
- [ ] You should see: "Login successful! Welcome, admin"

---

## ✅ Step 6: First Git Commit

### 6.1 Initialize Git (if not already done)
```bash
git init
```

### 6.2 Add Remote (your Olympus repository)
```bash
git remote add origin https://olympus.ntu.ac.uk/YOUR_USERNAME/SOFT40051_LoadBalancer.git
```

### 6.3 Add and Commit Files
```bash
git add .
git commit -m "Initial commit: User authentication with BCrypt and SQLite"
git push -u origin main
```

---

## ✅ Step 7: Verify Database

After running the application once:
- [ ] Check that `loadbalancer.db` file exists in your project root
- [ ] This is your SQLite database

You can inspect it with a SQLite viewer to see:
- `users_cache` table with the admin user
- Your registered test user

---

## 🎉 Success Indicators

If everything works, you should have:

✅ Application compiles without errors  
✅ JavaFX window opens with login screen  
✅ Can register new users  
✅ Can login with registered users  
✅ Default admin account works  
✅ `loadbalancer.db` file created  
✅ No error messages in console  

---

## ❌ Common Problems and Solutions

### Problem: "package com.ntu.loadbalancer does not exist"
**Solution:** Files are in wrong locations. Check Step 2 again.

### Problem: "Cannot find symbol: class User"
**Solution:** User.java is not in the right place. Should be in `models/` folder.

### Problem: "resource not found: /fxml/login.fxml"
**Solution:** login.fxml is not in `src/main/resources/fxml/`

### Problem: Maven doesn't recognize pom.xml
**Solution:** pom.xml must be in project root, same level as `src/`

### Problem: "Main class not found"
**Solution:** Main.java must be in `src/main/java/com/ntu/loadbalancer/`

---

## 📞 Need Help?

1. **Check all file locations** - Use the structure in Step 3
2. **Look at error messages** - They usually tell you what's wrong
3. **Run `mvn clean install`** - This downloads all dependencies
4. **Check the README_SETUP.md** - Has more troubleshooting tips

---

## 🎯 What's Next?

Once this works, you'll have completed:
- ✅ Requirement #1 (User Management) - PASS level
- ✅ Requirement #2 (User Roles) - PASS level  
- ✅ Requirement #10 (SQLite Database) - PASS level
- ✅ Password encryption with BCrypt
- ✅ JavaFX user interface

Next steps:
1. Add file management (Requirements #3, #4)
2. Set up MySQL database (Requirement #11)
3. Implement load balancer (Requirement #6)

But first - **make sure this basic login system works!**

---

Good luck! 🚀

Once you've completed all these checkboxes, you'll have a solid foundation for your coursework.
