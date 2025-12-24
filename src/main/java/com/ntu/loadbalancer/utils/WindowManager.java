package com.ntu.loadbalancer.utils;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import com.ntu.loadbalancer.models.User;
import com.ntu.loadbalancer.controllers.LogsController;

import java.io.IOException;

/**
 * WindowManager - Utility class for consistent window sizing across the application
 *
 * Ensures all scenes maintain consistent dimensions and prevents unwanted resizing
 *
 * SOFT40051 - Advanced Software Engineering
 * Student ID: N1431074
 */
public class WindowManager {

    // Standard window dimensions
    public static final double LOGIN_WIDTH = 500;
    public static final double LOGIN_HEIGHT = 720;

    public static final double DASHBOARD_WIDTH = 600;
    public static final double DASHBOARD_HEIGHT = 700;

    public static final double FILE_MANAGEMENT_WIDTH = 1100;
    public static final double FILE_MANAGEMENT_HEIGHT = 700;

    public static final double USER_MANAGEMENT_WIDTH = 900;
    public static final double USER_MANAGEMENT_HEIGHT = 600;

    public static final double LOGS_WIDTH = 1100;
    public static final double LOGS_HEIGHT = 700;

    public static final double MIN_WIDTH = 800;
    public static final double MIN_HEIGHT = 600;

    /**
     * Configure stage with standard settings
     * Sets minimum size and allows resizing
     *
     * @param stage The stage to configure
     * @param minWidth Minimum width
     * @param minHeight Minimum height
     */
    public static void configureStage(Stage stage, double minWidth, double minHeight) {
        stage.setMinWidth(minWidth);
        stage.setMinHeight(minHeight);
        stage.setResizable(true);
    }

    /**
     * Configure stage with default minimum size
     *
     * @param stage The stage to configure
     */
    public static void configureStage(Stage stage) {
        configureStage(stage, MIN_WIDTH, MIN_HEIGHT);
    }

    /**
     * Create a scene with fixed size
     *
     * @param root The root node
     * @param width Scene width
     * @param height Scene height
     * @return Configured scene
     */
    public static Scene createScene(javafx.scene.Parent root, double width, double height) {
        return new Scene(root, width, height);
    }

    /**
     * Apply scene to stage with size configuration
     *
     * @param stage The stage
     * @param scene The scene
     * @param width Desired width
     * @param height Desired height
     */
    public static void applyScene(Stage stage, Scene scene, double width, double height) {
        stage.setScene(scene);
        stage.setWidth(width);
        stage.setHeight(height);
        stage.centerOnScreen();
    }

    /**
     * Show the Logs & Terminal screen
     * Helper method for navigating to logs from anywhere in the application
     *
     * @param stage The stage to show logs in
     * @param currentUser The current logged-in user
     */
    public static void showLogs(Stage stage, User currentUser) {
        try {
            FXMLLoader loader = new FXMLLoader(
                WindowManager.class.getResource("/fxml/logs.fxml")
            );
            Parent root = loader.load();

            LogsController controller = loader.getController();
            controller.setCurrentUser(currentUser);

            Scene scene = createScene(root, LOGS_WIDTH, LOGS_HEIGHT);
            applyScene(stage, scene, LOGS_WIDTH, LOGS_HEIGHT);
            configureStage(stage);
            stage.setTitle("Logs & Terminal - Cloud Load Balancer");

        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to load logs screen", e);
        }
    }

    /**
     * Get the current stage from any scene
     * Helper method for navigation
     *
     * @param scene The current scene
     * @return The stage containing the scene
     */
    public static Stage getStage(Scene scene) {
        return (Stage) scene.getWindow();
    }
}
