package com.ntu.loadbalancer.controllers;

import com.ntu.loadbalancer.database.SQLiteManager;
import com.ntu.loadbalancer.models.User;
import com.ntu.loadbalancer.security.PasswordUtil;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Controller for login screen
 * Handles user authentication and registration
 * 
 * Satisfies requirement #1: User Management
 */
public class LoginController {
    
    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);
    
    @FXML
    private TextField usernameField;
    
    @FXML
    private PasswordField passwordField;
    
    @FXML
    private Label errorLabel;
    
    @FXML
    private Button loginButton;
    
    @FXML
    private Button registerButton;
    
    private SQLiteManager dbManager;
    
    /**
     * Initialize the controller
     * Called automatically by JavaFX after FXML is loaded
     */
    @FXML
    public void initialize() {
        dbManager = new SQLiteManager();
        errorLabel.setText(""); // Clear any error messages
        
        // Add Enter key handler for password field
        passwordField.setOnAction(this::handleLogin);
        
        logger.info("Login controller initialized");
    }
    
    /**
     * Handle login button click
     */
    @FXML
    private void handleLogin(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        
        // Validate input
        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password");
            return;
        }
        
        // Attempt authentication
        User user = dbManager.authenticateUser(username, password);
        
        if (user != null) {
            logger.info("Login successful for user: {} (Role: {})", username, user.getRole());
            showSuccess("Login successful! Welcome, " + username);
            // TODO: Open main screen
            // openMainScreen(user);
        } else {
            showError("Invalid username or password");
            passwordField.clear();
        }
    }
    
    /**
     * Handle register button click
     */
    @FXML
    private void handleRegister(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        
        // Validate input
        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password");
            return;
        }
        
        // Validate password strength
        if (!PasswordUtil.isValidPassword(password)) {
            showError("Password must be at least 1 character");
            return;
        }
        
        try {
            // Create new user (standard role by default)
            User newUser = dbManager.createUser(username, password, User.Role.STANDARD);
            logger.info("New user registered: {} (ID: {})", username, newUser.getUserId());
            
            // Show success message
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Registration Successful");
            alert.setHeaderText(null);
            alert.setContentText("Account created successfully!\n\nUsername: " + username + "\n\nYou can now login.");
            alert.showAndWait();
            
            // Clear fields
            usernameField.clear();
            passwordField.clear();
            errorLabel.setText("");
            errorLabel.setStyle("-fx-text-fill: #27ae60;");
            errorLabel.setText("Registration successful! Please login.");
            
        } catch (Exception e) {
            logger.error("Registration failed for user: {}", username, e);
            
            if (e.getMessage().contains("UNIQUE constraint failed")) {
                showError("Username already exists. Please choose a different username.");
            } else {
                showError("Registration failed. Please try again.");
            }
        }
    }
    
    /**
     * Display error message
     */
    private void showError(String message) {
        errorLabel.setStyle("-fx-text-fill: #e74c3c;");
        errorLabel.setText(message);
    }
    
    /**
     * Display success message
     */
    private void showSuccess(String message) {
        errorLabel.setStyle("-fx-text-fill: #27ae60;");
        errorLabel.setText(message);
    }
}
