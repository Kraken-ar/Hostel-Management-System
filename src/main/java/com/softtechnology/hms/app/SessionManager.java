package com.softtechnology.hms.app;

import com.softtechnology.hms.models.User;
import java.time.LocalDateTime;

public class SessionManager {

    private static SessionManager instance;
    private User currentUser;
    private LocalDateTime loginTime;

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public void login(User user) {
        this.currentUser = user;
        this.loginTime = LocalDateTime.now();
    }

    public void logout() {
        this.currentUser = null;
        this.loginTime = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean hasRole(String role) {
        return currentUser != null && currentUser.getRole().equalsIgnoreCase(role);
    }

    public boolean hasAnyRole(String... roles) {
        if (currentUser == null) return false;
        for (String role : roles) {
            if (currentUser.getRole().equalsIgnoreCase(role)) return true;
        }
        return false;
    }

    public boolean isAdmin() {
        return hasRole("ADMIN");
    }

    public boolean isManager() {
        return hasAnyRole("ADMIN", "MANAGER");
    }

    public boolean isReceptionist() {
        return hasAnyRole("ADMIN", "MANAGER", "RECEPTIONIST");
    }

    public LocalDateTime getLoginTime() {
        return loginTime;
    }

    public String getCurrentUsername() {
        return currentUser != null ? currentUser.getUsername() : "Unknown";
    }

    public String getCurrentUserFullName() {
        return currentUser != null ? currentUser.getFullName() : "Unknown";
    }
}
