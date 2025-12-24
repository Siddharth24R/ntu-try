package com.ntu.loadbalancer.backend.services.scheduling;

import com.ntu.loadbalancer.backend.models.RequestEntity;
import com.ntu.loadbalancer.backend.models.ServerEntity;

/**
 * Strategy interface for load balancing scheduling algorithms
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 *
 * Supports:
 * - FCFS (First-Come-First-Served)
 * - SJN (Shortest Job Next)
 * - RR (Round Robin)
 * - AGING (Starvation Prevention)
 */
public interface SchedulingStrategy {

    /**
     * Select the best server for a given request
     *
     * @param request The request to be scheduled
     * @return The selected server, or null if no servers available
     */
    ServerEntity selectServer(RequestEntity request);

    /**
     * Get the next request to process from the queue
     *
     * @return The next request, or null if queue is empty
     */
    RequestEntity getNextRequest();

    /**
     * Get the algorithm name
     */
    String getAlgorithmName();
}
