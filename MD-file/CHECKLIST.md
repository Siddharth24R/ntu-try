# 📋 SOFT40051 Cloud Load Balancer - Progress Checklist

**Student**: Siddharth Ravishankar (N1431074)  
**Deadline**: January 15, 2026 (2:30pm UK time)  
**Target Grade**: Distinction (70%+)

---

## ✅ PHASE 1: COMPLETED (Week 1)

### Authentication System ✓
- [x] User.java model with Role enum
- [x] PasswordUtil with BCrypt encryption
- [x] SQLiteManager with singleton pattern
- [x] Login/Logout functionality
- [x] User registration
- [x] Default admin account (admin/admin)
- [x] LoginController with JavaFX
- [x] DashboardController with role-based UI
- [x] login.fxml and dashboard.fxml
- [x] Main.java application entry point
- [x] SLF4J logging configured
- [x] Maven pom.xml with all dependencies

### Database ✓
- [x] SQLite database (loadbalancer.db)
- [x] users_cache table created
- [x] User CRUD operations working
- [x] Password encryption working
- [x] Database utility tool (DatabaseUtil.java)

### What Works Right Now ✓
- [x] Application compiles with `mvn clean compile`
- [x] Application runs with `mvn javafx:run`
- [x] Login with admin/admin works
- [x] Register new users works
- [x] Dashboard displays after login
- [x] Logout returns to login screen
- [x] Role-based button visibility (admin sees User Management)

---

## 🔴 URGENT: THIS WEEK (Week 1 - Nov 23-30)

### Priority 1: User Management UI (2-3 hours)
- [ ] Create UserManagementController.java
- [ ] Create user-management.fxml
- [ ] TableView showing all users (ID, Username, Role)
- [ ] Add User button (opens dialog)
- [ ] Delete User button (with confirmation)
- [ ] Promote to Admin button
- [ ] Demote to Standard button
- [ ] Connect to dashboard "User Management" button
- [ ] Test all CRUD operations work

**Why**: Backend is done, just need UI. Required for demo.  
**Impact**: Completes Requirement #2 (Pass level)

### Priority 2: Unit Tests with JUnit 5 (2-3 hours)
- [ ] Create test directory structure
- [ ] PasswordUtilTest.java (5+ tests)
  - [ ] Test hashPassword()
  - [ ] Test verifyPassword()
  - [ ] Test password strength validation
- [ ] SQLiteManagerTest.java (10+ tests)
  - [ ] Test authenticateUser()
  - [ ] Test createUser()
  - [ ] Test deleteUser()
  - [ ] Test registerUser()
  - [ ] Test promoteToAdmin()
  - [ ] Test demoteToStandard()
- [ ] UserTest.java (5+ tests)
  - [ ] Test constructors
  - [ ] Test getters/setters
  - [ ] Test isAdmin()
- [ ] Run: `mvn test`
- [ ] Target: 20+ passing tests

**Why**: Requirement #20 (Pass level). Shows best practices.  
**Impact**: Demonstrates testing knowledge for demo.

### Priority 3: Git & Version Control (30 mins)
- [ ] Set up private repository on Olympus GitLab
  - URL: https://olympus.ntu.ac.uk/N1431074/SOFT40051-LoadBalancer
- [ ] Configure git with NTU credentials
- [ ] Initial commit with message: "Phase 1: Authentication system complete"
- [ ] Daily commits from now on
- [ ] Tag: `v1.0-authentication`

**Why**: MANDATORY requirement. Frequent commits = better grade.

### Priority 4: NetBeans Testing (30 mins)
- [ ] Import project into NetBeans
- [ ] Verify Maven build works
- [ ] Verify application runs
- [ ] Fix any NetBeans-specific issues
- [ ] Document any differences from VS Code

**Why**: MANDATORY - must compile in NetBeans for submission.

---

## 🟡 WEEK 2: File Management (Dec 1-7)

### File Management Backend
- [ ] Create File.java model
- [ ] Create FileManager.java
- [ ] File upload method
- [ ] File download method
- [ ] File delete method
- [ ] File list method
- [ ] Store files in `/files` directory
- [ ] Add files_cache table to database

### File Management UI
- [ ] Create FileManagementController.java
- [ ] Create file-management.fxml
- [ ] Upload file button with file chooser
- [ ] Download file button
- [ ] Delete file button with confirmation
- [ ] TableView showing files (name, size, owner, date)
- [ ] Connect to dashboard "File Management" button
- [ ] Test upload/download/delete works

### Testing & Docker
- [ ] Unit tests for FileManager (10+ tests)
- [ ] Test in Docker container (pedrombmachado/ntu_lubuntu:soft40051)
- [ ] Fix any Docker-specific issues
- [ ] Document Docker setup

**Why**: Requirements #3, #19 (Pass level)  
**Impact**: Core functionality for demo

---

## 🟡 WEEK 3: File Sharing (Dec 8-14)

### File Sharing Backend
- [ ] Create file_permissions table
- [ ] Add shareFile() method to FileManager
- [ ] Add getSharedFiles() method
- [ ] Add revokeShare() method
- [ ] Implement READ/WRITE permissions

### File Sharing UI
- [ ] Share file dialog (select user, set permissions)
- [ ] Shared files tab in file management
- [ ] Permission indicators (read/write icons)
- [ ] Revoke share button
- [ ] Test sharing between users

### Testing
- [ ] Unit tests for file sharing (10+ tests)
- [ ] Integration tests
- [ ] Weekly NetBeans check
- [ ] Weekly Git commits

**Why**: Requirement #4 (Pass level)  
**Impact**: Shows collaboration features

---

## 🟡 WEEK 4: MySQL Database (Dec 15-21)

### MySQL Setup
- [ ] Create docker-compose.yml
- [ ] MySQL container configuration
- [ ] Create MySQL schema (users, files, permissions)
- [ ] MySQLManager.java class
- [ ] Test MySQL connection

### Database Synchronization
- [ ] Implement sync mechanism
- [ ] Sync users: SQLite ↔ MySQL
- [ ] Sync files metadata: SQLite ↔ MySQL
- [ ] Handle connection failures gracefully
- [ ] Offline mode support

### Testing
- [ ] Unit tests for MySQLManager (10+ tests)
- [ ] Test sync scenarios
- [ ] Test offline mode
- [ ] Weekly checks (NetBeans, Docker, Git)

**Why**: Requirements #11, #12 (Pass + Commendation)  
**Impact**: Distributed database knowledge

---

## 🟢 WEEK 5: File Encryption (Dec 22-28)

### Encryption Implementation
- [ ] EncryptionUtil.java class
- [ ] AES encryption for files
- [ ] Encrypt on upload
- [ ] Decrypt on download
- [ ] Key management

### File Chunking
- [ ] Split files into chunks (e.g., 1MB each)
- [ ] CRC32 validation for each chunk
- [ ] Store chunk metadata in database
- [ ] Reconstruct file from chunks
- [ ] Validate chunks on download

### Testing
- [ ] Unit tests for encryption (10+ tests)
- [ ] Test chunking with various file sizes
- [ ] Test chunk validation
- [ ] Performance testing

**Why**: Requirement #5 (Commendation)  
**Impact**: Security + distributed storage

---

## 🟢 WEEK 6: Load Balancer (Dec 29 - Jan 4)

### Simple Load Balancer
- [ ] LoadBalancer.java class
- [ ] Round-robin algorithm
- [ ] Distribute file operations
- [ ] Artificial delays (1-5 seconds)
- [ ] Request queue

### Host Manager
- [ ] HostManager.java class
- [ ] ProcessBuilder for Docker commands
- [ ] Start/stop containers
- [ ] Monitor container status
- [ ] Basic health checks

### Optional: MQTT (if time allows)
- [ ] MQTT broker setup
- [ ] Publish scaling requests
- [ ] Subscribe to container status
- [ ] Dynamic scaling

### Testing
- [ ] Load balancer tests (10+ tests)
- [ ] Test concurrent requests
- [ ] Test container management
- [ ] Weekly checks

**Why**: Requirements #6, #7, #15 (Commendation + Distinction)  
**Impact**: Core distributed system feature

---

## 🔵 WEEK 7: Polish & Testing (Jan 5-11)

### More Unit Tests
- [ ] Increase test coverage to 80%+
- [ ] Integration tests
- [ ] End-to-end tests
- [ ] Performance tests
- [ ] Target: 40+ passing tests total

### Terminal Emulation (if time)
- [ ] Implement ProcessBuilder commands
- [ ] mv, cp, ls, mkdir, ps, whoami, tree, nano
- [ ] TerminalController.java
- [ ] terminal.fxml

### Bug Fixes & Polish
- [ ] Fix all known bugs
- [ ] Improve error messages
- [ ] UI polish and consistency
- [ ] Performance optimization
- [ ] Code cleanup and comments

### Environment Testing
- [ ] Final NetBeans test
- [ ] Final Docker container test
- [ ] Test on clean system
- [ ] Fix any compatibility issues

**Why**: Quality assurance  
**Impact**: Professional polish for higher grade

---

## 🟣 WEEK 8: Demo Preparation (Jan 12-15)

### Presentation (Max 6 Pages)
- [ ] Download PowerPoint template
- [ ] Slide 1: Title + Student Info
- [ ] Slide 2: System Architecture Diagram
- [ ] Slide 3: Key Features (with screenshots)
- [ ] Slide 4: Technical Implementation
- [ ] Slide 5: Testing & Quality Assurance
- [ ] Slide 6: Demo Walkthrough + Conclusion
- [ ] Export as PDF
- [ ] Verify PDF not cropped

### Demo Preparation
- [ ] Prepare demo script
- [ ] Practice live demo (3-5 times)
- [ ] Prepare talking points
- [ ] Anticipate questions
- [ ] Test all features work perfectly
- [ ] Backup plan if something fails

### Demo Features to Show
- [ ] User registration and login
- [ ] Role-based access control
- [ ] User management (admin only)
- [ ] File upload, download, delete
- [ ] File sharing with permissions
- [ ] Database synchronization
- [ ] Load balancer distributing requests
- [ ] Concurrent operations
- [ ] Error handling and logging

### Final Submissions
- [ ] Create executable JAR file
- [ ] Test JAR on clean system
- [ ] Final Git commit: "Submission ready"
- [ ] Git tag: `v1.0-submission`
- [ ] Submit presentation PDF (Main folder)
- [ ] Submit presentation PDF (Draft folder first!)
- [ ] Submit source code ZIP
- [ ] Submit GenAI acknowledgement form
- [ ] Verify all submissions uploaded

### Submission Checklist
- [ ] Code compiles in NetBeans
- [ ] Code runs in Docker container
- [ ] All Pass requirements completed
- [ ] Unit tests passing (20+ minimum)
- [ ] Git repository on Olympus
- [ ] Frequent commits visible
- [ ] Presentation under 6 pages
- [ ] Presentation as PDF (not cropped)
- [ ] Source code ZIP contains NetBeans project

**Why**: Presentation and demo = 40-50% of grade  
**Impact**: Make or break for Distinction

---

## 📊 REQUIREMENTS COVERAGE TRACKER

### Pass Level (40-49%) - MANDATORY
- [x] #1: User Management (DONE)
- [x] #2: User Roles (90% DONE - need UI)
- [ ] #3: File Management
- [ ] #4: File Sharing
- [ ] #7: Host Manager
- [x] #10: Local SQLite (DONE)
- [ ] #11: Remote MySQL
- [x] #14: Logging (DONE)
- [x] #16: User Interface (DONE)
- [ ] #17: Terminal Emulation
- [ ] #19: File Storage (local)
- [ ] #20: Unit Tests (URGENT)

### Commendation (50-69%)
- [ ] #5: File Encryption & Chunking
- [ ] #6: Load Balancer
- [ ] #8: Health Checks
- [ ] #9: Concurrency Control
- [ ] #12: Database Sync
- [ ] #18: Remote Terminal (JSch)
- [ ] #19: File Storage (encrypted)
- [ ] #21: Jenkins CI/CD (optional)
- [ ] #22: GitHub Container (optional)

### Distinction (70%+)
- [ ] #13: Conflict Handling
- [ ] #15: Dynamic Scaling
- [ ] #19: File Storage (distributed chunks)

---

## 🎯 GRADE PROJECTION

**Current Status**: 25% complete  
**Projected Grade**: 40-45% (Pass)

**After Week 2**: 40% complete → 50-55% (Pass+)  
**After Week 4**: 60% complete → 60-65% (Commendation)  
**After Week 6**: 75% complete → 70-75% (Distinction)  
**After Week 8**: 85% complete → 75-85% (High Distinction)

---

## ⏰ TIME TRACKING

**Total Available**: 8 weeks = ~200 hours (4-6 hrs/day)  
**Used So Far**: ~15 hours (Phase 1)  
**Remaining**: ~185 hours ✅

**Weekly Breakdown**:
- Week 1: 10-12 hours (User Mgmt + Tests)
- Week 2-3: 15-20 hours (File Mgmt)
- Week 4: 10-12 hours (MySQL)
- Week 5: 12-15 hours (Encryption)
- Week 6: 12-15 hours (Load Balancer)
- Week 7: 15-20 hours (Testing/Polish)
- Week 8: 10-12 hours (Demo Prep)

**Total Needed**: ~100-120 hours  
**Buffer**: 65-85 hours ✅ **PLENTY OF TIME!**

---

## 🚨 CRITICAL REMINDERS

### Must Do Every Week
- [ ] Daily Git commits (5 mins/day)
- [ ] Test in NetBeans (15 mins/week)
- [ ] Write unit tests (1-2 hours/week)
- [ ] Update this checklist (10 mins/week)

### Absolute Requirements
- [ ] MUST compile in NetBeans
- [ ] MUST run in Docker container
- [ ] MUST do live demo (or FAIL module)
- [ ] MUST submit on Olympus GitLab
- [ ] MUST use provided PowerPoint template
- [ ] MUST be max 6 pages presentation

### Don't Forget
- [ ] Frequent Git commits (graded!)
- [ ] Comment your code
- [ ] Log important actions
- [ ] Handle errors gracefully
- [ ] Test edge cases
- [ ] Practice explaining your code

---

## 📞 HELP & RESOURCES

### When Stuck
1. Check coursework spec PDF
2. Review lab materials (Weeks 4-10)
3. Test in NetBeans
4. Check Olympus GitLab examples
5. Ask tutor during lab sessions

### Important Links
- Olympus GitLab: https://olympus.ntu.ac.uk
- Docker Image: pedrombmachado/ntu_lubuntu:soft40051
- PowerPoint Template: (download from NOW)
- Submission Dropbox: (on NOW)

---

## ✅ NEXT IMMEDIATE ACTIONS

**TODAY/TOMORROW**:
1. Build User Management UI (2-3 hours)
2. Write 20+ Unit Tests (2-3 hours)
3. Set up Olympus Git (30 mins)
4. Test in NetBeans (30 mins)

**THIS WEEKEND**:
1. Complete any remaining Week 1 tasks
2. Start planning File Management
3. Review coursework spec again
4. Commit everything to Git

---

**Current Status**: Authentication Complete ✅  
**Next Milestone**: User Management UI + Unit Tests  
**Target Date**: Nov 30, 2025  
**Days Until Deadline**: 53 days  

🚀 **You're on track for Distinction! Keep going!**
