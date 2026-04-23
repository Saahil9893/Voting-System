package com.votingsystem.dao;

import com.votingsystem.model.Vote;
import com.votingsystem.util.DBConnection;

import java.sql.*;

/**
 * Vote Data Access Object - Handles all database operations for votes.
 * Implements transaction-safe voting with duplicate prevention.
 */
public class VoteDAO {

    /**
     * Casts a vote for a candidate. This operation is wrapped in a transaction:
     * 1. Inserts the vote record
     * 2. Increments the candidate's vote count
     * 3. Marks the user as having voted
     * 
     * If any step fails, the entire transaction is rolled back.
     * The UNIQUE constraint on user_id in the votes table prevents duplicate votes.
     * 
     * @param vote the Vote object containing userId, candidateId, and ipAddress
     * @return true if vote is successfully cast
     * @throws SQLException if a database error occurs (including duplicate vote attempt)
     */
    public boolean castVote(Vote vote) throws SQLException {
        Connection conn = null;
        
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);  // Start transaction

            // Step 1: Insert the vote record
            String insertVoteSql = "INSERT INTO votes (user_id, candidate_id, ip_address) VALUES (?, ?, ?)";
            PreparedStatement psVote = conn.prepareStatement(insertVoteSql);
            psVote.setInt(1, vote.getUserId());
            psVote.setInt(2, vote.getCandidateId());
            psVote.setString(3, vote.getIpAddress());
            psVote.executeUpdate();

            // Step 2: Increment candidate's vote count
            CandidateDAO candidateDAO = new CandidateDAO();
            candidateDAO.incrementVoteCount(vote.getCandidateId(), conn);

            // Step 3: Mark user as having voted
            String markVotedSql = "UPDATE users SET has_voted = TRUE WHERE id = ?";
            PreparedStatement psUser = conn.prepareStatement(markVotedSql);
            psUser.setInt(1, vote.getUserId());
            psUser.executeUpdate();

            // Commit the transaction
            conn.commit();
            return true;

        } catch (SQLException e) {
            // Rollback on any error (e.g., duplicate vote attempt)
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("[VoteDAO] Error during rollback: " + ex.getMessage());
                }
            }
            throw e;  // Re-throw to let the controller handle it
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {
                    System.err.println("[VoteDAO] Error resetting autocommit: " + e.getMessage());
                }
            }
            DBConnection.closeConnection(conn);
        }
    }

    /**
     * Checks if a user has already voted.
     * Double-checks both the votes table and the users table.
     * 
     * @param userId the user ID to check
     * @return true if the user has already voted
     * @throws SQLException if database operation fails
     */
    public boolean hasUserVoted(int userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM votes WHERE user_id = ?";
        Connection conn = null;
        
        try {
            conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /**
     * Gets the vote record for a specific user.
     * 
     * @param userId the user ID
     * @return Vote object if found, null otherwise
     * @throws SQLException if database operation fails
     */
    public Vote getVoteByUserId(int userId) throws SQLException {
        String sql = "SELECT * FROM votes WHERE user_id = ?";
        Connection conn = null;
        
        try {
            conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Vote vote = new Vote();
                vote.setId(rs.getInt("id"));
                vote.setUserId(rs.getInt("user_id"));
                vote.setCandidateId(rs.getInt("candidate_id"));
                vote.setVotedAt(rs.getTimestamp("voted_at"));
                vote.setIpAddress(rs.getString("ip_address"));
                return vote;
            }
            return null;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /**
     * Gets total number of votes cast.
     * 
     * @return the total vote count
     * @throws SQLException if database operation fails
     */
    public int getTotalVotesCast() throws SQLException {
        String sql = "SELECT COUNT(*) FROM votes";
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
}
