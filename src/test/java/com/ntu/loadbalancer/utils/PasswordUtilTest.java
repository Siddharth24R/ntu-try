package com.ntu.loadbalancer.utils;

import com.ntu.loadbalancer.security.PasswordUtil;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for PasswordUtil class
 * Tests BCrypt password hashing and verification
 */
public class PasswordUtilTest {

    /**
     * Test 1: Password hashing works
     */
    @Test
    public void testHashPassword() {
        String plainPassword = "myPassword123";
        String hashedPassword = PasswordUtil.hashPassword(plainPassword);
        
        assertNotNull(hashedPassword, "Hashed password should not be null");
        assertTrue(hashedPassword.length() > 0, "Hashed password should not be empty");
        
        System.out.println("✅ Test 1 PASSED: Password hashing works!");
    }

    /**
     * Test 2: Correct password verification
     */
    @Test
    public void testVerifyCorrectPassword() {
        String plainPassword = "testPassword";
        String hashedPassword = PasswordUtil.hashPassword(plainPassword);
        
        boolean isValid = PasswordUtil.verifyPassword(plainPassword, hashedPassword);
        
        assertTrue(isValid, "Correct password should be verified as valid");
        
        System.out.println("✅ Test 2 PASSED: Correct password verified!");
    }

    /**
     * Test 3: Wrong password verification
     */
    @Test
    public void testVerifyWrongPassword() {
        String correctPassword = "correctPassword";
        String wrongPassword = "wrongPassword";
        String hashedPassword = PasswordUtil.hashPassword(correctPassword);
        
        boolean isValid = PasswordUtil.verifyPassword(wrongPassword, hashedPassword);
        
        assertFalse(isValid, "Wrong password should be rejected");
        
        System.out.println("✅ Test 3 PASSED: Wrong password rejected!");
    }

    /**
     * Test 4: Different hashes for same password
     */
    @Test
    public void testDifferentHashesForSamePassword() {
        String password = "samePassword";
        String hash1 = PasswordUtil.hashPassword(password);
        String hash2 = PasswordUtil.hashPassword(password);
        
        assertNotEquals(hash1, hash2, "Two hashes of same password should be different due to salt");
        
        assertTrue(PasswordUtil.verifyPassword(password, hash1), "Hash 1 should verify password");
        assertTrue(PasswordUtil.verifyPassword(password, hash2), "Hash 2 should verify password");
        
        System.out.println("✅ Test 4 PASSED: Different hashes generated with salt!");
    }

    /**
     * Test 5: Hash format validation
     */
    @Test
    public void testHashFormat() {
        String password = "testPassword";
        String hash = PasswordUtil.hashPassword(password);
        
        assertTrue(hash.startsWith("$2a$") || hash.startsWith("$2b$"), 
                   "Hash should start with BCrypt identifier");
        
        assertEquals(60, hash.length(), "BCrypt hash should be 60 characters");
        
        System.out.println("✅ Test 5 PASSED: Hash format is correct!");
    }
}
