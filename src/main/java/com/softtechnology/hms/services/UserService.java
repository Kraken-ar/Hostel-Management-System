package com.softtechnology.hms.services;

import com.softtechnology.hms.models.User;
import com.softtechnology.hms.repositories.UserRepository;
import com.softtechnology.hms.utils.PasswordUtils;
import java.util.List;
import java.util.Optional;

public class UserService {

    private final UserRepository userRepository = new UserRepository();

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<User> getUsersByRole(String role) {
        return userRepository.findByRole(role);
    }

    public Optional<User> getUserById(int id) {
        return userRepository.findById(id);
    }

    public String createUser(User user, String plainPassword) {
        if (user.getUsername() == null || user.getUsername().isBlank()) return "Username is required";
        if (user.getFullName() == null || user.getFullName().isBlank()) return "Full name is required";
        if (user.getRole() == null || user.getRole().isBlank()) return "Role is required";
        if (plainPassword == null || plainPassword.length() < 6) return "Password must be at least 6 characters";
        if (userRepository.usernameExists(user.getUsername().trim(), 0)) return "Username already exists";

        user.setUsername(user.getUsername().trim());
        user.setPasswordHash(PasswordUtils.hash(plainPassword));
        user.setActive(true);

        int id = userRepository.save(user);
        return id > 0 ? null : "Failed to create user";
    }

    public String updateUser(User user) {
        if (user.getUsername() == null || user.getUsername().isBlank()) return "Username is required";
        if (user.getFullName() == null || user.getFullName().isBlank()) return "Full name is required";
        if (userRepository.usernameExists(user.getUsername().trim(), user.getId())) return "Username already exists";

        user.setUsername(user.getUsername().trim());
        userRepository.save(user);
        return null;
    }

    public String resetPassword(int userId, String newPassword) {
        if (newPassword == null || newPassword.length() < 6) return "Password must be at least 6 characters";
        userRepository.updatePassword(userId, PasswordUtils.hash(newPassword));
        return null;
    }

    /** Toggles the active flag — deactivates if active, re-activates if inactive. */
    public void deactivateUser(int userId) {
        userRepository.findById(userId).ifPresent(u -> {
            u.setActive(!u.isActive());
            userRepository.save(u);
        });
    }
}
