package com.votingsystem.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Database Connection Utility - Manages MySQL database connections.
 * Uses JDBC driver to establish connections to the voting_system database.
 * 
 * IMPORTANT: Update the DB_URL, DB_USER, and DB_PASS constants
 * to match your MySQL configuration before running.
 */
public class DBConnection {

    // Database configuration constants
    private static final String DB_URL = "jdbc:mysql://localhost:3306/voting_system?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "root"; // Update with your MySQL password

    // Load JDBC driver once when the class is loaded
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("[DBConnection] MySQL JDBC Driver loaded successfully.");
        } catch (ClassNotFoundException e) {
            System.err.println("[DBConnection] ERROR: MySQL JDBC Driver not found!");
            e.printStackTrace();
            throw new RuntimeException("MySQL JDBC Driver not found", e);
        }
    }

    /**
     * Gets a new database connection.
     * Each call returns a fresh connection that must be closed by the caller.
     * 
     * @return Connection object to the voting_system database
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
        return conn;
    }

    /**
     * Safely closes a database connection.
     * 
     * @param conn the connection to close (can be null)
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.err.println("[DBConnection] Error closing connection: " + e.getMessage());
            }
        }
    }
}
