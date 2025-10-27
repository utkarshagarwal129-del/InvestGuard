package com.investguard.database;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Alternative database connection using SQLite for easy setup
 */
public class SQLiteConnection {
    private static final Logger logger = LoggerFactory.getLogger(SQLiteConnection.class);
    
    // SQLite database file path
    private static final String DB_FILE = "investguard.db";
    private static final String DB_URL = "jdbc:sqlite:" + DB_FILE;
    
    static {
        try {
            Class.forName("org.sqlite.JDBC");
            logger.info("SQLite JDBC Driver loaded successfully");
            initializeDatabase();
        } catch (ClassNotFoundException e) {
            logger.error("Failed to load SQLite JDBC Driver", e);
            throw new RuntimeException("Failed to load SQLite JDBC Driver", e);
        }
    }
    
    /**
     * Get SQLite database connection
     */
    public static Connection getConnection() throws SQLException {
        try {
            Connection connection = DriverManager.getConnection(DB_URL);
            logger.debug("SQLite database connection established successfully");
            return connection;
        } catch (SQLException e) {
            logger.error("Failed to establish SQLite database connection", e);
            throw e;
        }
    }
    
    /**
     * Initialize database with tables if they don't exist
     */
    private static void initializeDatabase() {
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            
            // Create reports table
            String createReportsTable = "CREATE TABLE IF NOT EXISTS reports (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "app_name TEXT NOT NULL, " +
                "url TEXT, " +
                "description TEXT, " +
                "verdict TEXT NOT NULL, " +
                "risk_score INTEGER NOT NULL DEFAULT 0, " +
                "report_date DATETIME DEFAULT CURRENT_TIMESTAMP" +
                ")";
            
            // Create watchlist table
            String createWatchlistTable = "CREATE TABLE IF NOT EXISTS watchlist (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "app_name TEXT NOT NULL UNIQUE, " +
                "alert_status BOOLEAN DEFAULT 1, " +
                "created_date DATETIME DEFAULT CURRENT_TIMESTAMP" +
                ")";
            
            statement.execute(createReportsTable);
            statement.execute(createWatchlistTable);
            
            // Insert sample data if tables are empty
            insertSampleData(statement);
            
            logger.info("SQLite database initialized successfully");
            
        } catch (SQLException e) {
            logger.error("Failed to initialize SQLite database", e);
        }
    }
    
    /**
     * Insert sample data for testing
     */
    private static void insertSampleData(Statement statement) throws SQLException {
        // Check if data already exists
        var resultSet = statement.executeQuery("SELECT COUNT(*) FROM reports");
        if (resultSet.next() && resultSet.getInt(1) == 0) {
            // Insert sample reports
            statement.execute("INSERT INTO reports (app_name, url, description, verdict, risk_score) VALUES " +
                "('SafeInvest Pro', 'https://safeinvest.com', 'SEBI registered mutual fund platform with proper disclosures', 'Safe', 15), " +
                "('QuickMoney App', 'https://bit.ly/quickmoney', 'Guaranteed 500% returns in 30 days! Join our Telegram group for insider tips.', 'Scam', 95), " +
                "('CryptoTrade Plus', 'https://cryptotradeplus.net', 'High-risk cryptocurrency trading platform with suspicious guarantees', 'Suspicious', 65)");
            
            // Insert sample watchlist
            statement.execute("INSERT INTO watchlist (app_name, alert_status) VALUES " +
                "('QuickMoney App', 1), " +
                "('FastCash Investment', 1), " +
                "('DoubleMoney Scheme', 0)");
            
            logger.info("Sample data inserted into SQLite database");
        }
    }
    
    /**
     * Test database connectivity
     */
    public static boolean testConnection() {
        try (Connection connection = getConnection()) {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            logger.error("SQLite database connection test failed", e);
            return false;
        }
    }
    
    /**
     * Close database connection safely
     */
    public static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
                logger.debug("SQLite database connection closed successfully");
            } catch (SQLException e) {
                logger.error("Error closing SQLite database connection", e);
            }
        }
    }
    
    /**
     * Get database URL for configuration
     */
    public static String getDbUrl() {
        return DB_URL;
    }
}