package com.investguard.backend;

import com.investguard.database.ReportDAO;
import com.investguard.model.Report;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Manager class for handling scam reports
 */
public class ReportManager {
    private static final Logger logger = LoggerFactory.getLogger(ReportManager.class);
    
    private final ReportDAO reportDAO;
    private final ScamAnalyzer scamAnalyzer;
    
    public ReportManager() {
        this.reportDAO = new ReportDAO();
        this.scamAnalyzer = new ScamAnalyzer();
    }
    
    /**
     * Create and save a new report after analysis
     */
    public Report createReport(String appName, String url, String description) {
        logger.info("Creating new report for app: {}", appName);
        
        try {
            // Analyze the input for scam indicators
            ScamAnalyzer.ScamAnalysisResult analysisResult = 
                scamAnalyzer.analyzeScam(appName, url, description);
            
            // Create report object
            Report report = new Report(
                appName,
                url,
                description,
                analysisResult.getVerdict(),
                analysisResult.getRiskScore()
            );
            
            // Save to database
            boolean saved = reportDAO.saveReport(report);
            
            if (saved) {
                logger.info("Report created and saved successfully with ID: {}", report.getId());
                return report;
            } else {
                logger.error("Failed to save report to database");
                return null;
            }
            
        } catch (Exception e) {
            logger.error("Error creating report for app: {}", appName, e);
            return null;
        }
    }
    
    /**
     * Get all reports from database
     */
    public List<Report> getAllReports() {
        logger.info("Retrieving all reports");
        
        try {
            List<Report> reports = reportDAO.getAllReports();
            logger.info("Retrieved {} reports", reports.size());
            return reports;
        } catch (Exception e) {
            logger.error("Error retrieving reports", e);
            return List.of(); // Return empty list on error
        }
    }
    
    /**
     * Get a specific report by ID
     */
    public Report getReportById(int id) {
        logger.info("Retrieving report with ID: {}", id);
        
        try {
            Report report = reportDAO.getReportById(id);
            if (report != null) {
                logger.info("Report found with ID: {}", id);
            } else {
                logger.warn("No report found with ID: {}", id);
            }
            return report;
        } catch (Exception e) {
            logger.error("Error retrieving report with ID: {}", id, e);
            return null;
        }
    }
    
    /**
     * Update an existing report
     */
    public boolean updateReport(Report report) {
        logger.info("Updating report with ID: {}", report.getId());
        
        try {
            // Re-analyze if any content has changed
            ScamAnalyzer.ScamAnalysisResult analysisResult = 
                scamAnalyzer.analyzeScam(report.getAppName(), report.getUrl(), report.getDescription());
            
            // Update verdict and risk score based on new analysis
            report.setVerdict(analysisResult.getVerdict());
            report.setRiskScore(analysisResult.getRiskScore());
            
            boolean updated = reportDAO.updateReport(report);
            
            if (updated) {
                logger.info("Report updated successfully with ID: {}", report.getId());
            } else {
                logger.error("Failed to update report with ID: {}", report.getId());
            }
            
            return updated;
            
        } catch (Exception e) {
            logger.error("Error updating report with ID: {}", report.getId(), e);
            return false;
        }
    }
    
    /**
     * Delete a report by ID
     */
    public boolean deleteReport(int id) {
        logger.info("Deleting report with ID: {}", id);
        
        try {
            boolean deleted = reportDAO.deleteReport(id);
            
            if (deleted) {
                logger.info("Report deleted successfully with ID: {}", id);
            } else {
                logger.error("Failed to delete report with ID: {}", id);
            }
            
            return deleted;
            
        } catch (Exception e) {
            logger.error("Error deleting report with ID: {}", id, e);
            return false;
        }
    }
    
    /**
     * Analyze input without saving to database
     */
    public ScamAnalyzer.ScamAnalysisResult analyzeOnly(String appName, String url, String description) {
        logger.info("Performing analysis only for app: {}", appName);
        
        try {
            return scamAnalyzer.analyzeScam(appName, url, description);
        } catch (Exception e) {
            logger.error("Error during analysis for app: {}", appName, e);
            return new ScamAnalyzer.ScamAnalysisResult(0, "Error", "Analysis failed due to technical error");
        }
    }
    
    /**
     * Get statistics about reports
     */
    public ReportStatistics getReportStatistics() {
        logger.info("Generating report statistics");
        
        try {
            List<Report> allReports = getAllReports();
            
            int totalReports = allReports.size();
            int safeReports = 0;
            int suspiciousReports = 0;
            int scamReports = 0;
            int totalRiskScore = 0;
            
            for (Report report : allReports) {
                totalRiskScore += report.getRiskScore();
                
                switch (report.getVerdict()) {
                    case ScamAnalyzer.VERDICT_SAFE:
                        safeReports++;
                        break;
                    case ScamAnalyzer.VERDICT_SUSPICIOUS:
                        suspiciousReports++;
                        break;
                    case ScamAnalyzer.VERDICT_SCAM:
                        scamReports++;
                        break;
                }
            }
            
            double averageRiskScore = totalReports > 0 ? (double) totalRiskScore / totalReports : 0.0;
            
            ReportStatistics stats = new ReportStatistics(
                totalReports, safeReports, suspiciousReports, scamReports, averageRiskScore
            );
            
            logger.info("Generated statistics: {}", stats);
            return stats;
            
        } catch (Exception e) {
            logger.error("Error generating report statistics", e);
            return new ReportStatistics(0, 0, 0, 0, 0.0);
        }
    }
    
    /**
     * Statistics class for reports
     */
    public static class ReportStatistics {
        private final int totalReports;
        private final int safeReports;
        private final int suspiciousReports;
        private final int scamReports;
        private final double averageRiskScore;
        
        public ReportStatistics(int totalReports, int safeReports, int suspiciousReports, 
                               int scamReports, double averageRiskScore) {
            this.totalReports = totalReports;
            this.safeReports = safeReports;
            this.suspiciousReports = suspiciousReports;
            this.scamReports = scamReports;
            this.averageRiskScore = averageRiskScore;
        }
        
        // Getters
        public int getTotalReports() { return totalReports; }
        public int getSafeReports() { return safeReports; }
        public int getSuspiciousReports() { return suspiciousReports; }
        public int getScamReports() { return scamReports; }
        public double getAverageRiskScore() { return averageRiskScore; }
        
        @Override
        public String toString() {
            return String.format(
                "ReportStatistics{total=%d, safe=%d, suspicious=%d, scam=%d, avgRisk=%.1f}",
                totalReports, safeReports, suspiciousReports, scamReports, averageRiskScore
            );
        }
    }
}