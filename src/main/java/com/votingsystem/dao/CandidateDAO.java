package com.votingsystem.dao;

import com.votingsystem.model.Candidate;
import com.votingsystem.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Candidate Data Access Object - Handles all database operations for
 * candidates.
 * Provides methods to query candidates, get vote counts, and manage rankings.
 */
public class CandidateDAO {

    /**
     * Gets all candidates ordered by vote count (descending).
     * This provides the live ranking of candidates.
     * 
     * @return list of all candidates sorted by votes
     * @throws SQLException if database operation fails
     */
    public List<Candidate> getAllCandidates() throws SQLException {
        String sql = "SELECT * FROM candidates ORDER BY vote_count DESC, name ASC";
        List<Candidate> candidates = new ArrayList<>();
        Connection conn = null;

        try {
            conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                candidates.add(extractCandidate(rs));
            }
            return candidates;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /**
     * Gets a specific candidate by their ID.
     * 
     * @param id the candidate ID
     * @return Candidate object if found, null otherwise
     * @throws SQLException if database operation fails
     */
    public Candidate getCandidateById(int id) throws SQLException {
        String sql = "SELECT * FROM candidates WHERE id = ?";
        Connection conn = null;

        try {
            conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return extractCandidate(rs);
            }
            return null;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /**
     * Gets a candidate linked to a specific user account.
     * 
     * @param userId the user ID of the candidate
     * @return Candidate object if found, null otherwise
     * @throws SQLException if database operation fails
     */
    public Candidate getCandidateByUserId(int userId) throws SQLException {
        String sql = "SELECT * FROM candidates WHERE user_id = ?";
        Connection conn = null;

        try {
            conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return extractCandidate(rs);
            }
            return null;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /**
     * Increments the vote count for a candidate.
     * This is called within a transaction during vote casting.
     * 
     * @param candidateId the candidate ID
     * @param conn        the existing connection (for transaction support)
     * @return true if update is successful
     * @throws SQLException if database operation fails
     */
    public boolean incrementVoteCount(int candidateId, Connection conn) throws SQLException {
        String sql = "UPDATE candidates SET vote_count = vote_count + 1 WHERE id = ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, candidateId);
        return ps.executeUpdate() > 0;
    }

    /**
     * Gets the total number of votes cast across all candidates.
     * 
     * @return total vote count
     * @throws SQLException if database operation fails
     */
    public int getTotalVotes() throws SQLException {
        String sql = "SELECT COALESCE(SUM(vote_count), 0) FROM candidates";
        Connection conn = null;

        try {
            conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /**
     * Gets the rank/position of a specific candidate.
     * 
     * @param candidateId the candidate ID
     * @return the ranking position (1-based)
     * @throws SQLException if database operation fails
     */
    public int getCandidateRank(int candidateId) throws SQLException {
        String sql = "SELECT COUNT(*) + 1 FROM candidates c1 " +
                "WHERE c1.vote_count > (SELECT c2.vote_count FROM candidates c2 WHERE c2.id = ?)";
        Connection conn = null;

        try {
            conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, candidateId);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /**
     * Adds a new candidate to the database.
     * 
     * @param userId      the user ID of the candidate
     * @param name        the candidate's display name
     * @param party       the party/organization name
     * @param description the campaign description
     * @return true if insertion is successful
     * @throws SQLException if database operation fails
     */
    public boolean addCandidate(int userId, String name, String party, String description) throws SQLException {
        String sql = "INSERT INTO candidates (user_id, name, party, description) VALUES (?, ?, ?, ?)";
        Connection conn = null;

        try {
            conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setString(2, name);
            ps.setString(3, party);
            ps.setString(4, description);

            int rows = ps.executeUpdate();
            return rows > 0;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /**
     * Extracts a Candidate object from a ResultSet row.
     */
    private Candidate extractCandidate(ResultSet rs) throws SQLException {
        Candidate candidate = new Candidate();
        candidate.setId(rs.getInt("id"));

        int userId = rs.getInt("user_id");
        candidate.setUserId(rs.wasNull() ? null : userId);

        candidate.setName(rs.getString("name"));
        candidate.setParty(rs.getString("party"));
        candidate.setDescription(rs.getString("description"));
        candidate.setPhotoUrl(rs.getString("photo_url"));
        candidate.setVoteCount(rs.getInt("vote_count"));
        candidate.setCreatedAt(rs.getTimestamp("created_at"));
        return candidate;
    }
}
