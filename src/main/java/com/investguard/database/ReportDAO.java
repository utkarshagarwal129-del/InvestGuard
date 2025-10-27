package com.investguard.database;

import com.investguard.model.Report;
import com.investguard.model.Watchlist;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for managing Report and Watchlist entities
 */
public class ReportDAO {
    private static final Logger logger = LoggerFactory.getLogger(ReportDAO.class);

    // SQL Queries for Reports
    private static final String INSERT_REPORT = 
        "INSERT INTO reports (app_name, url, description, verdict, risk_score) VALUES (?, ?, ?, ?, ?)";
    
    private static final String SELECT_ALL_REPORTS = 
        "SELECT id, app_name, url, description, verdict, risk_score, report_date FROM reports ORDER BY report_date DESC";
    
    private static final String SELECT_REPORT_BY_ID = 
        "SELECT id, app_name, url, description, verdict, risk_score, report_date FROM reports WHERE id = ?";
    
    private static final String DELETE_REPORT = 
        "DELETE FROM reports WHERE id = ?";
    
    private static final String UPDATE_REPORT = 
        "UPDATE reports SET app_name = ?, url = ?, description = ?, verdict = ?, risk_score = ? WHERE id = ?";

    // SQL Queries for Watchlist
    private static final String INSERT_WATCHLIST = 
        "INSERT INTO watchlist (app_name, alert_status) VALUES (?, ?)";
    
    private static final String SELECT_ALL_WATCHLIST = 
        "SELECT id, app_name, alert_status FROM watchlist ORDER BY app_name";
    
    private static final String SELECT_WATCHLIST_BY_APP = 
        "SELECT id, app_name, alert_status FROM watchlist WHERE app_name = ?";
    
    private static final String DELETE_WATCHLIST_BY_APP = 
        "DELETE FROM watchlist WHERE app_name = ?";
    
    private static final String UPDATE_WATCHLIST_ALERT = 
        "UPDATE watchlist SET alert_status = ? WHERE id = ?";

    // Report CRUD Operations
    
    /**
     * Save a new report to the database
     */
    public boolean saveReport(Report report) {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_REPORT, Statement.RETURN_GENERATED_KEYS)) {
            
            statement.setString(1, report.getAppName());
            statement.setString(2, report.getUrl());
            statement.setString(3, report.getDescription());
            statement.setString(4, report.getVerdict());
            statement.setInt(5, report.getRiskScore());
            
            int rowsAffected = statement.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet generatedKeys = statement.getGeneratedKeys();
                if (generatedKeys.next()) {
                    report.setId(generatedKeys.getInt(1));
                }
                logger.info("Report saved successfully with ID: {}", report.getId());
                return true;
            }
            
        } catch (SQLException e) {
            logger.error("Error saving report", e);
        }
        return false;
    }
    
    /**
     * Retrieve all reports from the database
     */
    public List<Report> getAllReports() {
        List<Report> reports = new ArrayList<>();
        
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_ALL_REPORTS);
             ResultSet resultSet = statement.executeQuery()) {
            
            while (resultSet.next()) {
                Report report = mapResultSetToReport(resultSet);
                reports.add(report);
            }
            
            logger.info("Retrieved {} reports from database", reports.size());
            
        } catch (SQLException e) {
            logger.error("Error retrieving reports", e);
        }
        
        return reports;
    }
    
    /**
     * Retrieve a specific report by ID
     */
    public Report getReportById(int id) {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_REPORT_BY_ID)) {
            
            statement.setInt(1, id);
            ResultSet resultSet = statement.executeQuery();
            
            if (resultSet.next()) {
                return mapResultSetToReport(resultSet);
            }
            
        } catch (SQLException e) {
            logger.error("Error retrieving report by ID: {}", id, e);
        }
        
        return null;
    }
    
    /**
     * Update an existing report
     */
    public boolean updateReport(Report report) {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_REPORT)) {
            
            statement.setString(1, report.getAppName());
            statement.setString(2, report.getUrl());
            statement.setString(3, report.getDescription());
            statement.setString(4, report.getVerdict());
            statement.setInt(5, report.getRiskScore());
            statement.setInt(6, report.getId());
            
            int rowsAffected = statement.executeUpdate();
            
            if (rowsAffected > 0) {
                logger.info("Report updated successfully with ID: {}", report.getId());
                return true;
            }
            
        } catch (SQLException e) {
            logger.error("Error updating report", e);
        }
        
        return false;
    }
    
    /**
     * Delete a report by ID
     */
    public boolean deleteReport(int id) {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_REPORT)) {
            
            statement.setInt(1, id);
            int rowsAffected = statement.executeUpdate();
            
            if (rowsAffected > 0) {
                logger.info("Report deleted successfully with ID: {}", id);
                return true;
            }
            
        } catch (SQLException e) {
            logger.error("Error deleting report with ID: {}", id, e);
        }
        
        return false;
    }

    // Watchlist CRUD Operations
    
    /**
     * Add an app to watchlist
     */
    public boolean addToWatchlist(String appName) {
        // Check if app already exists in watchlist
        if (getWatchlistByApp(appName) != null) {
            logger.warn("App {} already exists in watchlist", appName);
            return false;
        }
        
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_WATCHLIST, Statement.RETURN_GENERATED_KEYS)) {
            
            statement.setString(1, appName);
            statement.setBoolean(2, true); // Default alert status to true
            
            int rowsAffected = statement.executeUpdate();
            
            if (rowsAffected > 0) {
                logger.info("App {} added to watchlist successfully", appName);
                return true;
            }
            
        } catch (SQLException e) {
            logger.error("Error adding app to watchlist: {}", appName, e);
        }
        
        return false;
    }
    
    /**
     * Get all watchlist entries
     */
    public List<Watchlist> getAllWatchlist() {
        List<Watchlist> watchlistEntries = new ArrayList<>();
        
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_ALL_WATCHLIST);
             ResultSet resultSet = statement.executeQuery()) {
            
            while (resultSet.next()) {
                Watchlist watchlist = mapResultSetToWatchlist(resultSet);
                watchlistEntries.add(watchlist);
            }
            
            logger.info("Retrieved {} watchlist entries from database", watchlistEntries.size());
            
        } catch (SQLException e) {
            logger.error("Error retrieving watchlist entries", e);
        }
        
        return watchlistEntries;
    }
    
    /**
     * Get watchlist entry by app name
     */
    public Watchlist getWatchlistByApp(String appName) {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_WATCHLIST_BY_APP)) {
            
            statement.setString(1, appName);
            ResultSet resultSet = statement.executeQuery();
            
            if (resultSet.next()) {
                return mapResultSetToWatchlist(resultSet);
            }
            
        } catch (SQLException e) {
            logger.error("Error retrieving watchlist entry for app: {}", appName, e);
        }
        
        return null;
    }
    
    /**
     * Remove app from watchlist
     */
    public boolean removeFromWatchlist(String appName) {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_WATCHLIST_BY_APP)) {
            
            statement.setString(1, appName);
            int rowsAffected = statement.executeUpdate();
            
            if (rowsAffected > 0) {
                logger.info("App {} removed from watchlist successfully", appName);
                return true;
            }
            
        } catch (SQLException e) {
            logger.error("Error removing app from watchlist: {}", appName, e);
        }
        
        return false;
    }
    
    /**
     * Update alert status for watchlist entry
     */
    public boolean updateWatchlistAlert(int id, boolean alertStatus) {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_WATCHLIST_ALERT)) {
            
            statement.setBoolean(1, alertStatus);
            statement.setInt(2, id);
            
            int rowsAffected = statement.executeUpdate();
            
            if (rowsAffected > 0) {
                logger.info("Watchlist alert status updated for ID: {}", id);
                return true;
            }
            
        } catch (SQLException e) {
            logger.error("Error updating watchlist alert status for ID: {}", id, e);
        }
        
        return false;
    }

    // Helper methods
    
    /**
     * Map ResultSet to Report object
     */
    private Report mapResultSetToReport(ResultSet resultSet) throws SQLException {
        int id = resultSet.getInt("id");
        String appName = resultSet.getString("app_name");
        String url = resultSet.getString("url");
        String description = resultSet.getString("description");
        String verdict = resultSet.getString("verdict");
        int riskScore = resultSet.getInt("risk_score");
        
        Timestamp timestamp = resultSet.getTimestamp("report_date");
        LocalDateTime reportDate = timestamp != null ? timestamp.toLocalDateTime() : LocalDateTime.now();
        
        return new Report(id, appName, url, description, verdict, riskScore, reportDate);
    }
    
    /**
     * Map ResultSet to Watchlist object
     */
    private Watchlist mapResultSetToWatchlist(ResultSet resultSet) throws SQLException {
        int id = resultSet.getInt("id");
        String appName = resultSet.getString("app_name");
        boolean alertStatus = resultSet.getBoolean("alert_status");
        
        return new Watchlist(id, appName, alertStatus);
    }
}