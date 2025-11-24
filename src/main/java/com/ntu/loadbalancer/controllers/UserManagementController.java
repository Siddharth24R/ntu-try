package com.ntu.loadbalancer.controllers;

import com.ntu.loadbalancer.database.SQLiteManager;
import com.ntu.loadbalancer.models.Role;
import com.ntu.loadbalancer.models.User;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Controller for User Management UI
 * Allows admins to view, create, delete, and manage users
 * 
 * This satisfies Requirement #2 (Pass level): User Roles and Access Control
 * - View all users
 * - Create new users
 * - Delete users
 * - Promote/demote users
 */
public class UserManagementController {

    private static final Logger logger = LoggerFactory.getLogger(UserManagementController.class);

    @FXML
    private TableView<UserTableRow> usersTable;

    @FXML
    private TableColumn<UserTableRow, Integer> idColumn;

    @FXML
    private TableColumn<UserTableRow, String> usernameColumn;

    @FXML
    private TableColumn<UserTableRow, String> roleColumn;

    @FXML
    private Button addUserButton;

    @FXML
    private Button deleteUserButton;

    @FXML
    private Button promoteButton;

    @FXML
    private Button demoteButton;

    @FXML
    private Button refreshButton;

    @FXML
    private Button changePasswordButton;

    @FXML
    private Button backButton;

    @FXML
    private Label statusLabel;

    private SQLiteManager dbManager;
    private ObservableList<UserTableRow> userList;
    private User currentUser; // The logged-in admin user

    /**
     * Initialize the controller
     */
    @FXML
    public void initialize() {
        dbManager = SQLiteManager.getInstance();
        userList = FXCollections.observableArrayList();

        // Setup table columns
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        roleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));

        // Bind table to data
        usersTable.setItems(userList);

        // Enable row selection
        usersTable.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);

        // Load users
        loadUsers();

        logger.info("User Management screen initialized");
    }

    /**
     * Set the current logged-in user
     */
    public void setCurrentUser(User user) {
        this.currentUser = user;
        logger.info("Current user set: {}", user.getUsername());
    }

    /**
     * Load all users from database
     */
    private void loadUsers() {
        try {
            List<User> users = dbManager.getAllUsers();
            userList.clear();

            for (User user : users) {
                userList.add(new UserTableRow(
                        user.getId(),
                        user.getUsername(),
                        user.getRole().name()
                ));
            }

            statusLabel.setText("Loaded " + users.size() + " users");
            logger.info("Loaded {} users", users.size());

        } catch (SQLException e) {
            logger.error("Failed to load users", e);
            showError("Failed to load users", e.getMessage());
        }
    }

    /**
     * Handle Add User button
     */
    @FXML
    private void handleAddUser() {
        logger.info("Add User button clicked");

        // Create dialog for user input
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add New User");
        dialog.setHeaderText("Create a new user account");

        // Set button types
        ButtonType createButtonType = new ButtonType("Create", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(createButtonType, ButtonType.CANCEL);

        // Create form fields
        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm Password");

        ComboBox<String> roleComboBox = new ComboBox<>();
        roleComboBox.getItems().addAll("STANDARD", "ADMIN");
        roleComboBox.setValue("STANDARD");

        // Layout
        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20, 150, 10, 10));

        grid.add(new Label("Username:"), 0, 0);
        grid.add(usernameField, 1, 0);
        grid.add(new Label("Password:"), 0, 1);
        grid.add(passwordField, 1, 1);
        grid.add(new Label("Confirm Password:"), 0, 2);
        grid.add(confirmPasswordField, 1, 2);
        grid.add(new Label("Role:"), 0, 3);
        grid.add(roleComboBox, 1, 3);

        dialog.getDialogPane().setContent(grid);

        // Request focus on username field
        javafx.application.Platform.runLater(usernameField::requestFocus);

        // Show dialog and process result
        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent() && result.get() == createButtonType) {
            String username = usernameField.getText().trim();
            String password = passwordField.getText();
            String confirmPassword = confirmPasswordField.getText();
            String roleStr = roleComboBox.getValue();

            // Validation
            if (username.isEmpty()) {
                showError("Invalid Input", "Username cannot be empty!");
                return;
            }

            if (password.isEmpty()) {
                showError("Invalid Input", "Password cannot be empty!");
                return;
            }

            if (!password.equals(confirmPassword)) {
                showError("Invalid Input", "Passwords do not match!");
                return;
            }

            // Create user
            try {
                Role role = Role.valueOf(roleStr);
                User newUser = dbManager.createUser(username, password, role);

                if (newUser != null) {
                    showSuccess("User Created", "User '" + username + "' created successfully!");
                    loadUsers(); // Refresh table
                    logger.info("User created: {}", username);
                } else {
                    showError("Creation Failed", "Failed to create user. Username may already exist.");
                }

            } catch (SQLException e) {
                logger.error("Failed to create user", e);
                showError("Database Error", "Failed to create user: " + e.getMessage());
            }
        }
    }

    /**
     * Handle Delete User button
     */
    @FXML
    private void handleDeleteUser() {
        UserTableRow selectedRow = usersTable.getSelectionModel().getSelectedItem();

        if (selectedRow == null) {
            showError("No Selection", "Please select a user to delete.");
            return;
        }

        // Prevent deleting admin
        if (selectedRow.getUsername().equalsIgnoreCase("admin")) {
            showError("Cannot Delete", "Cannot delete the default admin account!");
            return;
        }

        // Confirm deletion
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Deletion");
        confirmAlert.setHeaderText("Delete User");
        confirmAlert.setContentText("Are you sure you want to delete user '" + selectedRow.getUsername() + "'?");

        Optional<ButtonType> result = confirmAlert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                boolean success = dbManager.deleteUserByUsername(selectedRow.getUsername());

                if (success) {
                    showSuccess("User Deleted", "User '" + selectedRow.getUsername() + "' deleted successfully!");
                    loadUsers(); // Refresh table
                    logger.info("User deleted: {}", selectedRow.getUsername());
                } else {
                    showError("Deletion Failed", "Failed to delete user.");
                }

            } catch (SQLException e) {
                logger.error("Failed to delete user", e);
                showError("Database Error", "Failed to delete user: " + e.getMessage());
            }
        }
    }

    /**
     * Handle Promote to Admin button
     */
    @FXML
    private void handlePromoteUser() {
        UserTableRow selectedRow = usersTable.getSelectionModel().getSelectedItem();

        if (selectedRow == null) {
            showError("No Selection", "Please select a user to promote.");
            return;
        }

        if (selectedRow.getRole().equals("ADMIN")) {
            showInfo("Already Admin", "User '" + selectedRow.getUsername() + "' is already an admin.");
            return;
        }

        // Confirm promotion
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Promotion");
        confirmAlert.setHeaderText("Promote User to Admin");
        confirmAlert.setContentText("Are you sure you want to promote '" + selectedRow.getUsername() + "' to admin?");

        Optional<ButtonType> result = confirmAlert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                boolean success = dbManager.promoteToAdmin(selectedRow.getId());

                if (success) {
                    showSuccess("User Promoted", "User '" + selectedRow.getUsername() + "' promoted to admin!");
                    loadUsers(); // Refresh table
                    logger.info("User promoted to admin: {}", selectedRow.getUsername());
                } else {
                    showError("Promotion Failed", "Failed to promote user.");
                }

            } catch (SQLException e) {
                logger.error("Failed to promote user", e);
                showError("Database Error", "Failed to promote user: " + e.getMessage());
            }
        }
    }

    /**
     * Handle Demote to Standard button
     */
    @FXML
    private void handleDemoteUser() {
        UserTableRow selectedRow = usersTable.getSelectionModel().getSelectedItem();

        if (selectedRow == null) {
            showError("No Selection", "Please select a user to demote.");
            return;
        }

        if (selectedRow.getRole().equals("STANDARD")) {
            showInfo("Already Standard", "User '" + selectedRow.getUsername() + "' is already a standard user.");
            return;
        }

        // Prevent demoting the default admin
        if (selectedRow.getUsername().equalsIgnoreCase("admin")) {
            showError("Cannot Demote", "Cannot demote the default admin account!");
            return;
        }

        // Confirm demotion
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Demotion");
        confirmAlert.setHeaderText("Demote User to Standard");
        confirmAlert.setContentText("Are you sure you want to demote '" + selectedRow.getUsername() + "' to standard user?");

        Optional<ButtonType> result = confirmAlert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                boolean success = dbManager.demoteToStandard(selectedRow.getId());

                if (success) {
                    showSuccess("User Demoted", "User '" + selectedRow.getUsername() + "' demoted to standard user!");
                    loadUsers(); // Refresh table
                    logger.info("User demoted to standard: {}", selectedRow.getUsername());
                } else {
                    showError("Demotion Failed", "Failed to demote user.");
                }

            } catch (SQLException e) {
                logger.error("Failed to demote user", e);
                showError("Database Error", "Failed to demote user: " + e.getMessage());
            }
        }
    }

    /**
     * Handle Change Password button
     */
    @FXML
    private void handleChangePassword() {
        UserTableRow selectedRow = usersTable.getSelectionModel().getSelectedItem();

        if (selectedRow == null) {
            showError("No Selection", "Please select a user to change password.");
            return;
        }

        // Create dialog for password input
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Change Password");
        dialog.setHeaderText("Change password for user: " + selectedRow.getUsername());

        ButtonType changeButtonType = new ButtonType("Change", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(changeButtonType, ButtonType.CANCEL);

        PasswordField newPasswordField = new PasswordField();
        newPasswordField.setPromptText("New Password");

        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm Password");

        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new javafx.geometry.Insets(20, 150, 10, 10));

        grid.add(new Label("New Password:"), 0, 0);
        grid.add(newPasswordField, 1, 0);
        grid.add(new Label("Confirm Password:"), 0, 1);
        grid.add(confirmPasswordField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent() && result.get() == changeButtonType) {
            String newPassword = newPasswordField.getText();
            String confirmPassword = confirmPasswordField.getText();

            if (newPassword.isEmpty()) {
                showError("Invalid Input", "Password cannot be empty!");
                return;
            }

            if (!newPassword.equals(confirmPassword)) {
                showError("Invalid Input", "Passwords do not match!");
                return;
            }

            try {
                boolean success = dbManager.updatePasswordByUsername(selectedRow.getUsername(), newPassword);

                if (success) {
                    showSuccess("Password Changed", "Password updated successfully for user: " + selectedRow.getUsername());
                    logger.info("Password changed for user: {}", selectedRow.getUsername());
                } else {
                    showError("Update Failed", "Failed to update password.");
                }

            } catch (SQLException e) {
                logger.error("Failed to update password", e);
                showError("Database Error", "Failed to update password: " + e.getMessage());
            }
        }
    }

    /**
     * Handle Refresh button
     */
    @FXML
    private void handleRefresh() {
        logger.info("Refresh button clicked");
        loadUsers();
    }

    /**
     * Handle Back button
     */
    @FXML
    private void handleBack() {
        logger.info("Back button clicked");
        Stage stage = (Stage) backButton.getScene().getWindow();
        stage.close();
    }

    /**
     * Show error alert
     */
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
        statusLabel.setText("Error: " + title);
    }

    /**
     * Show success alert
     */
    private void showSuccess(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
        statusLabel.setText(title);
    }

    /**
     * Show info alert
     */
    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
        statusLabel.setText(title);
    }

    /**
     * Inner class for TableView rows
     */
    public static class UserTableRow {
        private final SimpleIntegerProperty id;
        private final SimpleStringProperty username;
        private final SimpleStringProperty role;

        public UserTableRow(int id, String username, String role) {
            this.id = new SimpleIntegerProperty(id);
            this.username = new SimpleStringProperty(username);
            this.role = new SimpleStringProperty(role);
        }

        public int getId() {
            return id.get();
        }

        public SimpleIntegerProperty idProperty() {
            return id;
        }

        public String getUsername() {
            return username.get();
        }

        public SimpleStringProperty usernameProperty() {
            return username;
        }

        public String getRole() {
            return role.get();
        }

        public SimpleStringProperty roleProperty() {
            return role;
        }
    }
}
