package com.ntu.loadbalancer.controllers;

import java.sql.Timestamp;
import javafx.scene.layout.GridPane;
import com.ntu.loadbalancer.database.FileDAO;
import com.ntu.loadbalancer.database.SQLiteManager;
import com.ntu.loadbalancer.models.File;
import com.ntu.loadbalancer.models.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * FileManagementController - Handles file management UI
 * 
 * SATISFIES REQUIREMENTS:
 * - Requirement #3: File Management (Create, Update, Delete)
 * - Requirement #4: File Sharing (with read/write permissions)
 * 
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 */
public class FileManagementController {

    private static final Logger logger = LoggerFactory.getLogger(FileManagementController.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // FXML Components
    @FXML
    private Label userInfoLabel;
    @FXML
    private Label statusLabel;
    @FXML
    private Label fileCountLabel;

    @FXML
    private TableView<File> filesTableView;
    @FXML
    private TableColumn<File, Integer> fileIdColumn;
    @FXML
    private TableColumn<File, String> filenameColumn;
    @FXML
    private TableColumn<File, Integer> fileSizeColumn;
    @FXML
    private TableColumn<File, Integer> ownerColumn;
    @FXML
    private TableColumn<File, String> createdAtColumn;
    @FXML
    private TableColumn<File, String> updatedAtColumn;

    @FXML
    private Button createFileButton;
    @FXML
    private Button editFileButton;
    @FXML
    private Button deleteFileButton;
    @FXML
    private Button shareFileButton;
    @FXML
    private Button refreshButton;

    // Data
    private User currentUser;
    private FileDAO fileDAO;
    private ObservableList<File> filesList;

    /**
     * Initialize the controller
     * Called automatically by JavaFX after FXML is loaded
     */
    @FXML
    public void initialize() {
        logger.info("File management screen initialized");

        // Initialize FileDAO
        SQLiteManager dbManager = SQLiteManager.getInstance();
        fileDAO = new FileDAO(dbManager.getConnection());

        // Initialize table columns
        setupTableColumns();

        // Setup table selection listener
        filesTableView.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> updateButtonStates(newValue));

        // Initialize empty list
        filesList = FXCollections.observableArrayList();
        filesTableView.setItems(filesList);
    }

    /**
     * Setup table columns with proper cell value factories
     */
    private void setupTableColumns() {
        fileIdColumn.setCellValueFactory(new PropertyValueFactory<>("fileId"));
        filenameColumn.setCellValueFactory(new PropertyValueFactory<>("filename"));
        fileSizeColumn.setCellValueFactory(new PropertyValueFactory<>("fileSize"));
        ownerColumn.setCellValueFactory(new PropertyValueFactory<>("ownerId"));

        // Format dates nicely
        createdAtColumn.setCellValueFactory(cellData -> {
            Timestamp timestamp = cellData.getValue().getCreatedAt();
            return new javafx.beans.property.SimpleStringProperty(
                    timestamp != null ? new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm").format(timestamp) : "");
        });

        updatedAtColumn.setCellValueFactory(cellData -> {
            Timestamp timestamp = cellData.getValue().getUpdatedAt();
            return new javafx.beans.property.SimpleStringProperty(
                    timestamp != null ? new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm").format(timestamp) : "");
        });
    }

    /**
     * Set the current logged-in user
     * Called from DashboardController before showing this screen
     */
    public void setCurrentUser(User user) {
        this.currentUser = user;
        userInfoLabel.setText("User: " + user.getUsername() + " (" + user.getRole() + ")");
        loadFiles();
    }

    /**
     * Load files from database
     */
    private void loadFiles() {
        try {
            List<File> files = fileDAO.getFilesByOwner(currentUser.getId());
            filesList.clear();
            filesList.addAll(files);

            fileCountLabel.setText("Total files: " + files.size());
            statusLabel.setText("Files loaded successfully");
            logger.info("Loaded {} files for user {}", files.size(), currentUser.getUsername());

        } catch (Exception e) {
            logger.error("Error loading files", e);
            showError("Load Error", "Failed to load files: " + e.getMessage());
        }
    }

    /**
     * Update button enabled/disabled states based on selection
     */
    private void updateButtonStates(File selectedFile) {
        boolean fileSelected = (selectedFile != null);
        editFileButton.setDisable(!fileSelected);
        deleteFileButton.setDisable(!fileSelected);
        shareFileButton.setDisable(!fileSelected);
    }

    // ============================================
    // EVENT HANDLERS
    // ============================================

    /**
     * Handle Create New File button click
     */
    @FXML
    private void handleCreateFile() {
        logger.info("Create file button clicked");

        // Show dialog to get filename and content
        Dialog<File> dialog = new Dialog<>();
        dialog.setTitle("Create New File");
        dialog.setHeaderText("Enter file details");

        // Set up dialog buttons
        ButtonType createButtonType = new ButtonType("Create", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(createButtonType, ButtonType.CANCEL);

        // Create form fields
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        TextField filenameField = new TextField();
        filenameField.setPromptText("example.txt");
        TextArea contentArea = new TextArea();
        contentArea.setPromptText("Enter file content here...");
        contentArea.setPrefRowCount(10);

        grid.add(new Label("Filename:"), 0, 0);
        grid.add(filenameField, 1, 0);
        grid.add(new Label("Content:"), 0, 1);
        grid.add(contentArea, 1, 1);

        dialog.getDialogPane().setContent(grid);

        // Convert result when Create button is clicked
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == createButtonType) {
                String filename = filenameField.getText().trim();
                String content = contentArea.getText();

                if (filename.isEmpty()) {
                    showError("Validation Error", "Filename cannot be empty!");
                    return null;
                }

                // Create new File object
                return new File(filename, currentUser.getId(), content);
            }
            return null;
        });

        // Show dialog and handle result
        Optional<File> result = dialog.showAndWait();
        result.ifPresent(file -> {
            File createdFile = fileDAO.createFile(file);
            if (createdFile != null) {
                loadFiles(); // Refresh list
                statusLabel.setText("File created: " + createdFile.getFilename());
                showInfo("Success", "File created successfully!");
            } else {
                showError("Creation Failed", "Failed to create file");
            }
        });
    }

    /**
     * Handle Edit File button click
     */
    @FXML
    private void handleEditFile() {
        File selectedFile = filesTableView.getSelectionModel().getSelectedItem();
        if (selectedFile == null)
            return;

        logger.info("Edit file button clicked for file: {}", selectedFile.getFilename());

        // Show dialog to edit content
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Edit File");
        dialog.setHeaderText("Edit: " + selectedFile.getFilename());

        ButtonType saveButtonType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        TextArea contentArea = new TextArea(selectedFile.getContent());
        contentArea.setPrefRowCount(15);
        contentArea.setPrefColumnCount(50);

        dialog.getDialogPane().setContent(contentArea);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                return contentArea.getText();
            }
            return null;
        });

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(newContent -> {
            boolean success = fileDAO.updateFileContent(selectedFile.getFileId(), newContent);
            if (success) {
                loadFiles(); // Refresh list
                statusLabel.setText("File updated: " + selectedFile.getFilename());
                showInfo("Success", "File updated successfully!");
            } else {
                showError("Update Failed", "Failed to update file");
            }
        });
    }

    /**
     * Handle Delete File button click
     */
    @FXML
    private void handleDeleteFile() {
        File selectedFile = filesTableView.getSelectionModel().getSelectedItem();
        if (selectedFile == null)
            return;

        logger.info("Delete file button clicked for file: {}", selectedFile.getFilename());

        // Confirm deletion
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Deletion");
        confirmAlert.setHeaderText("Delete file: " + selectedFile.getFilename());
        confirmAlert.setContentText("Are you sure you want to delete this file? This action cannot be undone.");

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            boolean success = fileDAO.deleteFile(selectedFile.getFileId());
            if (success) {
                loadFiles(); // Refresh list
                statusLabel.setText("File deleted: " + selectedFile.getFilename());
                showInfo("Success", "File deleted successfully!");
            } else {
                showError("Deletion Failed", "Failed to delete file");
            }
        }
    }

    /**
     * Handle Share File button click
     */
    @FXML
    private void handleShareFile() {
        File selectedFile = filesTableView.getSelectionModel().getSelectedItem();
        if (selectedFile == null)
            return;

        logger.info("Share file button clicked for file: {}", selectedFile.getFilename());

        // Show dialog to get user ID and permissions
        Dialog<ShareFileResult> dialog = new Dialog<>();
        dialog.setTitle("Share File");
        dialog.setHeaderText("Share: " + selectedFile.getFilename());

        ButtonType shareButtonType = new ButtonType("Share", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(shareButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        TextField userIdField = new TextField();
        userIdField.setPromptText("User ID");
        CheckBox readCheckBox = new CheckBox("Can Read");
        readCheckBox.setSelected(true);
        CheckBox writeCheckBox = new CheckBox("Can Write");

        grid.add(new Label("User ID:"), 0, 0);
        grid.add(userIdField, 1, 0);
        grid.add(readCheckBox, 0, 1, 2, 1);
        grid.add(writeCheckBox, 0, 2, 2, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == shareButtonType) {
                try {
                    int userId = Integer.parseInt(userIdField.getText().trim());
                    return new ShareFileResult(userId, readCheckBox.isSelected(), writeCheckBox.isSelected());
                } catch (NumberFormatException e) {
                    showError("Invalid Input", "User ID must be a number!");
                    return null;
                }
            }
            return null;
        });

        Optional<ShareFileResult> result = dialog.showAndWait();
        result.ifPresent(shareResult -> {
            boolean success = fileDAO.shareFile(
                    selectedFile.getFileId(),
                    shareResult.userId,
                    shareResult.canRead,
                    shareResult.canWrite);

            if (success) {
                statusLabel.setText("File shared with user " + shareResult.userId);
                showInfo("Success", "File shared successfully!");
            } else {
                showError("Share Failed", "Failed to share file");
            }
        });
    }

    /**
     * Handle Refresh button click
     */
    @FXML
    private void handleRefresh() {
        logger.info("Refresh button clicked");
        loadFiles();
    }

    /**
     * Handle Back to Dashboard button click
     */
    @FXML
    private void handleBackToDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashboard.fxml"));
            Parent root = loader.load();

            DashboardController controller = loader.getController();
            controller.setCurrentUser(currentUser);

            Stage stage = (Stage) refreshButton.getScene().getWindow();
            stage.setScene(new Scene(root));

            logger.info("Navigated back to dashboard");

        } catch (Exception e) {
            logger.error("Error navigating to dashboard", e);
            showError("Navigation Error", "Failed to return to dashboard");
        }
    }

    // ============================================
    // HELPER METHODS
    // ============================================

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Inner class to hold share file dialog results
     */
    private static class ShareFileResult {
        int userId;
        boolean canRead;
        boolean canWrite;

        ShareFileResult(int userId, boolean canRead, boolean canWrite) {
            this.userId = userId;
            this.canRead = canRead;
            this.canWrite = canWrite;
        }
    }
}





