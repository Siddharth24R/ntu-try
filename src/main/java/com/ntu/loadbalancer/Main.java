/** 
 
# Make sure you're in the project directory
# Clean, compile, and run the JavaFX application
# Remove-Item 
cd "A:\Projects\VS - Code\Building\cloud-loadbalance"
mvn clean javafx:run
Remove-Item loadbalancer.db -Force
# Database Credentials
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p
# Enter password when prompted:
MySql-pass:Sidd@12345

**/

package com.ntu.loadbalancer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ntu.loadbalancer.services.HealthCheckScheduler;
import com.ntu.loadbalancer.services.RequestSchedulerService;

/**
 * Main application entry point
 * Initializes the JavaFX application and loads the login screen
 * 
 * SOFT40051 - Cloud Load Balancer
 * Author: [Your Name]
 * Student ID: [Your Student ID]
 */
public class Main extends Application {
    
    private static final Logger logger = LoggerFactory.getLogger(Main.class);
    
    @Override
    public void start(Stage primaryStage) {
        try {
            // Load login screen
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/login.fxml")
            );
            Parent root = loader.load();
            
            // Set up the scene
            Scene scene = new Scene(root, 800, 600);
            
            // Configure stage
            primaryStage.setTitle("Cloud Load Balancer - NTU SOFT40051");
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);
            primaryStage.show();
            
            logger.info("Application started successfully");
            
        } catch (Exception e) {
            logger.error("Failed to start application", e);
            e.printStackTrace();
        }
    }
    
    @Override
    public void stop() {
        logger.info("Application shutting down...");

        // Stop background health monitoring
        try {
            HealthCheckScheduler healthScheduler = HealthCheckScheduler.getInstance();
            if (healthScheduler != null) {
                healthScheduler.stop();
                logger.info("Health check scheduler stopped");
            }
        } catch (Exception e) {
            logger.warn("Health scheduler was not running: {}", e.getMessage());
        }

        // Stop request scheduler
        try {
            RequestSchedulerService requestScheduler = RequestSchedulerService.getInstance();
            if (requestScheduler != null) {
                requestScheduler.stop();
                logger.info("Request scheduler stopped");
            }
        } catch (Exception e) {
            logger.warn("Request scheduler was not running: {}", e.getMessage());
        }

        // Force exit to ensure all threads are terminated
        Platform.exit();
        System.exit(0);

        logger.info("Application shutdown complete");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
