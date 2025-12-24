package com.ntu.loadbalancer.backend.services;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.zip.CRC32;

/**
 * CRC32 Checksum Validation Service
 * Validates file chunk integrity using CRC32 checksums
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 *
 * Features:
 * - Fast checksum calculation
 * - Detects data corruption
 * - Industry-standard algorithm
 */
@Service
@Slf4j
public class CRC32ValidationService {

    /**
     * Calculate CRC32 checksum for data
     *
     * @param data Data to calculate checksum for
     * @return CRC32 checksum value
     */
    public long calculateCRC32(byte[] data) {
        if (data == null || data.length == 0) {
            log.warn("Attempting to calculate CRC32 for null or empty data");
            return 0L;
        }

        CRC32 crc = new CRC32();
        crc.update(data);
        long checksum = crc.getValue();

        log.trace("Calculated CRC32 checksum: {} for {} bytes", checksum, data.length);
        return checksum;
    }

    /**
     * Validate data against expected CRC32 checksum
     *
     * @param data Data to validate
     * @param expectedCRC32 Expected checksum value
     * @return true if checksums match, false otherwise
     */
    public boolean validate(byte[] data, long expectedCRC32) {
        if (data == null) {
            log.error("Cannot validate null data");
            return false;
        }

        long calculatedCRC32 = calculateCRC32(data);
        boolean isValid = calculatedCRC32 == expectedCRC32;

        if (!isValid) {
            log.warn("CRC32 validation failed! Expected: {}, Got: {}",
                    expectedCRC32, calculatedCRC32);
        } else {
            log.debug("CRC32 validation successful for {} bytes", data.length);
        }

        return isValid;
    }

    /**
     * Calculate and validate in one step
     *
     * @param data Data to validate
     * @param expectedCRC32 Expected checksum
     * @return ValidationResult with details
     */
    public ValidationResult validateWithDetails(byte[] data, long expectedCRC32) {
        long calculated = calculateCRC32(data);
        boolean isValid = calculated == expectedCRC32;

        return new ValidationResult(
                isValid,
                calculated,
                expectedCRC32,
                data != null ? data.length : 0
        );
    }

    /**
     * Validation result details
     */
    public record ValidationResult(
            boolean isValid,
            long calculatedCRC32,
            long expectedCRC32,
            int dataSize
    ) {
        @Override
        public String toString() {
            return String.format("CRC32 Validation [Valid: %s, Expected: %d, Calculated: %d, Size: %d bytes]",
                    isValid, expectedCRC32, calculatedCRC32, dataSize);
        }
    }
}
