package com.ntu.loadbalancer.backend.repositories;

import com.ntu.loadbalancer.backend.models.ServerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA Repository for Servers
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 */
@Repository
public interface ServerRepository extends JpaRepository<ServerEntity, Integer> {

    Optional<ServerEntity> findByServerName(String serverName);

    Optional<ServerEntity> findByEndpoint(String endpoint);

    List<ServerEntity> findByStatus(ServerEntity.ServerStatus status);

    @Query("SELECT s FROM ServerEntity s WHERE s.status = 'HEALTHY' ORDER BY s.loadPercent ASC")
    List<ServerEntity> findHealthyServersOrderedByLoad();

    @Query("SELECT s FROM ServerEntity s WHERE s.status = 'HEALTHY' ORDER BY s.activeConnections ASC")
    List<ServerEntity> findHealthyServersOrderedByConnections();

    @Query("SELECT s FROM ServerEntity s WHERE s.status = 'HEALTHY' AND s.loadPercent < :maxLoad")
    List<ServerEntity> findAvailableServers(Double maxLoad);

    @Query("SELECT s FROM ServerEntity s WHERE s.lastHealthCheck < :threshold")
    List<ServerEntity> findStaleServers(LocalDateTime threshold);

    @Query("SELECT AVG(s.loadPercent) FROM ServerEntity s WHERE s.status = 'HEALTHY'")
    Double getAverageLoad();

    @Query("SELECT s FROM ServerEntity s WHERE s.status = 'HEALTHY' ORDER BY s.totalRequests ASC LIMIT 1")
    ServerEntity findLeastUsedServer();
}
