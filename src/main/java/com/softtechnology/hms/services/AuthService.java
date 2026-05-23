package com.softtechnology.hms.services;

import com.softtechnology.hms.app.SessionManager;
import com.softtechnology.hms.models.User;
import com.softtechnology.hms.repositories.UserRepository;
import com.softtechnology.hms.utils.DateUtils;
import com.softtechnology.hms.utils.PasswordUtils;
import java.util.List;
import java.util.Optional;

public class AuthService {

    private final UserRepository userRepository = new UserRepository();

    public boolean login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return false;
        }
        Optional<User> userOpt = userRepository.findByUsername(username.trim());
        if (userOpt.isEmpty()) return false;

        User user = userOpt.get();
        if (!user.isActive()) return false;
        if (!PasswordUtils.verify(password, user.getPasswordHash())) return false;

        userRepository.updateLastLogin(user.getId(), DateUtils.nowDatetime());
        SessionManager.getInstance().login(user);
        return true;
    }

    public void logout() {
        SessionManager.getInstance().logout();
    }

    public boolean changePassword(int userId, String oldPassword, String newPassword) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) return false;

        User user = userOpt.get();
        if (!PasswordUtils.verify(oldPassword, user.getPasswordHash())) return false;
        if (newPassword == null || newPassword.length() < 6) return false;

        userRepository.updatePassword(userId, PasswordUtils.hash(newPassword));
        return true;
    }

    public boolean resetPassword(int userId, String newPassword) {
        if (newPassword == null || newPassword.length() < 6) return false;
        userRepository.updatePassword(userId, PasswordUtils.hash(newPassword));
        return true;
    }

    // ── Security-question recovery ────────────────────────────────────────────

    /**
     * Returns the security question text for the given username, or empty if the
     * user doesn't exist or has not set one.
     */
    public Optional<String> getSecurityQuestion(String username) {
        if (username == null || username.isBlank()) return Optional.empty();
        Optional<User> userOpt = userRepository.findByUsernameForRecovery(username.trim());
        if (userOpt.isEmpty()) return Optional.empty();
        User user = userOpt.get();
        if (!user.hasSecurityQuestion()) return Optional.empty();
        return Optional.of(user.getSecurityQuestion());
    }

    /**
     * Resets password after verifying the security answer.
     * Answers are case-insensitive and trimmed before comparison.
     * Returns null on success, or an error message string on failure.
     */
    public String resetPasswordViaRecovery(String username, String answer, String newPassword) {
        if (username == null || username.isBlank()) return "Username is required";
        if (answer == null || answer.isBlank()) return "Security answer is required";
        if (newPassword == null || newPassword.length() < 6) return "Password must be at least 6 characters";

        Optional<User> userOpt = userRepository.findByUsernameForRecovery(username.trim());
        if (userOpt.isEmpty()) return "User not found";
        User user = userOpt.get();

        if (!user.hasSecurityQuestion()) return "No security question set for this account";
        if (!PasswordUtils.verify(answer.toLowerCase().trim(), user.getSecurityAnswerHash()))
            return "Incorrect security answer";

        userRepository.updatePassword(user.getId(), PasswordUtils.hash(newPassword));
        return null;
    }

    /**
     * Sets or updates the security question for a user.
     * Requires the current password to prevent unauthorised changes.
     * Returns null on success, or an error message on failure.
     */
    public String setSecurityQuestion(int userId, String currentPassword, String question, String answer) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) return "User not found";
        if (!PasswordUtils.verify(currentPassword, userOpt.get().getPasswordHash()))
            return "Incorrect current password";
        if (question == null || question.isBlank()) return "Security question is required";
        if (answer == null || answer.isBlank()) return "Security answer is required";

        userRepository.updateSecurityQuestion(userId, question, PasswordUtils.hash(answer.toLowerCase().trim()));
        return null;
    }

    /**
     * Combined account-settings save: optionally changes password AND/OR security question.
     * currentPassword is always required for any change.
     */
    public String saveAccountSettings(int userId, String currentPassword,
                                      String newPassword, String confirmPassword,
                                      String question, String answer) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) return "User not found";
        if (!PasswordUtils.verify(currentPassword, userOpt.get().getPasswordHash()))
            return "Incorrect current password";

        boolean changingPassword = newPassword != null && !newPassword.isBlank();
        boolean changingQuestion  = question  != null && !question.isBlank()
                                 && answer    != null && !answer.isBlank();

        if (!changingPassword && !changingQuestion)
            return "Nothing to update — fill in at least one section";

        if (changingPassword) {
            if (newPassword.length() < 6) return "New password must be at least 6 characters";
            if (!newPassword.equals(confirmPassword)) return "New passwords do not match";
            userRepository.updatePassword(userId, PasswordUtils.hash(newPassword));
        }

        if (changingQuestion) {
            userRepository.updateSecurityQuestion(userId, question,
                PasswordUtils.hash(answer.toLowerCase().trim()));
        }

        return null;
    }
}
