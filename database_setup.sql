-- InvestGuard Database Setup Script
-- This script creates the necessary database and tables for the InvestGuard application

-- Create database
CREATE DATABASE IF NOT EXISTS investguard;
USE investguard;

-- Create reports table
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

-- Create watchlist table
CREATE TABLE IF NOT EXISTS watchlist (
    id INT AUTO_INCREMENT PRIMARY KEY,
    app_name VARCHAR(255) NOT NULL UNIQUE,
    alert_status BOOLEAN DEFAULT TRUE,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_app_name (app_name),
    INDEX idx_alert_status (alert_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insert some sample data for testing (optional)
INSERT INTO reports (app_name, url, description, verdict, risk_score) VALUES
('SafeInvest Pro', 'https://safeinvest.com', 'SEBI registered mutual fund platform with proper disclosures', 'Safe', 15),
('QuickMoney App', 'https://bit.ly/quickmoney', 'Guaranteed 500% returns in 30 days! Join our Telegram group for insider tips.', 'Scam', 95),
('CryptoTrade Plus', 'https://cryptotradeplus.net', 'High-risk cryptocurrency trading platform with suspicious guarantees', 'Suspicious', 65);

INSERT INTO watchlist (app_name, alert_status) VALUES
('QuickMoney App', TRUE),
('FastCash Investment', TRUE),
('DoubleMoney Scheme', FALSE);

-- Create a view for report statistics
CREATE VIEW report_statistics AS
SELECT 
    COUNT(*) as total_reports,
    SUM(CASE WHEN verdict = 'Safe' THEN 1 ELSE 0 END) as safe_reports,
    SUM(CASE WHEN verdict = 'Suspicious' THEN 1 ELSE 0 END) as suspicious_reports,
    SUM(CASE WHEN verdict = 'Scam' THEN 1 ELSE 0 END) as scam_reports,
    AVG(risk_score) as average_risk_score
FROM reports;

-- Create a view for watchlist summary
CREATE VIEW watchlist_summary AS
SELECT 
    COUNT(*) as total_apps,
    SUM(CASE WHEN alert_status = TRUE THEN 1 ELSE 0 END) as active_alerts,
    SUM(CASE WHEN alert_status = FALSE THEN 1 ELSE 0 END) as inactive_alerts
FROM watchlist;

-- Show the created tables
SHOW TABLES;

-- Display table structures
DESCRIBE reports;
DESCRIBE watchlist;

-- Display sample data
SELECT 'Sample Reports:' as Info;
SELECT * FROM reports;

SELECT 'Sample Watchlist:' as Info;
SELECT * FROM watchlist;

SELECT 'Report Statistics:' as Info;
SELECT * FROM report_statistics;

SELECT 'Watchlist Summary:' as Info;
SELECT * FROM watchlist_summary;