package com.ntu.loadbalancer.models;

import java.sql.Timestamp;

/**
 * QueuedRequest model representing a pending request in the load balancer queue
 * Stores request information from the request_queue table
 *
 * Student ID: N1431074
 * Module: SOFT40051 - Advanced Software Engineering
 */
public class QueuedRequest {
    private int requestId;
    private String requestType;
    private String filename;
    private int userId;
    private String username;
    private int estimatedTime;
    private String priority;
    private String status;
    private Integer assignedServerId;
    private String assignedServerEndpoint;
    private Timestamp queuedAt;
    private Timestamp startedAt;
    private Timestamp completedAt;

    // Default constructor
    public QueuedRequest() {
    }

    // Constructor for new request
    public QueuedRequest(String requestType, String filename, int userId, int estimatedTime) {
        this.requestType = requestType;
        this.filename = filename;
        this.userId = userId;
        this.estimatedTime = estimatedTime;
        this.priority = "NORMAL";
        this.status = "QUEUED";
        this.queuedAt = new Timestamp(System.currentTimeMillis());
    }

    // Full constructor
    public QueuedRequest(int requestId, String requestType, String filename, int userId,
                        String username, int estimatedTime, String priority, String status,
                        Integer assignedServerId, String assignedServerEndpoint,
                        Timestamp queuedAt, Timestamp startedAt, Timestamp completedAt) {
        this.requestId = requestId;
        this.requestType = requestType;
        this.filename = filename;
        this.userId = userId;
        this.username = username;
        this.estimatedTime = estimatedTime;
        this.priority = priority;
        this.status = status;
        this.assignedServerId = assignedServerId;
        this.assignedServerEndpoint = assignedServerEndpoint;
        this.queuedAt = queuedAt;
        this.startedAt = startedAt;
        this.completedAt = completedAt;
    }

    // Getters
    public int getRequestId() {
        return requestId;
    }

    public String getRequestType() {
        return requestType;
    }

    public String getFilename() {
        return filename;
    }

    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public int getEstimatedTime() {
        return estimatedTime;
    }

    public String getPriority() {
        return priority;
    }

    public String getStatus() {
        return status;
    }

    public Integer getAssignedServerId() {
        return assignedServerId;
    }

    public String getAssignedServerEndpoint() {
        return assignedServerEndpoint;
    }

    public Timestamp getQueuedAt() {
        return queuedAt;
    }

    public Timestamp getStartedAt() {
        return startedAt;
    }

    public Timestamp getCompletedAt() {
        return completedAt;
    }

    // Setters
    public void setRequestId(int requestId) {
        this.requestId = requestId;
    }

    public void setRequestType(String requestType) {
        this.requestType = requestType;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setEstimatedTime(int estimatedTime) {
        this.estimatedTime = estimatedTime;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setAssignedServerId(Integer assignedServerId) {
        this.assignedServerId = assignedServerId;
    }

    public void setAssignedServerEndpoint(String assignedServerEndpoint) {
        this.assignedServerEndpoint = assignedServerEndpoint;
    }

    public void setQueuedAt(Timestamp queuedAt) {
        this.queuedAt = queuedAt;
    }

    public void setStartedAt(Timestamp startedAt) {
        this.startedAt = startedAt;
    }

    public void setCompletedAt(Timestamp completedAt) {
        this.completedAt = completedAt;
    }

    // Helper methods
    public String getFormattedEstimatedTime() {
        if (estimatedTime < 60) {
            return estimatedTime + "s";
        } else if (estimatedTime < 3600) {
            return (estimatedTime / 60) + "m " + (estimatedTime % 60) + "s";
        } else {
            return (estimatedTime / 3600) + "h " + ((estimatedTime % 3600) / 60) + "m";
        }
    }

    public String getAssignedServer() {
        return assignedServerEndpoint != null ? assignedServerEndpoint : "Not assigned";
    }

    public boolean isQueued() {
        return "QUEUED".equalsIgnoreCase(status);
    }

    public boolean isProcessing() {
        return "PROCESSING".equalsIgnoreCase(status);
    }

    public boolean isCompleted() {
        return "COMPLETED".equalsIgnoreCase(status);
    }

    @Override
    public String toString() {
        return "QueuedRequest{" +
                "requestId=" + requestId +
                ", requestType='" + requestType + '\'' +
                ", filename='" + filename + '\'' +
                ", userId=" + userId +
                ", username='" + username + '\'' +
                ", estimatedTime=" + estimatedTime +
                ", priority='" + priority + '\'' +
                ", status='" + status + '\'' +
                ", assignedServerId=" + assignedServerId +
                ", queuedAt=" + queuedAt +
                '}';
    }
}
