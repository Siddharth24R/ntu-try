package com.ntu.loadbalancer.database;

import com.ntu.loadbalancer.models.QueuedRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for QueuedRequest operations
 * Handles database interactions for request_queue table
 *
 * Student ID: N1431074
 * Module: SOFT40051 - Advanced Software Engineering
 */
public class RequestQueueDAO {

    private static final Logger logger = LoggerFactory.getLogger(RequestQueueDAO.class);
    private final Connection connection;

    /**
     * Constructor
     * @param connection Database connection (MySQL)
     */
    public RequestQueueDAO(Connection connection) {
        this.connection = connection;
    }

    /**
     * Get all queued requests
     * @return List of all queued requests
     */
    public List<QueuedRequest> getAllRequests() {
        List<QueuedRequest> requests = new ArrayList<>();
        String query = "SELECT rq.*, u.username FROM request_queue rq " +
                      "LEFT JOIN users u ON rq.user_id = u.user_id " +
                      "ORDER BY rq.queued_at DESC";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                requests.add(extractRequestFromResultSet(rs));
            }

            logger.info("Retrieved {} requests from queue", requests.size());

        } catch (SQLException e) {
            logger.error("Error retrieving requests from queue", e);
        }

        return requests;
    }

    /**
     * Get pending requests (QUEUED status)
     * @return List of pending requests
     */
    public List<QueuedRequest> getPendingRequests() {
        List<QueuedRequest> requests = new ArrayList<>();
        String query = "SELECT rq.*, u.username FROM request_queue rq " +
                      "LEFT JOIN users u ON rq.user_id = u.user_id " +
                      "WHERE rq.status = 'QUEUED' " +
                      "ORDER BY rq.priority DESC, rq.queued_at ASC";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                requests.add(extractRequestFromResultSet(rs));
            }

            logger.info("Retrieved {} pending requests", requests.size());

        } catch (SQLException e) {
            logger.error("Error retrieving pending requests", e);
        }

        return requests;
    }

    /**
     * Get processing requests
     * @return List of processing requests
     */
    public List<QueuedRequest> getProcessingRequests() {
        List<QueuedRequest> requests = new ArrayList<>();
        String query = "SELECT rq.*, u.username, s.endpoint as server_endpoint " +
                      "FROM request_queue rq " +
                      "LEFT JOIN users u ON rq.user_id = u.user_id " +
                      "LEFT JOIN server_registry s ON rq.assigned_server_id = s.server_id " +
                      "WHERE rq.status = 'PROCESSING' " +
                      "ORDER BY rq.started_at DESC";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                QueuedRequest request = extractRequestFromResultSet(rs);
                request.setAssignedServerEndpoint(rs.getString("server_endpoint"));
                requests.add(request);
            }

            logger.info("Retrieved {} processing requests", requests.size());

        } catch (SQLException e) {
            logger.error("Error retrieving processing requests", e);
        }

        return requests;
    }

    /**
     * Get a request by ID
     * @param requestId Request ID
     * @return QueuedRequest object or null if not found
     */
    public QueuedRequest getRequestById(int requestId) {
        String query = "SELECT rq.*, u.username, s.endpoint as server_endpoint " +
                      "FROM request_queue rq " +
                      "LEFT JOIN users u ON rq.user_id = u.user_id " +
                      "LEFT JOIN server_registry s ON rq.assigned_server_id = s.server_id " +
                      "WHERE rq.request_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setInt(1, requestId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    QueuedRequest request = extractRequestFromResultSet(rs);
                    request.setAssignedServerEndpoint(rs.getString("server_endpoint"));
                    return request;
                }
            }

        } catch (SQLException e) {
            logger.error("Error retrieving request by ID: {}", requestId, e);
        }

        return null;
    }

    /**
     * Add a new request to the queue
     * @param request Request to add
     * @return true if successful, false otherwise
     */
    public boolean addRequest(QueuedRequest request) {
        String query = "INSERT INTO request_queue (request_type, filename, user_id, estimated_time, " +
                      "priority, status, queued_at) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, request.getRequestType());
            pstmt.setString(2, request.getFilename());
            pstmt.setInt(3, request.getUserId());
            pstmt.setInt(4, request.getEstimatedTime());
            pstmt.setString(5, request.getPriority());
            pstmt.setString(6, request.getStatus());
            pstmt.setTimestamp(7, request.getQueuedAt());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        request.setRequestId(generatedKeys.getInt(1));
                    }
                }
                logger.info("Request added to queue: {} - {}", request.getRequestType(), request.getFilename());
                return true;
            }

        } catch (SQLException e) {
            logger.error("Error adding request to queue", e);
        }

        return false;
    }

    /**
     * Update request status
     * @param requestId Request ID
     * @param status New status
     * @return true if successful, false otherwise
     */
    public boolean updateRequestStatus(int requestId, String status) {
        String query = "UPDATE request_queue SET status = ? WHERE request_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, requestId);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                logger.info("Request status updated: {} -> {}", requestId, status);
                return true;
            }

        } catch (SQLException e) {
            logger.error("Error updating request status: {}", requestId, e);
        }

        return false;
    }

    /**
     * Assign request to a server
     * @param requestId Request ID
     * @param serverId Server ID
     * @return true if successful, false otherwise
     */
    public boolean assignRequestToServer(int requestId, int serverId) {
        String query = "UPDATE request_queue SET assigned_server_id = ?, status = 'PROCESSING', " +
                      "started_at = ? WHERE request_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setInt(1, serverId);
            pstmt.setTimestamp(2, new Timestamp(System.currentTimeMillis()));
            pstmt.setInt(3, requestId);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                logger.info("Request {} assigned to server {}", requestId, serverId);
                return true;
            }

        } catch (SQLException e) {
            logger.error("Error assigning request {} to server {}", requestId, serverId, e);
        }

        return false;
    }

    /**
     * Complete a request
     * @param requestId Request ID
     * @return true if successful, false otherwise
     */
    public boolean completeRequest(int requestId) {
        String query = "UPDATE request_queue SET status = 'COMPLETED', completed_at = ? " +
                      "WHERE request_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setTimestamp(1, new Timestamp(System.currentTimeMillis()));
            pstmt.setInt(2, requestId);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                logger.info("Request {} marked as completed", requestId);
                return true;
            }

        } catch (SQLException e) {
            logger.error("Error completing request: {}", requestId, e);
        }

        return false;
    }

    /**
     * Delete a request from the queue
     * @param requestId Request ID
     * @return true if successful, false otherwise
     */
    public boolean deleteRequest(int requestId) {
        String query = "DELETE FROM request_queue WHERE request_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setInt(1, requestId);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                logger.info("Request deleted from queue: {}", requestId);
                return true;
            }

        } catch (SQLException e) {
            logger.error("Error deleting request: {}", requestId, e);
        }

        return false;
    }

    /**
     * Get queue statistics
     * @return Array with [queued_count, processing_count, completed_count]
     */
    public int[] getQueueStatistics() {
        int[] stats = new int[3]; // [queued, processing, completed]
        String query = "SELECT status, COUNT(*) as count FROM request_queue " +
                      "WHERE status IN ('QUEUED', 'PROCESSING', 'COMPLETED') " +
                      "GROUP BY status";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                String status = rs.getString("status");
                int count = rs.getInt("count");

                switch (status) {
                    case "QUEUED":
                        stats[0] = count;
                        break;
                    case "PROCESSING":
                        stats[1] = count;
                        break;
                    case "COMPLETED":
                        stats[2] = count;
                        break;
                }
            }

        } catch (SQLException e) {
            logger.error("Error retrieving queue statistics", e);
        }

        return stats;
    }

    /**
     * Extract QueuedRequest object from ResultSet
     * @param rs ResultSet
     * @return QueuedRequest object
     * @throws SQLException if error extracting data
     */
    private QueuedRequest extractRequestFromResultSet(ResultSet rs) throws SQLException {
        QueuedRequest request = new QueuedRequest(
            rs.getInt("request_id"),
            rs.getString("request_type"),
            rs.getString("filename"),
            rs.getInt("user_id"),
            rs.getString("username"),
            rs.getInt("estimated_time"),
            rs.getString("priority"),
            rs.getString("status"),
            rs.getObject("assigned_server_id", Integer.class),
            null, // server endpoint will be set separately if needed
            rs.getTimestamp("queued_at"),
            rs.getTimestamp("started_at"),
            rs.getTimestamp("completed_at")
        );

        return request;
    }
}
