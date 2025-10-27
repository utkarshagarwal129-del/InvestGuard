package com.investguard.ui;

import com.investguard.backend.ScamAnalyzer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;

/**
 * Panel for displaying scam analysis results with color-coded verdicts
 */
public class ResultPanel extends JPanel {
    private static final Logger logger = LoggerFactory.getLogger(ResultPanel.class);
    
    // UI Components
    private JLabel verdictLabel;
    private JLabel riskScoreLabel;
    private JProgressBar riskProgressBar;
    private JTextArea analysisTextArea;
    private JScrollPane scrollPane;
    
    // Colors for different verdicts
    private static final Color SAFE_COLOR = new Color(0, 150, 0);      // Green
    private static final Color SUSPICIOUS_COLOR = new Color(255, 140, 0); // Orange
    private static final Color SCAM_COLOR = new Color(220, 20, 60);    // Red
    private static final Color DEFAULT_COLOR = Color.GRAY;
    
    public ResultPanel() {
        initializeComponents();
        setupLayout();
        setupDefaultState();
    }
    
    /**
     * Initialize UI components
     */
    private void initializeComponents() {
        // Verdict label
        verdictLabel = new JLabel("No Analysis Yet");
        verdictLabel.setFont(new Font("Arial", Font.BOLD, 18));
        verdictLabel.setHorizontalAlignment(SwingConstants.CENTER);
        verdictLabel.setOpaque(true);
        verdictLabel.setBackground(DEFAULT_COLOR);
        verdictLabel.setForeground(Color.WHITE);
        verdictLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createRaisedBevelBorder(),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        
        // Risk score label
        riskScoreLabel = new JLabel("Risk Score: --/100");
        riskScoreLabel.setFont(new Font("Arial", Font.BOLD, 14));
        riskScoreLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        // Risk progress bar
        riskProgressBar = new JProgressBar(0, 100);
        riskProgressBar.setStringPainted(true);
        riskProgressBar.setString("Risk Level");
        riskProgressBar.setFont(new Font("Arial", Font.BOLD, 12));
        
        // Analysis text area
        analysisTextArea = new JTextArea(15, 50);
        analysisTextArea.setEditable(false);
        analysisTextArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        analysisTextArea.setBackground(new Color(248, 248, 248));
        analysisTextArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        analysisTextArea.setLineWrap(true);
        analysisTextArea.setWrapStyleWord(true);
        
        // Scroll pane for analysis
        scrollPane = new JScrollPane(analysisTextArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Detailed Analysis"));
    }
    
    /**
     * Setup layout
     */
    private void setupLayout() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Top panel for verdict and risk score
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.add(verdictLabel, BorderLayout.NORTH);
        
        // Risk score panel
        JPanel riskPanel = new JPanel(new BorderLayout(5, 5));
        riskPanel.add(riskScoreLabel, BorderLayout.NORTH);
        riskPanel.add(riskProgressBar, BorderLayout.CENTER);
        
        topPanel.add(riskPanel, BorderLayout.CENTER);
        
        // Add panels to main layout
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    /**
     * Setup default state
     */
    private void setupDefaultState() {
        displayResult(null);
    }
    
    /**
     * Display analysis result
     */
    public void displayResult(ScamAnalyzer.ScamAnalysisResult result) {
        if (result == null) {
            // Reset to default state
            verdictLabel.setText("No Analysis Yet");
            verdictLabel.setBackground(DEFAULT_COLOR);
            riskScoreLabel.setText("Risk Score: --/100");
            riskProgressBar.setValue(0);
            riskProgressBar.setForeground(DEFAULT_COLOR);
            analysisTextArea.setText("Enter app details and click 'Check Scam' to analyze potential risks.");
            return;
        }
        
        // Update verdict
        String verdict = result.getVerdict();
        String verdictIcon = getVerdictIcon(verdict);
        verdictLabel.setText(verdictIcon + " " + verdict);
        verdictLabel.setBackground(getVerdictColor(verdict));
        
        // Update risk score
        int riskScore = result.getRiskScore();
        riskScoreLabel.setText("Risk Score: " + riskScore + "/100");
        riskProgressBar.setValue(riskScore);
        riskProgressBar.setForeground(getRiskColor(riskScore));
        riskProgressBar.setString("Risk Level: " + getRiskLevel(riskScore));
        
        // Update analysis text
        analysisTextArea.setText(result.getAnalysis());
        analysisTextArea.setCaretPosition(0); // Scroll to top
        
        // Log the result
        logger.info("Displayed analysis result: {} (Score: {})", verdict, riskScore);
        
        // Repaint to ensure changes are visible
        repaint();
    }
    
    /**
     * Get color based on verdict
     */
    private Color getVerdictColor(String verdict) {
        switch (verdict) {
            case ScamAnalyzer.VERDICT_SAFE:
                return SAFE_COLOR;
            case ScamAnalyzer.VERDICT_SUSPICIOUS:
                return SUSPICIOUS_COLOR;
            case ScamAnalyzer.VERDICT_SCAM:
                return SCAM_COLOR;
            default:
                return DEFAULT_COLOR;
        }
    }
    
    /**
     * Get color based on risk score
     */
    private Color getRiskColor(int riskScore) {
        if (riskScore < 30) {
            return SAFE_COLOR;
        } else if (riskScore < 70) {
            return SUSPICIOUS_COLOR;
        } else {
            return SCAM_COLOR;
        }
    }
    
    /**
     * Get icon for verdict
     */
    private String getVerdictIcon(String verdict) {
        switch (verdict) {
            case ScamAnalyzer.VERDICT_SAFE:
                return "✅";
            case ScamAnalyzer.VERDICT_SUSPICIOUS:
                return "⚠️";
            case ScamAnalyzer.VERDICT_SCAM:
                return "❌";
            default:
                return "❓";
        }
    }
    
    /**
     * Get risk level description
     */
    private String getRiskLevel(int riskScore) {
        if (riskScore < 30) {
            return "Low";
        } else if (riskScore < 70) {
            return "Medium";
        } else {
            return "High";
        }
    }
    
    /**
     * Clear the results
     */
    public void clearResults() {
        displayResult(null);
    }
    
    /**
     * Show loading state
     */
    public void showLoading() {
        verdictLabel.setText("🔄 Analyzing...");
        verdictLabel.setBackground(Color.BLUE);
        riskScoreLabel.setText("Risk Score: Calculating...");
        riskProgressBar.setIndeterminate(true);
        analysisTextArea.setText("Please wait while we analyze the provided information...");
        repaint();
    }
    
    /**
     * Show error state
     */
    public void showError(String errorMessage) {
        verdictLabel.setText("❌ Error");
        verdictLabel.setBackground(SCAM_COLOR);
        riskScoreLabel.setText("Risk Score: Error");
        riskProgressBar.setIndeterminate(false);
        riskProgressBar.setValue(0);
        analysisTextArea.setText("Error during analysis: " + errorMessage + "\n\nPlease try again or contact support if the problem persists.");
        repaint();
    }
}