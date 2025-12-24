package com.ntu.loadbalancer.controllers;

import com.ntu.loadbalancer.models.User;
import com.ntu.loadbalancer.utils.WindowManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Controller for the Dashboard screen
 * Displays after successful login
 * Shows different options based on user role
 * 
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 */
public class DashboardController {

    private static final Logger logger = LoggerFactory.getLogger(DashboardController.class);

    @FXML
    private Label welcomeLabel;

    @FXML
    private Label roleLabel;

    @FXML
    private Button fileManagementButton;

    @FXML
    private Button loadBalancerButton;

    @FXML
    private Button userManagementButton;

    @FXML
    private Button logsButton;

    @FXML
    private Button logoutButton;

    private User currentUser;
    private Stage primaryStage;

    /**
     * Initialize the controller
     */
    @FXML
    public void initialize() {
        logger.info("Dashboard initialized");
    }

    /**
     * Set the current logged-in user and update UI
     */
    public void setUser(User user) {
        this.currentUser = user;
        updateUI();
    }
    
    /**
     * Set the current user (alternative method name for compatibility)
     */
    public void setCurrentUser(User user) {
        this.currentUser = user;
        updateUI();
    }

    /**
     * Set the primary stage
     */
    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }

    /**
     * Update UI based on user role
     */
    private void updateUI() {
        if (currentUser != null) {
            welcomeLabel.setText("Welcome, " + currentUser.getUsername() + "!");
            roleLabel.setText("Role: " + currentUser.getRole().name());

            // Show/hide User Management button based on role
            userManagementButton.setVisible(currentUser.isAdmin());
            userManagementButton.setManaged(currentUser.isAdmin());

            // Show/hide Load Balancer button based on role (admin only)
            loadBalancerButton.setVisible(currentUser.isAdmin());
            loadBalancerButton.setManaged(currentUser.isAdmin());

            logger.info("Dashboard loaded for user: {} ({})",
                    currentUser.getUsername(),
                    currentUser.getRole());
        }
    }

    /**
     * Handle File Management button click
     * Opens the file management screen - NOW FULLY FUNCTIONAL!
     */
    @FXML
    private void handleFileManagement() {
        logger.info("File Management button clicked");

        try {
            // Load file management FXML - using V2
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/file-management-v2.fxml"));
            Parent root = loader.load();

            // Get controller and pass current user
            FileManagementControllerV2 controller = loader.getController();
            controller.setCurrentUser(currentUser);

            // Get current stage and switch scene with consistent sizing
            Stage stage = (Stage) fileManagementButton.getScene().getWindow();
            Scene scene = WindowManager.createScene(root,
                WindowManager.FILE_MANAGEMENT_WIDTH,
                WindowManager.FILE_MANAGEMENT_HEIGHT);
            WindowManager.applyScene(stage, scene,
                WindowManager.FILE_MANAGEMENT_WIDTH,
                WindowManager.FILE_MANAGEMENT_HEIGHT);
            WindowManager.configureStage(stage);
            stage.setTitle("File Management - Cloud Load Balancer");

            logger.info("Navigated to file management screen");

        } catch (IOException e) {
            logger.error("Error opening file management", e);
            showErrorDialog("Navigation Error", "Failed to open file management: " + e.getMessage());
        }
    }

    /**
     * Handle Load Balancer button click
     * Only accessible by admin users
     */
    @FXML
    private void handleLoadBalancer() {
        logger.info("Load Balancer button clicked");

        // Security check: Only admins can access Load Balancer
        if (currentUser == null || !currentUser.isAdmin()) {
            logger.warn("Non-admin user {} attempted to access Load Balancer",
                currentUser != null ? currentUser.getUsername() : "unknown");
            showErrorDialog("Access Denied",
                "You do not have permission to access the Load Balancer.\n\n" +
                "This feature is only available to administrators.");
            return;
        }

        try {
            // Load Load Balancer FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/loadbalancer.fxml"));
            Parent root = loader.load();

            // Get controller and pass current user
            LoadBalancerController controller = loader.getController();
            controller.setCurrentUser(currentUser);

            // Get current stage and switch scene with consistent sizing
            Stage stage = (Stage) loadBalancerButton.getScene().getWindow();
            Scene scene = WindowManager.createScene(root,
                WindowManager.FILE_MANAGEMENT_WIDTH,
                WindowManager.FILE_MANAGEMENT_HEIGHT);
            WindowManager.applyScene(stage, scene,
                WindowManager.FILE_MANAGEMENT_WIDTH,
                WindowManager.FILE_MANAGEMENT_HEIGHT);
            WindowManager.configureStage(stage);
            stage.setTitle("Load Balancer Management - Cloud Load Balancer");

            logger.info("Navigated to Load Balancer management screen");

        } catch (IOException e) {
            logger.error("Error opening Load Balancer management", e);
            showErrorDialog("Navigation Error", "Failed to open Load Balancer management: " + e.getMessage());
        }
    }

    /**
     * Handle User Management button click
     * Opens the User Management window
     */
    @FXML
    private void handleUserManagement() {
        logger.info("User Management button clicked by admin: {}", currentUser.getUsername());

        try {
            // Load User Management FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/user-management.fxml"));
            Parent root = loader.load();

            // Get controller and pass current user
            UserManagementController controller = loader.getController();
            controller.setCurrentUser(currentUser);

            // Create new stage for User Management with consistent sizing
            Stage userManagementStage = new Stage();
            userManagementStage.setTitle("User Management - Cloud Load Balancer");
            userManagementStage.initModality(Modality.APPLICATION_MODAL);
            userManagementStage.initOwner(primaryStage);

            Scene scene = WindowManager.createScene(root,
                WindowManager.USER_MANAGEMENT_WIDTH,
                WindowManager.USER_MANAGEMENT_HEIGHT);
            userManagementStage.setScene(scene);
            WindowManager.configureStage(userManagementStage);

            logger.info("Opening User Management window");
            userManagementStage.showAndWait();

        } catch (IOException e) {
            logger.error("Failed to load User Management window", e);
            showErrorDialog("Error", "Failed to open User Management: " + e.getMessage());
        }
    }

    /**
     * Handle Logs button click
     * Opens the Logs & Terminal screen with system logs, terminal emulator, and event logs
     */
    @FXML
    private void handleLogs() {
        logger.info("Logs button clicked by user: {}", currentUser.getUsername());

        try {
            // Load Logs FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/logs.fxml"));
            Parent root = loader.load();

            // Get controller and pass current user
            LogsController controller = loader.getController();
            controller.setCurrentUser(currentUser);

            // Get current stage and switch scene with consistent sizing
            Stage stage = (Stage) logsButton.getScene().getWindow();
            Scene scene = WindowManager.createScene(root,
                WindowManager.FILE_MANAGEMENT_WIDTH,
                WindowManager.FILE_MANAGEMENT_HEIGHT);
            WindowManager.applyScene(stage, scene,
                WindowManager.FILE_MANAGEMENT_WIDTH,
                WindowManager.FILE_MANAGEMENT_HEIGHT);
            WindowManager.configureStage(stage);
            stage.setTitle("Logs & Terminal - Cloud Load Balancer");

            logger.info("Navigated to logs screen");

        } catch (IOException e) {
            logger.error("Error opening logs", e);
            showErrorDialog("Navigation Error", "Failed to open logs: " + e.getMessage());
        }
    }

    /**
     * Handle Logout button click
     */
    @FXML
    private void handleLogout() {
        logger.info("Logout button clicked by user: {}", currentUser.getUsername());

        try {
            // Load login screen
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            Parent root = loader.load();

            // Get the current stage
            Stage stage = (Stage) logoutButton.getScene().getWindow();

            // Set the scene back to login with consistent sizing
            Scene scene = WindowManager.createScene(root,
                WindowManager.LOGIN_WIDTH,
                WindowManager.LOGIN_HEIGHT);
            WindowManager.applyScene(stage, scene,
                WindowManager.LOGIN_WIDTH,
                WindowManager.LOGIN_HEIGHT);
            stage.setTitle("Cloud Load Balancer - Login");
            stage.setResizable(false);  // Login should not be resizable

            logger.info("User logged out successfully: {}", currentUser.getUsername());

        } catch (IOException e) {
            logger.error("Failed to load login screen", e);
            showErrorDialog("Error", "Failed to logout: " + e.getMessage());
        }
    }

    /**
     * Show "Coming Soon" dialog
     */
    private void showComingSoonDialog(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Coming Soon");
        alert.setHeaderText(title);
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
