@echo off
REM Quick MySQL Setup - Use this if you know your MySQL password

echo ============================================
echo Quick MySQL Database Setup
echo ============================================
echo.
echo This script will:
echo 1. Create the loadbalancer_db database
echo 2. Create all required tables
echo 3. Insert sample data
echo.

set /p MYSQL_PASSWORD="Enter MySQL root password (or press Enter if none): "

if "%MYSQL_PASSWORD%"=="" (
    echo.
    echo Attempting connection without password...
    mysql -u root -h 127.0.0.1 -P 3306 < database_schema.sql
) else (
    echo.
    echo Attempting connection with password...
    mysql -u root -p%MYSQL_PASSWORD% -h 127.0.0.1 -P 3306 < database_schema.sql
)

if errorlevel 1 (
    echo.
    echo ERROR: Failed to setup database!
    echo.
    echo Common issues:
    echo 1. Wrong password
    echo 2. MySQL not running (run: net start MySQL80)
    echo 3. Access denied (check MySQL user permissions)
    echo.
    echo Try running MySQL command line manually:
    echo    mysql -u root -p
    echo.
    pause
    exit /b 1
)

echo.
echo ============================================
echo SUCCESS! Database setup complete!
echo ============================================
echo.
echo Verifying installation...

if "%MYSQL_PASSWORD%"=="" (
    mysql -u root -h 127.0.0.1 -P 3306 -e "USE loadbalancer_db; SHOW TABLES;"
) else (
    mysql -u root -p%MYSQL_PASSWORD% -h 127.0.0.1 -P 3306 -e "USE loadbalancer_db; SHOW TABLES;"
)

echo.
echo Database tables created successfully!
echo.
echo Next: Update your Java code with the MySQL password
echo   File 1: LoadBalancerController.java (line 52)
echo   File 2: ServerDAO.java (line 40)
echo   Change: MYSQL_PASSWORD = "%MYSQL_PASSWORD%"
echo.
pause
