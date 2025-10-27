package com.investguard.backend;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Risk calculator for determining scam risk scores
 */
public class RiskCalculator {
    private static final Logger logger = LoggerFactory.getLogger(RiskCalculator.class);
    
    // High-risk keywords that significantly increase risk score
    private static final Set<String> HIGH_RISK_KEYWORDS = new HashSet<>(Arrays.asList(
        "guaranteed profit", "guaranteed returns", "double your money", "triple your investment",
        "quick money", "easy money", "get rich quick", "instant profit", "huge returns",
        "join telegram", "whatsapp group", "limited time offer", "act now", "urgent",
        "secret method", "insider information", "exclusive opportunity", "risk-free",
        "no loss", "100% success", "millionaire overnight", "financial freedom"
    ));
    
    // Medium-risk keywords that moderately increase risk score
    private static final Set<String> MEDIUM_RISK_KEYWORDS = new HashSet<>(Arrays.asList(
        "investment scheme", "trading tips", "stock tips", "forex trading", "crypto trading",
        "binary options", "high returns", "passive income", "work from home",
        "make money online", "investment opportunity", "financial advisor",
        "portfolio management", "wealth creation", "market analysis"
    ));
    
    // Suspicious URL patterns
    private static final Set<String> SUSPICIOUS_URL_PATTERNS = new HashSet<>(Arrays.asList(
        "bit.ly", "tinyurl", "t.me", "wa.me", "telegram.me", "whatsapp.com",
        "blogspot", "wordpress", "github.io", "herokuapp", "000webhostapp"
    ));
    
    // Legitimate keywords that reduce risk score
    private static final Set<String> LEGITIMATE_KEYWORDS = new HashSet<>(Arrays.asList(
        "sebi approved", "sebi registered", "rbi approved", "rbi licensed",
        "mutual fund", "systematic investment", "long term investment",
        "diversified portfolio", "risk disclosure", "terms and conditions",
        "regulatory compliance", "licensed broker", "certified financial planner"
    ));
    
    // Financial regulatory terms
    private static final Set<String> REGULATORY_TERMS = new HashSet<>(Arrays.asList(
        "sebi", "rbi", "irdai", "amfi", "nse", "bse", "mcx", "ncdex",
        "securities", "commodity exchange", "insurance regulatory"
    ));

    /**
     * Calculate risk score based on input text and URL
     */
    public int calculateRiskScore(String appName, String url, String description) {
        int riskScore = 0;
        
        // Combine all input text for analysis
        String combinedText = (appName + " " + url + " " + description).toLowerCase();
        
        logger.debug("Calculating risk score for combined text: {}", combinedText);
        
        // Check for high-risk keywords
        riskScore += checkHighRiskKeywords(combinedText);
        
        // Check for medium-risk keywords
        riskScore += checkMediumRiskKeywords(combinedText);
        
        // Check URL patterns
        if (url != null && !url.trim().isEmpty()) {
            riskScore += checkSuspiciousUrlPatterns(url.toLowerCase());
        }
        
        // Check for legitimate indicators (reduces score)
        riskScore -= checkLegitimateKeywords(combinedText);
        
        // Check for regulatory compliance mentions
        riskScore -= checkRegulatoryTerms(combinedText);
        
        // Additional risk factors
        riskScore += checkAdditionalRiskFactors(combinedText);
        
        // Ensure score is within valid range (0-100)
        riskScore = Math.max(0, Math.min(100, riskScore));
        
        logger.info("Calculated risk score: {} for app: {}", riskScore, appName);
        
        return riskScore;
    }
    
    /**
     * Check for high-risk keywords
     */
    private int checkHighRiskKeywords(String text) {
        int score = 0;
        
        for (String keyword : HIGH_RISK_KEYWORDS) {
            if (text.contains(keyword)) {
                score += 25; // High penalty for dangerous keywords
                logger.debug("High-risk keyword found: {}", keyword);
            }
        }
        
        return Math.min(score, 75); // Cap high-risk contribution
    }
    
    /**
     * Check for medium-risk keywords
     */
    private int checkMediumRiskKeywords(String text) {
        int score = 0;
        
        for (String keyword : MEDIUM_RISK_KEYWORDS) {
            if (text.contains(keyword)) {
                score += 10; // Medium penalty
                logger.debug("Medium-risk keyword found: {}", keyword);
            }
        }
        
        return Math.min(score, 40); // Cap medium-risk contribution
    }
    
    /**
     * Check for suspicious URL patterns
     */
    private int checkSuspiciousUrlPatterns(String url) {
        int score = 0;
        
        for (String pattern : SUSPICIOUS_URL_PATTERNS) {
            if (url.contains(pattern)) {
                score += 15; // Penalty for suspicious URLs
                logger.debug("Suspicious URL pattern found: {}", pattern);
            }
        }
        
        // Additional URL checks
        if (url.length() > 100) {
            score += 5; // Very long URLs can be suspicious
        }
        
        if (url.contains("bit.ly") || url.contains("tinyurl")) {
            score += 20; // Shortened URLs are more suspicious
        }
        
        return Math.min(score, 35); // Cap URL-based risk
    }
    
    /**
     * Check for legitimate keywords (reduces risk score)
     */
    private int checkLegitimateKeywords(String text) {
        int reduction = 0;
        
        for (String keyword : LEGITIMATE_KEYWORDS) {
            if (text.contains(keyword)) {
                reduction += 15; // Reward for legitimate indicators
                logger.debug("Legitimate keyword found: {}", keyword);
            }
        }
        
        return Math.min(reduction, 45); // Cap legitimate reduction
    }
    
    /**
     * Check for regulatory terms (reduces risk score)
     */
    private int checkRegulatoryTerms(String text) {
        int reduction = 0;
        
        for (String term : REGULATORY_TERMS) {
            if (text.contains(term)) {
                reduction += 10; // Reward for regulatory mentions
                logger.debug("Regulatory term found: {}", term);
            }
        }
        
        return Math.min(reduction, 30); // Cap regulatory reduction
    }
    
    /**
     * Check additional risk factors
     */
    private int checkAdditionalRiskFactors(String text) {
        int score = 0;
        
        // Check for excessive capital letters
        long upperCaseCount = text.chars().filter(Character::isUpperCase).count();
        if (upperCaseCount > text.length() * 0.3) {
            score += 10; // Penalty for excessive caps
            logger.debug("Excessive capital letters detected");
        }
        
        // Check for multiple exclamation marks
        if (text.contains("!!!") || text.contains("!!!")) {
            score += 10; // Penalty for excessive punctuation
            logger.debug("Excessive exclamation marks detected");
        }
        
        // Check for urgent language
        if (text.contains("hurry") || text.contains("limited time") || text.contains("expires soon")) {
            score += 15; // Penalty for urgency tactics
            logger.debug("Urgent language detected");
        }
        
        // Check for money-related numbers
        if (text.matches(".*\\d+%.*") && text.contains("return")) {
            score += 20; // Penalty for specific return percentages
            logger.debug("Specific return percentage detected");
        }
        
        return Math.min(score, 30); // Cap additional factors
    }
    
    /**
     * Get risk level description based on score
     */
    public String getRiskLevel(int riskScore) {
        if (riskScore < 30) {
            return "Low Risk";
        } else if (riskScore < 70) {
            return "Medium Risk";
        } else {
            return "High Risk";
        }
    }
    
    /**
     * Get detailed risk analysis
     */
    public String getRiskAnalysis(String appName, String url, String description) {
        StringBuilder analysis = new StringBuilder();
        String combinedText = (appName + " " + url + " " + description).toLowerCase();
        
        // Analyze high-risk factors
        boolean hasHighRisk = false;
        for (String keyword : HIGH_RISK_KEYWORDS) {
            if (combinedText.contains(keyword)) {
                if (!hasHighRisk) {
                    analysis.append("High-risk indicators found:\n");
                    hasHighRisk = true;
                }
                analysis.append("- Contains '").append(keyword).append("'\n");
            }
        }
        
        // Analyze legitimate factors
        boolean hasLegitimate = false;
        for (String keyword : LEGITIMATE_KEYWORDS) {
            if (combinedText.contains(keyword)) {
                if (!hasLegitimate) {
                    analysis.append("Legitimate indicators found:\n");
                    hasLegitimate = true;
                }
                analysis.append("+ Contains '").append(keyword).append("'\n");
            }
        }
        
        return analysis.length() > 0 ? analysis.toString() : "No specific risk indicators identified.";
    }
}