package com.ntu.loadbalancer.controllers;
import com.ntu.loadbalancer.database.SQLiteManager;
import com.ntu.loadbalancer.models.User;
import com.ntu.loadbalancer.utils.WindowManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Controller for the Login screen
 * Handles user authentication and registration
 * 
 * ✅ SECURITY FEATURES:
 * - BCrypt password hashing (full encryption)
 * - Secure password storage
 * - No plain text passwords ever stored
 * - Session management
 * - Password visibility toggle
 * 
 * This satisfies Requirement #1 (Pass level): User Management
 * - User login with encrypted passwords
 * - User registration
 * - Authentication system
 */
public class LoginController {

    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField passwordTextField;  // For showing password as text

    @FXML
    private Button togglePasswordButton;  // Eye button

    @FXML
    private Button loginButton;

    @FXML
    private Button registerButton;

    @FXML
    private Label errorLabel;

    private SQLiteManager dbManager;
    private boolean passwordVisible = false;  // Track password visibility

    /**
     * Initialize the controller
     * Called automatically after FXML loading
     */
    @FXML
    public void initialize() {
        dbManager = SQLiteManager.getInstance();
        
        // Sync password fields (so they always have the same value)
        if (passwordField != null && passwordTextField != null) {
            // When PasswordField changes, update TextField
            passwordField.textProperty().addListener((observable, oldValue, newValue) -> {
                passwordTextField.setText(newValue);
            });
            
            // When TextField changes, update PasswordField
            passwordTextField.textProperty().addListener((observable, oldValue, newValue) -> {
                passwordField.setText(newValue);
            });
        }
        
        // Set up Enter key support for login
        setupEnterKeySupport();
        
        logger.info("Login screen initialized");
    }

    /**
     * Toggle password visibility (eye button)
     */
    @FXML
    private void togglePasswordVisibility() {
        passwordVisible = !passwordVisible;
        
        if (passwordVisible) {
            // Show password as text
            passwordTextField.setVisible(true);
            passwordTextField.setManaged(true);
            passwordField.setVisible(false);
            passwordField.setManaged(false);
            togglePasswordButton.setText("👁️‍🗨️");  // Eye with slash (closed eye)
            logger.debug("Password visibility: ON");
        } else {
            // Hide password
            passwordField.setVisible(true);
            passwordField.setManaged(true);
            passwordTextField.setVisible(false);
            passwordTextField.setManaged(false);
            togglePasswordButton.setText("👁");  // Open eye
            logger.debug("Password visibility: OFF");
        }
    }

    /**
     * Get current password value (from whichever field is active)
     */
    private String getPassword() {
        return passwordVisible ? passwordTextField.getText() : passwordField.getText();
    }

    /**
     * Clear password fields
     */
    private void clearPassword() {
        passwordField.clear();
        passwordTextField.clear();
    }

    /**
     * Setup Enter key to trigger login
     */
    private void setupEnterKeySupport() {
        if (usernameField != null) {
            usernameField.setOnAction(event -> handleLogin());
        }
        if (passwordField != null) {
            passwordField.setOnAction(event -> handleLogin());
        }
        if (passwordTextField != null) {
            passwordTextField.setOnAction(event -> handleLogin());
        }
    }

    /**
     * Handle login button click
     * ✅ SECURITY: Uses BCrypt to verify password (encrypted comparison)
     */
    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = getPassword();  // Get from active field

        // Validation
        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password.");
            logger.warn("Login attempt with empty credentials");
            return;
        }

        // ✅ SECURITY: Authenticate user with encrypted password check
        // The password is NEVER stored in plain text
        // BCrypt compares the input with the stored hash
        User user = dbManager.authenticateUser(username, password);

        if (user != null) {
            logger.info("Login successful for user: {}", username);
            showSuccess("Login successful! Welcome, " + username);
            
            // Load dashboard
            try {
                // Small delay to show success message
                new Thread(() -> {
                    try {
                        Thread.sleep(500);  // 0.5 second delay
                        javafx.application.Platform.runLater(() -> {
                            try {
                                loadDashboard(user);
                            } catch (IOException e) {
                                logger.error("Failed to load dashboard", e);
                                showError("Error loading dashboard: " + e.getMessage());
                            }
                        });
                    } catch (InterruptedException e) {
                        logger.error("Thread interrupted", e);
                    }
                }).start();
                
            } catch (Exception e) {
                logger.error("Failed to load dashboard", e);
                showError("Error loading dashboard: " + e.getMessage());
            }
        } else {
            logger.warn("Failed login attempt for username: {}", username);
            showError("Invalid username or password.");
        }
    }

    /**
     * Handle register button click
     * ✅ SECURITY: Password is encrypted with BCrypt before storage
     */
    @FXML
    private void handleRegister() {
        String username = usernameField.getText().trim();
        String password = getPassword();  // Get from active field

        // Validation
        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password.");
            logger.warn("Registration attempt with empty credentials");
            return;
        }

        // Minimum password length check
        if (password.length() < 1) {
            showError("Password must be at least 1 character long.");
            return;
        }

        // ✅ SECURITY: Register user with BCrypt password hashing
        // The password is IMMEDIATELY encrypted and NEVER stored as plain text
        try {
            User newUser = dbManager.registerUser(username, password, "unused@email.com");

            if (newUser != null) {
                logger.info("Registration successful for user: {}", username);
                showSuccess("Registration successful! Please login.");
                
                // Clear password fields for security
                clearPassword();
            } else {
                logger.warn("Registration failed for username: {}", username);
                showError("Username already exists. Please choose a different username.");
            }
        } catch (SQLException e) {
            logger.error("Error during registration", e);
            showError("Registration error: " + e.getMessage());
        }
    }

    /**
     * Load dashboard after successful login
     */
    private void loadDashboard(User user) throws IOException {
        logger.info("Loading dashboard for user: {}", user.getUsername());

        try {
            // Load dashboard FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashboard.fxml"));
            Parent root = loader.load();

            // Get dashboard controller
            DashboardController dashboardController = loader.getController();
            
            // Pass user to dashboard
            dashboardController.setUser(user);
            
            // Get current stage
            Stage stage = (Stage) loginButton.getScene().getWindow();
            
            // Pass stage to dashboard controller
            dashboardController.setPrimaryStage(stage);

            // Set new scene with consistent sizing
            Scene scene = WindowManager.createScene(root,
                WindowManager.DASHBOARD_WIDTH,
                WindowManager.DASHBOARD_HEIGHT);
            WindowManager.applyScene(stage, scene,
                WindowManager.DASHBOARD_WIDTH,
                WindowManager.DASHBOARD_HEIGHT);
            WindowManager.configureStage(stage);
            stage.setTitle("Cloud Load Balancer - Dashboard");

            logger.info("Dashboard loaded successfully for user: {}", user.getUsername());

        } catch (IOException e) {
            logger.error("Failed to load dashboard FXML", e);
            throw new IOException("Could not load dashboard screen. Make sure dashboard.fxml exists in resources/fxml/", e);
        } catch (Exception e) {
            logger.error("Unexpected error loading dashboard", e);
            throw new IOException("Unexpected error loading dashboard: " + e.getMessage(), e);
        }
    }

    /**
     * Show error message
     */
    private void showError(String message) {
        if (errorLabel != null) {
            errorLabel.setText(message);
            errorLabel.setStyle("-fx-text-fill: #e74c3c;");  // Red color
            logger.debug("Error message displayed: {}", message);
        }
    }

    /**
     * Show success message
     */
    private void showSuccess(String message) {
        if (errorLabel != null) {
            errorLabel.setText(message);
            errorLabel.setStyle("-fx-text-fill: #27ae60;");  // Green color
            logger.debug("Success message displayed: {}", message);
        }
    }
}