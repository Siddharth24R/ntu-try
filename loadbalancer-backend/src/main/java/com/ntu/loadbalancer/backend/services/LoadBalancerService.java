package com.ntu.loadbalancer.backend.services;

import com.ntu.loadbalancer.backend.models.RequestEntity;
import com.ntu.loadbalancer.backend.models.ServerEntity;
import com.ntu.loadbalancer.backend.repositories.RequestRepository;
import com.ntu.loadbalancer.backend.repositories.ServerRepository;
import com.ntu.loadbalancer.backend.services.scheduling.SchedulingStrategy;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Main Load Balancer Service
 * Coordinates request scheduling and server assignment
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 *
 * Features:
 * - Dynamic algorithm switching (FCFS, SJN, RR, AGING)
 * - Server assignment based on current algorithm
 * - Concurrent request processing
 * - Artificial delay simulation
 * - Request status tracking
 */
@Service
@Slf4j
public class LoadBalancerService {

    private final Map<String, SchedulingStrategy> schedulers;
    private final ServerRepository serverRepository;
    private final RequestRepository requestRepository;
    private final DelaySimulatorService delaySimulator;

    private SchedulingStrategy currentScheduler;
    private final ExecutorService executorService;

    @Value("${loadbalancer.scheduling.algorithm:FCFS}")
    private String defaultAlgorithm;

    @Value("${loadbalancer.scheduling.max-concurrent-requests:10}")
    private int maxConcurrentRequests;

    public LoadBalancerService(
            Map<String, SchedulingStrategy> schedulers,
            ServerRepository serverRepository,
            RequestRepository requestRepository,
            DelaySimulatorService delaySimulator) {

        this.schedulers = schedulers;
        this.serverRepository = serverRepository;
        this.requestRepository = requestRepository;
        this.delaySimulator = delaySimulator;
        this.executorService = Executors.newFixedThreadPool(maxConcurrentRequests);
    }

    /**
     * Initialize with configured algorithm
     */
    @PostConstruct
    public void init() {
        switchAlgorithm(defaultAlgorithm);
        log.info("Load Balancer Service initialized with algorithm: {}",
                currentScheduler.getAlgorithmName());
    }

    /**
     * Switch scheduling algorithm
     *
     * @param algorithm Algorithm name (FCFS, SJN, RR, AGING)
     */
    public void switchAlgorithm(String algorithm) {
        String schedulerBean = switch (algorithm.toUpperCase()) {
            case "FCFS" -> "fcfsScheduler";
            case "SJN" -> "sjnScheduler";
            case "RR", "ROUNDROBIN" -> "roundRobinScheduler";
            case "AGING" -> "agingScheduler";
            default -> throw new IllegalArgumentException("Unknown algorithm: " + algorithm);
        };

        SchedulingStrategy newScheduler = schedulers.get(schedulerBean);
        if (newScheduler == null) {
            throw new IllegalStateException("Scheduler bean not found: " + schedulerBean);
        }

        this.currentScheduler = newScheduler;
        log.info("Switched to scheduling algorithm: {}", currentScheduler.getAlgorithmName());
    }

    /**
     * Get current algorithm name
     */
    public String getCurrentAlgorithmName() {
        return currentScheduler != null ? currentScheduler.getAlgorithmName() : "NONE";
    }

    /**
     * Assign a server to a request
     *
     * @param request Request to process
     * @return Assigned server
     */
    @Transactional
    public ServerEntity assignServer(RequestEntity request) {
        log.info("Assigning server for request {} using {}",
                request.getRequestId(), currentScheduler.getAlgorithmName());

        // Select server using current algorithm
        ServerEntity server = currentScheduler.selectServer(request);

        if (server == null) {
            log.error("No healthy server available for request {}", request.getRequestId());
            request.markFailed("No healthy servers available");
            requestRepository.save(request);
            return null;
        }

        // Mark request as started
        request.markStarted(server.getServerId());
        requestRepository.save(request);

        // Update server metrics
        server.setActiveConnections(server.getActiveConnections() + 1);
        serverRepository.save(server);

        log.info("Assigned request {} to server {} ({})",
                request.getRequestId(), server.getServerName(), server.getEndpoint());

        return server;
    }

    /**
     * Process next request from queue
     */
    @Transactional
    public void processNextRequest() {
        // Get next request using current scheduler
        RequestEntity request = currentScheduler.getNextRequest();

        if (request == null) {
            log.debug("No requests in queue");
            return;
        }

        // Submit to executor for async processing
        executorService.submit(() -> processRequestAsync(request));
    }

    /**
     * Process request asynchronously
     */
    private void processRequestAsync(RequestEntity request) {
        try {
            log.info("Processing request {} asynchronously", request.getRequestId());

            // Assign server
            ServerEntity server = assignServer(request);
            if (server == null) {
                return; // Already marked as failed
            }

            // Simulate network/processing delay
            delaySimulator.simulateProcessingDelay(
                    String.format("Request %d (%s)", request.getRequestId(), request.getRequestType())
            );

            // Mark request as completed
            request.markCompleted();
            requestRepository.save(request);

            // Update server metrics
            server.setActiveConnections(server.getActiveConnections() - 1);
            server.incrementRequests(true);
            serverRepository.save(server);

            log.info("Successfully processed request {} on server {} (took {} ms)",
                    request.getRequestId(), server.getServerName(), request.getActualTimeMs());

        } catch (Exception e) {
            log.error("Failed to process request {}", request.getRequestId(), e);
            request.markFailed(e.getMessage());
            requestRepository.save(request);

            // Update server failure count
            if (request.getAssignedServerId() != null) {
                serverRepository.findById(request.getAssignedServerId()).ifPresent(server -> {
                    server.incrementRequests(false);
                    serverRepository.save(server);
                });
            }
        }
    }

    /**
     * Start auto-processing requests from queue
     */
    public void startAutoProcessing() {
        executorService.submit(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    processNextRequest();
                    Thread.sleep(100); // Check queue every 100ms
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });

        log.info("Started auto-processing of request queue");
    }

    /**
     * Get load balancer statistics
     */
    public LoadBalancerStatistics getStatistics() {
        Long queuedCount = requestRepository.countQueuedRequests();
        Long processingCount = requestRepository.countProcessingRequests();
        Double avgProcessingTime = requestRepository.getAverageProcessingTime();
        Double avgServerLoad = serverRepository.getAverageLoad();

        return new LoadBalancerStatistics(
                currentScheduler.getAlgorithmName(),
                queuedCount != null ? queuedCount : 0,
                processingCount != null ? processingCount : 0,
                avgProcessingTime != null ? avgProcessingTime : 0.0,
                avgServerLoad != null ? avgServerLoad : 0.0
        );
    }

    /**
     * Load balancer statistics record
     */
    public record LoadBalancerStatistics(
            String currentAlgorithm,
            long queuedRequests,
            long processingRequests,
            double averageProcessingTimeMs,
            double averageServerLoad
    ) {
        @Override
        public String toString() {
            return String.format("Algorithm: %s, Queued: %d, Processing: %d, Avg Time: %.0f ms, Avg Load: %.1f%%",
                    currentAlgorithm, queuedRequests, processingRequests,
                    averageProcessingTimeMs, averageServerLoad);
        }
    }
}
