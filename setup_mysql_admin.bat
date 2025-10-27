@echo off
echo ================================================
echo InvestGuard MySQL Setup (Administrator Required)
echo ================================================
echo.

REM Check if running as administrator
net session >nul 2>&1
if %errorLevel% == 0 (
    echo ✓ Running with administrator privileges
    echo.
) else (
    echo ERROR: This script must be run as Administrator
    echo.
    echo Please:
    echo 1. Right-click this file and select "Run as administrator"
    echo 2. Or open Command Prompt as Administrator and run this file
    echo.
    pause
    exit /b 1
)

echo Step 1: Initializing MySQL (first time setup)...
"C:\Program Files\MySQL\MySQL Server 8.4\bin\mysqld.exe" --initialize-insecure --console
if %errorLevel% == 0 (
    echo ✓ MySQL initialized successfully
) else (
    echo Note: MySQL may already be initialized
)

echo.
echo Step 2: Installing MySQL as Windows Service...
"C:\Program Files\MySQL\MySQL Server 8.4\bin\mysqld.exe" --install MySQL
if %errorLevel% == 0 (
    echo ✓ MySQL service installed successfully
) else (
    echo Note: MySQL service may already be installed
)

echo.
echo Step 3: Starting MySQL Service...
net start MySQL
if %errorLevel% == 0 (
    echo ✓ MySQL service started successfully
    echo.
    echo Step 4: Creating InvestGuard Database...
    "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe" -u root -e "source database_setup.sql"
    if %errorLevel% == 0 (
        echo.
        echo ================================================
        echo ✓ MYSQL SETUP COMPLETED SUCCESSFULLY!
        echo ================================================
        echo.
        echo MySQL is now running and configured for InvestGuard
        echo Connection details:
        echo   Host: localhost:3306
        echo   Username: root
        echo   Password: (none)
        echo   Database: investguard
        echo.
        echo You can now run InvestGuard and it will use MySQL!
    ) else (
        echo Database creation had issues, but MySQL is running
    )
) else (
    echo Failed to start MySQL service
    echo You may need to start it manually or configure MySQL first
)

echo.
echo Setup complete!
pause