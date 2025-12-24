package com.ntu.loadbalancer.backend.controllers;

import com.ntu.loadbalancer.backend.models.ServerEntity;
import com.ntu.loadbalancer.backend.repositories.ServerRepository;
import com.ntu.loadbalancer.backend.services.HealthCheckService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Server Management REST Controller
 * Manages server registry and health monitoring
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 *
 * Endpoints:
 * - GET /api/servers - Get all servers
 * - GET /api/servers/{id} - Get server by ID
 * - POST /api/servers - Register new server
 * - PUT /api/servers/{id} - Update server
 * - DELETE /api/servers/{id} - Deregister server
 * - POST /api/servers/{id}/health - Trigger health check
 * - GET /api/servers/healthy - Get healthy servers only
 */
@RestController
@RequestMapping("/api/servers")
@RequiredArgsConstructor
@Slf4j
public class ServerController {

    private final ServerRepository serverRepository;
    private final HealthCheckService healthCheckService;

    /**
     * Get all registered servers
     *
     * GET /api/servers
     */
    @GetMapping
    public ResponseEntity<List<ServerEntity>> getAllServers() {
        log.debug("Retrieving all servers");
        List<ServerEntity> servers = serverRepository.findAll();
        return ResponseEntity.ok(servers);
    }

    /**
     * Get server by ID
     *
     * GET /api/servers/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ServerEntity> getServerById(@PathVariable Integer id) {
        log.debug("Retrieving server with ID: {}", id);
        Optional<ServerEntity> server = serverRepository.findById(id);

        return server.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get all healthy servers
     *
     * GET /api/servers/healthy
     */
    @GetMapping("/healthy")
    public ResponseEntity<List<ServerEntity>> getHealthyServers() {
        log.debug("Retrieving healthy servers");
        List<ServerEntity> servers = serverRepository.findHealthyServersOrderedByLoad();
        return ResponseEntity.ok(servers);
    }

    /**
     * Register a new server
     *
     * POST /api/servers
     *
     * Request Body:
     * {
     *   "serverName": "file-server-1",
     *   "endpoint": "http://file-server-1:8081",
     *   "maxConnections": 100
     * }
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> registerServer(@RequestBody ServerEntity server) {
        try {
            log.info("Registering new server: {}", server.getServerName());

            // Set initial status
            server.setStatus(ServerEntity.ServerStatus.UNKNOWN);
            server.setActiveConnections(0);
            server.setTotalRequests(0L);
            server.setFailedRequests(0L);

            ServerEntity savedServer = serverRepository.save(server);

            // Trigger immediate health check
            healthCheckService.checkServerHealth(savedServer);

            log.info("Server {} registered successfully with ID: {}",
                    savedServer.getServerName(), savedServer.getServerId());

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "message", "Server registered successfully",
                    "serverId", savedServer.getServerId(),
                    "serverName", savedServer.getServerName()
            ));

        } catch (Exception e) {
            log.error("Failed to register server", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "error", "Failed to register server",
                    "details", e.getMessage()
            ));
        }
    }

    /**
     * Update server details
     *
     * PUT /api/servers/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateServer(
            @PathVariable Integer id,
            @RequestBody ServerEntity serverUpdate) {

        try {
            log.info("Updating server with ID: {}", id);

            Optional<ServerEntity> existingServer = serverRepository.findById(id);

            if (existingServer.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                        "error", "Server not found",
                        "serverId", id
                ));
            }

            ServerEntity server = existingServer.get();

            // Update fields
            if (serverUpdate.getServerName() != null) {
                server.setServerName(serverUpdate.getServerName());
            }
            if (serverUpdate.getEndpoint() != null) {
                server.setEndpoint(serverUpdate.getEndpoint());
            }
            if (serverUpdate.getMaxConnections() != null) {
                server.setMaxConnections(serverUpdate.getMaxConnections());
            }

            serverRepository.save(server);

            log.info("Server {} updated successfully", id);

            return ResponseEntity.ok(Map.of(
                    "message", "Server updated successfully",
                    "serverId", id
            ));

        } catch (Exception e) {
            log.error("Failed to update server {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "error", "Failed to update server",
                    "details", e.getMessage()
            ));
        }
    }

    /**
     * Deregister a server
     *
     * DELETE /api/servers/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deregisterServer(@PathVariable Integer id) {
        try {
            log.info("Deregistering server with ID: {}", id);

            Optional<ServerEntity> server = serverRepository.findById(id);

            if (server.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                        "error", "Server not found",
                        "serverId", id
                ));
            }

            serverRepository.deleteById(id);

            log.info("Server {} deregistered successfully", id);

            return ResponseEntity.ok(Map.of(
                    "message", "Server deregistered successfully",
                    "serverId", id
            ));

        } catch (Exception e) {
            log.error("Failed to deregister server {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "error", "Failed to deregister server",
                    "details", e.getMessage()
            ));
        }
    }

    /**
     * Trigger health check for specific server
     *
     * POST /api/servers/{id}/health
     */
    @PostMapping("/{id}/health")
    public ResponseEntity<Map<String, Object>> checkServerHealth(@PathVariable Integer id) {
        try {
            log.info("Triggering health check for server ID: {}", id);

            Optional<ServerEntity> serverOpt = serverRepository.findById(id);

            if (serverOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                        "error", "Server not found",
                        "serverId", id
                ));
            }

            ServerEntity server = serverOpt.get();
            healthCheckService.checkServerHealth(server);

            // Reload to get updated status
            server = serverRepository.findById(id).orElseThrow();

            return ResponseEntity.ok(Map.of(
                    "message", "Health check completed",
                    "serverId", id,
                    "status", server.getStatus(),
                    "loadPercent", server.getLoadPercent()
            ));

        } catch (Exception e) {
            log.error("Failed to check health for server {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "error", "Failed to check server health",
                    "details", e.getMessage()
            ));
        }
    }

    /**
     * Get server statistics
     *
     * GET /api/servers/{id}/stats
     */
    @GetMapping("/{id}/stats")
    public ResponseEntity<Map<String, Object>> getServerStats(@PathVariable Integer id) {
        log.debug("Retrieving statistics for server ID: {}", id);

        Optional<ServerEntity> serverOpt = serverRepository.findById(id);

        if (serverOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "error", "Server not found",
                    "serverId", id
            ));
        }

        ServerEntity server = serverOpt.get();

        return ResponseEntity.ok(Map.of(
                "serverId", server.getServerId(),
                "serverName", server.getServerName(),
                "status", server.getStatus(),
                "loadPercent", server.getLoadPercent(),
                "activeConnections", server.getActiveConnections(),
                "totalRequests", server.getTotalRequests(),
                "failedRequests", server.getFailedRequests(),
                "successRate", server.getTotalRequests() > 0
                        ? ((server.getTotalRequests() - server.getFailedRequests()) * 100.0 / server.getTotalRequests())
                        : 0.0
        ));
    }
}
