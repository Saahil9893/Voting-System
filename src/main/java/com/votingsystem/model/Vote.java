package com.votingsystem.model;

import java.sql.Timestamp;

/**
 * Vote Model - Represents a single vote cast by a user.
 * Each user can only have one vote record (enforced by UNIQUE constraint).
 */
public class Vote {
    private int id;
    private int userId;
    private int candidateId;
    private Timestamp votedAt;
    private String ipAddress;

    // Default constructor
    public Vote() {}

    // Constructor for casting a vote
    public Vote(int userId, int candidateId, String ipAddress) {
        this.userId = userId;
        this.candidateId = candidateId;
        this.ipAddress = ipAddress;
    }

    // Full constructor
    public Vote(int id, int userId, int candidateId, Timestamp votedAt, String ipAddress) {
        this.id = id;
        this.userId = userId;
        this.candidateId = candidateId;
        this.votedAt = votedAt;
        this.ipAddress = ipAddress;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getCandidateId() { return candidateId; }
    public void setCandidateId(int candidateId) { this.candidateId = candidateId; }

    public Timestamp getVotedAt() { return votedAt; }
    public void setVotedAt(Timestamp votedAt) { this.votedAt = votedAt; }

    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }

    @Override
    public String toString() {
        return "Vote{id=" + id + ", userId=" + userId + ", candidateId=" + candidateId + "}";
    }
}
