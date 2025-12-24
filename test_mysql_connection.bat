@echo off
echo ============================================
echo MySQL Connection Test
echo ============================================
echo.

echo Testing MySQL connection...
echo.

"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -pSidd@12345 -h localhost -P 3306 -e "USE loadbalancer_db; SELECT 'SUCCESS: MySQL connection works!' AS Status; SELECT COUNT(*) AS TableCount, 'tables in database' AS Description FROM information_schema.tables WHERE table_schema='loadbalancer_db'; SELECT endpoint, status FROM server_registry; SELECT config_key, config_value FROM load_balancer_config WHERE config_key='scheduling_algorithm';"

if errorlevel 1 (
    echo.
    echo ERROR: MySQL connection failed!
    pause
    exit /b 1
)

echo.
echo ============================================
echo MySQL is properly configured!
echo ============================================
echo.
echo Next steps:
echo 1. Run: mvn javafx:run
echo 2. Login as admin/admin
echo 3. Click "Load Balancer" tab
echo 4. Verify "Connected to MySQL database successfully" in console
echo.
pause
