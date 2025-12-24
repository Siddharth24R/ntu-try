package com.ntu.loadbalancer.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/**
 * FileLockManager - Manages file locks using Semaphores
 * Prevents simultaneous read/write/delete conflicts
 *
 * CRITICAL: REAL concurrency control using Java Semaphores
 * NO fake locks - actual thread synchronization
 *
 * Student ID: N1431074
 * Module: SOFT40051 - Advanced Software Engineering
 *
 * Requirements:
 * - Requirement #9: Concurrency control with semaphores (Commendation level)
 */
public class FileLockManager {

    private static final Logger logger = LoggerFactory.getLogger(FileLockManager.class);

    // Map of filename -> Semaphore (one permit = exclusive access)
    private final ConcurrentHashMap<String, Semaphore> fileLocks = new ConcurrentHashMap<>();

    // Singleton instance
    private static FileLockManager instance;

    private FileLockManager() {}

    /**
     * Get singleton instance
     */
    public static synchronized FileLockManager getInstance() {
        if (instance == null) {
            instance = new FileLockManager();
        }
        return instance;
    }

    /**
     * Acquire lock on a file (REAL lock using Semaphore)
     *
     * @param filename Name of the file to lock
     * @param timeout Maximum time to wait for lock
     * @param unit Time unit
     * @return true if lock acquired, false if timeout
     * @throws InterruptedException if thread is interrupted while waiting
     */
    public boolean acquireLock(String filename, long timeout, TimeUnit unit)
            throws InterruptedException {

        logger.debug("Attempting to acquire lock on file: {}", filename);

        // Get or create semaphore for this file (1 permit = exclusive access)
        Semaphore semaphore = fileLocks.computeIfAbsent(filename, k -> new Semaphore(1, true));

        // Try to acquire the lock with timeout
        boolean acquired = semaphore.tryAcquire(timeout, unit);

        if (acquired) {
            logger.info("✓ Lock acquired on file: {}", filename);
        } else {
            logger.warn("✗ Failed to acquire lock on file: {} (timeout)", filename);
        }

        return acquired;
    }

    /**
     * Acquire lock without timeout (waits indefinitely)
     *
     * @param filename Name of the file to lock
     * @throws InterruptedException if thread is interrupted
     */
    public void acquireLock(String filename) throws InterruptedException {
        logger.debug("Acquiring lock on file: {} (no timeout)", filename);

        Semaphore semaphore = fileLocks.computeIfAbsent(filename, k -> new Semaphore(1, true));
        semaphore.acquire();

        logger.info("✓ Lock acquired on file: {}", filename);
    }

    /**
     * Release lock on a file
     *
     * @param filename Name of the file to unlock
     */
    public void releaseLock(String filename) {
        Semaphore semaphore = fileLocks.get(filename);

        if (semaphore == null) {
            logger.warn("Attempted to release non-existent lock on file: {}", filename);
            return;
        }

        semaphore.release();
        logger.info("✓ Lock released on file: {}", filename);

        // Clean up if no threads are waiting
        if (semaphore.availablePermits() == 1 && !semaphore.hasQueuedThreads()) {
            fileLocks.remove(filename);
            logger.debug("Removed lock for file: {} (no longer needed)", filename);
        }
    }

    /**
     * Check if file is currently locked
     *
     * @param filename Name of the file
     * @return true if file is locked by another thread
     */
    public boolean isLocked(String filename) {
        Semaphore semaphore = fileLocks.get(filename);
        if (semaphore == null) {
            return false;
        }

        return semaphore.availablePermits() == 0;
    }

    /**
     * Get number of threads waiting for lock on a file
     *
     * @param filename Name of the file
     * @return Number of waiting threads
     */
    public int getQueueLength(String filename) {
        Semaphore semaphore = fileLocks.get(filename);
        if (semaphore == null) {
            return 0;
        }

        return semaphore.getQueueLength();
    }

    /**
     * Execute operation with file lock (try-with-resources pattern)
     *
     * @param filename File to lock
     * @param operation Operation to execute while holding lock
     * @throws Exception if operation fails or lock cannot be acquired
     */
    public void executeWithLock(String filename, FileOperation operation) throws Exception {
        boolean lockAcquired = false;
        try {
            // Try to acquire lock with 30 second timeout
            lockAcquired = acquireLock(filename, 30, TimeUnit.SECONDS);

            if (!lockAcquired) {
                throw new Exception("Failed to acquire lock on file: " + filename +
                        " (timeout after 30 seconds)");
            }

            // Execute the operation while holding the lock
            operation.execute();

        } finally {
            if (lockAcquired) {
                releaseLock(filename);
            }
        }
    }

    /**
     * Functional interface for file operations
     */
    @FunctionalInterface
    public interface FileOperation {
        void execute() throws Exception;
    }

    /**
     * Clear all locks (use with caution - for testing/restart only)
     */
    public void clearAllLocks() {
        logger.warn("Clearing all file locks ({} files)", fileLocks.size());
        fileLocks.clear();
    }

    /**
     * Get statistics about current locks
     */
    public String getLockStatistics() {
        int totalLocks = fileLocks.size();
        int activeLocks = 0;
        int waitingThreads = 0;

        for (Semaphore semaphore : fileLocks.values()) {
            if (semaphore.availablePermits() == 0) {
                activeLocks++;
            }
            waitingThreads += semaphore.getQueueLength();
        }

        return String.format("FileLocks[total=%d, active=%d, waiting=%d threads]",
                totalLocks, activeLocks, waitingThreads);
    }

    @Override
    public String toString() {
        return getLockStatistics();
    }
}
