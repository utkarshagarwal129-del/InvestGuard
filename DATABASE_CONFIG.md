# InvestGuard Database Configuration

This file contains the database configuration details for the InvestGuard application.

## Database Requirements

- MySQL 8.0 or higher
- Database name: `investguard`
- Default username: `root`
- Default password: `password`
- Port: `3306`
- Host: `localhost`

## Setup Instructions

1. **Install MySQL**
   - Download and install MySQL 8.0 or higher
   - Start the MySQL service
   - Set up root password as 'password' (or update DBConnection.java with your credentials)

2. **Create Database**
   - Run the `database_setup.sql` script to create the database and tables
   - You can execute this script using MySQL Workbench or command line:
   ```bash
   mysql -u root -p < database_setup.sql
   ```

3. **Verify Connection**
   - Use the "Test Database Connection" option in the InvestGuard application
   - Or test manually using MySQL command line:
   ```bash
   mysql -u root -p investguard
   ```

## Database Schema

### Tables

#### reports
- `id` (INT, AUTO_INCREMENT, PRIMARY KEY)
- `app_name` (VARCHAR(255), NOT NULL)
- `url` (VARCHAR(500))
- `description` (TEXT)
- `verdict` (VARCHAR(50), NOT NULL)
- `risk_score` (INT, NOT NULL, DEFAULT 0)
- `report_date` (TIMESTAMP, DEFAULT CURRENT_TIMESTAMP)

#### watchlist
- `id` (INT, AUTO_INCREMENT, PRIMARY KEY)
- `app_name` (VARCHAR(255), NOT NULL, UNIQUE)
- `alert_status` (BOOLEAN, DEFAULT TRUE)
- `created_date` (TIMESTAMP, DEFAULT CURRENT_TIMESTAMP)

### Indexes
- Reports table has indexes on app_name, verdict, risk_score, and report_date
- Watchlist table has indexes on app_name and alert_status

### Views
- `report_statistics`: Aggregated statistics about all reports
- `watchlist_summary`: Summary of watchlist entries

## Configuration Changes

If you need to change the database connection settings, update the following constants in `DBConnection.java`:

```java
private static final String DB_URL = "jdbc:mysql://localhost:3306/investguard";
private static final String DB_USER = "root";
private static final String DB_PASSWORD = "password";
```

## Troubleshooting

### Common Issues

1. **Connection Refused**
   - Ensure MySQL service is running
   - Check if port 3306 is available
   - Verify firewall settings

2. **Access Denied**
   - Check username and password
   - Ensure user has proper privileges
   - Grant privileges if needed:
   ```sql
   GRANT ALL PRIVILEGES ON investguard.* TO 'root'@'localhost';
   FLUSH PRIVILEGES;
   ```

3. **Database Not Found**
   - Run the `database_setup.sql` script
   - Ensure the database was created successfully

4. **SSL/TLS Issues**
   - The application is configured with `useSSL=false` for local development
   - For production, enable SSL and update connection properties

### MySQL Commands for Debugging

```sql
-- Check if database exists
SHOW DATABASES;

-- Use the database
USE investguard;

-- Check tables
SHOW TABLES;

-- Check table structure
DESCRIBE reports;
DESCRIBE watchlist;

-- Check data
SELECT COUNT(*) FROM reports;
SELECT COUNT(*) FROM watchlist;

-- View statistics
SELECT * FROM report_statistics;
SELECT * FROM watchlist_summary;
```