package com.softtechnology.hms.models;

public class User {

    public enum Role {
        ADMIN, MANAGER, RECEPTIONIST, ACCOUNTANT, HOUSEKEEPING;

        public String getDisplayName() {
            return switch (this) {
                case ADMIN -> "Administrator";
                case MANAGER -> "Manager";
                case RECEPTIONIST -> "Receptionist";
                case ACCOUNTANT -> "Accountant";
                case HOUSEKEEPING -> "Housekeeping";
            };
        }
    }

    private int id;
    private String username;
    private String passwordHash;
    private String fullName;
    private String role;
    private String email;
    private String phone;
    private boolean active;
    private String lastLogin;
    private String createdAt;
    private String securityQuestion;
    private String securityAnswerHash;

    public User() {}

    public User(int id, String username, String passwordHash, String fullName, String role,
                String email, String phone, boolean active, String lastLogin, String createdAt) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.role = role;
        this.email = email;
        this.phone = phone;
        this.active = active;
        this.lastLogin = lastLogin;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public String getLastLogin() { return lastLogin; }
    public void setLastLogin(String lastLogin) { this.lastLogin = lastLogin; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getSecurityQuestion() { return securityQuestion; }
    public void setSecurityQuestion(String securityQuestion) { this.securityQuestion = securityQuestion; }

    public String getSecurityAnswerHash() { return securityAnswerHash; }
    public void setSecurityAnswerHash(String securityAnswerHash) { this.securityAnswerHash = securityAnswerHash; }

    public boolean hasSecurityQuestion() {
        return securityQuestion != null && !securityQuestion.isBlank()
            && securityAnswerHash != null && !securityAnswerHash.isBlank();
    }

    public String getActiveStatus() { return active ? "Active" : "Inactive"; }

    @Override
    public String toString() {
        return fullName + " (" + role + ")";
    }
}
