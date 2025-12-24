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
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Round Robin Scheduling Algorithm
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 *
 * Features:
 * - Distributes requests evenly across servers
 * - Ensures fairness
 * - Simple and efficient
 */
@Service("roundRobinScheduler")
@Slf4j
@RequiredArgsConstructor
public class RoundRobinScheduler implements SchedulingStrategy {

    private final ServerRepository serverRepository;
    private final RequestRepository requestRepository;
    private final Semaphore semaphore = new Semaphore(10);
    private final AtomicInteger currentServerIndex = new AtomicInteger(0);

    @Override
    public ServerEntity selectServer(RequestEntity request) {
        try {
            semaphore.acquire();

            log.debug("RR: Selecting server for request {}", request.getRequestId());

            // Get all healthy servers
            List<ServerEntity> healthyServers = serverRepository.findHealthyServersOrderedByLoad();

            if (healthyServers.isEmpty()) {
                log.warn("RR: No healthy servers available");
                return null;
            }

            // Round-robin selection
            int index = currentServerIndex.getAndIncrement() % healthyServers.size();
            ServerEntity selectedServer = healthyServers.get(index);

            log.info("RR: Selected server {} (index: {}/{})",
                    selectedServer.getServerName(),
                    index,
                    healthyServers.size());

            return selectedServer;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("RR: Interrupted while acquiring semaphore", e);
            return null;
        } finally {
            semaphore.release();
        }
    }

    @Override
    public RequestEntity getNextRequest() {
        // Get requests in FIFO order (RR doesn't prioritize)
        List<RequestEntity> queuedRequests = requestRepository.findQueuedRequestsFCFS();

        if (queuedRequests.isEmpty()) {
            return null;
        }

        RequestEntity nextRequest = queuedRequests.get(0);

        log.debug("RR: Next request is {}", nextRequest.getRequestId());

        return nextRequest;
    }

    @Override
    public String getAlgorithmName() {
        return "RR (Round Robin)";
    }
}
