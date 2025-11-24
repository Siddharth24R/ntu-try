/**
1. Make sure you're in the right directory 
2. Clean and compile
3. Run the database utility(USE THIS COMMAND)

cd"A:\Projects\VS - Code\Building\cloud-loadbalance"

 mvn clean compile

mvn exec:java"-Dexec.mainClass=com.ntu.loadbalancer.utils.DatabaseUtil" 

**/

package com.ntu.loadbalancer.utils;
import com.ntu.loadbalancer.database.SQLiteManager;
import com.ntu.loadbalancer.models.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * Database utility for managing users
 * Run this to delete users, change passwords, etc.
 */
public class DatabaseUtil {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseUtil.class);

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        try {
            SQLiteManager db = SQLiteManager.getInstance();

            while (true) {
                System.out.println("\n========================================");
                System.out.println("    DATABASE MANAGEMENT UTILITY");
                System.out.println("========================================");
                System.out.println("1. List all users");
                System.out.println("2. Delete user by username");
                System.out.println("3. Delete all users except admin");
                System.out.println("4. Update user password");
                System.out.println("5. Exit");
                System.out.println("========================================");
                System.out.print("Choose option: ");

                String input = scanner.nextLine().trim();

                if (input.isEmpty()) {
                    continue;
                }

                int choice;
                try {
                    choice = Integer.parseInt(input);
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input! Please enter a number 1-5.");
                    continue;
                }

                switch (choice) {
                    case 1:
                        listAllUsers(db);
                        break;
                    case 2:
                        deleteUserByUsername(db, scanner);
                        break;
                    case 3:
                        deleteAllExceptAdmin(db, scanner);
                        break;
                    case 4:
                        updateUserPassword(db, scanner);
                        break;
                    case 5:
                        System.out.println("\nExiting... Goodbye!");
                        db.close();
                        scanner.close();
                        return;
                    default:
                        System.out.println("Invalid option! Please choose 1-5.");
                }

                // Pause before showing menu again
                System.out.println("\nPress Enter to continue...");
                scanner.nextLine();
            }

        } catch (Exception e) {
            logger.error("Error in database utility", e);
            System.err.println("ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void listAllUsers(SQLiteManager db) throws SQLException {
        System.out.println("\n========================================");
        System.out.println("           ALL USERS");
        System.out.println("========================================");

        List<User> users = db.getAllUsers();

        if (users.isEmpty()) {
            System.out.println("No users found in database.");
        } else {
            System.out.printf("%-5s %-20s %-10s%n", "ID", "USERNAME", "ROLE");
            System.out.println("----------------------------------------");
            for (User user : users) {
                System.out.printf("%-5d %-20s %-10s%n",
                        user.getId(),
                        user.getUsername(),
                        user.getRole().name());
            }
            System.out.println("----------------------------------------");
            System.out.println("Total users: " + users.size());
        }
    }

    private static void deleteUserByUsername(SQLiteManager db, Scanner scanner) throws SQLException {
        System.out.println("\n========================================");
        System.out.println("         DELETE USER");
        System.out.println("========================================");

        // First show all users
        List<User> users = db.getAllUsers();
        if (users.size() <= 1) {
            System.out.println("Only admin exists. No users to delete.");
            return;
        }

        System.out.println("Current users:");
        for (User user : users) {
            if (!user.getUsername().equals("admin")) {
                System.out.println("  - " + user.getUsername());
            }
        }

        System.out.print("\nEnter username to delete: ");
        String username = scanner.nextLine().trim();

        if (username.isEmpty()) {
            System.out.println("Username cannot be empty!");
            return;
        }

        if (username.equalsIgnoreCase("admin")) {
            System.out.println("ERROR: Cannot delete admin user!");
            return;
        }

        System.out.print("Are you sure you want to delete user '" + username + "'? (yes/no): ");
        String confirm = scanner.nextLine().trim();

        if (confirm.equalsIgnoreCase("yes") || confirm.equalsIgnoreCase("y")) {
            boolean success = db.deleteUserByUsername(username);
            if (success) {
                System.out.println("✓ User '" + username + "' deleted successfully!");
            } else {
                System.out.println("✗ User '" + username + "' not found!");
            }
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    private static void deleteAllExceptAdmin(SQLiteManager db, Scanner scanner) throws SQLException {
        System.out.println("\n========================================");
        System.out.println("      DELETE ALL USERS (EXCEPT ADMIN)");
        System.out.println("========================================");

        List<User> users = db.getAllUsers();
        int nonAdminCount = 0;

        System.out.println("Users that will be deleted:");
        for (User user : users) {
            if (!user.getUsername().equalsIgnoreCase("admin")) {
                System.out.println("  - " + user.getUsername());
                nonAdminCount++;
            }
        }

        if (nonAdminCount == 0) {
            System.out.println("No users to delete (only admin exists).");
            return;
        }

        System.out.println("\nTotal users to delete: " + nonAdminCount);
        System.out.print("\nAre you ABSOLUTELY sure? (yes/no): ");
        String confirm = scanner.nextLine().trim();

        if (confirm.equalsIgnoreCase("yes") || confirm.equalsIgnoreCase("y")) {
            int deletedCount = 0;

            for (User user : users) {
                if (!user.getUsername().equalsIgnoreCase("admin")) {
                    if (db.deleteUser(user.getId())) {
                        System.out.println("✓ Deleted: " + user.getUsername());
                        deletedCount++;
                    }
                }
            }

            System.out.println("\n========================================");
            System.out.println("✓ Total users deleted: " + deletedCount);
            System.out.println("========================================");
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    private static void updateUserPassword(SQLiteManager db, Scanner scanner) throws SQLException {
        System.out.println("\n========================================");
        System.out.println("       UPDATE USER PASSWORD");
        System.out.println("========================================");

        // Show all users
        List<User> users = db.getAllUsers();
        System.out.println("Available users:");
        for (User user : users) {
            System.out.println("  - " + user.getUsername());
        }

        System.out.print("\nEnter username: ");
        String username = scanner.nextLine().trim();

        if (username.isEmpty()) {
            System.out.println("Username cannot be empty!");
            return;
        }

        // Check if user exists
        User user = db.getUserByUsername(username);
        if (user == null) {
            System.out.println("✗ User '" + username + "' not found!");
            return;
        }

        System.out.print("Enter new password: ");
        String newPassword = scanner.nextLine().trim();

        if (newPassword.isEmpty()) {
            System.out.println("Password cannot be empty!");
            return;
        }

        System.out.print("Confirm new password: ");
        String confirmPassword = scanner.nextLine().trim();

        if (!newPassword.equals(confirmPassword)) {
            System.out.println("✗ Passwords do not match!");
            return;
        }

        boolean success = db.updatePasswordByUsername(username, newPassword);
        if (success) {
            System.out.println("✓ Password updated successfully for user: " + username);
        } else {
            System.out.println("✗ Failed to update password!");
        }
    }
}