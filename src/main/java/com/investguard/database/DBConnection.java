package com.investguard.database;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Database connection manager for InvestGuard application
 */
public class DBConnection {
    private static final Logger logger = LoggerFactory.getLogger(DBConnection.class);
    
    // Database configuration
    private static final String DB_URL = "jdbc:mysql://localhost:3306/investguard";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "password";
    
    // Connection pool configuration
    private static final String DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";
    
    static {
        try {
            Class.forName(DRIVER_CLASS);
            logger.info("MySQL JDBC Driver loaded successfully");
        } catch (ClassNotFoundException e) {
            logger.error("Failed to load MySQL JDBC Driver", e);
            throw new RuntimeException("Failed to load MySQL JDBC Driver", e);
        }
    }
    
    /**
     * Get database connection with automatic fallback to SQLite
     */
    public static Connection getConnection() throws SQLException {
        // Try MySQL first
        try {
            return getConnection(DB_URL, DB_USER, DB_PASSWORD);
        } catch (SQLException e) {
            logger.warn("MySQL connection failed, falling back to SQLite: {}", e.getMessage());
            // Fallback to SQLite
            return SQLiteConnection.getConnection();
        }
    }
    
    /**
     * Get database connection with custom configuration
     */
    public static Connection getConnection(String url, String username, String password) throws SQLException {
        Properties props = new Properties();
        props.setProperty("user", username);
        props.setProperty("password", password);
        props.setProperty("useSSL", "false");
        props.setProperty("allowPublicKeyRetrieval", "true");
        props.setProperty("serverTimezone", "UTC");
        props.setProperty("useUnicode", "true");
        props.setProperty("characterEncoding", "UTF-8");
        
        try {
            Connection connection = DriverManager.getConnection(url, props);
            logger.debug("Database connection established successfully");
            return connection;
        } catch (SQLException e) {
            logger.error("Failed to establish database connection", e);
            throw e;
        }
    }
    
    /**
     * Test database connectivity (tries MySQL first, then SQLite)
     */
    public static boolean testConnection() {
        // Try MySQL first
        try (Connection connection = getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            if (connection != null && !connection.isClosed()) {
                logger.info("MySQL connection test successful");
                return true;
            }
        } catch (SQLException e) {
            logger.debug("MySQL connection test failed: {}", e.getMessage());
        }
        
        // Try SQLite fallback
        try {
            boolean sqliteResult = SQLiteConnection.testConnection();
            if (sqliteResult) {
                logger.info("SQLite connection test successful");
            }
            return sqliteResult;
        } catch (Exception e) {
            logger.error("Both MySQL and SQLite connection tests failed", e);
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
                logger.debug("Database connection closed successfully");
            } catch (SQLException e) {
                logger.error("Error closing database connection", e);
            }
        }
    }
    
    /**
     * Get database URL for configuration
     */
    public static String getDbUrl() {
        return DB_URL;
    }
    
    /**
     * Get database user for configuration
     */
    public static String getDbUser() {
        return DB_USER;
    }
}