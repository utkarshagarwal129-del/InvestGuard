package com.investguard.backend;

import com.investguard.database.ReportDAO;
import com.investguard.model.Watchlist;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Manager class for handling watchlist operations
 */
public class WatchlistManager {
    private static final Logger logger = LoggerFactory.getLogger(WatchlistManager.class);
    
    private final ReportDAO reportDAO;
    private final ScamAnalyzer scamAnalyzer;
    
    public WatchlistManager() {
        this.reportDAO = new ReportDAO();
        this.scamAnalyzer = new ScamAnalyzer();
    }
    
    /**
     * Add an app to the watchlist
     */
    public boolean addToWatchlist(String appName) {
        logger.info("Adding app to watchlist: {}", appName);
        
        if (appName == null || appName.trim().isEmpty()) {
            logger.warn("Cannot add empty app name to watchlist");
            return false;
        }
        
        try {
            // Check if app already exists in watchlist
            if (isInWatchlist(appName)) {
                logger.warn("App {} is already in watchlist", appName);
                return false;
            }
            
            boolean added = reportDAO.addToWatchlist(appName.trim());
            
            if (added) {
                logger.info("App {} successfully added to watchlist", appName);
                
                // Optionally perform quick analysis and log if suspicious
                int riskScore = scamAnalyzer.getRiskScore(appName, "", "");
                if (riskScore > 70) {
                    logger.warn("HIGH RISK app added to watchlist: {} (Risk Score: {})", appName, riskScore);
                }
            } else {
                logger.error("Failed to add app {} to watchlist", appName);
            }
            
            return added;
            
        } catch (Exception e) {
            logger.error("Error adding app {} to watchlist", appName, e);
            return false;
        }
    }
    
    /**
     * Remove an app from the watchlist
     */
    public boolean removeFromWatchlist(String appName) {
        logger.info("Removing app from watchlist: {}", appName);
        
        if (appName == null || appName.trim().isEmpty()) {
            logger.warn("Cannot remove empty app name from watchlist");
            return false;
        }
        
        try {
            boolean removed = reportDAO.removeFromWatchlist(appName.trim());
            
            if (removed) {
                logger.info("App {} successfully removed from watchlist", appName);
            } else {
                logger.warn("App {} was not found in watchlist or removal failed", appName);
            }
            
            return removed;
            
        } catch (Exception e) {
            logger.error("Error removing app {} from watchlist", appName, e);
            return false;
        }
    }
    
    /**
     * Get all apps in the watchlist
     */
    public List<Watchlist> getAllWatchlistEntries() {
        logger.info("Retrieving all watchlist entries");
        
        try {
            List<Watchlist> watchlistEntries = reportDAO.getAllWatchlist();
            logger.info("Retrieved {} watchlist entries", watchlistEntries.size());
            return watchlistEntries;
        } catch (Exception e) {
            logger.error("Error retrieving watchlist entries", e);
            return List.of(); // Return empty list on error
        }
    }
    
    /**
     * Check if an app is in the watchlist
     */
    public boolean isInWatchlist(String appName) {
        if (appName == null || appName.trim().isEmpty()) {
            return false;
        }
        
        try {
            Watchlist entry = reportDAO.getWatchlistByApp(appName.trim());
            return entry != null;
        } catch (Exception e) {
            logger.error("Error checking if app {} is in watchlist", appName, e);
            return false;
        }
    }
    
    /**
     * Get a specific watchlist entry by app name
     */
    public Watchlist getWatchlistEntry(String appName) {
        logger.info("Retrieving watchlist entry for app: {}", appName);
        
        if (appName == null || appName.trim().isEmpty()) {
            logger.warn("Cannot retrieve watchlist entry for empty app name");
            return null;
        }
        
        try {
            Watchlist entry = reportDAO.getWatchlistByApp(appName.trim());
            
            if (entry != null) {
                logger.info("Watchlist entry found for app: {}", appName);
            } else {
                logger.info("No watchlist entry found for app: {}", appName);
            }
            
            return entry;
            
        } catch (Exception e) {
            logger.error("Error retrieving watchlist entry for app: {}", appName, e);
            return null;
        }
    }
    
    /**
     * Update alert status for a watchlist entry
     */
    public boolean updateAlertStatus(int watchlistId, boolean alertStatus) {
        logger.info("Updating alert status for watchlist ID {} to {}", watchlistId, alertStatus);
        
        try {
            boolean updated = reportDAO.updateWatchlistAlert(watchlistId, alertStatus);
            
            if (updated) {
                logger.info("Alert status updated successfully for watchlist ID: {}", watchlistId);
            } else {
                logger.error("Failed to update alert status for watchlist ID: {}", watchlistId);
            }
            
            return updated;
            
        } catch (Exception e) {
            logger.error("Error updating alert status for watchlist ID: {}", watchlistId, e);
            return false;
        }
    }
    
    /**
     * Get apps with active alerts
     */
    public List<Watchlist> getActiveAlerts() {
        logger.info("Retrieving apps with active alerts");
        
        try {
            List<Watchlist> allEntries = getAllWatchlistEntries();
            List<Watchlist> activeAlerts = allEntries.stream()
                    .filter(Watchlist::isAlertStatus)
                    .toList();
            
            logger.info("Found {} apps with active alerts", activeAlerts.size());
            return activeAlerts;
            
        } catch (Exception e) {
            logger.error("Error retrieving active alerts", e);
            return List.of();
        }
    }
    
    /**
     * Perform risk analysis on all watchlist apps
     */
    public WatchlistRiskSummary analyzeWatchlistRisks() {
        logger.info("Performing risk analysis on watchlist apps");
        
        try {
            List<Watchlist> allEntries = getAllWatchlistEntries();
            
            int totalApps = allEntries.size();
            int highRiskApps = 0;
            int mediumRiskApps = 0;
            int lowRiskApps = 0;
            
            for (Watchlist entry : allEntries) {
                int riskScore = scamAnalyzer.getRiskScore(entry.getAppName(), "", "");
                
                if (riskScore >= 70) {
                    highRiskApps++;
                } else if (riskScore >= 30) {
                    mediumRiskApps++;
                } else {
                    lowRiskApps++;
                }
            }
            
            WatchlistRiskSummary summary = new WatchlistRiskSummary(
                totalApps, highRiskApps, mediumRiskApps, lowRiskApps
            );
            
            logger.info("Watchlist risk analysis completed: {}", summary);
            return summary;
            
        } catch (Exception e) {
            logger.error("Error analyzing watchlist risks", e);
            return new WatchlistRiskSummary(0, 0, 0, 0);
        }
    }
    
    /**
     * Clear all watchlist entries
     */
    public boolean clearWatchlist() {
        logger.info("Clearing all watchlist entries");
        
        try {
            List<Watchlist> allEntries = getAllWatchlistEntries();
            boolean allRemoved = true;
            
            for (Watchlist entry : allEntries) {
                boolean removed = removeFromWatchlist(entry.getAppName());
                if (!removed) {
                    allRemoved = false;
                }
            }
            
            if (allRemoved) {
                logger.info("All watchlist entries cleared successfully");
            } else {
                logger.warn("Some watchlist entries could not be removed");
            }
            
            return allRemoved;
            
        } catch (Exception e) {
            logger.error("Error clearing watchlist", e);
            return false;
        }
    }
    
    /**
     * Risk summary class for watchlist
     */
    public static class WatchlistRiskSummary {
        private final int totalApps;
        private final int highRiskApps;
        private final int mediumRiskApps;
        private final int lowRiskApps;
        
        public WatchlistRiskSummary(int totalApps, int highRiskApps, int mediumRiskApps, int lowRiskApps) {
            this.totalApps = totalApps;
            this.highRiskApps = highRiskApps;
            this.mediumRiskApps = mediumRiskApps;
            this.lowRiskApps = lowRiskApps;
        }
        
        // Getters
        public int getTotalApps() { return totalApps; }
        public int getHighRiskApps() { return highRiskApps; }
        public int getMediumRiskApps() { return mediumRiskApps; }
        public int getLowRiskApps() { return lowRiskApps; }
        
        @Override
        public String toString() {
            return String.format(
                "WatchlistRiskSummary{total=%d, high=%d, medium=%d, low=%d}",
                totalApps, highRiskApps, mediumRiskApps, lowRiskApps
            );
        }
    }
}