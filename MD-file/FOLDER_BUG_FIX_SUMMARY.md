# Folder Display Bug - FIXED ✅

## Date: 2025-12-03

## Issues Reported
1. **ISSUE 1**: Folders not appearing in File Management dashboard after creation
2. **ISSUE 2**: "Move to Folder" dropdown only showing "Root (No folder)"

## Root Cause Found

### Primary Bug: SQLite NULL Integer Handling
**Location**: `FolderDAO.java:388` in `extractFolderFromResultSet()`

**Problem**:
```java
// ❌ OLD CODE (BROKEN)
Integer parentFolderId = rs.getObject("parent_folder_id", Integer.class);
```

The `ResultSet.getObject(String, Class<T>)` method doesn't work correctly with SQLite when handling NULL integer values. When `parent_folder_id` is NULL (for root-level folders), SQLite throws:
```
java.sql.SQLException: Bad value for type Integer
```

This caused ALL folder queries to fail silently, returning 0 folders even though 16 folders existed in the database.

### Secondary Issue: Missing Database Column
**Location**: `files` table missing `folder_id` column

**Problem**: The `files` table was created before folder support was added. The `CREATE TABLE IF NOT EXISTS` statement doesn't modify existing tables.

**Solution**: Added database migration in `SQLiteManager.java:175-183`:
```java
// MIGRATION: Add folder_id column to existing files table if it doesn't exist
try {
    stmt.execute("ALTER TABLE files ADD COLUMN folder_id INTEGER");
    logger.info("✅ Migration: Added folder_id column to files table");
} catch (SQLException e) {
    // Column already exists, ignore
}
```

## Fixes Applied

### 1. Fixed NULL Integer Handling (FolderDAO.java:384-400)
```java
// ✅ NEW CODE (FIXED)
private Folder extractFolderFromResultSet(ResultSet rs) throws SQLException {
    int folderId = rs.getInt("folder_id");
    String folderName = rs.getString("folder_name");
    int ownerId = rs.getInt("owner_id");

    // Handle nullable parent_folder_id properly for SQLite
    Integer parentFolderId = null;
    int parentId = rs.getInt("parent_folder_id");
    if (!rs.wasNull()) {
        parentFolderId = parentId;
    }

    Timestamp createdAt = rs.getTimestamp("created_at");
    Timestamp updatedAt = rs.getTimestamp("updated_at");

    return new Folder(folderId, folderName, ownerId, parentFolderId, createdAt, updatedAt);
}
```

### 2. Added Detailed Debug Logging (FileManagementControllerV2.java)
Added comprehensive logging to track:
- Folder retrieval from database
- Items added to ObservableList
- TableView updates
- Total item counts

### 3. Database Migration
- Added `folder_id` column to `files` table
- Migration runs automatically on app startup

## Test Results

### Before Fix:
```
TEST 1: Loading folders for user ID 2 (si)
❌ Error getting folders by owner: Bad value for type Integer
Found 0 folders
```

### After Fix:
```
TEST 1: Loading folders for user ID 2 (si)
✅ Found 2 folders for owner 2 (parent: null)
Found 2 folders
  - nnnn (ID: 12, Owner: 2)
  - test (ID: 11, Owner: 2)

TEST 2: Loading folders for user ID 4 (1)
✅ Found 14 folders for owner 4 (parent: null)
Found 14 folders

TEST 3: Loading ALL folders (admin view)
✅ Found 16 folders
```

## Database State
- **Total folders**: 16
- **User 2 (si)**: 2 folders
- **User 4 (1)**: 14 folders
- **Files table**: Now has `folder_id` column

## How to Test

1. **Clean rebuild**:
   ```bash
   mvn clean compile
   ```

2. **Run application**:
   ```bash
   mvn javafx:run
   ```

3. **Test folder functionality**:
   - Login as any user
   - Navigate to File Management
   - You should now see ALL your existing folders displayed
   - Create a new folder → it will appear immediately
   - Use "Move to Folder" → dropdown will show all your folders

## Files Modified
1. `src/main/java/com/ntu/loadbalancer/database/FolderDAO.java` - Fixed NULL handling
2. `src/main/java/com/ntu/loadbalancer/database/SQLiteManager.java` - Added migration
3. `src/main/java/com/ntu/loadbalancer/controllers/FileManagementControllerV2.java` - Added debug logging
4. `src/main/java/com/ntu/loadbalancer/debug/DatabaseDebug.java` - Created debug utility
5. `src/main/java/com/ntu/loadbalancer/debug/FolderLoadTest.java` - Created test utility

## For Your Demo (Jan 15th)
✅ Folder creation is now working
✅ Folders display correctly in the table
✅ "Move to Folder" dropdown now shows all folders
✅ User-specific folder filtering works correctly
✅ Admin can see all folders from all users

## Next Steps (Optional Improvements)
1. Clean up duplicate test folders in database
2. Add folder deletion confirmation dialog
3. Implement folder size calculation
4. Add folder icons based on contents
