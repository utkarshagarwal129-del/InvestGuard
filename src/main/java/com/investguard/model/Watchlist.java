package com.investguard.model;

/**
 * Watchlist model class representing a watchlist entry
 */
public class Watchlist {
    private int id;
    private String appName;
    private boolean alertStatus;

    // Default constructor
    public Watchlist() {
        this.alertStatus = false;
    }

    // Constructor with parameters
    public Watchlist(String appName, boolean alertStatus) {
        this.appName = appName;
        this.alertStatus = alertStatus;
    }

    // Constructor with id (for database retrieval)
    public Watchlist(int id, String appName, boolean alertStatus) {
        this.id = id;
        this.appName = appName;
        this.alertStatus = alertStatus;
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

    public boolean isAlertStatus() {
        return alertStatus;
    }

    public void setAlertStatus(boolean alertStatus) {
        this.alertStatus = alertStatus;
    }

    @Override
    public String toString() {
        return "Watchlist{" +
                "id=" + id +
                ", appName='" + appName + '\'' +
                ", alertStatus=" + alertStatus +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Watchlist watchlist = (Watchlist) obj;
        return id == watchlist.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}