package com.votingsystem.dao;

import com.votingsystem.model.User;
import com.votingsystem.util.DBConnection;
import com.votingsystem.util.PasswordUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * User Data Access Object - Handles all database operations for users.
 * Implements CRUD operations and authentication logic.
 */
public class UserDAO {

    /**
     * Registers a new user in the database.
     * Password is hashed before storage using SHA-256.
     * 
     * @param user the user to register
     * @return true if registration is successful
     * @throws SQLException if database operation fails
     */
    public boolean registerUser(User user) throws SQLException {
        String sql = "INSERT INTO users (username, email, password, full_name, role) VALUES (?, ?, ?, ?, ?)";
        Connection conn = null;

        try {
            conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setString(3, PasswordUtil.hashPassword(user.getPassword()));
            ps.setString(4, user.getFullName());
            ps.setString(5, user.getRole() != null ? user.getRole() : "voter");

            int rows = ps.executeUpdate();
            return rows > 0;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /**
     * Authenticates a user by username and password.
     * 
     * @param username the username
     * @param password the plain text password
     * @return User object if authentication succeeds, null otherwise
     * @throws SQLException if database operation fails
     */
    public User loginUser(String username, String password) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        Connection conn = null;

        try {
            conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, PasswordUtil.hashPassword(password));

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return extractUser(rs);
            }
            return null;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /**
     * Gets a user by their ID.
     * 
     * @param id the user ID
     * @return User object if found, null otherwise
     * @throws SQLException if database operation fails
     */
    public User getUserById(int id) throws SQLException {
        String sql = "SELECT * FROM users WHERE id = ?";
        Connection conn = null;

        try {
            conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return extractUser(rs);
            }
            return null;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /**
     * Gets a user by their username.
     * 
     * @param username the username
     * @return User object if found, null otherwise
     * @throws SQLException if database operation fails
     */
    public User getUserByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ?";
        Connection conn = null;

        try {
            conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return extractUser(rs);
            }
            return null;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /**
     * Checks if a username already exists.
     * 
     * @param username the username to check
     * @return true if username exists
     * @throws SQLException if database operation fails
     */
    public boolean usernameExists(String username) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        Connection conn = null;

        try {
            conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);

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
     * Checks if an email already exists.
     * 
     * @param email the email to check
     * @return true if email exists
     * @throws SQLException if database operation fails
     */
    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
        Connection conn = null;

        try {
            conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, email);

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
     * Marks a user as having voted.
     * 
     * @param userId the user ID
     * @return true if update is successful
     * @throws SQLException if database operation fails
     */
    public boolean markAsVoted(int userId) throws SQLException {
        String sql = "UPDATE users SET has_voted = TRUE WHERE id = ?";
        Connection conn = null;

        try {
            conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);

            int rows = ps.executeUpdate();
            return rows > 0;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /**
     * Gets the total count of registered voters.
     * 
     * @return the count of voters
     * @throws SQLException if database operation fails
     */
    public int getTotalVoters() throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE role = 'voter'";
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
     * Gets all users (for admin purposes).
     * 
     * @return list of all users
     * @throws SQLException if database operation fails
     */
    public List<User> getAllUsers() throws SQLException {
        String sql = "SELECT * FROM users ORDER BY created_at DESC";
        List<User> users = new ArrayList<>();
        Connection conn = null;

        try {
            conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                users.add(extractUser(rs));
            }
            return users;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /**
     * Updates a user's email address.
     */
    public boolean updateEmail(int userId, String newEmail) throws SQLException {
        String sql = "UPDATE users SET email = ? WHERE id = ?";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, newEmail);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /**
     * Updates a user's password (hashed).
     */
    public boolean updatePassword(int userId, String newPassword) throws SQLException {
        String sql = "UPDATE users SET password = ? WHERE id = ?";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, PasswordUtil.hashPassword(newPassword));
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /**
     * Updates a user's full name.
     */
    public boolean updateFullName(int userId, String newName) throws SQLException {
        String sql = "UPDATE users SET full_name = ? WHERE id = ?";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, newName);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    /**
     * Deletes a user by ID, along with their votes and activity logs.
     * Admin users cannot be deleted for safety.
     * 
     * @param userId the ID of the user to delete
     * @return true if deletion is successful
     * @throws SQLException if database operation fails
     */
    public boolean deleteUser(int userId) throws SQLException {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // Safety check: prevent deleting admin users
            PreparedStatement checkPs = conn.prepareStatement("SELECT role FROM users WHERE id = ?");
            checkPs.setInt(1, userId);
            ResultSet rs = checkPs.executeQuery();
            if (!rs.next()) {
                conn.rollback();
                return false; // User not found
            }
            if ("admin".equals(rs.getString("role"))) {
                conn.rollback();
                return false; // Cannot delete admin
            }

            // If user has voted, decrement the candidate's vote_count
            PreparedStatement voteCheckPs = conn.prepareStatement("SELECT candidate_id FROM votes WHERE user_id = ?");
            voteCheckPs.setInt(1, userId);
            ResultSet voteRs = voteCheckPs.executeQuery();
            if (voteRs.next()) {
                int candidateId = voteRs.getInt("candidate_id");
                PreparedStatement decrementPs = conn.prepareStatement(
                        "UPDATE candidates SET vote_count = GREATEST(vote_count - 1, 0) WHERE id = ?");
                decrementPs.setInt(1, candidateId);
                decrementPs.executeUpdate();
            }

            // Nullify candidate user_id link (don't delete candidate — other votes
            // reference it)
            PreparedStatement candidatePs = conn
                    .prepareStatement("UPDATE candidates SET user_id = NULL WHERE user_id = ?");
            candidatePs.setInt(1, userId);
            candidatePs.executeUpdate();

            // Delete votes by this user (CASCADE would handle this, but explicit is safer)
            PreparedStatement votePs = conn.prepareStatement("DELETE FROM votes WHERE user_id = ?");
            votePs.setInt(1, userId);
            votePs.executeUpdate();

            // Nullify activity logs (SET NULL would handle this, but explicit is safer)
            PreparedStatement logPs = conn
                    .prepareStatement("UPDATE activity_logs SET user_id = NULL WHERE user_id = ?");
            logPs.setInt(1, userId);
            logPs.executeUpdate();

            // Delete the user
            PreparedStatement userPs = conn.prepareStatement("DELETE FROM users WHERE id = ?");
            userPs.setInt(1, userId);
            int rows = userPs.executeUpdate();

            conn.commit();
            return rows > 0;
        } catch (SQLException e) {
            if (conn != null)
                conn.rollback();
            throw e;
        } finally {
            if (conn != null)
                conn.setAutoCommit(true);
            DBConnection.closeConnection(conn);
        }
    }

    /**
     * Extracts a User object from a ResultSet row.
     * 
     * @param rs the ResultSet positioned at the current row
     * @return User object populated from the ResultSet
     * @throws SQLException if column access fails
     */
    private User extractUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password"));
        user.setFullName(rs.getString("full_name"));
        user.setRole(rs.getString("role"));
        user.setHasVoted(rs.getBoolean("has_voted"));
        user.setCreatedAt(rs.getTimestamp("created_at"));
        user.setUpdatedAt(rs.getTimestamp("updated_at"));
        return user;
    }
}
