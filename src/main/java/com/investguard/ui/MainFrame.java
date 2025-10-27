package com.investguard.ui;

import com.investguard.backend.ReportManager;
import com.investguard.backend.WatchlistManager;
import com.investguard.database.DBConnection;
import com.investguard.model.Report;
import com.investguard.model.Watchlist;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Main application window for InvestGuard
 */
public class MainFrame extends JFrame {
    private static final Logger logger = LoggerFactory.getLogger(MainFrame.class);
    
    // UI Components
    private JTabbedPane tabbedPane;
    private ReportForm reportForm;
    private ResultPanel resultPanel;
    private JTable reportsTable;
    private JTable watchlistTable;
    private DefaultTableModel reportsTableModel;
    private DefaultTableModel watchlistTableModel;
    
    // Backend services
    private final ReportManager reportManager;
    private final WatchlistManager watchlistManager;
    
    // Constants
    private static final String APP_TITLE = "InvestGuard - Protecting Investors from Online Financial Scams";
    private static final String VERSION = "v1.0.0";
    
    public MainFrame() {
        this.reportManager = new ReportManager();
        this.watchlistManager = new WatchlistManager();
        
        initializeFrame();
        initializeComponents();
        setupLayout();
        setupMenuBar();
        setupEventHandlers();
        checkDatabaseConnection();
        loadData();
        
        logger.info("InvestGuard application started successfully");
    }
    
    /**
     * Initialize the main frame
     */
    private void initializeFrame() {
        setTitle(APP_TITLE + " " + VERSION);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        
        // Set application icon (you can add an icon file if available)
        try {
            setIconImage(Toolkit.getDefaultToolkit().getImage("icon.png"));
        } catch (Exception e) {
            // Icon not found, continue without it
        }
    }
    
    /**
     * Initialize UI components
     */
    private void initializeComponents() {
        // Create tabbed pane
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 12));
        
        // Create main analysis components
        reportForm = new ReportForm();
        resultPanel = new ResultPanel();
        reportForm.setResultPanel(resultPanel);
        
        // Create tables
        createReportsTable();
        createWatchlistTable();
    }
    
    /**
     * Create reports table
     */
    private void createReportsTable() {
        String[] columnNames = {"ID", "App Name", "URL", "Verdict", "Risk Score", "Report Date"};
        reportsTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };
        
        reportsTable = new JTable(reportsTableModel);
        reportsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        reportsTable.setFont(new Font("Arial", Font.PLAIN, 11));
        reportsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        // Set column widths
        reportsTable.getColumnModel().getColumn(0).setPreferredWidth(50);  // ID
        reportsTable.getColumnModel().getColumn(1).setPreferredWidth(150); // App Name
        reportsTable.getColumnModel().getColumn(2).setPreferredWidth(200); // URL
        reportsTable.getColumnModel().getColumn(3).setPreferredWidth(100); // Verdict
        reportsTable.getColumnModel().getColumn(4).setPreferredWidth(80);  // Risk Score
        reportsTable.getColumnModel().getColumn(5).setPreferredWidth(150); // Date
        
        // Custom renderer for verdict column (color coding)
        reportsTable.getColumnModel().getColumn(3).setCellRenderer(new VerdictCellRenderer());
        reportsTable.getColumnModel().getColumn(4).setCellRenderer(new RiskScoreCellRenderer());
    }
    
    /**
     * Create watchlist table
     */
    private void createWatchlistTable() {
        String[] columnNames = {"ID", "App Name", "Alert Status"};
        watchlistTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };
        
        watchlistTable = new JTable(watchlistTableModel);
        watchlistTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        watchlistTable.setFont(new Font("Arial", Font.PLAIN, 11));
        watchlistTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        // Set column widths
        watchlistTable.getColumnModel().getColumn(0).setPreferredWidth(50);  // ID
        watchlistTable.getColumnModel().getColumn(1).setPreferredWidth(200); // App Name
        watchlistTable.getColumnModel().getColumn(2).setPreferredWidth(100); // Alert Status
    }
    
    /**
     * Setup layout
     */
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Main analysis tab
        JPanel analysisPanel = new JPanel(new BorderLayout(10, 10));
        analysisPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(reportForm, BorderLayout.CENTER);
        leftPanel.setPreferredSize(new Dimension(500, 600));
        
        analysisPanel.add(leftPanel, BorderLayout.WEST);
        analysisPanel.add(resultPanel, BorderLayout.CENTER);
        
        // Reports tab
        JPanel reportsPanel = new JPanel(new BorderLayout(10, 10));
        reportsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JScrollPane reportsScrollPane = new JScrollPane(reportsTable);
        reportsScrollPane.setBorder(BorderFactory.createTitledBorder("All Reports"));
        
        JPanel reportsButtonPanel = new JPanel(new FlowLayout());
        JButton refreshReportsButton = new JButton("🔄 Refresh");
        JButton deleteReportButton = new JButton("🗑️ Delete Selected");
        JButton exportReportsButton = new JButton("📁 Export");
        
        reportsButtonPanel.add(refreshReportsButton);
        reportsButtonPanel.add(deleteReportButton);
        reportsButtonPanel.add(exportReportsButton);
        
        reportsPanel.add(reportsScrollPane, BorderLayout.CENTER);
        reportsPanel.add(reportsButtonPanel, BorderLayout.SOUTH);
        
        // Watchlist tab
        JPanel watchlistPanel = new JPanel(new BorderLayout(10, 10));
        watchlistPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JScrollPane watchlistScrollPane = new JScrollPane(watchlistTable);
        watchlistScrollPane.setBorder(BorderFactory.createTitledBorder("Watchlist"));
        
        JPanel watchlistButtonPanel = new JPanel(new FlowLayout());
        JButton refreshWatchlistButton = new JButton("🔄 Refresh");
        JButton removeFromWatchlistButton = new JButton("❌ Remove Selected");
        JButton clearWatchlistButton = new JButton("🗑️ Clear All");
        
        watchlistButtonPanel.add(refreshWatchlistButton);
        watchlistButtonPanel.add(removeFromWatchlistButton);
        watchlistButtonPanel.add(clearWatchlistButton);
        
        watchlistPanel.add(watchlistScrollPane, BorderLayout.CENTER);
        watchlistPanel.add(watchlistButtonPanel, BorderLayout.SOUTH);
        
        // Add tabs
        tabbedPane.addTab("🔍 Scam Analysis", analysisPanel);
        tabbedPane.addTab("📋 Reports", reportsPanel);
        tabbedPane.addTab("👁️ Watchlist", watchlistPanel);
        
        add(tabbedPane, BorderLayout.CENTER);
        
        // Status bar
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(BorderFactory.createLoweredBevelBorder());
        JLabel statusLabel = new JLabel(" Ready");
        statusBar.add(statusLabel, BorderLayout.WEST);
        add(statusBar, BorderLayout.SOUTH);
        
        // Setup button event handlers
        setupButtonEventHandlers(refreshReportsButton, deleteReportButton, exportReportsButton,
                                refreshWatchlistButton, removeFromWatchlistButton, clearWatchlistButton);
    }
    
    /**
     * Setup menu bar
     */
    private void setupMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        // File menu
        JMenu fileMenu = new JMenu("File");
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);
        
        // Tools menu
        JMenu toolsMenu = new JMenu("Tools");
        JMenuItem dbTestItem = new JMenuItem("Test Database Connection");
        dbTestItem.addActionListener(e -> testDatabaseConnection());
        JMenuItem statsItem = new JMenuItem("View Statistics");
        statsItem.addActionListener(e -> showStatistics());
        toolsMenu.add(dbTestItem);
        toolsMenu.add(statsItem);
        
        // Help menu
        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> showAboutDialog());
        helpMenu.add(aboutItem);
        
        menuBar.add(fileMenu);
        menuBar.add(toolsMenu);
        menuBar.add(helpMenu);
        
        setJMenuBar(menuBar);
    }
    
    /**
     * Setup event handlers
     */
    private void setupEventHandlers() {
        // Tab change listener to refresh data when switching tabs
        tabbedPane.addChangeListener(e -> {
            int selectedIndex = tabbedPane.getSelectedIndex();
            if (selectedIndex == 1) { // Reports tab
                loadReportsData();
            } else if (selectedIndex == 2) { // Watchlist tab
                loadWatchlistData();
            }
        });
    }
    
    /**
     * Setup button event handlers
     */
    private void setupButtonEventHandlers(JButton refreshReportsButton, JButton deleteReportButton, 
                                        JButton exportReportsButton, JButton refreshWatchlistButton,
                                        JButton removeFromWatchlistButton, JButton clearWatchlistButton) {
        
        // Reports buttons
        refreshReportsButton.addActionListener(e -> loadReportsData());
        
        deleteReportButton.addActionListener(e -> deleteSelectedReport());
        
        exportReportsButton.addActionListener(e -> exportReports());
        
        // Watchlist buttons
        refreshWatchlistButton.addActionListener(e -> loadWatchlistData());
        
        removeFromWatchlistButton.addActionListener(e -> removeSelectedFromWatchlist());
        
        clearWatchlistButton.addActionListener(e -> clearWatchlist());
    }
    
    /**
     * Check database connection on startup
     */
    private void checkDatabaseConnection() {
        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return DBConnection.testConnection();
            }
            
            @Override
            protected void done() {
                try {
                    boolean connected = get();
                    if (!connected) {
                        JOptionPane.showMessageDialog(MainFrame.this,
                            "Warning: Could not connect to database.\n" +
                            "Please ensure MySQL is running and the database 'investguard' exists.\n" +
                            "Some features may not work properly.",
                            "Database Connection Warning",
                            JOptionPane.WARNING_MESSAGE);
                    }
                } catch (Exception e) {
                    logger.error("Error checking database connection", e);
                }
            }
        };
        
        worker.execute();
    }
    
    /**
     * Load all data
     */
    private void loadData() {
        loadReportsData();
        loadWatchlistData();
    }
    
    /**
     * Load reports data
     */
    private void loadReportsData() {
        SwingWorker<List<Report>, Void> worker = new SwingWorker<List<Report>, Void>() {
            @Override
            protected List<Report> doInBackground() throws Exception {
                return reportManager.getAllReports();
            }
            
            @Override
            protected void done() {
                try {
                    List<Report> reports = get();
                    updateReportsTable(reports);
                } catch (Exception e) {
                    logger.error("Error loading reports", e);
                    JOptionPane.showMessageDialog(MainFrame.this,
                        "Error loading reports: " + e.getMessage(),
                        "Data Load Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        
        worker.execute();
    }
    
    /**
     * Load watchlist data
     */
    private void loadWatchlistData() {
        SwingWorker<List<Watchlist>, Void> worker = new SwingWorker<List<Watchlist>, Void>() {
            @Override
            protected List<Watchlist> doInBackground() throws Exception {
                return watchlistManager.getAllWatchlistEntries();
            }
            
            @Override
            protected void done() {
                try {
                    List<Watchlist> watchlistEntries = get();
                    updateWatchlistTable(watchlistEntries);
                } catch (Exception e) {
                    logger.error("Error loading watchlist", e);
                    JOptionPane.showMessageDialog(MainFrame.this,
                        "Error loading watchlist: " + e.getMessage(),
                        "Data Load Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        
        worker.execute();
    }
    
    /**
     * Update reports table
     */
    private void updateReportsTable(List<Report> reports) {
        reportsTableModel.setRowCount(0);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        
        for (Report report : reports) {
            Object[] row = {
                report.getId(),
                report.getAppName(),
                report.getUrl(),
                report.getVerdict(),
                report.getRiskScore(),
                report.getReportDate().format(formatter)
            };
            reportsTableModel.addRow(row);
        }
    }
    
    /**
     * Update watchlist table
     */
    private void updateWatchlistTable(List<Watchlist> watchlistEntries) {
        watchlistTableModel.setRowCount(0);
        
        for (Watchlist entry : watchlistEntries) {
            Object[] row = {
                entry.getId(),
                entry.getAppName(),
                entry.isAlertStatus() ? "Active" : "Inactive"
            };
            watchlistTableModel.addRow(row);
        }
    }
    
    /**
     * Delete selected report
     */
    private void deleteSelectedReport() {
        int selectedRow = reportsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select a report to delete.",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int reportId = (int) reportsTableModel.getValueAt(selectedRow, 0);
        String appName = (String) reportsTableModel.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete the report for '" + appName + "'?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            boolean deleted = reportManager.deleteReport(reportId);
            if (deleted) {
                loadReportsData();
                JOptionPane.showMessageDialog(this,
                    "Report deleted successfully.",
                    "Delete Successful",
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                    "Failed to delete report.",
                    "Delete Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * Export reports to text file
     */
    private void exportReports() {
        // Simple export functionality
        JOptionPane.showMessageDialog(this,
            "Export functionality would be implemented here.\n" +
            "Reports would be exported to CSV or PDF format.",
            "Export Reports",
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Remove selected app from watchlist
     */
    private void removeSelectedFromWatchlist() {
        int selectedRow = watchlistTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select an app to remove from watchlist.",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String appName = (String) watchlistTableModel.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to remove '" + appName + "' from watchlist?",
            "Confirm Remove",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            boolean removed = watchlistManager.removeFromWatchlist(appName);
            if (removed) {
                loadWatchlistData();
                JOptionPane.showMessageDialog(this,
                    "App removed from watchlist successfully.",
                    "Remove Successful",
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                    "Failed to remove app from watchlist.",
                    "Remove Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * Clear entire watchlist
     */
    private void clearWatchlist() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to clear the entire watchlist?\n" +
            "This action cannot be undone.",
            "Confirm Clear Watchlist",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            boolean cleared = watchlistManager.clearWatchlist();
            if (cleared) {
                loadWatchlistData();
                JOptionPane.showMessageDialog(this,
                    "Watchlist cleared successfully.",
                    "Clear Successful",
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                    "Failed to clear watchlist.",
                    "Clear Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * Test database connection
     */
    private void testDatabaseConnection() {
        boolean connected = DBConnection.testConnection();
        String message = connected ? 
            "Database connection successful!" : 
            "Database connection failed. Please check your MySQL setup.";
        
        int messageType = connected ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE;
        
        JOptionPane.showMessageDialog(this, message, "Database Connection Test", messageType);
    }
    
    /**
     * Show statistics dialog
     */
    private void showStatistics() {
        ReportManager.ReportStatistics stats = reportManager.getReportStatistics();
        WatchlistManager.WatchlistRiskSummary watchlistStats = watchlistManager.analyzeWatchlistRisks();
        
        String statsMessage = String.format(
            "Report Statistics:\n" +
            "Total Reports: %d\n" +
            "Safe Reports: %d\n" +
            "Suspicious Reports: %d\n" +
            "Scam Reports: %d\n" +
            "Average Risk Score: %.1f\n\n" +
            "Watchlist Statistics:\n" +
            "Total Apps: %d\n" +
            "High Risk Apps: %d\n" +
            "Medium Risk Apps: %d\n" +
            "Low Risk Apps: %d",
            stats.getTotalReports(),
            stats.getSafeReports(),
            stats.getSuspiciousReports(),
            stats.getScamReports(),
            stats.getAverageRiskScore(),
            watchlistStats.getTotalApps(),
            watchlistStats.getHighRiskApps(),
            watchlistStats.getMediumRiskApps(),
            watchlistStats.getLowRiskApps()
        );
        
        JOptionPane.showMessageDialog(this, statsMessage, "Application Statistics", JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Show about dialog
     */
    private void showAboutDialog() {
        String aboutMessage = 
            "InvestGuard " + VERSION + "\n\n" +
            "Protecting Investors from Online Financial Scams\n\n" +
            "Features:\n" +
            "• Scam detection using keyword analysis\n" +
            "• Risk scoring (0-100 scale)\n" +
            "• Report management and storage\n" +
            "• Watchlist functionality\n" +
            "• Real-time analysis\n\n" +
            "Technology Stack:\n" +
            "• Java Swing (Frontend)\n" +
            "• Core Java (Backend)\n" +
            "• MySQL (Database)\n" +
            "• Maven (Build Tool)\n\n" +
            "© 2024 InvestGuard Team";
        
        JOptionPane.showMessageDialog(this, aboutMessage, "About InvestGuard", JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Custom cell renderer for verdict column
     */
    private static class VerdictCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (value != null) {
                String verdict = value.toString();
                switch (verdict) {
                    case "Safe":
                        c.setForeground(new Color(0, 150, 0));
                        setText("✅ " + verdict);
                        break;
                    case "Suspicious":
                        c.setForeground(new Color(255, 140, 0));
                        setText("⚠️ " + verdict);
                        break;
                    case "Scam":
                        c.setForeground(new Color(220, 20, 60));
                        setText("❌ " + verdict);
                        break;
                    default:
                        c.setForeground(Color.BLACK);
                        setText(verdict);
                }
            }
            
            return c;
        }
    }
    
    /**
     * Custom cell renderer for risk score column
     */
    private static class RiskScoreCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (value != null) {
                int riskScore = (Integer) value;
                if (riskScore < 30) {
                    c.setForeground(new Color(0, 150, 0));
                } else if (riskScore < 70) {
                    c.setForeground(new Color(255, 140, 0));
                } else {
                    c.setForeground(new Color(220, 20, 60));
                }
            }
            
            return c;
        }
    }
    
    /**
     * Main method to start the application
     */
    public static void main(String[] args) {
        // Create and show GUI on EDT
        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}