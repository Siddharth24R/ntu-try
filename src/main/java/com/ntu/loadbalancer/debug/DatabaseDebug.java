package com.ntu.loadbalancer.debug;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Quick debug utility to inspect database contents
 */
public class DatabaseDebug {
    public static void main(String[] args) {
        String dbPath = "loadbalancer.db";
        String url = "jdbc:sqlite:" + dbPath;

        try (Connection conn = DriverManager.getConnection(url)) {
            System.out.println("\n========== USERS_CACHE TABLE ==========");
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT * FROM users_cache")) {
                while (rs.next()) {
                    System.out.printf("User ID: %d, Username: %s, Role: %s%n",
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("role"));
                }
            }

            System.out.println("\n========== FOLDERS TABLE ==========");
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT * FROM folders")) {
                int count = 0;
                while (rs.next()) {
                    System.out.printf("Folder ID: %d, Name: '%s', Owner ID: %d, Parent ID: %s, Created: %s%n",
                        rs.getInt("folder_id"),
                        rs.getString("folder_name"),
                        rs.getInt("owner_id"),
                        rs.getObject("parent_folder_id"),
                        rs.getTimestamp("created_at"));
                    count++;
                }
                System.out.println("Total folders: " + count);
            }

            System.out.println("\n========== FILES TABLE ==========");
            // Check if folder_id column exists first
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("PRAGMA table_info(files)")) {
                System.out.println("Files table structure:");
                while (rs.next()) {
                    System.out.printf("  Column: %s (type: %s)%n",
                        rs.getString("name"),
                        rs.getString("type"));
                }
            }

            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT file_id, filename, owner_id FROM files")) {
                int count = 0;
                while (rs.next()) {
                    System.out.printf("File ID: %d, Name: '%s', Owner ID: %d%n",
                        rs.getInt("file_id"),
                        rs.getString("filename"),
                        rs.getInt("owner_id"));
                    count++;
                }
                System.out.println("Total files: " + count);
            }

            System.out.println("\n========== FOLDERS WITH USERS JOIN TEST ==========");
            String query = "SELECT f.*, u.username as owner_username " +
                          "FROM folders f " +
                          "INNER JOIN users_cache u ON f.owner_id = u.user_id " +
                          "WHERE f.parent_folder_id IS NULL " +
                          "ORDER BY f.folder_name ASC";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(query)) {
                int count = 0;
                while (rs.next()) {
                    System.out.printf("✅ Folder: '%s' (ID: %d, Owner: %s)%n",
                        rs.getString("folder_name"),
                        rs.getInt("folder_id"),
                        rs.getString("owner_username"));
                    count++;
                }
                System.out.println("Folders returned by JOIN query: " + count);
                if (count == 0) {
                    System.out.println("⚠️  WARNING: JOIN query returned 0 folders!");
                    System.out.println("This means either:");
                    System.out.println("1. No folders exist");
                    System.out.println("2. owner_id in folders doesn't match user_id in users_cache");
                }
            }

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
