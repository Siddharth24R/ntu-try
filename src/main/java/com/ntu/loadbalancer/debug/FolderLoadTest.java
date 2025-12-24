package com.ntu.loadbalancer.debug;

import com.ntu.loadbalancer.database.FolderDAO;
import com.ntu.loadbalancer.database.SQLiteManager;
import com.ntu.loadbalancer.models.Folder;

import java.util.List;

/**
 * Test if folders are loading correctly from the database
 */
public class FolderLoadTest {
    public static void main(String[] args) {
        System.out.println("\n========== FOLDER LOAD TEST ==========\n");

        // Initialize database
        SQLiteManager.getInstance();
        FolderDAO folderDAO = new FolderDAO(SQLiteManager.getInstance().getConnection());

        // Test 1: Get all root folders for user ID 2 (si)
        System.out.println("TEST 1: Loading folders for user ID 2 (si)");
        List<Folder> foldersUser2 = folderDAO.getFoldersByOwner(2, null);
        System.out.println("Found " + foldersUser2.size() + " folders");
        for (Folder f : foldersUser2) {
            System.out.printf("  - %s (ID: %d, Owner: %d)%n",
                f.getFolderName(), f.getFolderId(), f.getOwnerId());
        }

        // Test 2: Get all root folders for user ID 4 (1)
        System.out.println("\nTEST 2: Loading folders for user ID 4 (1)");
        List<Folder> foldersUser4 = folderDAO.getFoldersByOwner(4, null);
        System.out.println("Found " + foldersUser4.size() + " folders");
        for (Folder f : foldersUser4) {
            System.out.printf("  - %s (ID: %d, Owner: %d)%n",
                f.getFolderName(), f.getFolderId(), f.getOwnerId());
        }

        // Test 3: Get ALL folders (admin view)
        System.out.println("\nTEST 3: Loading ALL folders (admin view)");
        List<Folder> allFolders = folderDAO.getAllFolders(null);
        System.out.println("Found " + allFolders.size() + " folders");
        for (Folder f : allFolders) {
            System.out.printf("  - %s (ID: %d, Owner: %d, OwnerName: %s)%n",
                f.getFolderName(), f.getFolderId(), f.getOwnerId(),
                f.getOwnerUsername() != null ? f.getOwnerUsername() : "NULL");
        }

        System.out.println("\n========== TEST COMPLETE ==========\n");
        System.exit(0);
    }
}
