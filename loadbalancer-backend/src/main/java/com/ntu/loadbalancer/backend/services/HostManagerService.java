package com.ntu.loadbalancer.backend.services;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Host Manager Service
 * Manages Docker containers using ProcessBuilder
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 *
 * Features:
 * - Start new Docker containers
 * - Stop existing containers
 * - List running containers
 * - Execute commands in containers
 * - Uses ProcessBuilder for system command execution
 */
@Service
@Slf4j
public class HostManagerService {

    @Value("${docker.image.fileserver:fileserver:latest}")
    private String fileServerImage;

    @Value("${docker.network:loadbalancer-network}")
    private String dockerNetwork;

    @Value("${docker.enabled:false}")
    private boolean enabled;

    /**
     * Start a new file server container
     *
     * @param containerName Name for the container
     * @param port Port mapping (e.g., "8081:8080")
     * @return true if successful
     */
    public boolean startFileServerContainer(String containerName, String port) {
        if (!enabled) {
            log.warn("Docker management is disabled");
            return false;
        }

        try {
            log.info("Starting file server container: {} on port {}", containerName, port);

            List<String> command = new ArrayList<>();
            command.add("docker");
            command.add("run");
            command.add("-d"); // Detached mode
            command.add("--name");
            command.add(containerName);
            command.add("--network");
            command.add(dockerNetwork);
            command.add("-p");
            command.add(port);
            command.add(fileServerImage);

            ProcessBuilder processBuilder = new ProcessBuilder(command);
            Process process = processBuilder.start();

            int exitCode = process.waitFor();

            if (exitCode == 0) {
                log.info("Successfully started container: {}", containerName);
                return true;
            } else {
                String error = readProcessOutput(process.getErrorStream());
                log.error("Failed to start container: {} - {}", containerName, error);
                return false;
            }

        } catch (IOException | InterruptedException e) {
            log.error("Error starting container: {}", containerName, e);
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /**
     * Stop a Docker container
     *
     * @param containerName Name of the container to stop
     * @return true if successful
     */
    public boolean stopContainer(String containerName) {
        if (!enabled) {
            log.warn("Docker management is disabled");
            return false;
        }

        try {
            log.info("Stopping container: {}", containerName);

            ProcessBuilder processBuilder = new ProcessBuilder("docker", "stop", containerName);
            Process process = processBuilder.start();

            int exitCode = process.waitFor();

            if (exitCode == 0) {
                log.info("Successfully stopped container: {}", containerName);
                return true;
            } else {
                String error = readProcessOutput(process.getErrorStream());
                log.error("Failed to stop container: {} - {}", containerName, error);
                return false;
            }

        } catch (IOException | InterruptedException e) {
            log.error("Error stopping container: {}", containerName, e);
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /**
     * Remove a stopped container
     *
     * @param containerName Name of the container to remove
     * @return true if successful
     */
    public boolean removeContainer(String containerName) {
        if (!enabled) {
            log.warn("Docker management is disabled");
            return false;
        }

        try {
            log.info("Removing container: {}", containerName);

            ProcessBuilder processBuilder = new ProcessBuilder("docker", "rm", containerName);
            Process process = processBuilder.start();

            int exitCode = process.waitFor();

            if (exitCode == 0) {
                log.info("Successfully removed container: {}", containerName);
                return true;
            } else {
                String error = readProcessOutput(process.getErrorStream());
                log.error("Failed to remove container: {} - {}", containerName, error);
                return false;
            }

        } catch (IOException | InterruptedException e) {
            log.error("Error removing container: {}", containerName, e);
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /**
     * List running Docker containers
     *
     * @return List of container names
     */
    public List<String> listRunningContainers() {
        List<String> containers = new ArrayList<>();

        if (!enabled) {
            log.warn("Docker management is disabled");
            return containers;
        }

        try {
            ProcessBuilder processBuilder = new ProcessBuilder(
                    "docker", "ps", "--format", "{{.Names}}"
            );
            Process process = processBuilder.start();

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {

                String line;
                while ((line = reader.readLine()) != null) {
                    containers.add(line.trim());
                }
            }

            process.waitFor();
            log.debug("Found {} running containers", containers.size());

        } catch (IOException | InterruptedException e) {
            log.error("Error listing containers", e);
            Thread.currentThread().interrupt();
        }

        return containers;
    }

    /**
     * Execute a command inside a running container
     *
     * @param containerName Container name
     * @param command Command to execute
     * @return Command output
     */
    public String executeInContainer(String containerName, String... command) {
        if (!enabled) {
            log.warn("Docker management is disabled");
            return "Docker disabled";
        }

        try {
            List<String> fullCommand = new ArrayList<>();
            fullCommand.add("docker");
            fullCommand.add("exec");
            fullCommand.add(containerName);
            fullCommand.addAll(List.of(command));

            ProcessBuilder processBuilder = new ProcessBuilder(fullCommand);
            Process process = processBuilder.start();

            boolean completed = process.waitFor(30, TimeUnit.SECONDS);

            if (!completed) {
                process.destroy();
                return "Command timed out";
            }

            if (process.exitValue() == 0) {
                return readProcessOutput(process.getInputStream());
            } else {
                return "Error: " + readProcessOutput(process.getErrorStream());
            }

        } catch (IOException | InterruptedException e) {
            log.error("Error executing command in container: {}", containerName, e);
            Thread.currentThread().interrupt();
            return "Error: " + e.getMessage();
        }
    }

    /**
     * Scale file servers up by starting a new container
     *
     * @param instanceNumber Instance number for naming
     * @return true if successful
     */
    public boolean scaleUp(int instanceNumber) {
        String containerName = String.format("file-server-%d", instanceNumber);
        String port = String.format("%d:8080", 8080 + instanceNumber);

        log.info("Scaling up: Creating {}", containerName);
        return startFileServerContainer(containerName, port);
    }

    /**
     * Scale file servers down by stopping a container
     *
     * @param containerName Container to stop and remove
     * @return true if successful
     */
    public boolean scaleDown(String containerName) {
        log.info("Scaling down: Removing {}", containerName);

        boolean stopped = stopContainer(containerName);
        if (stopped) {
            return removeContainer(containerName);
        }
        return false;
    }

    /**
     * Read process output stream
     */
    private String readProcessOutput(java.io.InputStream inputStream) throws IOException {
        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }
        }
        return output.toString().trim();
    }

    /**
     * Check if Docker is available
     */
    public boolean isDockerAvailable() {
        if (!enabled) {
            return false;
        }

        try {
            ProcessBuilder processBuilder = new ProcessBuilder("docker", "--version");
            Process process = processBuilder.start();
            int exitCode = process.waitFor();
            return exitCode == 0;
        } catch (IOException | InterruptedException e) {
            log.debug("Docker not available", e);
            Thread.currentThread().interrupt();
            return false;
        }
    }
}
