# Simple MySQL Setup for InvestGuard

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "InvestGuard MySQL Setup" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

$mysqldPath = "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysqld.exe"
$mysqlPath = "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe"

# Check if MySQL exists
if (-not (Test-Path $mysqldPath)) {
    Write-Host "ERROR: MySQL not found!" -ForegroundColor Red
    exit 1
}

Write-Host "Found MySQL installation" -ForegroundColor Green

# Check admin privileges
$isAdmin = ([Security.Principal.WindowsPrincipal] [Security.Principal.WindowsIdentity]::GetCurrent()).IsInRole([Security.Principal.WindowsBuiltInRole] "Administrator")

if (-not $isAdmin) {
    Write-Host ""
    Write-Host "This script needs Administrator privileges." -ForegroundColor Yellow
    Write-Host "Please:"
    Write-Host "1. Right-click PowerShell and 'Run as Administrator'"
    Write-Host "2. Navigate to this folder and run the script again"
    Write-Host ""
    Write-Host "Or try the manual method below..."
    Write-Host ""
}

Write-Host ""
Write-Host "MANUAL MYSQL SETUP STEPS:" -ForegroundColor Cyan
Write-Host "=========================="

Write-Host ""
Write-Host "Method 1 - Quick Start (Run in Administrator PowerShell):" -ForegroundColor Yellow
Write-Host '1. & "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysqld.exe" --initialize-insecure' -ForegroundColor White
Write-Host '2. & "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysqld.exe" --install' -ForegroundColor White  
Write-Host "3. Start-Service MySQL" -ForegroundColor White
Write-Host ""

Write-Host "Method 2 - Direct Start:" -ForegroundColor Yellow
Write-Host "1. Open Command Prompt as Administrator" -ForegroundColor White
Write-Host '2. Run: "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysqld.exe" --console' -ForegroundColor White
Write-Host "3. Keep that window open (MySQL server running)" -ForegroundColor White
Write-Host "4. In NEW PowerShell window, run database setup" -ForegroundColor White
Write-Host ""

Write-Host "Method 3 - Test if MySQL is already running:" -ForegroundColor Yellow
Write-Host "Try connecting directly (if service is already running)" -ForegroundColor White

# Test if MySQL is already running
Write-Host ""
Write-Host "Testing MySQL connection..." -ForegroundColor Green

try {
    & $mysqlPath -u root -e "SELECT 'MySQL is running!' as Status;" 2>&1 | Out-Null
    if ($LASTEXITCODE -eq 0) {
        Write-Host ""
        Write-Host "SUCCESS: MySQL is already running!" -ForegroundColor Green
        Write-Host "Creating InvestGuard database..." -ForegroundColor Yellow
        
        $dbResult = & $mysqlPath -u root -e "source database_setup.sql" 2>&1
        if ($LASTEXITCODE -eq 0) {
            Write-Host ""
            Write-Host "DATABASE SETUP COMPLETE!" -ForegroundColor Green
            Write-Host "You can now run InvestGuard with MySQL support" -ForegroundColor Cyan
        } else {
            Write-Host "Database creation result:" -ForegroundColor Yellow
            Write-Host $dbResult
        }
    } else {
        Write-Host "MySQL is not running. Use one of the manual methods above." -ForegroundColor Yellow
    }
} catch {
    Write-Host "MySQL is not running. Use one of the manual methods above." -ForegroundColor Yellow
}

Write-Host ""
Read-Host "Press Enter to continue"