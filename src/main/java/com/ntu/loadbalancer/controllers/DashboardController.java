package com.ntu.loadbalancer.controllers;

import com.ntu.loadbalancer.models.User;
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
    private Button settingsButton;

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
            // Load file management FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/file-management.fxml"));
            Parent root = loader.load();
            
            // Get controller and pass current user
            FileManagementController controller = loader.getController();
            controller.setCurrentUser(currentUser);
            
            // Get current stage and switch scene
            Stage stage = (Stage) fileManagementButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("File Management - Cloud Load Balancer");
            
            logger.info("Navigated to file management screen");
            
        } catch (IOException e) {
            logger.error("Error opening file management", e);
            showErrorDialog("Navigation Error", "Failed to open file management: " + e.getMessage());
        }
    }

    /**
     * Handle Load Balancer button click
     */
    @FXML
    private void handleLoadBalancer() {
        logger.info("Load Balancer button clicked");
        showComingSoonDialog("Load Balancer",
                "Load Balancer feature will be implemented soon.\n\n" +
                        "This will include:\n" +
                        "- Monitor load distribution\n" +
                        "- View active containers\n" +
                        "- Manage scaling policies\n" +
                        "- View performance metrics");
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

            // Create new stage for User Management
            Stage userManagementStage = new Stage();
            userManagementStage.setTitle("User Management - Cloud Load Balancer");
            userManagementStage.initModality(Modality.APPLICATION_MODAL);
            userManagementStage.initOwner(primaryStage);

            Scene scene = new Scene(root, 900, 600);
            userManagementStage.setScene(scene);

            logger.info("Opening User Management window");
            userManagementStage.showAndWait();

        } catch (IOException e) {
            logger.error("Failed to load User Management window", e);
            showErrorDialog("Error", "Failed to open User Management: " + e.getMessage());
        }
    }

    /**
     * Handle Settings button click
     */
    @FXML
    private void handleSettings() {
        logger.info("Settings button clicked");
        showComingSoonDialog("Settings",
                "Settings feature will be implemented soon.\n\n" +
                        "This will include:\n" +
                        "- Change password\n" +
                        "- Update profile\n" +
                        "- Notification preferences\n" +
                        "- System configuration");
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

            // Set the scene back to login
            Scene scene = new Scene(root, 500, 600);
            stage.setScene(scene);
            stage.setTitle("Cloud Load Balancer - Login");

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
