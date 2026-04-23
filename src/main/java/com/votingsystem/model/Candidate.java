package com.votingsystem.model;

import java.sql.Timestamp;

/**
 * Candidate Model - Represents a candidate in the election.
 * Each candidate may be linked to a user account.
 */
public class Candidate {
    private int id;
    private Integer userId;     // Nullable - links to users table
    private String name;
    private String party;
    private String description;
    private String photoUrl;
    private int voteCount;
    private Timestamp createdAt;

    // Default constructor
    public Candidate() {}

    // Constructor for creating a candidate
    public Candidate(String name, String party, String description) {
        this.name = name;
        this.party = party;
        this.description = description;
        this.voteCount = 0;
    }

    // Full constructor
    public Candidate(int id, Integer userId, String name, String party, String description,
                     String photoUrl, int voteCount, Timestamp createdAt) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.party = party;
        this.description = description;
        this.photoUrl = photoUrl;
        this.voteCount = voteCount;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getParty() { return party; }
    public void setParty(String party) { this.party = party; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }

    public int getVoteCount() { return voteCount; }
    public void setVoteCount(int voteCount) { this.voteCount = voteCount; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Candidate{id=" + id + ", name='" + name + "', party='" + party + "', votes=" + voteCount + "}";
    }
}
