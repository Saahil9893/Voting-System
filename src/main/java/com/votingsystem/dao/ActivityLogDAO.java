package com.votingsystem.dao;

import com.votingsystem.model.ActivityLog;
import com.votingsystem.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ActivityLog Data Access Object - Handles logging of all user activities.
 * Used for auditing, fraud detection, and security monitoring.
 */
public class ActivityLogDAO {

    /**
     * Logs an activity to the database.
     * 
     * @param log the ActivityLog object to record
     * @return true if log is successfully inserted
     */
    public boolean logActivity(ActivityLog log) {
        String sql = "INSERT INTO activity_logs (user_id, action, details, ip_address, severity) VALUES (?, ?, ?, ?, ?)";
        Connection conn = null;
        
        try {
            conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            
            if (log.getUserId() != null) {
                ps.setInt(1, log.getUserId());
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            
            ps.setString(2, log.getAction());
            ps.setString(3, log.getDetails());
            ps.setString(4, log.getIpAddress());
            ps.setString(5, log.getSeverity());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ActivityLogDAO] Error logging activity: " + e.getMessage());
            return false;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /**
     * Convenience method to log an activity with minimal parameters.
     */
    public boolean logActivity(Integer userId, String action, String details, String ipAddress, String severity) {
        ActivityLog log = new ActivityLog(userId, action, details, ipAddress, severity);
        return logActivity(log);
    }

    /**
     * Gets all activity logs, ordered by most recent first.
     * 
     * @return list of all activity logs
     * @throws SQLException if database operation fails
     */
    public List<ActivityLog> getAllLogs() throws SQLException {
        String sql = "SELECT al.*, u.username FROM activity_logs al " +
                     "LEFT JOIN users u ON al.user_id = u.id " +
                     "ORDER BY al.created_at DESC LIMIT 200";
        List<ActivityLog> logs = new ArrayList<>();
        Connection conn = null;
        
        try {
            conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                logs.add(extractLog(rs));
            }
            return logs;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /**
     * Gets suspicious activity logs (WARNING and CRITICAL severity).
     * Used by admin dashboard for fraud detection.
     * 
     * @return list of suspicious logs
     * @throws SQLException if database operation fails
     */
    public List<ActivityLog> getSuspiciousLogs() throws SQLException {
        String sql = "SELECT al.*, u.username FROM activity_logs al " +
                     "LEFT JOIN users u ON al.user_id = u.id " +
                     "WHERE al.severity IN ('WARNING', 'CRITICAL') " +
                     "ORDER BY al.created_at DESC LIMIT 100";
        List<ActivityLog> logs = new ArrayList<>();
        Connection conn = null;
        
        try {
            conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                logs.add(extractLog(rs));
            }
            return logs;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /**
     * Gets the count of duplicate vote attempts (for fraud metrics).
     * 
     * @return count of duplicate vote attempts
     * @throws SQLException if database operation fails
     */
    public int getDuplicateVoteAttempts() throws SQLException {
        String sql = "SELECT COUNT(*) FROM activity_logs WHERE action = 'DUPLICATE_VOTE_ATTEMPT'";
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
     * Gets logs for a specific user.
     * 
     * @param userId the user ID
     * @return list of activity logs for the user
     * @throws SQLException if database operation fails
     */
    public List<ActivityLog> getLogsByUserId(int userId) throws SQLException {
        String sql = "SELECT * FROM activity_logs WHERE user_id = ? ORDER BY created_at DESC LIMIT 50";
        List<ActivityLog> logs = new ArrayList<>();
        Connection conn = null;
        
        try {
            conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                logs.add(extractLog(rs));
            }
            return logs;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /**
     * Extracts an ActivityLog object from a ResultSet row.
     */
    private ActivityLog extractLog(ResultSet rs) throws SQLException {
        ActivityLog log = new ActivityLog();
        log.setId(rs.getInt("id"));
        
        int userId = rs.getInt("user_id");
        log.setUserId(rs.wasNull() ? null : userId);
        
        log.setAction(rs.getString("action"));
        log.setDetails(rs.getString("details"));
        log.setIpAddress(rs.getString("ip_address"));
        log.setSeverity(rs.getString("severity"));
        log.setCreatedAt(rs.getTimestamp("created_at"));
        return log;
    }
}
