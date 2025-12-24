package com.ntu.loadbalancer.controllers;

import com.ntu.loadbalancer.database.FileDAO;
import com.ntu.loadbalancer.database.SQLiteManager;
import com.ntu.loadbalancer.models.File;
import com.ntu.loadbalancer.models.SharedFileInfo;
import com.ntu.loadbalancer.models.User;
import com.ntu.loadbalancer.services.FileService;
import com.ntu.loadbalancer.utils.WindowManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseButton;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.Desktop;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;

/**
 * FileManagementController - Google Drive style file management
 * Two-tab system: "My Files" and "Shared With Me"
 * Supports full permission model (Read, Write, Read+Write)
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 */
public class FileManagementController {
    private static final Logger logger = LoggerFactory.getLogger(FileManagementController.class);

    // UI Components
    @FXML private Label userInfoLabel;
    @FXML private Label statusLabel;
    @FXML private Label fileCountLabel;
    @FXML private TabPane tabPane;

    // My Files Tab (Owner View)
    @FXML private TableView<File> filesTableView;
    @FXML private TableColumn<File, String> filenameColumn;
    @FXML private TableColumn<File, String> fileSizeColumn;
    @FXML private TableColumn<File, String> ownerColumn;
    @FXML private TableColumn<File, String> createdAtColumn;
    @FXML private TableColumn<File, String> updatedAtColumn;
    @FXML private TableColumn<File, String> sharedWithColumn;

    // Shared With Me Tab (Recipient View)
    @FXML private TableView<SharedFileInfo> sharedFilesTableView;
    @FXML private TableColumn<SharedFileInfo, String> sharedFilenameColumn;
    @FXML private TableColumn<SharedFileInfo, String> sharedOwnerColumn;
    @FXML private TableColumn<SharedFileInfo, String> sharedSizeColumn;
    @FXML private TableColumn<SharedFileInfo, String> sharedPermissionColumn;
    @FXML private TableColumn<SharedFileInfo, String> sharedCreatedColumn;
    @FXML private TableColumn<SharedFileInfo, String> sharedUpdatedColumn;

    private User currentUser;
    private FileService fileService;
    private final ObservableList<File> filesList = FXCollections.observableArrayList();
    private final ObservableList<SharedFileInfo> sharedFilesList = FXCollections.observableArrayList();
    private final FileChooser fileChooser = new FileChooser();

    @FXML
    public void initialize() {
        fileService = new FileService(new FileDAO(SQLiteManager.getInstance().getConnection()));
        setupTableColumns();
        setupFileChooser();
        setupDoubleClickHandlers();

        filesTableView.setItems(filesList);
        sharedFilesTableView.setItems(sharedFilesList);
    }

    /**
     * Setup table columns for "My Files" tab
     */
    private void setupTableColumns() {
        // My Files table columns
        filenameColumn.setCellValueFactory(new PropertyValueFactory<>("filename"));
        fileSizeColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getFormattedSize()));
        ownerColumn.setCellValueFactory(new PropertyValueFactory<>("ownerUsername"));
        createdAtColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getCreatedAt().toString().substring(0, 16).replace("T", " ")
        ));
        updatedAtColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getUpdatedAt().toString().substring(0, 16).replace("T", " ")
        ));
        sharedWithColumn.setCellValueFactory(new PropertyValueFactory<>("sharedWith"));

        // Shared With Me table columns
        sharedFilenameColumn.setCellValueFactory(new PropertyValueFactory<>("filename"));
        sharedOwnerColumn.setCellValueFactory(new PropertyValueFactory<>("ownerUsername"));
        sharedSizeColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getFormattedSize()));
        sharedPermissionColumn.setCellValueFactory(new PropertyValueFactory<>("permissionLevel"));
        sharedCreatedColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getCreatedAt().toString().substring(0, 16).replace("T", " ")
        ));
        sharedUpdatedColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getUpdatedAt().toString().substring(0, 16).replace("T", " ")
        ));
    }

    /**
     * Setup file chooser with common file type filters
     */
    private void setupFileChooser() {
        fileChooser.setTitle("Select File");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("All Files", "*.*"),
                new FileChooser.ExtensionFilter("Images", "*.jpg", "*.jpeg", "*.png", "*.gif", "*.bmp"),
                new FileChooser.ExtensionFilter("Documents", "*.pdf", "*.doc", "*.docx", "*.txt", "*.rtf"),
                new FileChooser.ExtensionFilter("Spreadsheets", "*.xls", "*.xlsx", "*.csv"),
                new FileChooser.ExtensionFilter("Archives", "*.zip", "*.rar", "*.7z", "*.tar", "*.gz")
        );
    }

    /**
     * Setup double-click handlers for both tables
     * Google Drive behavior: Double-click to open file
     */
    private void setupDoubleClickHandlers() {
        // My Files table - double-click to open
        filesTableView.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
                File selectedFile = filesTableView.getSelectionModel().getSelectedItem();
                if (selectedFile != null) {
                    // Owner can always open
                    openFile(selectedFile.getFilepath(), selectedFile.getFilename());
                }
            }
        });

        // Shared Files table - double-click to open (with permission check)
        sharedFilesTableView.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
                SharedFileInfo selectedFile = sharedFilesTableView.getSelectionModel().getSelectedItem();
                if (selectedFile != null) {
                    handleOpenSharedFile();
                }
            }
        });
    }

    /**
     * Set current user and load their files
     */
    public void setCurrentUser(User user) {
        this.currentUser = user;
        userInfoLabel.setText("User: " + user.getUsername() + " (" + user.getRole() + ")");
        loadFiles();
        loadSharedFiles();
    }

    /**
     * Load user's own files (My Files tab)
     */
    private void loadFiles() {
        try {
            List<File> files = "admin".equalsIgnoreCase(currentUser.getRole().toString())
                    ? fileService.getAllFiles()
                    : fileService.getUserFiles(currentUser.getId());

            filesList.setAll(files);
            fileCountLabel.setText("My files: " + files.size() + " | Shared with me: " + sharedFilesList.size());
            statusLabel.setText("Files loaded successfully");
            statusLabel.setStyle("-fx-text-fill: green;");
        } catch (Exception e) {
            statusLabel.setText("Error loading files");
            statusLabel.setStyle("-fx-text-fill: red;");
            logger.error("Failed to load files", e);
        }
    }

    /**
     * Load files shared with current user (Shared With Me tab)
     */
    private void loadSharedFiles() {
        try {
            FileDAO fileDAO = new FileDAO(SQLiteManager.getInstance().getConnection());
            List<SharedFileInfo> sharedFiles = fileDAO.getSharedFilesWithPermissions(currentUser.getId());

            sharedFilesList.setAll(sharedFiles);
            fileCountLabel.setText("My files: " + filesList.size() + " | Shared with me: " + sharedFiles.size());
        } catch (Exception e) {
            statusLabel.setText("Error loading shared files");
            statusLabel.setStyle("-fx-text-fill: red;");
            logger.error("Failed to load shared files", e);
        }
    }

    /**
     * Refresh both tables
     */
    @FXML
    private void handleRefresh() {
        loadFiles();
        loadSharedFiles();
    }

    /**
     * Upload a new file (owner only, My Files tab)
     */
    @FXML
    private void handleUploadFile() {
        java.io.File file = fileChooser.showOpenDialog(filesTableView.getScene().getWindow());
        if (file != null) {
            try {
                fileService.uploadFile(file, currentUser);
                statusLabel.setText("Uploaded: " + file.getName());
                statusLabel.setStyle("-fx-text-fill: green;");
                loadFiles();
            } catch (IOException e) {
                statusLabel.setText("Upload failed: " + e.getMessage());
                statusLabel.setStyle("-fx-text-fill: red;");
                logger.error("Upload failed", e);
            }
        }
    }

    /**
     * Download selected file from My Files tab
     */
    @FXML
    private void handleDownloadFile() {
        File selected = filesTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Select a file first");
            statusLabel.setStyle("-fx-text-fill: orange;");
            return;
        }

        downloadFile(selected.getFilepath(), selected.getFilename());
    }

    /**
     * Delete file (owner or admin only)
     */
    @FXML
    private void handleDeleteFile() {
        File selected = filesTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Select a file first");
            statusLabel.setStyle("-fx-text-fill: orange;");
            return;
        }

        // Check permission: only owner or admin can delete
        if (!"admin".equalsIgnoreCase(currentUser.getRole().toString()) && selected.getOwnerId() != currentUser.getId()) {
            statusLabel.setText("No permission to delete this file");
            statusLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete '" + selected.getFilename() + "'?",
                ButtonType.YES, ButtonType.NO);

        if (alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            fileService.deleteFile(selected.getFileId());
            loadFiles();
            statusLabel.setText("File deleted");
            statusLabel.setStyle("-fx-text-fill: green;");
        }
    }

    /**
     * Share file with another user (owner only)
     */
    @FXML
    private void handleShareFile() {
        File selected = filesTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Select a file to share");
            statusLabel.setStyle("-fx-text-fill: orange;");
            return;
        }

        // Check if current user is the owner
        if (selected.getOwnerId() != currentUser.getId() && !"admin".equalsIgnoreCase(currentUser.getRole().toString())) {
            statusLabel.setText("Only the file owner can share");
            statusLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        try {
            // Load share dialog
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/share-dialog.fxml"));
            Parent root = loader.load();

            // Get controller and set file
            ShareDialogController controller = loader.getController();
            controller.setFile(selected, currentUser);

            // Show dialog
            Stage dialogStage = new Stage();
            dialogStage.setTitle("Share File");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(filesTableView.getScene().getWindow());
            dialogStage.setScene(new Scene(root));
            dialogStage.showAndWait();

            // Refresh if share was successful
            if (controller.isShareSuccessful()) {
                loadFiles();
                statusLabel.setText("File shared successfully");
                statusLabel.setStyle("-fx-text-fill: green;");
            }

        } catch (IOException e) {
            statusLabel.setText("Error opening share dialog");
            statusLabel.setStyle("-fx-text-fill: red;");
            logger.error("Failed to open share dialog", e);
        }
    }

    /**
     * Rename file (owner or Read+Write permission required)
     */
    @FXML
    private void handleRenameFile() {
        File selected = filesTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Select a file to rename");
            statusLabel.setStyle("-fx-text-fill: orange;");
            return;
        }

        // Check permission
        if (selected.getOwnerId() != currentUser.getId() && !"admin".equalsIgnoreCase(currentUser.getRole().toString())) {
            statusLabel.setText("Only the file owner can rename");
            statusLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        TextInputDialog dialog = new TextInputDialog(selected.getFilename());
        dialog.setTitle("Rename File");
        dialog.setHeaderText("Rename: " + selected.getFilename());
        dialog.setContentText("New filename:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(newName -> {
            if (!newName.trim().isEmpty()) {
                FileDAO fileDAO = new FileDAO(SQLiteManager.getInstance().getConnection());
                if (fileDAO.updateFileMetadata(selected.getFileId(), newName.trim())) {
                    loadFiles();
                    statusLabel.setText("File renamed successfully");
                    statusLabel.setStyle("-fx-text-fill: green;");
                } else {
                    statusLabel.setText("Failed to rename file");
                    statusLabel.setStyle("-fx-text-fill: red;");
                }
            }
        });
    }

    /**
     * Open/Download shared file (Shared With Me tab)
     * Checks permissions before allowing access
     */
    @FXML
    private void handleOpenSharedFile() {
        SharedFileInfo selected = sharedFilesTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Select a file first");
            statusLabel.setStyle("-fx-text-fill: orange;");
            return;
        }

        // Check if user has Read permission
        if (!selected.canView()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Permission Denied");
            alert.setHeaderText("Cannot View File");
            alert.setContentText("You have Write-Only permission. You cannot view this file.");
            alert.showAndWait();
            return;
        }

        // User has Read or Read+Write permission - allow download/open
        downloadFile(selected.getFilepath(), selected.getFilename());
    }

    /**
     * Upload new version of shared file (Write or Read+Write permission required)
     */
    @FXML
    private void handleUploadNewVersion() {
        SharedFileInfo selected = sharedFilesTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Select a file first");
            statusLabel.setStyle("-fx-text-fill: orange;");
            return;
        }

        // Check if user has Write permission
        if (!selected.canUpload()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Permission Denied");
            alert.setHeaderText("Cannot Upload");
            alert.setContentText("You have Read-Only permission. You cannot upload a new version.");
            alert.showAndWait();
            return;
        }

        // User has Write or Read+Write permission - allow upload
        java.io.File newFile = fileChooser.showOpenDialog(sharedFilesTableView.getScene().getWindow());
        if (newFile != null) {
            try {
                // Copy new file to replace old file
                Path sourcePath = newFile.toPath();
                Path destinationPath = Paths.get(selected.getFilepath());

                Files.copy(sourcePath, destinationPath, StandardCopyOption.REPLACE_EXISTING);

                // Update file metadata in database
                FileDAO fileDAO = new FileDAO(SQLiteManager.getInstance().getConnection());
                fileDAO.updateFileMetadata(selected.getFileId(), selected.getFilename());

                statusLabel.setText("New version uploaded successfully");
                statusLabel.setStyle("-fx-text-fill: green;");
                loadSharedFiles();

            } catch (IOException e) {
                statusLabel.setText("Upload failed: " + e.getMessage());
                statusLabel.setStyle("-fx-text-fill: red;");
                logger.error("Failed to upload new version", e);
            }
        }
    }

    /**
     * Helper: Download/open a file
     */
    private void downloadFile(String filepath, String filename) {
        fileChooser.setInitialFileName(filename);

        java.io.File dest = fileChooser.showSaveDialog(filesTableView.getScene().getWindow());
        if (dest != null) {
            try {
                Path sourcePath = Paths.get(filepath);
                Files.copy(sourcePath, dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
                statusLabel.setText("Downloaded: " + filename);
                statusLabel.setStyle("-fx-text-fill: green;");
            } catch (IOException e) {
                statusLabel.setText("Download failed: " + e.getMessage());
                statusLabel.setStyle("-fx-text-fill: red;");
                logger.error("Download failed", e);
            }
        }
    }

    /**
     * Helper: Open file with default application (double-click behavior)
     */
    private void openFile(String filepath, String filename) {
        try {
            // Download to temp directory first
            Path tempDir = Files.createTempDirectory("cloudload_temp_");
            Path tempFile = tempDir.resolve(filename);

            // Copy file to temp location
            Path sourcePath = Paths.get(filepath);
            Files.copy(sourcePath, tempFile, StandardCopyOption.REPLACE_EXISTING);

            // Open with default application
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(tempFile.toFile());
                statusLabel.setText("Opened: " + filename);
                statusLabel.setStyle("-fx-text-fill: green;");
            } else {
                statusLabel.setText("Cannot open file: Desktop not supported");
                statusLabel.setStyle("-fx-text-fill: red;");
            }

        } catch (IOException e) {
            statusLabel.setText("Error opening file: " + e.getMessage());
            statusLabel.setStyle("-fx-text-fill: red;");
            logger.error("Failed to open file", e);
        }
    }

    /**
     * Navigate back to dashboard
     */
    @FXML
    private void handleBackToDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashboard.fxml"));
            Parent root = loader.load();

            DashboardController controller = loader.getController();
            controller.setCurrentUser(currentUser);

            Stage stage = (Stage) filesTableView.getScene().getWindow();
            Scene scene = WindowManager.createScene(root,
                WindowManager.DASHBOARD_WIDTH,
                WindowManager.DASHBOARD_HEIGHT);
            WindowManager.applyScene(stage, scene,
                WindowManager.DASHBOARD_WIDTH,
                WindowManager.DASHBOARD_HEIGHT);
            WindowManager.configureStage(stage);
            stage.setTitle("Dashboard - Cloud Load Balancer");

            logger.info("Navigated back to dashboard");

        } catch (IOException e) {
            statusLabel.setText("Error navigating to dashboard");
            statusLabel.setStyle("-fx-text-fill: red;");
            logger.error("Failed to navigate to dashboard", e);
        }
    }
}
