package com.investguard.backend;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Scam analyzer that processes input and determines verdict and risk score
 */
public class ScamAnalyzer {
    private static final Logger logger = LoggerFactory.getLogger(ScamAnalyzer.class);
    
    private final RiskCalculator riskCalculator;
    
    // Verdict constants
    public static final String VERDICT_SAFE = "Safe";
    public static final String VERDICT_SUSPICIOUS = "Suspicious";
    public static final String VERDICT_SCAM = "Scam";
    
    // Risk score thresholds
    private static final int SAFE_THRESHOLD = 30;
    private static final int SUSPICIOUS_THRESHOLD = 70;
    
    public ScamAnalyzer() {
        this.riskCalculator = new RiskCalculator();
    }
    
    /**
     * Analyze input and return scam analysis result
     */
    public ScamAnalysisResult analyzeScam(String appName, String url, String description) {
        logger.info("Starting scam analysis for app: {}", appName);
        
        // Validate inputs
        if (isEmptyOrNull(appName) && isEmptyOrNull(url) && isEmptyOrNull(description)) {
            logger.warn("All input fields are empty");
            return new ScamAnalysisResult(0, VERDICT_SAFE, "No input provided for analysis");
        }
        
        // Calculate risk score
        int riskScore = riskCalculator.calculateRiskScore(
            sanitizeInput(appName), 
            sanitizeInput(url), 
            sanitizeInput(description)
        );
        
        // Determine verdict based on risk score
        String verdict = determineVerdict(riskScore);
        
        // Generate detailed analysis
        String analysis = generateAnalysis(appName, url, description, riskScore, verdict);
        
        logger.info("Analysis completed - App: {}, Risk Score: {}, Verdict: {}", 
                   appName, riskScore, verdict);
        
        return new ScamAnalysisResult(riskScore, verdict, analysis);
    }
    
    /**
     * Determine verdict based on risk score
     */
    private String determineVerdict(int riskScore) {
        if (riskScore < SAFE_THRESHOLD) {
            return VERDICT_SAFE;
        } else if (riskScore < SUSPICIOUS_THRESHOLD) {
            return VERDICT_SUSPICIOUS;
        } else {
            return VERDICT_SCAM;
        }
    }
    
    /**
     * Generate detailed analysis explanation
     */
    private String generateAnalysis(String appName, String url, String description, int riskScore, String verdict) {
        StringBuilder analysis = new StringBuilder();
        
        analysis.append("Risk Assessment: ").append(riskScore).append("/100\n");
        analysis.append("Verdict: ").append(verdict).append("\n\n");
        
        // Add risk level explanation
        if (riskScore < SAFE_THRESHOLD) {
            analysis.append("✅ This appears to be relatively safe based on our analysis.\n");
            analysis.append("No major red flags detected in the provided information.\n");
        } else if (riskScore < SUSPICIOUS_THRESHOLD) {
            analysis.append("⚠️ This requires caution. Some suspicious indicators found.\n");
            analysis.append("Please verify the legitimacy before proceeding.\n");
        } else {
            analysis.append("❌ High risk detected! Strong indicators of potential scam.\n");
            analysis.append("We strongly recommend avoiding this investment.\n");
        }
        
        // Add detailed keyword analysis
        String detailedAnalysis = riskCalculator.getRiskAnalysis(appName, url, description);
        if (!detailedAnalysis.isEmpty()) {
            analysis.append("\nDetailed Analysis:\n").append(detailedAnalysis);
        }
        
        // Add general recommendations
        analysis.append("\nGeneral Recommendations:\n");
        analysis.append("• Always verify SEBI registration for investment advisors\n");
        analysis.append("• Be cautious of guaranteed returns promises\n");
        analysis.append("• Never share personal financial information on social media\n");
        analysis.append("• Consult certified financial planners for investment advice\n");
        
        return analysis.toString();
    }
    
    /**
     * Sanitize input to prevent issues
     */
    private String sanitizeInput(String input) {
        if (input == null) {
            return "";
        }
        return input.trim();
    }
    
    /**
     * Check if string is null or empty
     */
    private boolean isEmptyOrNull(String str) {
        return str == null || str.trim().isEmpty();
    }
    
    /**
     * Quick scam check - returns true if likely scam
     */
    public boolean isLikelyScam(String appName, String url, String description) {
        ScamAnalysisResult result = analyzeScam(appName, url, description);
        return VERDICT_SCAM.equals(result.getVerdict());
    }
    
    /**
     * Get risk score only
     */
    public int getRiskScore(String appName, String url, String description) {
        return riskCalculator.calculateRiskScore(
            sanitizeInput(appName), 
            sanitizeInput(url), 
            sanitizeInput(description)
        );
    }
    
    /**
     * Get verdict only
     */
    public String getVerdict(String appName, String url, String description) {
        int riskScore = getRiskScore(appName, url, description);
        return determineVerdict(riskScore);
    }
    
    /**
     * Result class for scam analysis
     */
    public static class ScamAnalysisResult {
        private final int riskScore;
        private final String verdict;
        private final String analysis;
        
        public ScamAnalysisResult(int riskScore, String verdict, String analysis) {
            this.riskScore = riskScore;
            this.verdict = verdict;
            this.analysis = analysis;
        }
        
        public int getRiskScore() {
            return riskScore;
        }
        
        public String getVerdict() {
            return verdict;
        }
        
        public String getAnalysis() {
            return analysis;
        }
        
        @Override
        public String toString() {
            return "ScamAnalysisResult{" +
                    "riskScore=" + riskScore +
                    ", verdict='" + verdict + '\'' +
                    ", analysis='" + analysis + '\'' +
                    '}';
        }
    }
}