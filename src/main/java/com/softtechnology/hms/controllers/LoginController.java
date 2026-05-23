package com.softtechnology.hms.controllers;

import com.softtechnology.hms.services.AuthService;
import com.softtechnology.hms.utils.AlertUtils;
import com.softtechnology.hms.utils.NavigationManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import java.util.Optional;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Label errorLabel;
    @FXML private CheckBox rememberMeCheck;
    @FXML private Label versionLabel;

    private final AuthService authService = new AuthService();

    @FXML
    public void initialize() {
        versionLabel.setText("SoftTechnology HMS v1.0.0");
        errorLabel.setVisible(false);
        Platform.runLater(() -> usernameField.requestFocus());

        // Allow Enter key to trigger login
        passwordField.setOnKeyPressed(this::handleKeyPress);
        usernameField.setOnKeyPressed(this::handleKeyPress);
    }

    private void handleKeyPress(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            handleLogin();
        }
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        errorLabel.setVisible(false);

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter username and password");
            return;
        }

        loginButton.setDisable(true);
        loginButton.setText("Signing in...");

        // Run on background thread to avoid UI freeze
        new Thread(() -> {
            boolean success = authService.login(username, password);
            Platform.runLater(() -> {
                loginButton.setDisable(false);
                loginButton.setText("Sign In");
                if (success) {
                    NavigationManager.getInstance().navigateToMain();
                } else {
                    showError("Invalid username or password");
                    passwordField.clear();
                    usernameField.requestFocus();
                }
            });
        }).start();
    }

    @FXML
    private void handleForgotPassword() {
        // ── Step 1: ask for username ──────────────────────────────────────────
        TextInputDialog step1 = new TextInputDialog();
        step1.setTitle("Forgot Password");
        step1.setHeaderText("Password Recovery — Step 1 of 2");
        step1.setContentText("Enter your username:");
        Optional<String> usernameResult = step1.showAndWait();
        if (usernameResult.isEmpty() || usernameResult.get().isBlank()) return;

        String username = usernameResult.get().trim();
        Optional<String> questionOpt = authService.getSecurityQuestion(username);

        if (questionOpt.isEmpty()) {
            AlertUtils.showWarning("Recovery Not Available",
                "No security question has been set for account \"" + username + "\".\n\n" +
                "Please ask an administrator to reset your password,\n" +
                "or log in and set a security question via My Account.");
            return;
        }

        // ── Step 2: show question, collect answer + new password ──────────────
        Dialog<String[]> step2 = new Dialog<>();
        step2.setTitle("Forgot Password");
        step2.setHeaderText("Password Recovery — Step 2 of 2\nAnswer your security question to reset your password.");
        step2.getDialogPane().setPrefWidth(480);

        ButtonType resetBtn = new ButtonType("Reset Password", ButtonBar.ButtonData.OK_DONE);
        step2.getDialogPane().getButtonTypes().addAll(resetBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(10); grid.setPadding(new Insets(20));

        Label questionDisplay = new Label(questionOpt.get());
        questionDisplay.setStyle("-fx-font-style: italic; -fx-font-weight: bold;");
        questionDisplay.setWrapText(true);

        PasswordField answerField      = new PasswordField();
        PasswordField newPassField     = new PasswordField();
        PasswordField confirmPassField = new PasswordField();
        answerField.setPromptText("Your answer (case-insensitive)");
        newPassField.setPromptText("Minimum 6 characters");
        confirmPassField.setPromptText("Repeat new password");

        grid.addRow(0, new Label("Security Question:"), questionDisplay);
        grid.addRow(1, new Label("Your Answer:"),       answerField);
        grid.addRow(2, new Label("New Password:"),      newPassField);
        grid.addRow(3, new Label("Confirm Password:"),  confirmPassField);
        step2.getDialogPane().setContent(grid);

        step2.setResultConverter(btn -> btn == resetBtn
            ? new String[]{ answerField.getText(), newPassField.getText(), confirmPassField.getText() }
            : null);

        step2.showAndWait().ifPresent(data -> {
            if (!data[1].equals(data[2])) { AlertUtils.showError("Passwords do not match"); return; }
            String err = authService.resetPasswordViaRecovery(username, data[0], data[1]);
            if (err == null) {
                AlertUtils.showSuccess("Password reset successfully.\nYou can now log in with your new password.");
                passwordField.clear();
                usernameField.setText(username);
                passwordField.requestFocus();
            } else {
                AlertUtils.showError("Recovery Failed", err);
            }
        });
    }

    @FXML
    private void handleExitApp() {
        Platform.exit();
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }
}
