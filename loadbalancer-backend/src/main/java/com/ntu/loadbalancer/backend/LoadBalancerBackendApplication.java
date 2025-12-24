package com.ntu.loadbalancer.backend;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.client.RestTemplate;

/**
 * Load Balancer Backend Application
 * Main Spring Boot application entry point
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 *
 * Features:
 * - REST API for load balancing
 * - Multiple scheduling algorithms (FCFS, SJN, RR, AGING)
 * - File chunking, encryption, CRC32 validation
 * - Server health monitoring
 * - Request queue management
 * - Scheduled tasks enabled
 */
@SpringBootApplication
@EnableScheduling
@Slf4j
public class LoadBalancerBackendApplication {

    public static void main(String[] args) {
        log.info("Starting Load Balancer Backend Application...");
        SpringApplication.run(LoadBalancerBackendApplication.class, args);
        log.info("Load Balancer Backend Application started successfully");
    }

    /**
     * RestTemplate bean for HTTP requests
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
