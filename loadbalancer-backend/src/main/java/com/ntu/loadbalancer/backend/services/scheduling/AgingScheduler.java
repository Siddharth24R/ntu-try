package com.ntu.loadbalancer.backend.services.scheduling;

import com.ntu.loadbalancer.backend.models.RequestEntity;
import com.ntu.loadbalancer.backend.models.ServerEntity;
import com.ntu.loadbalancer.backend.repositories.RequestRepository;
import com.ntu.loadbalancer.backend.repositories.ServerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.Semaphore;

/**
 * Aging Scheduler - Prevents Starvation
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 *
 * Features:
 * - Increases priority of waiting requests over time
 * - Prevents starvation of long jobs
 * - Dynamic priority calculation: priority = (1/estimatedTime) + (age * agingFactor)
 * - Scheduled aging increment every second
 */
@Service("agingScheduler")
@Slf4j
@RequiredArgsConstructor
public class AgingScheduler implements SchedulingStrategy {

    private final ServerRepository serverRepository;
    private final RequestRepository requestRepository;
    private final Semaphore semaphore = new Semaphore(10);

    @Value("${loadbalancer.scheduling.aging-factor:0.1}")
    private double agingFactor;

    /**
     * Scheduled task to increment ages of queued requests
     * Runs every 1 second
     */
    @Scheduled(fixedDelay = 1000)
    @Transactional
    public void incrementAges() {
        try {
            requestRepository.incrementAges(agingFactor);
            log.trace("Aging: Incremented ages for queued requests");
        } catch (Exception e) {
            log.error("Aging: Failed to increment ages", e);
        }
    }

    @Override
    public ServerEntity selectServer(RequestEntity request) {
        try {
            semaphore.acquire();

            log.debug("Aging: Selecting server for request {} (priority: {}, age: {})",
                    request.getRequestId(),
                    request.getPriority(),
                    request.getAge());

            // Get healthy servers ordered by load
            List<ServerEntity> healthyServers = serverRepository.findHealthyServersOrderedByLoad();

            if (healthyServers.isEmpty()) {
                log.warn("Aging: No healthy servers available");
                return null;
            }

            // Select server with lowest load
            ServerEntity selectedServer = healthyServers.get(0);

            log.info("Aging: Selected server {} for request with priority {}",
                    selectedServer.getServerName(),
                    request.getPriority());

            return selectedServer;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Aging: Interrupted while acquiring semaphore", e);
            return null;
        } finally {
            semaphore.release();
        }
    }

    @Override
    public RequestEntity getNextRequest() {
        // Get requests ordered by dynamic priority (highest first)
        List<RequestEntity> queuedRequests = requestRepository.findQueuedRequestsByPriority();

        if (queuedRequests.isEmpty()) {
            return null;
        }

        // Return highest priority request
        RequestEntity nextRequest = queuedRequests.get(0);

        log.debug("Aging: Next request is {} (priority: {}, age: {})",
                nextRequest.getRequestId(),
                nextRequest.getPriority(),
                nextRequest.getAge());

        return nextRequest;
    }

    @Override
    public String getAlgorithmName() {
        return "AGING (Starvation Prevention)";
    }
}
