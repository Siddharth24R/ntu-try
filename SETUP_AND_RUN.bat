@echo off
REM ============================================
REM Cloud Load Balancer - Complete Setup Script
REM Student ID: N1431074
REM ============================================

echo ============================================
echo Cloud Load Balancer Setup
echo ============================================
echo.

REM Step 1: Check MySQL Service
echo [1/6] Checking MySQL service...
sc query MySQL80 | find "RUNNING" >nul
if errorlevel 1 (
    echo ERROR: MySQL80 service is not running!
    echo Please start MySQL service first:
    echo    net start MySQL80
    pause
    exit /b 1
)
echo OK: MySQL is running
echo.

REM Step 2: Check Docker Desktop
echo [2/6] Checking Docker Desktop...
docker ps >nul 2>&1
if errorlevel 1 (
    echo WARNING: Docker Desktop is not running!
    echo.
    echo You have two options:
    echo 1. Start Docker Desktop and run this script again
    echo 2. Continue without Docker (manual server endpoints only)
    echo.
    choice /C 12 /M "Choose option"
    if errorlevel 2 goto :skip_docker
    if errorlevel 1 (
        echo.
        echo Please start Docker Desktop and press any key when ready...
        pause >nul
        docker ps >nul 2>&1
        if errorlevel 1 (
            echo ERROR: Docker still not available!
            pause
            exit /b 1
        )
    )
)
echo OK: Docker is available
echo.

REM Step 3: Build file server image (if Docker is available)
docker ps >nul 2>&1
if not errorlevel 1 (
    echo [3/6] Building file server Docker image...
    cd file-server
    if exist Dockerfile (
        docker build -t file-server:latest . >nul 2>&1
        if errorlevel 0 (
            echo OK: File server image built
        ) else (
            echo WARNING: Could not build file server image
        )
    ) else (
        echo WARNING: Dockerfile not found in file-server directory
    )
    cd ..
) else (
    echo [3/6] Skipping Docker image build (Docker not available)
)
echo.

:skip_docker

REM Step 4: Setup database
echo [4/6] Setting up database...
echo Attempting to create database schema...
echo.
echo Please enter your MySQL root password when prompted.
echo If you don't have a password, just press Enter.
echo.

mysql -u root -p -h 127.0.0.1 -P 3306 < database_schema.sql
if errorlevel 1 (
    echo.
    echo ERROR: Failed to create database schema!
    echo.
    echo Troubleshooting:
    echo 1. Make sure MySQL root password is correct
    echo 2. Try running manually: mysql -u root -p < database_schema.sql
    echo 3. Check if loadbalancer_db exists: mysql -u root -p -e "SHOW DATABASES;"
    echo.
    pause
    exit /b 1
)
echo OK: Database schema created
echo.

REM Step 5: Compile project
echo [5/6] Compiling project...
call mvn clean compile -DskipTests
if errorlevel 1 (
    echo ERROR: Compilation failed!
    pause
    exit /b 1
)
echo OK: Project compiled successfully
echo.

REM Step 6: Start file servers (if Docker is available)
docker ps >nul 2>&1
if not errorlevel 1 (
    echo [6/6] Starting file server containers...

    REM Stop and remove existing containers
    docker stop file-server-1 file-server-2 file-server-3 >nul 2>&1
    docker rm file-server-1 file-server-2 file-server-3 >nul 2>&1

    REM Start new containers
    docker run -d --name file-server-1 -p 8081:8080 file-server:latest >nul 2>&1
    docker run -d --name file-server-2 -p 8082:8080 file-server:latest >nul 2>&1
    docker run -d --name file-server-3 -p 8083:8080 file-server:latest >nul 2>&1

    REM Wait for containers to start
    timeout /t 3 /nobreak >nul

    REM Verify containers are running
    docker ps | find "file-server" >nul
    if errorlevel 0 (
        echo OK: File servers started successfully
        docker ps --filter "name=file-server" --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"
    ) else (
        echo WARNING: File servers may not have started correctly
    )
) else (
    echo [6/6] Skipping file server startup (Docker not available)
    echo.
    echo You can add servers manually using the Load Balancer UI:
    echo - http://localhost:8081
    echo - http://localhost:8082
    echo - http://localhost:8083
)
echo.

echo ============================================
echo Setup Complete!
echo ============================================
echo.
echo Next steps:
echo 1. Run the application: mvn javafx:run
echo 2. Login as admin/admin
echo 3. Navigate to Load Balancer tab
echo 4. Add servers (will auto-detect Docker containers if running)
echo.
echo Press any key to start the application...
pause >nul

REM Start the application
echo.
echo Starting Cloud Load Balancer...
echo.
call mvn javafx:run

pause
