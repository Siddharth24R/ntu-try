package com.ntu.loadbalancer.backend.controllers;

import com.ntu.loadbalancer.backend.models.RequestEntity;
import com.ntu.loadbalancer.backend.models.ServerEntity;
import com.ntu.loadbalancer.backend.repositories.RequestRepository;
import com.ntu.loadbalancer.backend.services.LoadBalancerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Load Balancer REST Controller
 * Exposes load balancing functionality via REST APIs
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 *
 * Endpoints:
 * - GET /api/loadbalancer/algorithm - Get current algorithm
 * - POST /api/loadbalancer/algorithm - Switch algorithm
 * - POST /api/loadbalancer/enqueue - Add request to queue
 * - POST /api/loadbalancer/process - Process next request
 * - GET /api/loadbalancer/statistics - Get load balancer stats
 * - GET /api/loadbalancer/queue/status - Get queue status
 */
@RestController
@RequestMapping("/api/loadbalancer")
@RequiredArgsConstructor
@Slf4j
public class LoadBalancerController {

    private final LoadBalancerService loadBalancerService;
    private final RequestRepository requestRepository;

    /**
     * Get current scheduling algorithm
     *
     * GET /api/loadbalancer/algorithm
     *
     * Response:
     * {
     *   "algorithm": "FCFS"
     * }
     */
    @GetMapping("/algorithm")
    public ResponseEntity<Map<String, String>> getCurrentAlgorithm() {
        String algorithm = loadBalancerService.getCurrentAlgorithmName();
        log.info("Retrieved current algorithm: {}", algorithm);
        return ResponseEntity.ok(Map.of("algorithm", algorithm));
    }

    /**
     * Switch scheduling algorithm
     *
     * POST /api/loadbalancer/algorithm?algorithm=FCFS
     *
     * Request Parameters:
     * - algorithm: FCFS, SJN, RR, AGING
     *
     * Response:
     * {
     *   "message": "Switched to FCFS",
     *   "algorithm": "FCFS"
     * }
     */
    @PostMapping("/algorithm")
    public ResponseEntity<Map<String, String>> setAlgorithm(@RequestParam String algorithm) {
        try {
            log.info("Switching algorithm to: {}", algorithm);
            loadBalancerService.switchAlgorithm(algorithm);
            String newAlgorithm = loadBalancerService.getCurrentAlgorithmName();

            return ResponseEntity.ok(Map.of(
                    "message", "Switched to " + newAlgorithm,
                    "algorithm", newAlgorithm
            ));

        } catch (IllegalArgumentException e) {
            log.error("Invalid algorithm: {}", algorithm, e);
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Invalid algorithm: " + algorithm,
                    "validOptions", "FCFS, SJN, RR, AGING"
            ));
        }
    }

    /**
     * Enqueue a new request
     *
     * POST /api/loadbalancer/enqueue
     *
     * Request Body:
     * {
     *   "requestType": "FILE_UPLOAD",
     *   "userId": 1,
     *   "estimatedTimeMs": 2000,
     *   "priority": 5
     * }
     *
     * Response:
     * {
     *   "requestId": 123,
     *   "status": "QUEUED",
     *   "message": "Request enqueued successfully"
     * }
     */
    @PostMapping("/enqueue")
    public ResponseEntity<Map<String, Object>> enqueueRequest(@RequestBody RequestEntity request) {
        try {
            log.info("Enqueueing request: {}", request.getRequestType());

            // Save request to queue
            RequestEntity savedRequest = requestRepository.save(request);

            log.info("Request {} enqueued successfully", savedRequest.getRequestId());

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "requestId", savedRequest.getRequestId(),
                    "status", savedRequest.getStatus(),
                    "message", "Request enqueued successfully"
            ));

        } catch (Exception e) {
            log.error("Failed to enqueue request", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "error", "Failed to enqueue request",
                    "details", e.getMessage()
            ));
        }
    }

    /**
     * Process next request from queue
     *
     * POST /api/loadbalancer/process
     *
     * Response:
     * {
     *   "message": "Processing started",
     *   "queueSize": 5
     * }
     */
    @PostMapping("/process")
    public ResponseEntity<Map<String, Object>> processNextRequest() {
        try {
            log.info("Processing next request from queue");

            loadBalancerService.processNextRequest();

            Long queueSize = requestRepository.countQueuedRequests();

            return ResponseEntity.ok(Map.of(
                    "message", "Processing started",
                    "queueSize", queueSize != null ? queueSize : 0
            ));

        } catch (Exception e) {
            log.error("Failed to process request", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "error", "Failed to process request",
                    "details", e.getMessage()
            ));
        }
    }

    /**
     * Start auto-processing mode
     *
     * POST /api/loadbalancer/start-auto-processing
     */
    @PostMapping("/start-auto-processing")
    public ResponseEntity<Map<String, String>> startAutoProcessing() {
        try {
            log.info("Starting auto-processing mode");
            loadBalancerService.startAutoProcessing();

            return ResponseEntity.ok(Map.of(
                    "message", "Auto-processing started",
                    "status", "RUNNING"
            ));

        } catch (Exception e) {
            log.error("Failed to start auto-processing", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "error", "Failed to start auto-processing",
                    "details", e.getMessage()
            ));
        }
    }

    /**
     * Get load balancer statistics
     *
     * GET /api/loadbalancer/statistics
     *
     * Response:
     * {
     *   "currentAlgorithm": "FCFS",
     *   "queuedRequests": 5,
     *   "processingRequests": 2,
     *   "averageProcessingTimeMs": 2543.5,
     *   "averageServerLoad": 45.2
     * }
     */
    @GetMapping("/statistics")
    public ResponseEntity<LoadBalancerService.LoadBalancerStatistics> getStatistics() {
        log.debug("Retrieving load balancer statistics");
        LoadBalancerService.LoadBalancerStatistics stats = loadBalancerService.getStatistics();
        return ResponseEntity.ok(stats);
    }

    /**
     * Get queue status details
     *
     * GET /api/loadbalancer/queue/status
     *
     * Response:
     * {
     *   "queued": 5,
     *   "processing": 2,
     *   "completed": 100,
     *   "failed": 3
     * }
     */
    @GetMapping("/queue/status")
    public ResponseEntity<QueueStatus> getQueueStatus() {
        log.debug("Retrieving queue status");

        Long queued = requestRepository.countQueuedRequests();
        Long processing = requestRepository.countProcessingRequests();
        Long completed = requestRepository.countByStatus(RequestEntity.RequestStatus.COMPLETED);
        Long failed = requestRepository.countByStatus(RequestEntity.RequestStatus.FAILED);

        QueueStatus status = new QueueStatus(
                queued != null ? queued : 0,
                processing != null ? processing : 0,
                completed != null ? completed : 0,
                failed != null ? failed : 0
        );

        return ResponseEntity.ok(status);
    }

    /**
     * Queue status response
     */
    public record QueueStatus(
            long queued,
            long processing,
            long completed,
            long failed
    ) {
        public long total() {
            return queued + processing + completed + failed;
        }
    }
}
