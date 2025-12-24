package com.ntu.loadbalancer.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * HostManager - Docker container management using ProcessBuilder
 *
 * This class manages Docker containers for the file server instances.
 * Uses ProcessBuilder (NOT Docker Java SDK) as per coursework requirements.
 *
 * Features:
 * - Start/stop/remove containers
 * - List running containers
 * - Check container status
 * - Execute commands inside containers
 *
 * CRITICAL: Uses ProcessBuilder only (no Docker SDK allowed)
 * REQUIREMENT: Satisfies load balancer server management (#10, #11, #12)
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 */
public class HostManager {

    private static final Logger logger = LoggerFactory.getLogger(HostManager.class);
    private static final int COMMAND_TIMEOUT_SECONDS = 30;

    /**
     * Start a new Docker container
     *
     * @param containerName Name for the container
     * @param imageName Docker image to use (default: ubuntu:latest)
     * @param ports Port mappings (e.g., "8080:80")
     * @return Container ID if successful
     * @throws Exception if container fails to start
     */
    public String startContainer(String containerName, String imageName, String ports) throws Exception {
        logger.info("Starting container: {} with image: {}", containerName, imageName);

        List<String> command = new ArrayList<>();
        command.add("docker");
        command.add("run");
        command.add("-d"); // Detached mode
        command.add("--name");
        command.add(containerName);

        // Add port mappings if provided
        if (ports != null && !ports.isEmpty()) {
            command.add("-p");
            command.add(ports);
        }

        // Add image name
        command.add(imageName != null ? imageName : "ubuntu:latest");

        // Keep container running
        command.add("sleep");
        command.add("infinity");

        String output = executeDockerCommand(command);

        if (output != null && !output.trim().isEmpty()) {
            logger.info("Container started successfully: {} (ID: {})", containerName, output.trim());
            return output.trim(); // Returns container ID
        } else {
            throw new Exception("Failed to start container: " + containerName);
        }
    }

    /**
     * Start a container with default settings
     *
     * @param containerName Name for the container
     * @return Container ID if successful
     * @throws Exception if container fails to start
     */
    public String startContainer(String containerName) throws Exception {
        return startContainer(containerName, "ubuntu:latest", null);
    }

    /**
     * Stop a running Docker container
     *
     * @param containerName Name of the container to stop
     * @throws Exception if container fails to stop
     */
    public void stopContainer(String containerName) throws Exception {
        logger.info("Stopping container: {}", containerName);

        List<String> command = new ArrayList<>();
        command.add("docker");
        command.add("stop");
        command.add(containerName);

        executeDockerCommand(command);
        logger.info("Container stopped successfully: {}", containerName);
    }

    /**
     * Remove a Docker container (must be stopped first)
     *
     * @param containerName Name of the container to remove
     * @param force Force removal even if running
     * @throws Exception if container fails to be removed
     */
    public void removeContainer(String containerName, boolean force) throws Exception {
        logger.info("Removing container: {} (force: {})", containerName, force);

        List<String> command = new ArrayList<>();
        command.add("docker");
        command.add("rm");

        if (force) {
            command.add("-f"); // Force removal
        }

        command.add(containerName);

        executeDockerCommand(command);
        logger.info("Container removed successfully: {}", containerName);
    }

    /**
     * Remove a container (default: not forced)
     *
     * @param containerName Name of the container to remove
     * @throws Exception if container fails to be removed
     */
    public void removeContainer(String containerName) throws Exception {
        removeContainer(containerName, false);
    }

    /**
     * List all running Docker containers
     *
     * @return List of container names
     * @throws Exception if command fails
     */
    public List<String> listContainers() throws Exception {
        logger.info("Listing running containers");

        List<String> command = new ArrayList<>();
        command.add("docker");
        command.add("ps");
        command.add("--format");
        command.add("{{.Names}}");

        String output = executeDockerCommand(command);
        List<String> containers = new ArrayList<>();

        if (output != null && !output.trim().isEmpty()) {
            String[] lines = output.split("\n");
            for (String line : lines) {
                if (!line.trim().isEmpty()) {
                    containers.add(line.trim());
                }
            }
        }

        logger.info("Found {} running containers", containers.size());
        return containers;
    }

    /**
     * List all containers (including stopped ones)
     *
     * @return List of container names
     * @throws Exception if command fails
     */
    public List<String> listAllContainers() throws Exception {
        logger.info("Listing all containers (including stopped)");

        List<String> command = new ArrayList<>();
        command.add("docker");
        command.add("ps");
        command.add("-a"); // All containers
        command.add("--format");
        command.add("{{.Names}}");

        String output = executeDockerCommand(command);
        List<String> containers = new ArrayList<>();

        if (output != null && !output.trim().isEmpty()) {
            String[] lines = output.split("\n");
            for (String line : lines) {
                if (!line.trim().isEmpty()) {
                    containers.add(line.trim());
                }
            }
        }

        logger.info("Found {} total containers", containers.size());
        return containers;
    }

    /**
     * Get container status
     *
     * @param containerName Name of the container
     * @return Status string (running, exited, etc.) or null if not found
     * @throws Exception if command fails
     */
    public String getContainerStatus(String containerName) throws Exception {
        logger.info("Checking status of container: {}", containerName);

        List<String> command = new ArrayList<>();
        command.add("docker");
        command.add("inspect");
        command.add("--format");
        command.add("{{.State.Status}}");
        command.add(containerName);

        try {
            String output = executeDockerCommand(command);
            if (output != null && !output.trim().isEmpty()) {
                return output.trim();
            }
        } catch (Exception e) {
            logger.warn("Container not found: {}", containerName);
            return null;
        }

        return null;
    }

    /**
     * Check if Docker is installed and running
     *
     * @return true if Docker is available
     */
    public boolean isDockerAvailable() {
        try {
            List<String> command = new ArrayList<>();
            command.add("docker");
            command.add("version");

            String output = executeDockerCommand(command);
            return output != null && output.contains("Docker version");

        } catch (Exception e) {
            logger.warn("Docker is not available: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Get Docker version information
     *
     * @return Docker version string
     * @throws Exception if Docker is not available
     */
    public String getDockerVersion() throws Exception {
        List<String> command = new ArrayList<>();
        command.add("docker");
        command.add("--version");

        return executeDockerCommand(command).trim();
    }

    /**
     * Execute a command inside a running container
     *
     * @param containerName Name of the container
     * @param commandToExecute Command to execute
     * @return Command output
     * @throws Exception if execution fails
     */
    public String executeInContainer(String containerName, String commandToExecute) throws Exception {
        logger.info("Executing in container {}: {}", containerName, commandToExecute);

        List<String> command = new ArrayList<>();
        command.add("docker");
        command.add("exec");
        command.add(containerName);
        command.add("sh");
        command.add("-c");
        command.add(commandToExecute);

        return executeDockerCommand(command);
    }

    /**
     * Get container logs
     *
     * @param containerName Name of the container
     * @param lines Number of lines to retrieve (0 for all)
     * @return Container logs
     * @throws Exception if command fails
     */
    public String getContainerLogs(String containerName, int lines) throws Exception {
        logger.info("Getting logs for container: {} (last {} lines)", containerName, lines);

        List<String> command = new ArrayList<>();
        command.add("docker");
        command.add("logs");

        if (lines > 0) {
            command.add("--tail");
            command.add(String.valueOf(lines));
        }

        command.add(containerName);

        return executeDockerCommand(command);
    }

    /**
     * Restart a container
     *
     * @param containerName Name of the container to restart
     * @throws Exception if restart fails
     */
    public void restartContainer(String containerName) throws Exception {
        logger.info("Restarting container: {}", containerName);

        List<String> command = new ArrayList<>();
        command.add("docker");
        command.add("restart");
        command.add(containerName);

        executeDockerCommand(command);
        logger.info("Container restarted successfully: {}", containerName);
    }

    /**
     * Execute a Docker command using ProcessBuilder
     * CORE METHOD - Uses ProcessBuilder as required by coursework
     *
     * @param command List of command parts
     * @return Command output
     * @throws Exception if execution fails
     */
    private String executeDockerCommand(List<String> command) throws Exception {
        ProcessBuilder pb = new ProcessBuilder(command);
        pb.redirectErrorStream(true); // Combine stdout and stderr

        logger.debug("Executing command: {}", String.join(" ", command));

        Process process = pb.start();

        // Read output
        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }
        }

        // Wait for process to complete with timeout
        boolean completed = process.waitFor(COMMAND_TIMEOUT_SECONDS, TimeUnit.SECONDS);

        if (!completed) {
            process.destroy();
            throw new Exception("Command timed out after " + COMMAND_TIMEOUT_SECONDS + " seconds");
        }

        int exitCode = process.exitValue();

        // Check exit code
        if (exitCode != 0) {
            String errorMsg = "Docker command failed with exit code " + exitCode + ": " + output.toString();
            logger.error(errorMsg);
            throw new Exception(errorMsg);
        }

        return output.toString();
    }

    /**
     * Pull a Docker image
     *
     * @param imageName Name of the image to pull (e.g., "ubuntu:latest")
     * @throws Exception if pull fails
     */
    public void pullImage(String imageName) throws Exception {
        logger.info("Pulling Docker image: {}", imageName);

        List<String> command = new ArrayList<>();
        command.add("docker");
        command.add("pull");
        command.add(imageName);

        executeDockerCommand(command);
        logger.info("Image pulled successfully: {}", imageName);
    }

    /**
     * List available Docker images
     *
     * @return List of image names
     * @throws Exception if command fails
     */
    public List<String> listImages() throws Exception {
        logger.info("Listing Docker images");

        List<String> command = new ArrayList<>();
        command.add("docker");
        command.add("images");
        command.add("--format");
        command.add("{{.Repository}}:{{.Tag}}");

        String output = executeDockerCommand(command);
        List<String> images = new ArrayList<>();

        if (output != null && !output.trim().isEmpty()) {
            String[] lines = output.split("\n");
            for (String line : lines) {
                if (!line.trim().isEmpty()) {
                    images.add(line.trim());
                }
            }
        }

        logger.info("Found {} Docker images", images.size());
        return images;
    }
}
