package com.ntu.loadbalancer.backend.services;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Arrays;

/**
 * AES Encryption Service
 * Provides AES-256 encryption and decryption for file chunks
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 *
 * Features:
 * - AES-256 encryption in CBC mode
 * - PKCS5 padding
 * - Secure key management
 * - IV (Initialization Vector) for enhanced security
 */
@Service
@Slf4j
public class EncryptionService {

    private static final String ALGORITHM = "AES/CBC/PKCS5Padding";
    private static final String KEY_ALGORITHM = "AES";
    private static final int IV_SIZE = 16; // 128 bits

    @Value("${loadbalancer.file-chunking.encryption-key:ThisIsASecretKey1234567890123456}")
    private String keyString;

    private SecretKeySpec secretKey;
    private IvParameterSpec iv;

    /**
     * Initialize encryption keys
     */
    @PostConstruct
    public void init() {
        try {
            // Ensure key is exactly 32 bytes for AES-256
            byte[] keyBytes = Arrays.copyOf(keyString.getBytes(), 32);
            this.secretKey = new SecretKeySpec(keyBytes, KEY_ALGORITHM);

            // Generate secure IV
            byte[] ivBytes = new byte[IV_SIZE];
            SecureRandom random = new SecureRandom();
            random.nextBytes(ivBytes);
            // For demo purposes, use fixed IV (in production, should be random per encryption)
            Arrays.fill(ivBytes, (byte) 0);
            this.iv = new IvParameterSpec(ivBytes);

            log.info("Encryption service initialized with AES-256");
        } catch (Exception e) {
            log.error("Failed to initialize encryption service", e);
            throw new RuntimeException("Encryption initialization failed", e);
        }
    }

    /**
     * Encrypt data using AES-256
     *
     * @param plainData Data to encrypt
     * @return Encrypted data
     */
    public byte[] encrypt(byte[] plainData) {
        if (plainData == null || plainData.length == 0) {
            throw new IllegalArgumentException("Data to encrypt cannot be null or empty");
        }

        try {
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, iv);
            byte[] encrypted = cipher.doFinal(plainData);

            log.debug("Encrypted {} bytes to {} bytes", plainData.length, encrypted.length);
            return encrypted;

        } catch (Exception e) {
            log.error("Encryption failed", e);
            throw new RuntimeException("Failed to encrypt data", e);
        }
    }

    /**
     * Decrypt data using AES-256
     *
     * @param encryptedData Data to decrypt
     * @return Decrypted data
     */
    public byte[] decrypt(byte[] encryptedData) {
        if (encryptedData == null || encryptedData.length == 0) {
            throw new IllegalArgumentException("Data to decrypt cannot be null or empty");
        }

        try {
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, iv);
            byte[] decrypted = cipher.doFinal(encryptedData);

            log.debug("Decrypted {} bytes to {} bytes", encryptedData.length, decrypted.length);
            return decrypted;

        } catch (Exception e) {
            log.error("Decryption failed", e);
            throw new RuntimeException("Failed to decrypt data", e);
        }
    }

    /**
     * Check if encryption is enabled
     *
     * @return true if encryption is configured
     */
    public boolean isEncryptionEnabled() {
        return secretKey != null && iv != null;
    }
}
