package com.ntu.loadbalancer.backend.services.scheduling;

import com.ntu.loadbalancer.backend.models.RequestEntity;
import com.ntu.loadbalancer.backend.models.ServerEntity;
import com.ntu.loadbalancer.backend.repositories.RequestRepository;
import com.ntu.loadbalancer.backend.repositories.ServerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.Semaphore;

/**
 * FCFS (First-Come-First-Served) Scheduling Algorithm
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 *
 * Features:
 * - Processes requests in the order they arrive (FIFO)
 * - Selects server with lowest load
 * - Semaphore-based concurrency control
 */
@Service("fcfsScheduler")
@Slf4j
@RequiredArgsConstructor
public class FCFSScheduler implements SchedulingStrategy {

    private final ServerRepository serverRepository;
    private final RequestRepository requestRepository;
    private final Semaphore semaphore = new Semaphore(10); // Max 10 concurrent requests

    @Override
    public ServerEntity selectServer(RequestEntity request) {
        try {
            // Acquire semaphore (concurrency control)
            semaphore.acquire();

            log.debug("FCFS: Selecting server for request {}", request.getRequestId());

            // Get healthy servers ordered by load
            List<ServerEntity> healthyServers = serverRepository.findHealthyServersOrderedByLoad();

            if (healthyServers.isEmpty()) {
                log.warn("FCFS: No healthy servers available");
                return null;
            }

            // Select server with lowest load (first in list)
            ServerEntity selectedServer = healthyServers.get(0);

            log.info("FCFS: Selected server {} (load: {}%)",
                    selectedServer.getServerName(),
                    selectedServer.getLoadPercent());

            return selectedServer;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("FCFS: Interrupted while acquiring semaphore", e);
            return null;
        } finally {
            semaphore.release();
        }
    }

    @Override
    public RequestEntity getNextRequest() {
        // Get requests in FIFO order
        List<RequestEntity> queuedRequests = requestRepository.findQueuedRequestsFCFS();

        if (queuedRequests.isEmpty()) {
            return null;
        }

        // Return first request (oldest)
        RequestEntity nextRequest = queuedRequests.get(0);

        log.debug("FCFS: Next request is {} (queued at: {})",
                nextRequest.getRequestId(),
                nextRequest.getQueuedAt());

        return nextRequest;
    }

    @Override
    public String getAlgorithmName() {
        return "FCFS (First-Come-First-Served)";
    }
}
