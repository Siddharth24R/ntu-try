package com.ntu.loadbalancer.models;
import java.time.LocalDateTime;
/**
 * User model representing a system user
 * Contains user credentials and role information
 *
 * SOFT40051 - Advanced Software Engineering
 * NTU - Cloud Load Balancer Project
 */
public class User {
    // User attributes
    private int id;
    private String username;
    private String passwordHash;
    private Role role; // Changed from String to Role enum
    private LocalDateTime createdAt;
    private LocalDateTime lastLogin;
    /**
     * Default constructor
     */
    public User() {
        this.createdAt = LocalDateTime.now();
        this.role = Role.STANDARD; // Default role
    }
    /**
     * Constructor with essential fields
     *
     * @param id           User ID from database
     * @param username     Username
     * @param passwordHash BCrypt hashed password
     * @param role         User role
     */
    public User(int id, String username, String passwordHash, Role role) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.createdAt = LocalDateTime.now();
    }
    /**
     * Full constructor with all fields
     *
     * @param id           User ID
     * @param username     Username
     * @param passwordHash Hashed password
     * @param role         User role
     * @param createdAt    Account creation timestamp
     * @param lastLogin    Last login timestamp
     */
    public User(int id, String username, String passwordHash, Role role,
            LocalDateTime createdAt, LocalDateTime lastLogin) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.createdAt = createdAt;
        this.lastLogin = lastLogin;
    }
    // ==================== GETTERS ====================
    public int getId() {
        return id;
    }
    public String getUsername() {
        return username;
    }
    public String getPasswordHash() {
        return passwordHash;
    }
    public Role getRole() {
        return role;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public LocalDateTime getLastLogin() {
        return lastLogin;
    }
    // ==================== SETTERS ====================
    public void setId(int id) {
        this.id = id;
    }
    public void setUsername(String username) {
        this.username = username;
    }
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
    public void setRole(Role role) {
        this.role = role;
    }
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    public void setLastLogin(LocalDateTime lastLogin) {
        this.lastLogin = lastLogin;
    }
    // ==================== HELPER METHODS ====================
    public boolean isAdmin() {
        return this.role == Role.ADMIN;
    }
    public boolean isStandard() {
        return this.role == Role.STANDARD;
    }
    public void updateLastLogin() {
        this.lastLogin = LocalDateTime.now();
    }
    public String getDisplayName() {
        return username + " (" + role.toString().toLowerCase() + ")";
    }
    // ==================== OBJECT METHODS ====================
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", role=" + role +
                ", createdAt=" + createdAt +
                ", lastLogin=" + lastLogin +
                '}';
    }
    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        User user = (User) obj;
        return id == user.id && username.equals(user.username);
    }
    @Override
    public int hashCode() {
        int result = id;
        result = 31 * result + (username != null ? username.hashCode() : 0);
        return result;
    }
}
