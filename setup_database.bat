@echo off
echo ================================
echo InvestGuard Database Setup Script
echo ================================
echo.

echo Step 1: Starting MySQL Service...
echo Note: You may need to run this as Administrator

REM Try different possible service names
net start mysql
if %errorlevel% neq 0 (
    net start mysql84
)
if %errorlevel% neq 0 (
    net start "MySQL84"
)
if %errorlevel% neq 0 (
    echo.
    echo MySQL service could not be started automatically.
    echo Please follow the manual setup instructions below:
    echo.
    echo 1. Open Command Prompt as Administrator
    echo 2. Navigate to: "C:\Program Files\MySQL\MySQL Server 8.4\bin"
    echo 3. Run: mysqld --install
    echo 4. Run: net start mysql
    echo.
    pause
    goto :configure
)

:configure
echo.
echo Step 2: Configuring MySQL...
echo.

REM Set the MySQL path
set MYSQL_PATH="C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe"

echo Testing MySQL connection...
%MYSQL_PATH% -u root -e "SELECT 'MySQL is running!' as Status;"

if %errorlevel% neq 0 (
    echo.
    echo MySQL requires initial setup. Please follow these steps:
    echo.
    echo 1. Open MySQL Workbench (should be installed)
    echo 2. Create a new connection with these settings:
    echo    - Connection Name: InvestGuard
    echo    - Hostname: localhost
    echo    - Port: 3306
    echo    - Username: root
    echo    - Password: password (or set your own)
    echo.
    echo 3. After connecting, run the database_setup.sql script
    echo.
    pause
    goto :manual_setup
)

:create_database
echo.
echo Step 3: Creating InvestGuard Database...
echo.

%MYSQL_PATH% -u root -p -e "source database_setup.sql"

if %errorlevel% equ 0 (
    echo.
    echo ================================
    echo Database setup completed successfully!
    echo ================================
    echo.
    echo You can now run the InvestGuard application:
    echo mvn exec:java -Dexec.mainClass="com.investguard.ui.MainFrame"
    echo.
) else (
    echo.
    echo Database setup failed. Please check the error messages above.
    echo You may need to set a root password first.
    echo.
)

goto :end

:manual_setup
echo.
echo ================================
echo Manual Setup Instructions
echo ================================
echo.
echo Since automatic setup failed, please follow these manual steps:
echo.
echo 1. Open Command Prompt as Administrator
echo 2. Run: cd "C:\Program Files\MySQL\MySQL Server 8.4\bin"
echo 3. Run: mysqld --install
echo 4. Run: net start mysql
echo 5. Run: mysql -u root
echo 6. Set root password: ALTER USER 'root'@'localhost' IDENTIFIED BY 'password';
echo 7. Exit MySQL and run this script again
echo.

:end
echo.
echo For troubleshooting, see DATABASE_CONFIG.md
pause