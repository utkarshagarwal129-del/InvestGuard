package com.investguard.ui;

import com.investguard.backend.ReportManager;
import com.investguard.backend.ScamAnalyzer;
import com.investguard.backend.WatchlistManager;
import com.investguard.model.Report;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Form panel for entering scam report details
 */
public class ReportForm extends JPanel {
    private static final Logger logger = LoggerFactory.getLogger(ReportForm.class);
    
    // UI Components
    private JTextField appNameField;
    private JTextField urlField;
    private JTextArea descriptionArea;
    private JButton checkScamButton;
    private JButton addToWatchlistButton;
    private JButton saveReportButton;
    private JButton clearFormButton;
    
    // Backend services
    private final ReportManager reportManager;
    private final WatchlistManager watchlistManager;
    private final ScamAnalyzer scamAnalyzer;
    
    // Reference to result panel for displaying results
    private ResultPanel resultPanel;
    
    // Current analysis result
    private ScamAnalyzer.ScamAnalysisResult currentResult;
    
    public ReportForm() {
        this.reportManager = new ReportManager();
        this.watchlistManager = new WatchlistManager();
        this.scamAnalyzer = new ScamAnalyzer();
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
    }
    
    /**
     * Set reference to result panel
     */
    public void setResultPanel(ResultPanel resultPanel) {
        this.resultPanel = resultPanel;
    }
    
    /**
     * Initialize UI components
     */
    private void initializeComponents() {
        // App name field
        appNameField = new JTextField(30);
        appNameField.setFont(new Font("Arial", Font.PLAIN, 12));
        
        // URL field
        urlField = new JTextField(30);
        urlField.setFont(new Font("Arial", Font.PLAIN, 12));
        
        // Description area
        descriptionArea = new JTextArea(6, 30);
        descriptionArea.setFont(new Font("Arial", Font.PLAIN, 12));
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLoweredBevelBorder(),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        
        // Buttons
        checkScamButton = new JButton("🔍 Check Scam");
        checkScamButton.setFont(new Font("Arial", Font.BOLD, 12));
        checkScamButton.setBackground(new Color(70, 130, 180));
        checkScamButton.setForeground(Color.WHITE);
        checkScamButton.setPreferredSize(new Dimension(150, 35));
        
        addToWatchlistButton = new JButton("👁️ Add to Watchlist");
        addToWatchlistButton.setFont(new Font("Arial", Font.BOLD, 12));
        addToWatchlistButton.setBackground(new Color(255, 140, 0));
        addToWatchlistButton.setForeground(Color.WHITE);
        addToWatchlistButton.setPreferredSize(new Dimension(150, 35));
        addToWatchlistButton.setEnabled(false); // Disabled until app name is entered
        
        saveReportButton = new JButton("💾 Save Report");
        saveReportButton.setFont(new Font("Arial", Font.BOLD, 12));
        saveReportButton.setBackground(new Color(34, 139, 34));
        saveReportButton.setForeground(Color.WHITE);
        saveReportButton.setPreferredSize(new Dimension(150, 35));
        saveReportButton.setEnabled(false); // Disabled until analysis is done
        
        clearFormButton = new JButton("🗑️ Clear Form");
        clearFormButton.setFont(new Font("Arial", Font.BOLD, 12));
        clearFormButton.setBackground(new Color(128, 128, 128));
        clearFormButton.setForeground(Color.WHITE);
        clearFormButton.setPreferredSize(new Dimension(150, 35));
    }
    
    /**
     * Setup layout
     */
    private void setupLayout() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createTitledBorder("Enter Investment Details"));
        
        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // App Name
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("App/Company Name:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        formPanel.add(appNameField, gbc);
        
        // URL
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        formPanel.add(new JLabel("Website/App URL:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        formPanel.add(urlField, gbc);
        
        // Description
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formPanel.add(new JLabel("Description/Message:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.BOTH; gbc.weightx = 1.0; gbc.weighty = 1.0;
        
        JScrollPane descScrollPane = new JScrollPane(descriptionArea);
        descScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        formPanel.add(descScrollPane, gbc);
        
        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.add(checkScamButton);
        buttonPanel.add(addToWatchlistButton);
        buttonPanel.add(saveReportButton);
        buttonPanel.add(clearFormButton);
        
        // Add to main panel
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    /**
     * Setup event handlers
     */
    private void setupEventHandlers() {
        // Check Scam button
        checkScamButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                performScamCheck();
            }
        });
        
        // Add to Watchlist button
        addToWatchlistButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addToWatchlist();
            }
        });
        
        // Save Report button
        saveReportButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveReport();
            }
        });
        
        // Clear Form button
        clearFormButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearForm();
            }
        });
        
        // Enable/disable buttons based on form state
        appNameField.addCaretListener(e -> updateButtonStates());
        urlField.addCaretListener(e -> updateButtonStates());
        descriptionArea.addCaretListener(e -> updateButtonStates());
    }
    
    /**
     * Perform scam check analysis
     */
    private void performScamCheck() {
        String appName = appNameField.getText().trim();
        String url = urlField.getText().trim();
        String description = descriptionArea.getText().trim();
        
        // Validate input
        if (appName.isEmpty() && url.isEmpty() && description.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter at least one field (App Name, URL, or Description) to analyze.", 
                "Input Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Show loading state
        if (resultPanel != null) {
            resultPanel.showLoading();
        }
        
        // Disable buttons during analysis
        setButtonsEnabled(false);
        
        // Perform analysis in background thread
        SwingWorker<ScamAnalyzer.ScamAnalysisResult, Void> worker = new SwingWorker<ScamAnalyzer.ScamAnalysisResult, Void>() {
            @Override
            protected ScamAnalyzer.ScamAnalysisResult doInBackground() throws Exception {
                return scamAnalyzer.analyzeScam(appName, url, description);
            }
            
            @Override
            protected void done() {
                try {
                    currentResult = get();
                    
                    // Display result
                    if (resultPanel != null) {
                        resultPanel.displayResult(currentResult);
                    }
                    
                    // Enable save button if analysis was successful
                    saveReportButton.setEnabled(true);
                    
                    logger.info("Scam analysis completed for app: {}", appName);
                    
                } catch (Exception ex) {
                    logger.error("Error during scam analysis", ex);
                    
                    if (resultPanel != null) {
                        resultPanel.showError("Analysis failed: " + ex.getMessage());
                    }
                    
                    JOptionPane.showMessageDialog(ReportForm.this, 
                        "Analysis failed: " + ex.getMessage(), 
                        "Analysis Error", JOptionPane.ERROR_MESSAGE);
                } finally {
                    // Re-enable buttons
                    setButtonsEnabled(true);
                    updateButtonStates();
                }
            }
        };
        
        worker.execute();
    }
    
    /**
     * Add app to watchlist
     */
    private void addToWatchlist() {
        String appName = appNameField.getText().trim();
        
        if (appName.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter an app name to add to watchlist.", 
                "App Name Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Check if already in watchlist
        if (watchlistManager.isInWatchlist(appName)) {
            JOptionPane.showMessageDialog(this, 
                "'" + appName + "' is already in the watchlist.", 
                "Already in Watchlist", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // Add to watchlist
        boolean added = watchlistManager.addToWatchlist(appName);
        
        if (added) {
            JOptionPane.showMessageDialog(this, 
                "'" + appName + "' has been added to the watchlist.", 
                "Added to Watchlist", JOptionPane.INFORMATION_MESSAGE);
            logger.info("App added to watchlist: {}", appName);
        } else {
            JOptionPane.showMessageDialog(this, 
                "Failed to add '" + appName + "' to the watchlist.", 
                "Watchlist Error", JOptionPane.ERROR_MESSAGE);
            logger.error("Failed to add app to watchlist: {}", appName);
        }
    }
    
    /**
     * Save analysis report
     */
    private void saveReport() {
        if (currentResult == null) {
            JOptionPane.showMessageDialog(this, 
                "Please perform a scam check first before saving the report.", 
                "No Analysis Available", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String appName = appNameField.getText().trim();
        String url = urlField.getText().trim();
        String description = descriptionArea.getText().trim();
        
        // Create and save report
        Report report = reportManager.createReport(appName, url, description);
        
        if (report != null) {
            JOptionPane.showMessageDialog(this, 
                "Report saved successfully with ID: " + report.getId(), 
                "Report Saved", JOptionPane.INFORMATION_MESSAGE);
            logger.info("Report saved successfully: {}", report.getId());
            
            // Clear form after successful save
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, 
                "Failed to save the report. Please try again.", 
                "Save Error", JOptionPane.ERROR_MESSAGE);
            logger.error("Failed to save report");
        }
    }
    
    /**
     * Clear the form
     */
    private void clearForm() {
        appNameField.setText("");
        urlField.setText("");
        descriptionArea.setText("");
        currentResult = null;
        
        if (resultPanel != null) {
            resultPanel.clearResults();
        }
        
        updateButtonStates();
        logger.info("Form cleared");
    }
    
    /**
     * Update button states based on form content
     */
    private void updateButtonStates() {
        String appName = appNameField.getText().trim();
        String url = urlField.getText().trim();
        String description = descriptionArea.getText().trim();
        
        boolean hasContent = !appName.isEmpty() || !url.isEmpty() || !description.isEmpty();
        boolean hasAppName = !appName.isEmpty();
        
        checkScamButton.setEnabled(hasContent);
        addToWatchlistButton.setEnabled(hasAppName);
        // saveReportButton is enabled/disabled separately based on analysis completion
    }
    
    /**
     * Enable/disable all buttons
     */
    private void setButtonsEnabled(boolean enabled) {
        checkScamButton.setEnabled(enabled);
        addToWatchlistButton.setEnabled(enabled);
        saveReportButton.setEnabled(enabled);
        clearFormButton.setEnabled(enabled);
    }
    
    /**
     * Get current form data
     */
    public String getAppName() {
        return appNameField.getText().trim();
    }
    
    public String getUrl() {
        return urlField.getText().trim();
    }
    
    public String getDescription() {
        return descriptionArea.getText().trim();
    }
    
    /**
     * Set form data
     */
    public void setFormData(String appName, String url, String description) {
        appNameField.setText(appName != null ? appName : "");
        urlField.setText(url != null ? url : "");
        descriptionArea.setText(description != null ? description : "");
        updateButtonStates();
    }
}