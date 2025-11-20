package com.ntu.loadbalancer.security;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Utility class for password hashing and verification
 * Uses BCrypt for secure password storage
 * 
 * IMPORTANT FOR DEMO: Explain why BCrypt is used:
 * - Salt automatically generated for each password
 * - Computationally expensive (prevents brute force)
 * - Industry-standard for password hashing
 */
public class PasswordUtil {
    
    // Cost factor for BCrypt (higher = more secure but slower)
    // 12 is a good balance between security and performance
    private static final int BCRYPT_ROUNDS = 12;
    
    /**
     * Hash a plain text password using BCrypt
     * 
     * @param plainPassword The password to hash
     * @return BCrypt hashed password with salt
     */
    public static String hashPassword(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(BCRYPT_ROUNDS));
    }
    
    /**
     * Verify a plain text password against a hashed password
     * 
     * @param plainPassword The password to verify
     * @param hashedPassword The hashed password to compare against
     * @return true if passwords match, false otherwise
     */
    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (IllegalArgumentException e) {
            // Invalid hash format
            return false;
        }
    }
    
    /**
     * Check if a password meets minimum requirements
     * As per spec: minimum 1 character for testing purposes
     * 
     * @param password The password to validate
     * @return true if password is valid, false otherwise
     */
    public static boolean isValidPassword(String password) {
        // For testing purposes, accept minimum 1 character as per spec
        // In production, would enforce stronger requirements
        return password != null && password.length() >= 1;
    }
}
