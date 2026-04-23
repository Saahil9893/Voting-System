package com.votingsystem.model;

import java.sql.Timestamp;

/**
 * ActivityLog Model - Records user activities for auditing and fraud detection.
 * Tracks login attempts, vote submissions, and suspicious activities.
 */
public class ActivityLog {
    private int id;
    private Integer userId;
    private String action;
    private String details;
    private String ipAddress;
    private String severity;    // "INFO", "WARNING", "CRITICAL"
    private Timestamp createdAt;

    // Default constructor
    public ActivityLog() {}

    // Constructor for logging an activity
    public ActivityLog(Integer userId, String action, String details, String ipAddress, String severity) {
        this.userId = userId;
        this.action = action;
        this.details = details;
        this.ipAddress = ipAddress;
        this.severity = severity;
    }

    // Full constructor
    public ActivityLog(int id, Integer userId, String action, String details,
                       String ipAddress, String severity, Timestamp createdAt) {
        this.id = id;
        this.userId = userId;
        this.action = action;
        this.details = details;
        this.ipAddress = ipAddress;
        this.severity = severity;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "ActivityLog{id=" + id + ", action='" + action + "', severity='" + severity + "'}";
    }
}
