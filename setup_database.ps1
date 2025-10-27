# InvestGuard Database Setup PowerShell Script
# Run this script as Administrator

Write-Host "================================" -ForegroundColor Cyan
Write-Host "InvestGuard Database Setup" -ForegroundColor Cyan
Write-Host "================================" -ForegroundColor Cyan
Write-Host ""

# Check if running as administrator
$isAdmin = ([Security.Principal.WindowsPrincipal] [Security.Principal.WindowsIdentity]::GetCurrent()).IsInRole([Security.Principal.WindowsBuiltInRole] "Administrator")

if (-not $isAdmin) {
    Write-Host "WARNING: This script should be run as Administrator for best results." -ForegroundColor Yellow
    Write-Host "Some operations may fail without administrator privileges." -ForegroundColor Yellow
    Write-Host ""
}

# Define MySQL paths
$mysqlPath = "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe"
$mysqldPath = "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysqld.exe"

# Check if MySQL is installed
if (-not (Test-Path $mysqlPath)) {
    Write-Host "ERROR: MySQL not found at expected location." -ForegroundColor Red
    Write-Host "Please ensure MySQL is installed correctly." -ForegroundColor Red
    exit 1
}

Write-Host "Step 1: Installing MySQL as Windows Service..." -ForegroundColor Green

try {
    # Try to install MySQL service
    if ($isAdmin) {
        & $mysqldPath --install 2>&1 | Out-Null
        if ($LASTEXITCODE -eq 0) {
            Write-Host "MySQL service installed successfully." -ForegroundColor Green
        } else {
            Write-Host "MySQL service may already be installed." -ForegroundColor Yellow
        }
    } else {
        Write-Host "Skipping service installation (requires administrator)." -ForegroundColor Yellow
    }
} catch {
    Write-Host "Service installation step skipped." -ForegroundColor Yellow
}

Write-Host ""
Write-Host "Step 2: Starting MySQL Service..." -ForegroundColor Green

# Try to start MySQL service
$serviceNames = @("mysql", "mysql84", "MySQL84", "MySQL")
$serviceStarted = $false

foreach ($serviceName in $serviceNames) {
    try {
        Start-Service -Name $serviceName -ErrorAction Stop
        Write-Host "MySQL service '$serviceName' started successfully." -ForegroundColor Green
        $serviceStarted = $true
        break
    } catch {
        # Continue to next service name
    }
}

if (-not $serviceStarted) {
    Write-Host "Could not start MySQL service automatically." -ForegroundColor Yellow
    Write-Host "You may need to start it manually or run initial MySQL setup." -ForegroundColor Yellow
}

Write-Host ""
Write-Host "Step 3: Testing MySQL Connection..." -ForegroundColor Green

# Test MySQL connection
try {
    & $mysqlPath -u root -e "SELECT 'Connection successful!' as Status;" 2>&1 | Out-Null
    if ($LASTEXITCODE -eq 0) {
        Write-Host "MySQL connection successful!" -ForegroundColor Green
        
        Write-Host ""
        Write-Host "Step 4: Creating InvestGuard Database..." -ForegroundColor Green
        
        # Create database
        $createDbResult = & $mysqlPath -u root -e "source database_setup.sql" 2>&1
        if ($LASTEXITCODE -eq 0) {
            Write-Host ""
            Write-Host "================================" -ForegroundColor Green
            Write-Host "Database setup completed successfully!" -ForegroundColor Green
            Write-Host "================================" -ForegroundColor Green
            Write-Host ""
            Write-Host "You can now run the InvestGuard application:" -ForegroundColor Cyan
            Write-Host "mvn exec:java -Dexec.mainClass=`"com.investguard.ui.MainFrame`"" -ForegroundColor White
            Write-Host ""
        } else {
            Write-Host "Database creation failed. Error:" -ForegroundColor Red
            Write-Host $createDbResult -ForegroundColor Red
        }
    } else {
        Write-Host "MySQL connection failed. This usually means:" -ForegroundColor Red
        Write-Host "1. MySQL service is not running" -ForegroundColor Yellow
        Write-Host "2. Root password needs to be set" -ForegroundColor Yellow
        Write-Host "3. Initial MySQL configuration is required" -ForegroundColor Yellow
        Write-Host ""
        Write-Host "Recommended next steps:" -ForegroundColor Cyan
        Write-Host "1. Open MySQL Workbench" -ForegroundColor White
        Write-Host "2. Create a new connection (localhost:3306, root user)" -ForegroundColor White
        Write-Host "3. Set root password to 'password'" -ForegroundColor White
        Write-Host "4. Run the database_setup.sql script" -ForegroundColor White
    }
} catch {
    Write-Host "Error testing MySQL connection: $_" -ForegroundColor Red
}

Write-Host ""
Write-Host "================================" -ForegroundColor Cyan
Write-Host "Manual Setup Alternative" -ForegroundColor Cyan
Write-Host "================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "If automatic setup failed, you can:" -ForegroundColor Yellow
Write-Host "1. Open MySQL Workbench (GUI application)" -ForegroundColor White
Write-Host "2. Create connection with:" -ForegroundColor White
Write-Host "   - Host: localhost" -ForegroundColor Gray
Write-Host "   - Port: 3306" -ForegroundColor Gray
Write-Host "   - Username: root" -ForegroundColor Gray
Write-Host "   - Password: password" -ForegroundColor Gray
Write-Host "3. Open and execute 'database_setup.sql'" -ForegroundColor White
Write-Host ""
Write-Host "For detailed instructions, see DATABASE_CONFIG.md" -ForegroundColor Cyan

Read-Host "Press Enter to continue..."

