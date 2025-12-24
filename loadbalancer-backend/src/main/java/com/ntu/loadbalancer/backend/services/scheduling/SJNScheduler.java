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
 * SJN (Shortest Job Next) Scheduling Algorithm
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 *
 * Features:
 * - Processes shortest jobs first (by estimated time)
 * - Minimizes average waiting time
 * - Risk of starvation for long jobs (mitigated by aging)
 */
@Service("sjnScheduler")
@Slf4j
@RequiredArgsConstructor
public class SJNScheduler implements SchedulingStrategy {

    private final ServerRepository serverRepository;
    private final RequestRepository requestRepository;
    private final Semaphore semaphore = new Semaphore(10);

    @Override
    public ServerEntity selectServer(RequestEntity request) {
        try {
            semaphore.acquire();

            log.debug("SJN: Selecting server for request {} (est. time: {}ms)",
                    request.getRequestId(),
                    request.getEstimatedTimeMs());

            // Get healthy servers ordered by load
            List<ServerEntity> healthyServers = serverRepository.findHealthyServersOrderedByLoad();

            if (healthyServers.isEmpty()) {
                log.warn("SJN: No healthy servers available");
                return null;
            }

            // Select server with lowest load
            ServerEntity selectedServer = healthyServers.get(0);

            log.info("SJN: Selected server {} for job with est. time {}ms",
                    selectedServer.getServerName(),
                    request.getEstimatedTimeMs());

            return selectedServer;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("SJN: Interrupted while acquiring semaphore", e);
            return null;
        } finally {
            semaphore.release();
        }
    }

    @Override
    public RequestEntity getNextRequest() {
        // Get requests ordered by estimated time (shortest first)
        List<RequestEntity> queuedRequests = requestRepository.findQueuedRequestsSJN();

        if (queuedRequests.isEmpty()) {
            return null;
        }

        // Return shortest job
        RequestEntity nextRequest = queuedRequests.get(0);

        log.debug("SJN: Next request is {} (est. time: {}ms)",
                nextRequest.getRequestId(),
                nextRequest.getEstimatedTimeMs());

        return nextRequest;
    }

    @Override
    public String getAlgorithmName() {
        return "SJN (Shortest Job Next)";
    }
}
