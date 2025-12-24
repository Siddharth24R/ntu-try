package com.ntu.loadbalancer.controllers;
import com.ntu.loadbalancer.database.FileDAO;
import com.ntu.loadbalancer.database.FolderDAO;
import com.ntu.loadbalancer.database.RequestQueueDAO;
import com.ntu.loadbalancer.database.SQLiteManager;
import com.ntu.loadbalancer.models.*;
import com.ntu.loadbalancer.services.FileService;
import com.ntu.loadbalancer.utils.WindowManager;
import java.sql.Connection;
import java.sql.DriverManager;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * FileManagementController V2 - Modern Google Drive-style file management with folders
 * Complete rewrite with folder navigation, permission checks, and modern UI
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 */
public class FileManagementControllerV2 {
    private static final Logger logger = LoggerFactory.getLogger(FileManagementControllerV2.class);

    // UI Components
    @FXML private Label userInfoLabel;
    @FXML private Label statusLabel;
    @FXML private Label fileCountLabel;
    @FXML private Label breadcrumbLabel;
    @FXML private TabPane tabPane;
    @FXML private ToggleButton listViewToggle;

    // My Files Tab
    @FXML private TableView<FileItem> filesTableView;
    @FXML private TableColumn<FileItem, String> iconColumn;
    @FXML private TableColumn<FileItem, String> nameColumn;
    @FXML private TableColumn<FileItem, String> ownerColumn;
    @FXML private TableColumn<FileItem, String> sizeColumn;
    @FXML private TableColumn<FileItem, String> createdColumn;
    @FXML private TableColumn<FileItem, String> updatedColumn;
    @FXML private TableColumn<FileItem, String> sharedWithColumn;

    // Shared With Me Tab
    @FXML private TableView<SharedItemInfo> sharedFilesTableView;
    @FXML private TableColumn<SharedItemInfo, String> sharedIconColumn;
    @FXML private TableColumn<SharedItemInfo, String> sharedNameColumn;
    @FXML private TableColumn<SharedItemInfo, String> sharedOwnerColumn;
    @FXML private TableColumn<SharedItemInfo, String> sharedPermissionColumn;
    @FXML private TableColumn<SharedItemInfo, String> sharedSizeColumn;
    @FXML private TableColumn<SharedItemInfo, String> sharedModifiedColumn;

    private User currentUser;
    private FileService fileService;
    private FolderDAO folderDAO;
    private FileDAO fileDAO;
    private final ObservableList<FileItem> items = FXCollections.observableArrayList();
    private final ObservableList<SharedItemInfo> sharedFilesList = FXCollections.observableArrayList();
    private final FileChooser fileChooser = new FileChooser();

    // Navigation state
    private Integer currentFolderId = null;  // null = root folder
    private List<Folder> folderPath = new ArrayList<>();  // Breadcrumb trail

    @FXML
    public void initialize() {
        fileDAO = new FileDAO(SQLiteManager.getInstance().getConnection());
        folderDAO = new FolderDAO(SQLiteManager.getInstance().getConnection());
        fileService = new FileService(fileDAO);

        setupTableColumns();
        setupFileChooser();
        setupDoubleClickHandlers();

        filesTableView.setItems(items);
        sharedFilesTableView.setItems(sharedFilesList);
    }

    /**
     * Setup table columns for My Files tab
     */
    private void setupTableColumns() {
        // My Files table
        iconColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getIcon()));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        ownerColumn.setCellValueFactory(new PropertyValueFactory<>("owner"));
        sizeColumn.setCellValueFactory(new PropertyValueFactory<>("size"));
        createdColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getFormattedCreatedAt()));
        updatedColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getFormattedUpdatedAt()));
        sharedWithColumn.setCellValueFactory(new PropertyValueFactory<>("sharedWith"));

        // Shared With Me table - supports both files and folders
        sharedIconColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getIcon()));
        sharedNameColumn.setCellValueFactory(new PropertyValueFactory<>("filename"));
        sharedOwnerColumn.setCellValueFactory(new PropertyValueFactory<>("ownerUsername"));
        sharedPermissionColumn.setCellValueFactory(new PropertyValueFactory<>("permissionLevel"));
        sharedSizeColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getFormattedSize()));
        sharedModifiedColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getUpdatedAt().toString().substring(0, 16).replace("T", " ")
        ));
    }

    /**
     * Setup file chooser
     */
    private void setupFileChooser() {
        fileChooser.setTitle("Select File");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("All Files", "*.*"),
                new FileChooser.ExtensionFilter("Images", "*.jpg", "*.jpeg", "*.png", "*.gif"),
                new FileChooser.ExtensionFilter("Documents", "*.pdf", "*.doc", "*.docx", "*.txt"),
                new FileChooser.ExtensionFilter("Spreadsheets", "*.xls", "*.xlsx", "*.csv")
        );
    }

    /**
     * Setup double-click handlers for both tables
     */
    private void setupDoubleClickHandlers() {
        // My Files table - double-click to open folder or file
        filesTableView.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
                FileItem selectedItem = filesTableView.getSelectionModel().getSelectedItem();
                if (selectedItem != null) {
                    // Check if user owns the item
                    boolean isOwner = selectedItem.getOwnerId() == currentUser.getId();

                    if (selectedItem.isFolder()) {
                        // Check folder permission
                        if (isOwner || hasFolderAccess(selectedItem.getFolder().getFolderId())) {
                            navigateToFolder(selectedItem.getFolder());
                        } else {
                            showAccessDeniedAlert("Folder");
                        }
                    } else {
                        // Check file permission
                        if (isOwner || hasFileAccess(selectedItem.getFile().getFileId())) {
                            openFile(selectedItem.getFile());
                        } else {
                            showAccessDeniedAlert("File");
                        }
                    }
                }
            }
        });

        // Shared Files table - double-click to open
        sharedFilesTableView.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
                handleOpenSharedFile();
            }
        });
    }

    /**
     * Set current user and load files
     */
    public void setCurrentUser(User user) {
        this.currentUser = user;
        userInfoLabel.setText("User: " + user.getUsername() + " (" + user.getRole() + ")");
        loadCurrentFolder();
        loadSharedFiles();
    }

    /**
     * Load files and folders for current location
     */
    private void loadCurrentFolder() {
        items.clear();

        try {
            logger.info("🔄 Loading folder - User ID: {}, Folder ID: {}, IsAdmin: {}",
                currentUser.getId(), currentFolderId, isAdmin());

            // Load folders in current location
            List<Folder> folders;
            if (isAdmin()) {
                folders = folderDAO.getAllFolders(currentFolderId);
                logger.info("📁 Admin loading all folders for parent: {}", currentFolderId);
            } else {
                folders = folderDAO.getFoldersByOwner(currentUser.getId(), currentFolderId);
                logger.info("📁 User loading owned folders for owner: {} parent: {}",
                    currentUser.getId(), currentFolderId);
            }

            logger.info("📊 Retrieved {} owned folders from database", folders.size());

            // Add owned folders to items list
            int folderCount = 0;
            for (Folder folder : folders) {
                logger.info("  📋 Processing owned folder from DB: name='{}', ID={}, ownerId={}, parentId={}",
                    folder.getFolderName(), folder.getFolderId(), folder.getOwnerId(), folder.getParentFolderId());
                FileItem item = new FileItem(folder);
                items.add(item);
                folderCount++;
                logger.info("  ➕ Added owned folder to items list: {} (ID: {})", folder.getFolderName(), folder.getFolderId());
            }

            // Also load shared folders for current location (if user is inside a shared parent folder)
            if (!isAdmin() && currentFolderId != null) {
                List<Folder> sharedFolders = folderDAO.getSharedFolders(currentUser.getId(), currentFolderId);
                logger.info("📁 User loading shared subfolders for parent: {} - found {}", currentFolderId, sharedFolders.size());
                for (Folder folder : sharedFolders) {
                    FileItem item = new FileItem(folder);
                    items.add(item);
                    folderCount++;
                    logger.info("  ➕ Added shared folder to items list: {} (ID: {})", folder.getFolderName(), folder.getFolderId());
                }
            }

            logger.info("📦 Total items in ObservableList after folders: {} (owned + shared)", items.size());

            // Load files in current location
            List<File> files = new ArrayList<>();
            if (isAdmin()) {
                files = fileDAO.getAllFiles();
            } else {
                // Load owned files
                files.addAll(fileDAO.getFilesByOwner(currentUser.getId()));

                // Also load shared files (if user is inside a folder, they might have access to shared files)
                if (currentFolderId != null) {
                    List<File> sharedFiles = fileDAO.getSharedFiles(currentUser.getId());
                    logger.info("📄 User loading shared files - found {}", sharedFiles.size());
                    files.addAll(sharedFiles);
                }
            }

            logger.info("📄 Retrieved {} total files from database (owned + shared)", files.size());
            logger.info("🎯 Current folder ID for filtering: {}", currentFolderId);

            // Filter files by current folder AND read permission
            int fileCount = 0;
            int filteredByPermission = 0;
            for (File file : files) {
                boolean shouldInclude = false;

                logger.info("  🔍 Evaluating file: {} (ID: {}, FolderID: {})",
                    file.getFilename(), file.getFileId(), file.getFolderId());

                // First check if file is in current folder
                if (currentFolderId == null && file.getFolderId() == null) {
                    shouldInclude = true; // Root level file
                    logger.info("    ✓ MATCH: Both currentFolderId and file.folderId are NULL (root level)");
                } else if (currentFolderId != null && currentFolderId.equals(file.getFolderId())) {
                    shouldInclude = true; // File in current folder
                    logger.info("    ✓ MATCH: currentFolderId ({}) == file.folderId ({})", currentFolderId, file.getFolderId());
                } else {
                    logger.info("    ✗ NO MATCH: currentFolderId ({}) != file.folderId ({})", currentFolderId, file.getFolderId());
                }

                // If file is in current folder, check read permission
                if (shouldInclude) {
                    boolean canRead = canReadFile(file);
                    if (!canRead) {
                        logger.info("    🔒 FILTERED: User cannot read file {} - hiding from view", file.getFilename());
                        shouldInclude = false;
                        filteredByPermission++;
                    }
                }

                if (shouldInclude) {
                    FileItem item = new FileItem(file);
                    items.add(item);
                    fileCount++;
                    logger.info("  ➕ Added file: {} (ID: {}, FolderID: {})",
                        file.getFilename(), file.getFileId(), file.getFolderId());
                }
            }

            logger.info("📊 File filtering complete: {} files added, {} files hidden (no read permission)",
                fileCount, filteredByPermission);

            // Force table refresh
            logger.info("🔄 Setting TableView items - Total items to display: {}", items.size());
            logger.info("📋 Items details:");
            for (int i = 0; i < items.size() && i < 10; i++) {
                FileItem item = items.get(i);
                logger.info("    [{}] {} - {} (type: {})", i, item.getName(), item.getIcon(), item.getType());
            }

            filesTableView.setItems(null);
            filesTableView.setItems(items);
            filesTableView.refresh();

            updateBreadcrumb();
            fileCountLabel.setText(items.size() + " items");

            logger.info("✅ Loaded {} folders + {} files = {} total items",
                folderCount, fileCount, items.size());
            logger.info("🎯 TableView should now show {} items", filesTableView.getItems().size());

            // Show success message
            statusLabel.setText("Loaded " + items.size() + " items");
            statusLabel.setStyle("-fx-text-fill: green;");

        } catch (Exception e) {
            statusLabel.setText("Error loading folder");
            statusLabel.setStyle("-fx-text-fill: red;");
            logger.error("❌ Failed to load folder", e);
            e.printStackTrace();
        }
    }

    /**
     * Load shared files AND folders
     */
    private void loadSharedFiles() {
        try {
            logger.info("🔄 Loading shared items for user ID: {}", currentUser.getId());

            List<SharedItemInfo> allSharedItems = new ArrayList<>();

            // Get shared files
            List<SharedFileInfo> sharedFiles = fileDAO.getSharedFilesWithPermissions(currentUser.getId());
            logger.info("📄 Retrieved {} shared files", sharedFiles.size());

            // Convert shared files to SharedItemInfo
            for (SharedFileInfo fileInfo : sharedFiles) {
                SharedItemInfo item = new SharedItemInfo(
                    fileInfo.getFileId(),
                    fileInfo.getFilename(),
                    fileInfo.getOwnerUsername(),
                    fileInfo.getFilepath(),
                    fileInfo.getFileSize(),
                    fileInfo.getUpdatedAt(),
                    fileInfo.isCanRead(),
                    fileInfo.isCanWrite()
                );
                allSharedItems.add(item);
            }

            // Get shared folders (at root level for the shared tab)
            List<Folder> sharedFolders = folderDAO.getSharedFolders(currentUser.getId(), null);
            logger.info("📁 Retrieved {} shared folders", sharedFolders.size());

            // Convert shared folders to SharedItemInfo
            for (Folder folder : sharedFolders) {
                // Parse permissions from sharedWith string
                boolean canRead = folder.getSharedWith().contains("Read");
                boolean canWrite = folder.getSharedWith().contains("Write");

                SharedItemInfo item = new SharedItemInfo(
                    folder.getFolderId(),
                    folder.getFolderName(),
                    folder.getOwnerUsername(),
                    folder.getUpdatedAt(),
                    canRead,
                    canWrite,
                    true // isFolder flag
                );
                allSharedItems.add(item);
            }

            sharedFilesList.setAll(allSharedItems);

            logger.info("✅ Loaded {} shared files + {} shared folders = {} total shared items",
                sharedFiles.size(), sharedFolders.size(), allSharedItems.size());
        } catch (Exception e) {
            logger.error("Failed to load shared items", e);
        }
    }

    /**
     * Navigate into a folder
     */
    private void navigateToFolder(Folder folder) {
        currentFolderId = folder.getFolderId();
        folderPath.add(folder);
        loadCurrentFolder();
    }

    /**
     * Navigate back to parent folder
     */
    private void navigateToParent() {
        if (!folderPath.isEmpty()) {
            folderPath.remove(folderPath.size() - 1);
            currentFolderId = folderPath.isEmpty() ? null :
                    folderPath.get(folderPath.size() - 1).getFolderId();
            loadCurrentFolder();
        }
    }

    /**
     * Navigate to root folder
     */
    private void navigateToRoot() {
        currentFolderId = null;
        folderPath.clear();
        loadCurrentFolder();
    }

    /**
     * Update breadcrumb navigation
     */
    private void updateBreadcrumb() {
        StringBuilder breadcrumb = new StringBuilder("📂");
        for (Folder folder : folderPath) {
            breadcrumb.append(" > ").append(folder.getFolderName());
        }
        breadcrumbLabel.setText(breadcrumb.toString());
    }

    /**
     * Create new folder
     */
    @FXML
    private void handleCreateFolder() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Create Folder");
        dialog.setHeaderText("Create New Folder");
        dialog.setContentText("Folder name:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(folderName -> {
            if (!folderName.trim().isEmpty()) {
                logger.info("📁 Creating folder: '{}' for user ID: {} in parent folder ID: {}",
                    folderName.trim(), currentUser.getId(), currentFolderId);

                Folder folder = new Folder(folderName.trim(), currentUser.getId(), currentFolderId);
                Folder created = folderDAO.createFolder(folder);

                if (created != null) {
                    logger.info("✅ Folder created successfully with ID: {}", created.getFolderId());
                    logger.info("🔄 Reloading current folder...");
                    loadCurrentFolder();
                    statusLabel.setText("✅ Folder created: " + folderName);
                    statusLabel.setStyle("-fx-text-fill: green;");
                } else {
                    logger.error("❌ Failed to create folder in database");
                    statusLabel.setText("Failed to create folder");
                    statusLabel.setStyle("-fx-text-fill: red;");
                }
            } else {
                logger.warn("⚠️ Empty folder name provided");
            }
        });
    }

    /**
     * Upload file to current folder
     */
    @FXML
    private void handleUploadFile() {
        java.io.File file = fileChooser.showOpenDialog(filesTableView.getScene().getWindow());
        if (file != null) {
            try {
                // Add to Load Balancer request queue
                long fileSizeKB = file.length() / 1024;
                long estimatedTime = Math.max(5, Math.min(60, fileSizeKB / 100)); // 5-60 seconds
                addToRequestQueue("UPLOAD", file.getName(), estimatedTime);

                File uploadedFile = fileService.uploadFile(file, currentUser);
                if (uploadedFile != null) {
                    // FIX ISSUE 1: Upload to current folder, not Root
                    logger.info("📤 Uploading file {} to folder ID: {}", uploadedFile.getFilename(), currentFolderId);
                    updateFileFolderId(uploadedFile.getFileId(), currentFolderId);
                }

                loadCurrentFolder();
                statusLabel.setText("Uploaded: " + file.getName());
                statusLabel.setStyle("-fx-text-fill: green;");
            } catch (IOException e) {
                statusLabel.setText("Upload failed");
                statusLabel.setStyle("-fx-text-fill: red;");
                logger.error("Upload failed", e);
            }
        }
    }

    /**
     * Download selected file
     */
    @FXML
    private void handleDownloadFile() {
        FileItem selected = filesTableView.getSelectionModel().getSelectedItem();
        if (selected == null || selected.isFolder()) {
            statusLabel.setText("Select a file to download");
            statusLabel.setStyle("-fx-text-fill: orange;");
            return;
        }

        File file = selected.getFile();
        fileChooser.setInitialFileName(file.getFilename());

        java.io.File dest = fileChooser.showSaveDialog(filesTableView.getScene().getWindow());
        if (dest != null) {
            try {
                // Add to Load Balancer request queue
                long estimatedTime = Math.max(3, Math.min(45, file.getFileSize() / (1024 * 200))); // 3-45 seconds
                addToRequestQueue("DOWNLOAD", file.getFilename(), estimatedTime);

                fileService.downloadFile(file, dest);
                statusLabel.setText("Downloaded: " + file.getFilename());
                statusLabel.setStyle("-fx-text-fill: green;");
            } catch (IOException e) {
                statusLabel.setText("Download failed");
                statusLabel.setStyle("-fx-text-fill: red;");
            }
        }
    }

    /**
     * Rename selected file or folder
     */
    @FXML
    private void handleRenameItem() {
        FileItem selected = filesTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Select an item to rename");
            statusLabel.setStyle("-fx-text-fill: orange;");
            return;
        }

        // Check permission: Owner, Admin, or Read+Write permission (NOT just Write)
        boolean hasPermission = false;
        if (selected.getOwnerId() == currentUser.getId() || isAdmin()) {
            hasPermission = true;
        } else {
            // Check if user has BOTH read AND write permission (Read+Write)
            boolean canRead = false;
            boolean canWrite = false;

            if (selected.isFolder()) {
                canRead = folderDAO.hasFolderPermission(selected.getId(), currentUser.getId(), false);
                canWrite = folderDAO.hasFolderPermission(selected.getId(), currentUser.getId(), true);
            } else {
                canRead = fileDAO.hasPermission(selected.getId(), currentUser.getId(), false);
                canWrite = fileDAO.hasPermission(selected.getId(), currentUser.getId(), true);
            }

            hasPermission = canRead && canWrite; // Must have BOTH

            logger.info("🔐 Rename permission check - Item: {}, canRead: {}, canWrite: {}, hasPermission: {}",
                selected.getName(), canRead, canWrite, hasPermission);
        }

        if (!hasPermission) {
            showError("Permission Denied", "You need Read+Write permission to rename this item.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog(selected.getName());
        dialog.setTitle("Rename");
        dialog.setHeaderText("Rename: " + selected.getName());
        dialog.setContentText("New name:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(newName -> {
            if (!newName.trim().isEmpty()) {
                boolean success;
                if (selected.isFolder()) {
                    success = folderDAO.updateFolderMetadata(selected.getId(), newName.trim());
                } else {
                    success = fileDAO.updateFileMetadata(selected.getId(), newName.trim());
                }

                if (success) {
                    loadCurrentFolder();
                    statusLabel.setText("Renamed successfully");
                    statusLabel.setStyle("-fx-text-fill: green;");
                } else {
                    statusLabel.setText("Rename failed");
                    statusLabel.setStyle("-fx-text-fill: red;");
                }
            }
        });
    }

    /**
     * Delete selected file or folder
     */
    @FXML
    private void handleDeleteItem() {
        FileItem selected = filesTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Select an item to delete");
            statusLabel.setStyle("-fx-text-fill: orange;");
            return;
        }

        // Check permission - only owner or admin can delete
        if (selected.getOwnerId() != currentUser.getId() && !isAdmin()) {
            statusLabel.setText("Only the owner can delete");
            statusLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete '" + selected.getName() + "'?",
                ButtonType.YES, ButtonType.NO);

        if (alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            // Add to Load Balancer request queue
            addToRequestQueue("DELETE", selected.getName(), 3); // 3 seconds for delete

            boolean success;
            if (selected.isFolder()) {
                success = folderDAO.deleteFolder(selected.getId());
            } else {
                success = fileService.deleteFile(selected.getId());
            }

            if (success) {
                loadCurrentFolder();
                statusLabel.setText("Deleted successfully");
                statusLabel.setStyle("-fx-text-fill: green;");
            } else {
                statusLabel.setText("Delete failed");
                statusLabel.setStyle("-fx-text-fill: red;");
            }
        }
    }

    /**
     * Share selected item
     */
    @FXML
    private void handleShareItem() {
        FileItem selected = filesTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Select an item to share");
            statusLabel.setStyle("-fx-text-fill: orange;");
            return;
        }

        if (selected.getOwnerId() != currentUser.getId() && !isAdmin()) {
            statusLabel.setText("Only the owner can share");
            statusLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/share-dialog.fxml"));
            Parent root = loader.load();

            ShareDialogController controller = loader.getController();

            // FIX: Pass folder or file data to share dialog
            if (selected.isFolder()) {
                logger.info("📁 Opening share dialog for folder: {}", selected.getName());
                controller.setFolder(selected.getFolder(), currentUser);
            } else {
                logger.info("📄 Opening share dialog for file: {}", selected.getName());
                controller.setFile(selected.getFile(), currentUser);
            }

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Share " + (selected.isFolder() ? "Folder" : "File"));
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(filesTableView.getScene().getWindow());
            dialogStage.setScene(new Scene(root));
            dialogStage.showAndWait();

            if (controller.isShareSuccessful()) {
                loadCurrentFolder();
                statusLabel.setText("Shared successfully");
                statusLabel.setStyle("-fx-text-fill: green;");
            }
        } catch (IOException e) {
            statusLabel.setText("Error opening share dialog");
            statusLabel.setStyle("-fx-text-fill: red;");
            logger.error("Failed to open share dialog", e);
        }
    }

    /**
     * Move file to a different folder
     */
    @FXML
    private void handleMoveToFolder() {
        FileItem selected = filesTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Select an item to move");
            statusLabel.setStyle("-fx-text-fill: orange;");
            return;
        }

        // Only files can be moved, not folders (to avoid complex circular reference issues)
        if (selected.isFolder()) {
            showError("Cannot Move Folder", "Moving folders is not supported. You can only move files.");
            return;
        }

        // Check permission: Owner, Admin, or Write permission
        boolean hasPermission = false;
        if (selected.getOwnerId() == currentUser.getId() || isAdmin()) {
            hasPermission = true;
        } else {
            hasPermission = fileDAO.hasFilePermission(selected.getId(), currentUser.getId(), true);
        }

        if (!hasPermission) {
            showError("Permission Denied", "You need write permission to move this file.");
            return;
        }

        // FIX ISSUE 2: Get ALL folders owned by user (not just root-level folders)
        List<Folder> availableFolders = folderDAO.getAllFoldersByOwner(currentUser.getId());

        // Create choice dialog
        ChoiceDialog<String> dialog = new ChoiceDialog<>();
        dialog.setTitle("Move File");
        dialog.setHeaderText("Move: " + selected.getName());
        dialog.setContentText("Select destination folder:");

        // Add "Root" option
        dialog.getItems().add("📂 Root (No folder)");

        // Add folder options
        for (Folder folder : availableFolders) {
            dialog.getItems().add("📁 " + folder.getFolderName());
        }

        dialog.setSelectedItem("📂 Root (No folder)");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(choice -> {
            Integer targetFolderId = null;

            logger.info("📦 Move operation - User selected: '{}'", choice);

            if (!choice.equals("📂 Root (No folder)")) {
                // Find the folder ID - Remove emoji (which can be 2-4 chars in Java)
                // Format is "📁 FolderName", so find first space and take everything after it
                String folderName = choice.substring(choice.indexOf(' ') + 1).trim();
                logger.info("🔍 Parsed folder name: '{}'", folderName);

                for (Folder folder : availableFolders) {
                    logger.info("  Comparing with: '{}' (ID: {})", folder.getFolderName(), folder.getFolderId());
                    if (folder.getFolderName().equals(folderName)) {
                        targetFolderId = folder.getFolderId();
                        logger.info("  ✅ MATCH found! Target folder ID: {}", targetFolderId);
                        break;
                    }
                }

                if (targetFolderId == null) {
                    logger.error("❌ Could not find folder with name: '{}'", folderName);
                }
            } else {
                logger.info("📂 Moving to Root (folder_id = null)");
            }

            // Update file's folder_id in database
            File file = selected.getFile();
            logger.info("📝 Moving file '{}' (ID: {}) from folder {} to folder {}",
                file.getFilename(), file.getFileId(), file.getFolderId(), targetFolderId);
            updateFileFolderId(file.getFileId(), targetFolderId);
            loadCurrentFolder();
            statusLabel.setText("File moved successfully");
            statusLabel.setStyle("-fx-text-fill: green;");
        });
    }

    /**
     * Update file's folder_id in database
     */
    private void updateFileFolderId(int fileId, Integer folderId) {
        try {
            String sql = "UPDATE files SET folder_id = ? WHERE file_id = ?";
            java.sql.PreparedStatement pstmt = SQLiteManager.getInstance().getConnection().prepareStatement(sql);
            if (folderId == null) {
                pstmt.setNull(1, java.sql.Types.INTEGER);
            } else {
                pstmt.setInt(1, folderId);
            }
            pstmt.setInt(2, fileId);
            int rowsAffected = pstmt.executeUpdate();
            pstmt.close();
            logger.info("✅ Updated file {} folder_id to {} (rows affected: {})", fileId, folderId, rowsAffected);

            // Verify the update
            String verifySql = "SELECT folder_id FROM files WHERE file_id = ?";
            java.sql.PreparedStatement verifyStmt = SQLiteManager.getInstance().getConnection().prepareStatement(verifySql);
            verifyStmt.setInt(1, fileId);
            java.sql.ResultSet rs = verifyStmt.executeQuery();
            if (rs.next()) {
                Integer actualFolderId = rs.getInt("folder_id");
                if (rs.wasNull()) {
                    actualFolderId = null;
                }
                logger.info("🔍 VERIFY: File {} now has folder_id = {}", fileId, actualFolderId);
            }
            rs.close();
            verifyStmt.close();
        } catch (Exception e) {
            logger.error("❌ Failed to update file folder_id", e);
            e.printStackTrace();
        }
    }

    /**
     * Open file (double-click or button)
     */
    private void openFile(File file) {
        try {
            Path tempDir = Files.createTempDirectory("cloudload_");
            Path tempFile = tempDir.resolve(file.getFilename());

            Files.copy(Paths.get(file.getFilepath()), tempFile, StandardCopyOption.REPLACE_EXISTING);

            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(tempFile.toFile());
                statusLabel.setText("Opened: " + file.getFilename());
                statusLabel.setStyle("-fx-text-fill: green;");
            }
        } catch (IOException e) {
            statusLabel.setText("Error opening file");
            statusLabel.setStyle("-fx-text-fill: red;");
            logger.error("Failed to open file", e);
        }
    }

    /**
     * Open shared file (with permission check)
     */
    @FXML
    private void handleOpenSharedFile() {
        SharedItemInfo selected = sharedFilesTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Select an item");
            statusLabel.setStyle("-fx-text-fill: orange;");
            return;
        }

        // Check if user has read OR write permission
        if (!selected.canView() && !selected.canUpload()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Access Denied");
            alert.setHeaderText("Permission Required");
            alert.setContentText("You do not have permission to access this " +
                (selected.isFolder() ? "folder" : "file") + ".\n\n" +
                "Please contact the owner to request access.");
            alert.showAndWait();

            statusLabel.setText("Access denied: No permission");
            statusLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        // Handle FOLDER - navigate into it
        if (selected.isFolder()) {
            logger.info("📁 Opening shared folder: {} (ID: {})", selected.getItemName(), selected.getItemId());

            // Load the folder object and navigate to it
            try {
                Folder folder = folderDAO.getFolderById(selected.getItemId());
                if (folder != null) {
                    navigateToFolder(folder);
                    statusLabel.setText("Opened folder: " + selected.getItemName());
                    statusLabel.setStyle("-fx-text-fill: green;");
                } else {
                    logger.error("❌ Could not load folder with ID: {}", selected.getItemId());
                    statusLabel.setText("Error: Folder not found");
                    statusLabel.setStyle("-fx-text-fill: red;");
                }
            } catch (Exception e) {
                logger.error("Error opening shared folder", e);
                statusLabel.setText("Error opening folder");
                statusLabel.setStyle("-fx-text-fill: red;");
            }
            return;
        }

        // Handle FILE - download it
        if (!selected.canView()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Permission Denied");
            alert.setContentText("You have Write-Only permission. Cannot view this file.");
            alert.showAndWait();
            return;
        }

        fileChooser.setInitialFileName(selected.getFilename());
        java.io.File dest = fileChooser.showSaveDialog(sharedFilesTableView.getScene().getWindow());
        if (dest != null) {
            try {
                Files.copy(Paths.get(selected.getFilepath()), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
                statusLabel.setText("Downloaded: " + selected.getFilename());
                statusLabel.setStyle("-fx-text-fill: green;");
            } catch (IOException e) {
                statusLabel.setText("Download failed");
                statusLabel.setStyle("-fx-text-fill: red;");
            }
        }
    }

    /**
     * Upload new version of shared file
     */
    @FXML
    private void handleUploadNewVersion() {
        SharedItemInfo selected = sharedFilesTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Select a file");
            statusLabel.setStyle("-fx-text-fill: orange;");
            return;
        }

        if (!selected.canUpload()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Permission Denied");
            alert.setContentText("You have Read-Only permission. Cannot upload new version.");
            alert.showAndWait();
            return;
        }

        java.io.File newFile = fileChooser.showOpenDialog(sharedFilesTableView.getScene().getWindow());
        if (newFile != null) {
            try {
                Files.copy(newFile.toPath(), Paths.get(selected.getFilepath()), StandardCopyOption.REPLACE_EXISTING);
                fileDAO.updateFileMetadata(selected.getFileId(), selected.getFilename());

                statusLabel.setText("New version uploaded");
                statusLabel.setStyle("-fx-text-fill: green;");
                loadSharedFiles();
            } catch (IOException e) {
                statusLabel.setText("Upload failed");
                statusLabel.setStyle("-fx-text-fill: red;");
            }
        }
    }

    /**
     * Refresh current view
     */
    @FXML
    private void handleRefresh() {
        loadCurrentFolder();
        loadSharedFiles();
    }

    /**
     * Navigate back - Context-aware: goes to parent folder if in folder, dashboard if at root
     * FIX ISSUE 3: Context-aware back button navigation
     */
    @FXML
    private void handleBackToDashboard() {
        // If we're inside a folder, go back to parent folder
        if (currentFolderId != null && !folderPath.isEmpty()) {
            logger.info("🔙 Navigating back to parent folder from folder ID: {}", currentFolderId);
            navigateToParent();
            return;
        }

        // If we're at root level, go back to dashboard
        logger.info("🔙 Navigating back to dashboard from root");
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

        } catch (IOException e) {
            statusLabel.setText("Error navigating to dashboard");
            statusLabel.setStyle("-fx-text-fill: red;");
            logger.error("Failed to navigate to dashboard", e);
        }
    }

    /**
     * Check if current user is admin
     */
    private boolean isAdmin() {
        return "admin".equalsIgnoreCase(currentUser.getRole().toString());
    }

    /**
     * Show error dialog
     */
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Check if user has access to a folder (read or write permission)
     * Used for permission checking when opening shared folders
     */
    private boolean hasFolderAccess(int folderId) {
        // Check if user has read OR write permission
        boolean hasRead = folderDAO.hasFolderPermission(folderId, currentUser.getId(), false);
        boolean hasWrite = folderDAO.hasFolderPermission(folderId, currentUser.getId(), true);

        logger.info("🔐 Folder access check - FolderID: {}, UserID: {}, hasRead: {}, hasWrite: {}",
            folderId, currentUser.getId(), hasRead, hasWrite);

        return hasRead || hasWrite;
    }

    /**
     * Check if user has access to a file (read or write permission)
     * Used for permission checking when opening shared files
     */
    private boolean hasFileAccess(int fileId) {
        // Check if user has read OR write permission
        boolean hasRead = fileDAO.hasPermission(fileId, currentUser.getId(), false);
        boolean hasWrite = fileDAO.hasPermission(fileId, currentUser.getId(), true);

        logger.info("🔐 File access check - FileID: {}, UserID: {}, hasRead: {}, hasWrite: {}",
            fileId, currentUser.getId(), hasRead, hasWrite);

        return hasRead || hasWrite;
    }

    /**
     * Check if user can READ/DOWNLOAD a specific file
     * Returns true if user is owner OR has explicit read permission
     */
    private boolean canReadFile(File file) {
        // Owner and admin always have read access
        if (file.getOwnerId() == currentUser.getId() || isAdmin()) {
            return true;
        }

        // Check explicit read permission
        return fileDAO.hasPermission(file.getFileId(), currentUser.getId(), false);
    }

    /**
     * Check if user can WRITE/UPLOAD to a specific file
     * Returns true if user is owner OR has explicit write permission
     */
    private boolean canWriteFile(File file) {
        // Owner and admin always have write access
        if (file.getOwnerId() == currentUser.getId() || isAdmin()) {
            return true;
        }

        // Check explicit write permission
        return fileDAO.hasPermission(file.getFileId(), currentUser.getId(), true);
    }

    /**
     * Show access denied alert when user doesn't have permission
     */
    private void showAccessDeniedAlert(String itemType) {
        logger.warn("🚫 Access denied - User {} attempted to open {} without permission",
            currentUser.getUsername(), itemType);

        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Access Denied");
        alert.setHeaderText("Permission Required");
        alert.setContentText("You do not have permission to access this " + itemType.toLowerCase() + ".\n\n" +
            "Please contact the owner to request access.");
        alert.showAndWait();

        statusLabel.setText("Access denied: No permission");
        statusLabel.setStyle("-fx-text-fill: red;");
    }

    /**
     * Add request to MySQL Load Balancer queue for tracking
     * Integrates file operations with Load Balancer monitoring
     */
    private void addToRequestQueue(String requestType, String filename, long estimatedTime) {
        try {
            // Connect to MySQL Load Balancer database
            String url = "jdbc:mysql://127.0.0.1:3307/loadbalancer_db";
            String user = "root";
            String password = "root";

            Connection mysqlConn = DriverManager.getConnection(url, user, password);
            RequestQueueDAO requestDAO = new RequestQueueDAO(mysqlConn);

            // Create queued request
            QueuedRequest request = new QueuedRequest();
            request.setRequestType(requestType);
            request.setFilename(filename);
            request.setUserId(currentUser.getId());
            request.setEstimatedTime((int) estimatedTime);
            request.setPriority("NORMAL");
            request.setStatus("QUEUED");

            // Add to queue
            requestDAO.addRequest(request);

            logger.info("Added {} request to Load Balancer queue: {}", requestType, filename);

            mysqlConn.close();

        } catch (Exception e) {
            // Don't fail the operation if queue update fails - just log it
            logger.warn("Failed to add request to Load Balancer queue: {}", e.getMessage());
        }
    }
}
