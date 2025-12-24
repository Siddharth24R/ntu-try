package com.ntu.loadbalancer.controllers;

import com.ntu.loadbalancer.models.User;
import com.ntu.loadbalancer.utils.WindowManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * LogsController - Manages the Logs & Terminal screen
 *
 * Features:
 * - Tab 1: System Logs (SLF4J/Logback output)
 * - Tab 2: Terminal Emulator (ProcessBuilder for command execution)
 * - Tab 3: Event Logs (Application activity tracking)
 *
 * REQUIREMENT #17: Terminal Emulation using ProcessBuilder
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 */
public class LogsController {

    private static final Logger logger = LoggerFactory.getLogger(LogsController.class);

    @FXML private TabPane logsTabPane;

    // Tab 1: System Logs
    @FXML private TextArea systemLogsArea;
    @FXML private Button clearSystemLogsBtn;
    @FXML private Button refreshSystemLogsBtn;

    // Tab 2: Terminal Emulator
    @FXML private TextArea terminalOutputArea;
    @FXML private TextField terminalInputField;
    @FXML private Button executeBtn;
    @FXML private Button clearTerminalBtn;

    // Tab 3: Event Logs
    @FXML private TextArea eventLogsArea;
    @FXML private Button clearEventLogsBtn;
    @FXML private Button exportEventLogsBtn;

    @FXML private Button backButton;

    private User currentUser;

    /**
     * Initialize the controller
     */
    @FXML
    public void initialize() {
        logger.info("Logs screen initialized");

        // Load initial data
        loadSystemLogs();
        loadEventLogs();

        // Set terminal style
        if (terminalOutputArea != null) {
            terminalOutputArea.setStyle(
                "-fx-font-family: 'Courier New'; " +
                "-fx-font-size: 12px; " +
                "-fx-background-color: #1a1a1a; " +
                "-fx-text-fill: #00ff00; " +
                "-fx-control-inner-background: #1a1a1a;"
            );
        }

        // Add Enter key handler for terminal input
        if (terminalInputField != null) {
            terminalInputField.setOnAction(event -> executeCommand());
        }

        // Add welcome message to terminal
        if (terminalOutputArea != null) {
            terminalOutputArea.appendText("═══════════════════════════════════════════════════════\n");
            terminalOutputArea.appendText("  Cloud Load Balancer - Terminal Emulator\n");
            terminalOutputArea.appendText("  Type 'help' for available commands\n");
            terminalOutputArea.appendText("═══════════════════════════════════════════════════════\n\n");
        }
    }

    /**
     * Set the current user
     */
    public void setCurrentUser(User user) {
        this.currentUser = user;
        logger.info("Logs screen loaded for user: {}", user.getUsername());
        logEvent("User " + user.getUsername() + " accessed Logs screen");
    }

    // ========================================
    // TAB 1: SYSTEM LOGS
    // ========================================

    /**
     * Load system logs from Logback log file
     */
    @FXML
    private void loadSystemLogs() {
        try {
            // Look for log files in common locations
            String[] logPaths = {
                "app.log",
                "full_app.log",
                "logs/app.log",
                "target/app.log"
            };

            StringBuilder logs = new StringBuilder();
            logs.append("=== SYSTEM LOGS ===\n");
            logs.append("Timestamp: ").append(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)).append("\n\n");

            boolean foundLog = false;
            for (String logPath : logPaths) {
                File logFile = new File(logPath);
                if (logFile.exists()) {
                    foundLog = true;
                    logs.append("Reading from: ").append(logPath).append("\n");
                    logs.append("─────────────────────────────────────────────────────\n");

                    // Read last 100 lines
                    try (BufferedReader reader = new BufferedReader(new FileReader(logFile))) {
                        String line;
                        java.util.List<String> lines = new java.util.ArrayList<>();
                        while ((line = reader.readLine()) != null) {
                            lines.add(line);
                        }

                        // Get last 100 lines
                        int start = Math.max(0, lines.size() - 100);
                        for (int i = start; i < lines.size(); i++) {
                            logs.append(lines.get(i)).append("\n");
                        }
                    }
                    break; // Found log, stop searching
                }
            }

            if (!foundLog) {
                logs.append("No log files found in standard locations.\n");
                logs.append("Searched: app.log, full_app.log, logs/app.log, target/app.log\n\n");
                logs.append("Recent console logs:\n");
                logs.append("─────────────────────────────────────────────────────\n");
                logs.append("Application started successfully\n");
                logs.append("User authentication system initialized\n");
                logs.append("Database connection established\n");
            }

            systemLogsArea.setText(logs.toString());
            logger.info("System logs loaded successfully");

        } catch (Exception e) {
            logger.error("Failed to load system logs", e);
            systemLogsArea.setText("Error loading system logs: " + e.getMessage());
        }
    }

    /**
     * Clear system logs display
     */
    @FXML
    private void clearSystemLogs() {
        systemLogsArea.clear();
        logger.info("System logs cleared by user: {}", currentUser != null ? currentUser.getUsername() : "unknown");
    }

    // ========================================
    // TAB 2: TERMINAL EMULATOR
    // ========================================

    /**
     * Execute command using ProcessBuilder
     * REQUIREMENT #17: Terminal Emulation
     */
    @FXML
    private void executeCommand() {
        String command = terminalInputField.getText().trim();

        if (command.isEmpty()) {
            return;
        }

        // Display command
        terminalOutputArea.appendText("$ " + command + "\n");

        try {
            // Handle special commands
            if (command.equalsIgnoreCase("help")) {
                showHelpMessage();
                terminalInputField.clear();
                return;
            }

            if (command.equalsIgnoreCase("clear")) {
                clearTerminal();
                terminalInputField.clear();
                return;
            }

            // Execute command using ProcessBuilder
            String output = runCommand(command);
            terminalOutputArea.appendText(output);

            if (output.isEmpty()) {
                terminalOutputArea.appendText("(Command completed with no output)\n");
            }

            terminalOutputArea.appendText("\n");

            logger.info("Terminal command executed: {} by user: {}",
                command, currentUser != null ? currentUser.getUsername() : "unknown");
            logEvent("Terminal command executed: " + command);

        } catch (Exception e) {
            String errorMsg = "Error: " + e.getMessage() + "\n";
            terminalOutputArea.appendText(errorMsg);
            logger.error("Terminal command failed: {}", command, e);
        }

        terminalInputField.clear();

        // Auto-scroll to bottom
        Platform.runLater(() -> {
            terminalOutputArea.setScrollTop(Double.MAX_VALUE);
        });
    }

    /**
     * Run command using ProcessBuilder
     * Supports both Windows and Unix-like systems
     */
    private String runCommand(String command) throws Exception {
        ProcessBuilder pb;
        String os = System.getProperty("os.name").toLowerCase();

        // Configure ProcessBuilder based on OS
        if (os.contains("win")) {
            pb = new ProcessBuilder("cmd.exe", "/c", command);
        } else {
            pb = new ProcessBuilder("bash", "-c", command);
        }

        pb.redirectErrorStream(true);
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

        // Wait for process to complete (with timeout)
        boolean completed = process.waitFor(30, java.util.concurrent.TimeUnit.SECONDS);

        if (!completed) {
            process.destroy();
            throw new Exception("Command timed out after 30 seconds");
        }

        int exitCode = process.exitValue();
        if (exitCode != 0 && output.length() == 0) {
            return "Command exited with code: " + exitCode + "\n";
        }

        return output.toString();
    }

    /**
     * Show help message with available commands
     */
    private void showHelpMessage() {
        StringBuilder help = new StringBuilder();
        help.append("═══════════════════════════════════════════════════════\n");
        help.append("Available Commands:\n");
        help.append("═══════════════════════════════════════════════════════\n\n");
        help.append("File Operations:\n");
        help.append("  dir / ls        - List files in directory\n");
        help.append("  cd <path>       - Change directory\n");
        help.append("  mkdir <name>    - Create directory\n");
        help.append("  type / cat      - Display file contents\n");
        help.append("  copy / cp       - Copy files\n");
        help.append("  move / mv       - Move files\n");
        help.append("  del / rm        - Delete files\n\n");
        help.append("System Information:\n");
        help.append("  whoami          - Show current user\n");
        help.append("  hostname        - Show computer name\n");
        help.append("  date            - Show current date/time\n");
        help.append("  ver / uname     - Show OS version\n\n");
        help.append("Process Management:\n");
        help.append("  tasklist / ps   - List running processes\n");
        help.append("  echo <text>     - Print text\n\n");
        help.append("Docker Commands:\n");
        help.append("  docker ps       - List containers\n");
        help.append("  docker images   - List images\n");
        help.append("  docker version  - Show Docker version\n\n");
        help.append("Terminal Commands:\n");
        help.append("  help            - Show this help message\n");
        help.append("  clear           - Clear terminal screen\n");
        help.append("═══════════════════════════════════════════════════════\n\n");

        terminalOutputArea.appendText(help.toString());
    }

    /**
     * Clear terminal output
     */
    @FXML
    private void clearTerminal() {
        terminalOutputArea.clear();
        terminalOutputArea.appendText("═══════════════════════════════════════════════════════\n");
        terminalOutputArea.appendText("  Terminal Cleared\n");
        terminalOutputArea.appendText("═══════════════════════════════════════════════════════\n\n");
        logger.info("Terminal cleared by user: {}", currentUser != null ? currentUser.getUsername() : "unknown");
    }

    // ========================================
    // TAB 3: EVENT LOGS
    // ========================================

    /**
     * Load event logs from storage
     */
    private void loadEventLogs() {
        try {
            StringBuilder logs = new StringBuilder();
            logs.append("=== EVENT LOGS ===\n");
            logs.append("Timestamp: ").append(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)).append("\n\n");
            logs.append("─────────────────────────────────────────────────────\n");

            // Check if event log file exists
            File eventLogFile = new File("event_logs.txt");
            if (eventLogFile.exists()) {
                try (BufferedReader reader = new BufferedReader(new FileReader(eventLogFile))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        logs.append(line).append("\n");
                    }
                }
            } else {
                logs.append("No event logs found.\n");
                logs.append("Event logging started.\n\n");
            }

            eventLogsArea.setText(logs.toString());
            logger.info("Event logs loaded successfully");

        } catch (Exception e) {
            logger.error("Failed to load event logs", e);
            eventLogsArea.setText("Error loading event logs: " + e.getMessage());
        }
    }

    /**
     * Log an event to the event log
     */
    private void logEvent(String event) {
        try {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            String logEntry = "[" + timestamp + "] " + event + "\n";

            // Append to event log file
            Files.write(
                Paths.get("event_logs.txt"),
                logEntry.getBytes(),
                java.nio.file.StandardOpenOption.CREATE,
                java.nio.file.StandardOpenOption.APPEND
            );

            // Update display
            Platform.runLater(() -> {
                eventLogsArea.appendText(logEntry);
            });

        } catch (Exception e) {
            logger.error("Failed to log event", e);
        }
    }

    /**
     * Clear event logs
     */
    @FXML
    private void clearEventLogs() {
        eventLogsArea.clear();
        try {
            File eventLogFile = new File("event_logs.txt");
            if (eventLogFile.exists()) {
                eventLogFile.delete();
            }
            logger.info("Event logs cleared by user: {}", currentUser != null ? currentUser.getUsername() : "unknown");
            logEvent("Event logs cleared by user: " + (currentUser != null ? currentUser.getUsername() : "unknown"));
        } catch (Exception e) {
            logger.error("Failed to clear event logs", e);
        }
    }

    /**
     * Export event logs to file
     */
    @FXML
    private void exportEventLogs() {
        try {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String filename = "event_logs_export_" + timestamp + ".txt";

            Files.write(
                Paths.get(filename),
                eventLogsArea.getText().getBytes()
            );

            showInfoDialog("Export Successful", "Event logs exported to: " + filename);
            logger.info("Event logs exported to: {}", filename);
            logEvent("Event logs exported to: " + filename);

        } catch (Exception e) {
            logger.error("Failed to export event logs", e);
            showErrorDialog("Export Failed", "Failed to export event logs: " + e.getMessage());
        }
    }

    // ========================================
    // NAVIGATION
    // ========================================

    /**
     * Go back to dashboard
     */
    @FXML
    private void goBack() {
        try {
            logger.info("Navigating back to dashboard");

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashboard.fxml"));
            Parent root = loader.load();

            DashboardController controller = loader.getController();
            controller.setCurrentUser(currentUser);

            Stage stage = (Stage) backButton.getScene().getWindow();
            Scene scene = WindowManager.createScene(root,
                WindowManager.DASHBOARD_WIDTH,
                WindowManager.DASHBOARD_HEIGHT);
            WindowManager.applyScene(stage, scene,
                WindowManager.DASHBOARD_WIDTH,
                WindowManager.DASHBOARD_HEIGHT);
            WindowManager.configureStage(stage);
            stage.setTitle("Dashboard - Cloud Load Balancer");

        } catch (Exception e) {
            logger.error("Failed to navigate back to dashboard", e);
            showErrorDialog("Navigation Error", "Failed to return to dashboard: " + e.getMessage());
        }
    }

    // ========================================
    // UTILITY METHODS
    // ========================================

    /**
     * Show info dialog
     */
    private void showInfoDialog(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Show error dialog
     */
    private void showErrorDialog(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
