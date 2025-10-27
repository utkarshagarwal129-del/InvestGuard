# Quick MySQL Setup for InvestGuard
# This script initializes MySQL and creates the database

Write-Host "================================" -ForegroundColor Green
Write-Host "InvestGuard Quick Database Setup" -ForegroundColor Green
Write-Host "================================" -ForegroundColor Green
Write-Host ""

$mysqlDir = "C:\Program Files\MySQL\MySQL Server 8.4"
$dataDir = "$mysqlDir\data"
$mysqldPath = "$mysqlDir\bin\mysqld.exe"
$mysqlPath = "$mysqlDir\bin\mysql.exe"

# Step 1: Initialize MySQL data directory if it doesn't exist
if (-not (Test-Path $dataDir)) {
    Write-Host "Initializing MySQL data directory..." -ForegroundColor Yellow
    try {
        & $mysqldPath --initialize-insecure --user=mysql --datadir=$dataDir
        Write-Host "MySQL data directory initialized." -ForegroundColor Green
    } catch {
        Write-Host "Failed to initialize MySQL data directory." -ForegroundColor Red
        Write-Host "Error: $_" -ForegroundColor Red
    }
}

# Step 2: Start MySQL server in background
Write-Host "Starting MySQL server..." -ForegroundColor Yellow

Start-Process -FilePath $mysqldPath -ArgumentList "--console" -WindowStyle Hidden | Out-Null

Start-Sleep -Seconds 5  # Wait for MySQL to start

# Step 3: Test connection
Write-Host "Testing MySQL connection..." -ForegroundColor Yellow

try {
    $testResult = & $mysqlPath -u root -e "SELECT 'MySQL is running!' as Status;" 2>&1
    if ($LASTEXITCODE -eq 0) {
        Write-Host "MySQL connection successful!" -ForegroundColor Green
        
        # Step 4: Create database
        Write-Host "Creating InvestGuard database..." -ForegroundColor Yellow
        
        # Create the database and tables directly
        $createCommands = @"
CREATE DATABASE IF NOT EXISTS investguard;
USE investguard;

CREATE TABLE IF NOT EXISTS reports (
    id INT AUTO_INCREMENT PRIMARY KEY,
    app_name VARCHAR(255) NOT NULL,
    url VARCHAR(500),
    description TEXT,
    verdict VARCHAR(50) NOT NULL,
    risk_score INT NOT NULL DEFAULT 0,
    report_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_app_name (app_name),
    INDEX idx_verdict (verdict),
    INDEX idx_risk_score (risk_score),
    INDEX idx_report_date (report_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS watchlist (
    id INT AUTO_INCREMENT PRIMARY KEY,
    app_name VARCHAR(255) NOT NULL UNIQUE,
    alert_status BOOLEAN DEFAULT TRUE,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_app_name (app_name),
    INDEX idx_alert_status (alert_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO reports (app_name, url, description, verdict, risk_score) VALUES
('SafeInvest Pro', 'https://safeinvest.com', 'SEBI registered mutual fund platform with proper disclosures', 'Safe', 15),
('QuickMoney App', 'https://bit.ly/quickmoney', 'Guaranteed 500% returns in 30 days! Join our Telegram group for insider tips.', 'Scam', 95),
('CryptoTrade Plus', 'https://cryptotradeplus.net', 'High-risk cryptocurrency trading platform with suspicious guarantees', 'Suspicious', 65);

INSERT INTO watchlist (app_name, alert_status) VALUES
('QuickMoney App', TRUE),
('FastCash Investment', TRUE),
('DoubleMoney Scheme', FALSE);

SELECT 'Database setup completed!' as Status;
"@
        
        $createCommands | & $mysqlPath -u root
        
        if ($LASTEXITCODE -eq 0) {
            Write-Host ""
            Write-Host "================================" -ForegroundColor Green
            Write-Host "SUCCESS: Database setup completed!" -ForegroundColor Green
            Write-Host "================================" -ForegroundColor Green
            Write-Host ""
            Write-Host "Database Details:" -ForegroundColor Cyan
            Write-Host "- Database Name: investguard" -ForegroundColor White
            Write-Host "- Host: localhost" -ForegroundColor White
            Write-Host "- Port: 3306" -ForegroundColor White
            Write-Host "- Username: root" -ForegroundColor White
            Write-Host "- Password: (none)" -ForegroundColor White
            Write-Host ""
            Write-Host "You can now run the InvestGuard application:" -ForegroundColor Green
            Write-Host "mvn exec:java -Dexec.mainClass=`"com.investguard.ui.MainFrame`"" -ForegroundColor Yellow
        } else {
            Write-Host "Database creation failed." -ForegroundColor Red
        }
        
    } else {
        Write-Host "MySQL connection failed." -ForegroundColor Red
        Write-Host "Error: $testResult" -ForegroundColor Red
    }
} catch {
    Write-Host "Error: $_" -ForegroundColor Red
}

Write-Host ""
Write-Host "Note: MySQL server is running in the background." -ForegroundColor Yellow
Write-Host "You can stop it by closing the MySQL process or restarting your computer." -ForegroundColor Yellow

Read-Host "Press Enter to continue..."