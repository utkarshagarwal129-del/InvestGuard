# InvestGuard - Protecting Investors from Online Financial Scams

A comprehensive Java-based application that helps detect and report online financial scams in real-time using intelligent risk analysis and pattern recognition.

## 🎯 Features

- **Scam Detection**: Advanced keyword-based analysis with risk scoring (0-100)
- **Real-time Analysis**: Instant verdict classification (Safe/Suspicious/Scam)
- **Report Management**: Complete CRUD operations for scam reports
- **Watchlist System**: Monitor suspicious apps and schemes
- **Database Integration**: MySQL database for persistent storage
- **User-friendly GUI**: Clean Java Swing interface with color-coded results

## 🛠️ Technology Stack

- **Frontend**: Java Swing (GUI)
- **Backend**: Core Java with OOP architecture
- **Database**: MySQL 8.0+ with JDBC connectivity
- **Build Tool**: Maven
- **Logging**: SLF4J with Simple Logger

## 📋 Prerequisites

- Java JDK 11 or higher
- MySQL 8.0 or higher
- Maven 3.6 or higher
- IDE (IntelliJ IDEA, Eclipse, or NetBeans)

## 🚀 Quick Start

### 1. Clone and Setup

```bash
# Navigate to your project directory
cd "C:\Users\ayand\OneDrive\Desktop\APP\InvestGuard"

# Verify Maven is installed
mvn --version
```

### 2. Database Setup

```bash
# Start MySQL service
# Create database using the provided script
mysql -u root -p < database_setup.sql
```

### 3. Configure Database Connection

Update database credentials in `src/main/java/com/investguard/database/DBConnection.java` if needed:

```java
private static final String DB_URL = "jdbc:mysql://localhost:3306/investguard";
private static final String DB_USER = "root";
private static final String DB_PASSWORD = "password";
```

### 4. Build and Run

```bash
# Clean and compile
mvn clean compile

# Run the application
mvn exec:java -Dexec.mainClass="com.investguard.ui.MainFrame"

# Or build JAR and run
mvn clean package
java -jar target/investguard-1.0.0.jar
```

## 🏗️ Project Structure

```
InvestGuard/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── investguard/
│       │           ├── ui/           # Swing GUI components
│       │           │   ├── MainFrame.java
│       │           │   ├── ReportForm.java
│       │           │   └── ResultPanel.java
│       │           ├── backend/      # Business logic
│       │           │   ├── ScamAnalyzer.java
│       │           │   ├── RiskCalculator.java
│       │           │   ├── ReportManager.java
│       │           │   └── WatchlistManager.java
│       │           ├── database/     # Data access layer
│       │           │   ├── DBConnection.java
│       │           │   └── ReportDAO.java
│       │           └── model/        # Data models
│       │               ├── Report.java
│       │               └── Watchlist.java
│       └── resources/
├── target/                           # Compiled classes and JAR
├── database_setup.sql               # Database schema
├── DATABASE_CONFIG.md               # Database configuration guide
├── pom.xml                          # Maven configuration
└── README.md                        # This file
```

## 💡 How It Works

### Scam Detection Algorithm

The application uses a sophisticated keyword-based analysis system:

1. **High-Risk Keywords** (+25 points each): "guaranteed profit", "double your money", "join telegram"
2. **Medium-Risk Keywords** (+10 points each): "investment scheme", "trading tips", "high returns"
3. **Suspicious URLs** (+15 points each): Shortened URLs, social media links
4. **Legitimate Indicators** (-15 points each): "SEBI approved", "RBI licensed"
5. **Regulatory Terms** (-10 points each): Official regulatory body mentions

### Risk Score Classification

- **0-29**: ✅ Safe
- **30-69**: ⚠️ Suspicious  
- **70-100**: ❌ Scam

### Sample Analysis

```
Input: "Join our Telegram group for guaranteed 500% returns! Double your money in 30 days!"

Analysis:
+ "guaranteed" keyword (+25)
+ "double your money" keyword (+25)
+ "telegram" keyword (+25)
+ Excessive punctuation (+10)
+ Specific return percentage (+20)
= Risk Score: 85/100
= Verdict: Scam
```

## 🖥️ User Interface

### Main Features

1. **Scam Analysis Tab**
   - Input forms for app name, URL, and description
   - Real-time risk analysis with color-coded results
   - Save reports and add to watchlist

2. **Reports Tab**
   - View all submitted reports in a table
   - Delete reports and export functionality
   - Color-coded verdicts and risk scores

3. **Watchlist Tab**
   - Monitor suspicious apps
   - Manage alert status
   - Bulk operations (clear all, remove selected)

### Color Coding

- 🟢 **Green**: Safe investments (Low risk)
- 🟡 **Orange**: Suspicious investments (Medium risk)
- 🔴 **Red**: Scam investments (High risk)

## 🗄️ Database Schema

### Reports Table
```sql
CREATE TABLE reports (
    id INT AUTO_INCREMENT PRIMARY KEY,
    app_name VARCHAR(255) NOT NULL,
    url VARCHAR(500),
    description TEXT,
    verdict VARCHAR(50) NOT NULL,
    risk_score INT NOT NULL DEFAULT 0,
    report_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### Watchlist Table
```sql
CREATE TABLE watchlist (
    id INT AUTO_INCREMENT PRIMARY KEY,
    app_name VARCHAR(255) NOT NULL UNIQUE,
    alert_status BOOLEAN DEFAULT TRUE,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

## 🔧 Configuration

### Database Configuration
See `DATABASE_CONFIG.md` for detailed database setup instructions.

### Logging Configuration
The application uses SLF4J with Simple Logger. Logs are output to console by default.

### Maven Dependencies
- MySQL Connector/J 8.0.33
- SLF4J API and Simple Logger
- JUnit 4.13.2 (for testing)

## 🧪 Testing

```bash
# Run tests
mvn test

# Generate test reports
mvn surefire-report:report
```

## 📊 Application Statistics

The application provides built-in statistics:
- Total reports by verdict type
- Average risk scores
- Watchlist summary
- Risk distribution analysis

## 🚨 Security Considerations

- Input sanitization for SQL injection prevention
- Parameterized queries for database operations
- Error handling for graceful failure recovery
- Connection pooling for efficient database usage

## 🔮 Future Enhancements

- **SEBI API Integration**: Real-time verification of registered entities
- **Google Safe Browsing**: URL reputation checking
- **Machine Learning**: Advanced NLP for improved detection
- **Web API**: REST API for external integrations
- **Mobile App**: Android/iOS companion apps
- **Real-time Alerts**: Email/SMS notifications
- **Gamification**: User reporting rewards system

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## 📄 License

This project is developed for educational and public safety purposes. Please use responsibly.

## 🆘 Support

For issues and questions:
1. Check the `DATABASE_CONFIG.md` for database setup
2. Verify Java and Maven installations
3. Check MySQL service status
4. Review log files for error details

## ⚠️ Disclaimer

This application is for educational and informational purposes only. While it helps identify potential scams, users should:
- Always verify investment opportunities independently
- Consult certified financial advisors
- Check regulatory body registrations
- Never invest based solely on this tool's analysis

---

**InvestGuard Team** - Protecting investors through technology 🛡️