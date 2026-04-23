package com.votingsystem.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Password Utility - Handles password hashing using SHA-256.
 * Provides secure one-way hashing for storing and verifying passwords.
 */
public class PasswordUtil {

    /**
     * Hashes a plain text password using SHA-256 algorithm.
     * 
     * @param password the plain text password to hash
     * @return the hex-encoded SHA-256 hash of the password
     */
    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            
            // Convert byte array to hex string
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    /**
     * Verifies a plain text password against a stored hash.
     * 
     * @param plainPassword the plain text password to verify
     * @param hashedPassword the stored SHA-256 hash to compare against
     * @return true if the password matches the hash
     */
    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        String hashedInput = hashPassword(plainPassword);
        return hashedInput.equals(hashedPassword);
    }
}
