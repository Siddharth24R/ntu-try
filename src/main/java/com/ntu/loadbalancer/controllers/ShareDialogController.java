package com.ntu.loadbalancer.controllers;

import com.ntu.loadbalancer.database.FileDAO;
import com.ntu.loadbalancer.database.FolderDAO;
import com.ntu.loadbalancer.database.SQLiteManager;
import com.ntu.loadbalancer.models.File;
import com.ntu.loadbalancer.models.Folder;
import com.ntu.loadbalancer.models.User;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ShareDialogController - Handles the Share File/Folder dialog
 * Allows file/folder owners to share with other users
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 */
public class ShareDialogController {
    private static final Logger logger = LoggerFactory.getLogger(ShareDialogController.class);

    @FXML private Label fileNameLabel;
    @FXML private ComboBox<String> userComboBox;
    @FXML private RadioButton readOnlyRadio;
    @FXML private RadioButton writeOnlyRadio;
    @FXML private RadioButton readWriteRadio;
    @FXML private Button shareButton;
    @FXML private Button cancelButton;
    @FXML private Label statusLabel;

    private File currentFile;
    private Folder currentFolder;
    private User currentUser;
    private FileDAO fileDAO;
    private FolderDAO folderDAO;
    private boolean shareSuccessful = false;
    private boolean isFolder = false;

    @FXML
    public void initialize() {
        fileDAO = new FileDAO(SQLiteManager.getInstance().getConnection());
        folderDAO = new FolderDAO(SQLiteManager.getInstance().getConnection());

        // Group radio buttons
        ToggleGroup permissionGroup = new ToggleGroup();
        readOnlyRadio.setToggleGroup(permissionGroup);
        writeOnlyRadio.setToggleGroup(permissionGroup);
        readWriteRadio.setToggleGroup(permissionGroup);

        // Select read-only by default
        readOnlyRadio.setSelected(true);
    }

    /**
     * Set the file to be shared
     */
    public void setFile(File file, User currentUser) {
        this.currentFile = file;
        this.currentUser = currentUser;
        this.isFolder = false;
        this.fileNameLabel.setText("Share: " + file.getFilename());

        loadUsers();
    }

    /**
     * Set the folder to be shared
     */
    public void setFolder(Folder folder, User currentUser) {
        this.currentFolder = folder;
        this.currentUser = currentUser;
        this.isFolder = true;
        this.fileNameLabel.setText("Share: " + folder.getFolderName());

        loadUsers();
    }

    /**
     * Load all users except the current owner
     */
    private void loadUsers() {
        try {
            List<User> allUsers = SQLiteManager.getInstance().getAllUsers();

            // Filter out the current user (owner)
            List<String> usernames = allUsers.stream()
                    .filter(user -> user.getId() != currentUser.getId())
                    .map(User::getUsername)
                    .sorted()
                    .collect(Collectors.toList());

            ObservableList<String> usernameList = FXCollections.observableArrayList(usernames);
            userComboBox.setItems(usernameList);

            if (!usernames.isEmpty()) {
                userComboBox.getSelectionModel().selectFirst();
            }

        } catch (SQLException e) {
            logger.error("Error loading users", e);
            statusLabel.setText("Error loading users");
            statusLabel.setStyle("-fx-text-fill: red;");
        }
    }

    /**
     * Handle share button click
     */
    @FXML
    private void handleShare() {
        String selectedUsername = userComboBox.getSelectionModel().getSelectedItem();

        if (selectedUsername == null || selectedUsername.isEmpty()) {
            statusLabel.setText("Please select a user");
            statusLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        // Get the selected user's ID
        try {
            User selectedUser = SQLiteManager.getInstance().getUserByUsername(selectedUsername);
            if (selectedUser == null) {
                statusLabel.setText("User not found");
                statusLabel.setStyle("-fx-text-fill: red;");
                return;
            }

            // Determine permissions based on selected radio button
            boolean canRead = false;
            boolean canWrite = false;

            if (readOnlyRadio.isSelected()) {
                canRead = true;
                canWrite = false;
            } else if (writeOnlyRadio.isSelected()) {
                canRead = false;
                canWrite = true;
            } else if (readWriteRadio.isSelected()) {
                canRead = true;
                canWrite = true;
            }

            // Share the file or folder
            boolean success;
            String itemType;

            if (isFolder) {
                logger.info("📁 Sharing folder '{}' (ID: {}) with user '{}' (ID: {}), canRead={}, canWrite={}",
                    currentFolder.getFolderName(), currentFolder.getFolderId(),
                    selectedUsername, selectedUser.getId(), canRead, canWrite);

                success = folderDAO.shareFolder(
                        currentFolder.getFolderId(),
                        selectedUser.getId(),
                        canRead,
                        canWrite
                );
                itemType = "Folder";
            } else {
                logger.info("📄 Sharing file '{}' (ID: {}) with user '{}' (ID: {}), canRead={}, canWrite={}",
                    currentFile.getFilename(), currentFile.getFileId(),
                    selectedUsername, selectedUser.getId(), canRead, canWrite);

                success = fileDAO.shareFile(
                        currentFile.getFileId(),
                        selectedUser.getId(),
                        canRead,
                        canWrite
                );
                itemType = "File";
            }

            if (success) {
                statusLabel.setText(itemType + " shared successfully!");
                statusLabel.setStyle("-fx-text-fill: green;");
                shareSuccessful = true;

                // Close dialog after short delay
                new Thread(() -> {
                    try {
                        Thread.sleep(1000);
                        javafx.application.Platform.runLater(this::closeDialog);
                    } catch (InterruptedException e) {
                        logger.error("Sleep interrupted", e);
                    }
                }).start();
            } else {
                statusLabel.setText("Failed to share " + itemType.toLowerCase());
                statusLabel.setStyle("-fx-text-fill: red;");
            }

        } catch (SQLException e) {
            logger.error("Error sharing item", e);
            statusLabel.setText("Error: " + e.getMessage());
            statusLabel.setStyle("-fx-text-fill: red;");
        }
    }

    /**
     * Handle cancel button click
     */
    @FXML
    private void handleCancel() {
        closeDialog();
    }

    /**
     * Close the dialog
     */
    private void closeDialog() {
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        stage.close();
    }

    /**
     * Check if share was successful
     */
    public boolean isShareSuccessful() {
        return shareSuccessful;
    }
}
