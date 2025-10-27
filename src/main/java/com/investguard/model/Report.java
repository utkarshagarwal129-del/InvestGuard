package com.investguard.model;

import java.time.LocalDateTime;

/**
 * Report model class representing a scam report record
 */
public class Report {
    private int id;
    private String appName;
    private String url;
    private String description;
    private String verdict;
    private int riskScore;
    private LocalDateTime reportDate;

    // Default constructor
    public Report() {
        this.reportDate = LocalDateTime.now();
    }

    // Constructor with parameters
    public Report(String appName, String url, String description, String verdict, int riskScore) {
        this();
        this.appName = appName;
        this.url = url;
        this.description = description;
        this.verdict = verdict;
        this.riskScore = riskScore;
    }

    // Constructor with id (for database retrieval)
    public Report(int id, String appName, String url, String description, String verdict, int riskScore, LocalDateTime reportDate) {
        this.id = id;
        this.appName = appName;
        this.url = url;
        this.description = description;
        this.verdict = verdict;
        this.riskScore = riskScore;
        this.reportDate = reportDate;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getAppName() {
        return appName;
    }

    public void setAppName(String appName) {
        this.appName = appName;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getVerdict() {
        return verdict;
    }

    public void setVerdict(String verdict) {
        this.verdict = verdict;
    }

    public int getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(int riskScore) {
        this.riskScore = Math.max(0, Math.min(100, riskScore)); // Ensure score is between 0-100
    }

    public LocalDateTime getReportDate() {
        return reportDate;
    }

    public void setReportDate(LocalDateTime reportDate) {
        this.reportDate = reportDate;
    }

    @Override
    public String toString() {
        return "Report{" +
                "id=" + id +
                ", appName='" + appName + '\'' +
                ", url='" + url + '\'' +
                ", description='" + description + '\'' +
                ", verdict='" + verdict + '\'' +
                ", riskScore=" + riskScore +
                ", reportDate=" + reportDate +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Report report = (Report) obj;
        return id == report.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}