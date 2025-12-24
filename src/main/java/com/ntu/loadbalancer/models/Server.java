package com.ntu.loadbalancer.models;

import java.sql.Timestamp;

/**
 * Server model representing a file server in the load balancer system
 * Stores server information from the server_registry table
 *
 * Student ID: N1431074
 * Module: SOFT40051 - Advanced Software Engineering
 */
public class Server {
    private int serverId;
    private String endpoint;
    private String status;
    private double loadPercent;
    private double cpuUsage;
    private double memoryUsage;
    private int activeConnections;
    private Timestamp lastHealthCheck;
    private Timestamp registeredAt;

    // Default constructor
    public Server() {
    }

    // Constructor for new server registration
    public Server(String endpoint) {
        this.endpoint = endpoint;
        this.status = "UNKNOWN";
        this.loadPercent = 0.0;
        this.cpuUsage = 0.0;
        this.memoryUsage = 0.0;
        this.activeConnections = 0;
        this.registeredAt = new Timestamp(System.currentTimeMillis());
    }

    // Full constructor
    public Server(int serverId, String endpoint, String status, double loadPercent,
                  double cpuUsage, double memoryUsage, int activeConnections,
                  Timestamp lastHealthCheck, Timestamp registeredAt) {
        this.serverId = serverId;
        this.endpoint = endpoint;
        this.status = status;
        this.loadPercent = loadPercent;
        this.cpuUsage = cpuUsage;
        this.memoryUsage = memoryUsage;
        this.activeConnections = activeConnections;
        this.lastHealthCheck = lastHealthCheck;
        this.registeredAt = registeredAt;
    }

    // Getters
    public int getServerId() {
        return serverId;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public String getStatus() {
        return status;
    }

    public double getLoadPercent() {
        return loadPercent;
    }

    public double getCpuUsage() {
        return cpuUsage;
    }

    public double getMemoryUsage() {
        return memoryUsage;
    }

    public int getActiveConnections() {
        return activeConnections;
    }

    public Timestamp getLastHealthCheck() {
        return lastHealthCheck;
    }

    public Timestamp getRegisteredAt() {
        return registeredAt;
    }

    // Setters
    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setLoadPercent(double loadPercent) {
        this.loadPercent = loadPercent;
    }

    public void setCpuUsage(double cpuUsage) {
        this.cpuUsage = cpuUsage;
    }

    public void setMemoryUsage(double memoryUsage) {
        this.memoryUsage = memoryUsage;
    }

    public void setActiveConnections(int activeConnections) {
        this.activeConnections = activeConnections;
    }

    public void setLastHealthCheck(Timestamp lastHealthCheck) {
        this.lastHealthCheck = lastHealthCheck;
    }

    public void setRegisteredAt(Timestamp registeredAt) {
        this.registeredAt = registeredAt;
    }

    // Helper methods
    public String getFormattedLoadPercent() {
        return String.format("%.1f%%", loadPercent);
    }

    public String getFormattedCpuUsage() {
        return String.format("%.1f%%", cpuUsage);
    }

    public String getFormattedMemoryUsage() {
        return String.format("%.1f%%", memoryUsage);
    }

    public boolean isHealthy() {
        return "HEALTHY".equalsIgnoreCase(status);
    }

    @Override
    public String toString() {
        return "Server{" +
                "serverId=" + serverId +
                ", endpoint='" + endpoint + '\'' +
                ", status='" + status + '\'' +
                ", loadPercent=" + loadPercent +
                ", cpuUsage=" + cpuUsage +
                ", memoryUsage=" + memoryUsage +
                ", activeConnections=" + activeConnections +
                ", lastHealthCheck=" + lastHealthCheck +
                ", registeredAt=" + registeredAt +
                '}';
    }
}
