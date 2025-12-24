package com.ntu.loadbalancer.database;

import com.ntu.loadbalancer.models.Server;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Server operations
 * Handles database interactions for server_registry table
 *
 * Student ID: N1431074
 * Module: SOFT40051 - Advanced Software Engineering
 */
public class ServerDAO {

    private static final Logger logger = LoggerFactory.getLogger(ServerDAO.class);
    private final Connection connection;

    /**
     * Constructor with database connection
     * @param connection Database connection (MySQL)
     */
    public ServerDAO(Connection connection) {
        this.connection = connection;
    }

    /**
     * Default constructor
     * Creates own connection to MySQL for background services
     */
    public ServerDAO() {
        try {
            // Use same connection details as LoadBalancerController - MUST use 127.0.0.1 not localhost
            String url = "jdbc:mysql://127.0.0.1:3307/loadbalancer_db";  // Port 3307 (Docker MySQL)
            String user = "root";
            String password = "root";
            this.connection = DriverManager.getConnection(url, user, password);
            logger.info("ServerDAO created with new MySQL connection on port 3307");
        } catch (SQLException e) {
            logger.error("Failed to create ServerDAO connection", e);
            throw new RuntimeException("Cannot initialize ServerDAO", e);
        }
    }

    /**
     * Get all servers from the server_registry table
     * @return List of all servers
     */
    public List<Server> getAllServers() {
        List<Server> servers = new ArrayList<>();
        String query = "SELECT * FROM server_registry ORDER BY server_id";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                servers.add(extractServerFromResultSet(rs));
            }

            logger.info("Retrieved {} servers from database", servers.size());

        } catch (SQLException e) {
            logger.error("Error retrieving servers from database", e);
        }

        return servers;
    }

    /**
     * Get a server by ID
     * @param serverId Server ID
     * @return Server object or null if not found
     */
    public Server getServerById(int serverId) {
        String query = "SELECT * FROM server_registry WHERE server_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setInt(1, serverId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractServerFromResultSet(rs);
                }
            }

        } catch (SQLException e) {
            logger.error("Error retrieving server by ID: {}", serverId, e);
        }

        return null;
    }

    /**
     * Get a server by endpoint
     * @param endpoint Server endpoint URL
     * @return Server object or null if not found
     */
    public Server getServerByEndpoint(String endpoint) {
        String query = "SELECT * FROM server_registry WHERE endpoint = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, endpoint);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractServerFromResultSet(rs);
                }
            }

        } catch (SQLException e) {
            logger.error("Error retrieving server by endpoint: {}", endpoint, e);
        }

        return null;
    }

    /**
     * Add a new server to the registry
     * @param server Server to add
     * @return true if successful, false otherwise
     */
    public boolean addServer(Server server) {
        String query = "INSERT INTO server_registry (endpoint, status, load_percent, cpu_usage, " +
                      "memory_usage, active_connections, last_health_check, registered_at) " +
                      "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, server.getEndpoint());
            pstmt.setString(2, server.getStatus());
            pstmt.setDouble(3, server.getLoadPercent());
            pstmt.setDouble(4, server.getCpuUsage());
            pstmt.setDouble(5, server.getMemoryUsage());
            pstmt.setInt(6, server.getActiveConnections());
            pstmt.setTimestamp(7, server.getLastHealthCheck());
            pstmt.setTimestamp(8, server.getRegisteredAt());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        server.setServerId(generatedKeys.getInt(1));
                    }
                }
                logger.info("Server added successfully: {}", server.getEndpoint());
                return true;
            }

        } catch (SQLException e) {
            logger.error("Error adding server: {}", server.getEndpoint(), e);
        }

        return false;
    }

    /**
     * Update server information
     * @param server Server with updated information
     * @return true if successful, false otherwise
     */
    public boolean updateServer(Server server) {
        String query = "UPDATE server_registry SET endpoint = ?, status = ?, load_percent = ?, " +
                      "cpu_usage = ?, memory_usage = ?, active_connections = ?, last_health_check = ? " +
                      "WHERE server_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, server.getEndpoint());
            pstmt.setString(2, server.getStatus());
            pstmt.setDouble(3, server.getLoadPercent());
            pstmt.setDouble(4, server.getCpuUsage());
            pstmt.setDouble(5, server.getMemoryUsage());
            pstmt.setInt(6, server.getActiveConnections());
            pstmt.setTimestamp(7, server.getLastHealthCheck());
            pstmt.setInt(8, server.getServerId());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                logger.info("Server updated successfully: {}", server.getEndpoint());
                return true;
            }

        } catch (SQLException e) {
            logger.error("Error updating server: {}", server.getServerId(), e);
        }

        return false;
    }

    /**
     * Update server health status
     * @param serverId Server ID
     * @param status New status
     * @param loadPercent Load percentage
     * @param cpuUsage CPU usage
     * @param memoryUsage Memory usage
     * @param activeConnections Active connections
     * @return true if successful, false otherwise
     */
    public boolean updateServerHealth(int serverId, String status, double loadPercent,
                                     double cpuUsage, double memoryUsage, int activeConnections) {
        String query = "UPDATE server_registry SET status = ?, load_percent = ?, cpu_usage = ?, " +
                      "memory_usage = ?, active_connections = ?, last_health_check = ? " +
                      "WHERE server_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, status);
            pstmt.setDouble(2, loadPercent);
            pstmt.setDouble(3, cpuUsage);
            pstmt.setDouble(4, memoryUsage);
            pstmt.setInt(5, activeConnections);
            pstmt.setTimestamp(6, new Timestamp(System.currentTimeMillis()));
            pstmt.setInt(7, serverId);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            logger.error("Error updating server health: {}", serverId, e);
        }

        return false;
    }

    /**
     * Update server health using Server object
     * Overloaded method for HealthCheckScheduler
     *
     * @param server Server object with updated health data
     * @return true if successful, false otherwise
     */
    public boolean updateServerHealth(Server server) {
        return updateServerHealth(
            server.getServerId(),
            server.getStatus(),
            server.getLoadPercent(),
            server.getCpuUsage(),
            server.getMemoryUsage(),
            server.getActiveConnections()
        );
    }

    /**
     * Remove a server from the registry
     * @param serverId Server ID to remove
     * @return true if successful, false otherwise
     */
    public boolean removeServer(int serverId) {
        String query = "DELETE FROM server_registry WHERE server_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setInt(1, serverId);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                logger.info("Server removed successfully: {}", serverId);
                return true;
            }

        } catch (SQLException e) {
            logger.error("Error removing server: {}", serverId, e);
        }

        return false;
    }

    /**
     * Get all healthy servers
     * @return List of healthy servers
     */
    public List<Server> getHealthyServers() {
        List<Server> servers = new ArrayList<>();
        String query = "SELECT * FROM server_registry WHERE status = 'HEALTHY' ORDER BY load_percent";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                servers.add(extractServerFromResultSet(rs));
            }

            logger.info("Retrieved {} healthy servers", servers.size());

        } catch (SQLException e) {
            logger.error("Error retrieving healthy servers", e);
        }

        return servers;
    }

    /**
     * Get server with lowest load
     * @return Server with lowest load or null if none available
     */
    public Server getServerWithLowestLoad() {
        String query = "SELECT * FROM server_registry WHERE status = 'HEALTHY' " +
                      "ORDER BY load_percent ASC LIMIT 1";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            if (rs.next()) {
                return extractServerFromResultSet(rs);
            }

        } catch (SQLException e) {
            logger.error("Error retrieving server with lowest load", e);
        }

        return null;
    }

    /**
     * Extract Server object from ResultSet
     * @param rs ResultSet
     * @return Server object
     * @throws SQLException if error extracting data
     */
    private Server extractServerFromResultSet(ResultSet rs) throws SQLException {
        return new Server(
            rs.getInt("server_id"),
            rs.getString("endpoint"),
            rs.getString("status"),
            rs.getDouble("load_percent"),
            rs.getDouble("cpu_usage"),
            rs.getDouble("memory_usage"),
            rs.getInt("active_connections"),
            rs.getTimestamp("last_health_check"),
            rs.getTimestamp("registered_at")
        );
    }
}
