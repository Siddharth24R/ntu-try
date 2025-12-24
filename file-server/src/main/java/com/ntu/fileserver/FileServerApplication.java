package com.ntu.fileserver;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * File Server Application
 * Distributed file storage microservice
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 *
 * Features:
 * - Store encrypted file chunks
 * - Serve file chunks on request
 * - Health check endpoint
 * - Load reporting
 */
@SpringBootApplication
@Slf4j
public class FileServerApplication {

    public static void main(String[] args) {
        log.info("Starting File Server Application...");
        SpringApplication.run(FileServerApplication.class, args);
        log.info("File Server Application started successfully");
    }
}
