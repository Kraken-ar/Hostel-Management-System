package com.softtechnology.hms.controllers;

import com.softtechnology.hms.app.SessionManager;
import com.softtechnology.hms.services.AuthService;
import com.softtechnology.hms.utils.AlertUtils;
import com.softtechnology.hms.utils.NavigationManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.net.URL;

public class MainController {

    @FXML private BorderPane mainBorderPane;
    @FXML private StackPane contentArea;
    @FXML private Label userNameLabel;
    @FXML private Label userRoleLabel;

    // Nav buttons
    @FXML private Button navDashboard;
    @FXML private Button navRooms;
    @FXML private Button navReservations;
    @FXML private Button navGuests;
    @FXML private Button navBilling;
    @FXML private Button navHousekeeping;
    @FXML private Button navMaintenance;
    @FXML private Button navReports;
    @FXML private Button navUsers;

    private Button activeNavButton;
    private final AuthService authService = new AuthService();

    @FXML
    public void initialize() {
        SessionManager session = SessionManager.getInstance();
        if (session.getCurrentUser() != null) {
            userNameLabel.setText(session.getCurrentUserFullName());
            userRoleLabel.setText(session.getCurrentUser().getRole());
        }

        applyRoleBasedAccess();
        navigateTo("dashboard", navDashboard);
    }

    private void applyRoleBasedAccess() {
        String role = SessionManager.getInstance().getCurrentUser().getRole();
        // Users panel is ADMIN-only
        if (!role.equals("ADMIN")) navUsers.setVisible(false);

        if (role.equals("HOUSEKEEPING")) {
            navRooms.setDisable(true);
            navReservations.setDisable(true);
            navBilling.setDisable(true);
            navReports.setDisable(true);
        } else if (role.equals("ACCOUNTANT")) {
            navHousekeeping.setDisable(true);
            navMaintenance.setDisable(true);
        }
    }

    @FXML private void showDashboard() { navigateTo("dashboard", navDashboard); }
    @FXML private void showRooms() { navigateTo("rooms", navRooms); }
    @FXML private void showReservations() { navigateTo("reservations", navReservations); }
    @FXML private void showGuests() { navigateTo("guests", navGuests); }
    @FXML private void showBilling() { navigateTo("billing", navBilling); }
    @FXML private void showHousekeeping() { navigateTo("housekeeping", navHousekeeping); }
    @FXML private void showMaintenance() { navigateTo("maintenance", navMaintenance); }
    @FXML private void showReports() { navigateTo("reports", navReports); }
    @FXML private void showUsers() { navigateTo("users", navUsers); }

    private void navigateTo(String module, Button navBtn) {
        try {
            if (activeNavButton != null) {
                activeNavButton.getStyleClass().remove("nav-active");
            }
            navBtn.getStyleClass().add("nav-active");
            activeNavButton = navBtn;

            URL url = getClass().getResource("/fxml/" + module + ".fxml");
            if (url == null) throw new RuntimeException("Cannot find /fxml/" + module + ".fxml");

            FXMLLoader loader = new FXMLLoader(url);
            Node content = loader.load();
            contentArea.getChildren().setAll(content);

        } catch (Exception e) {
            e.printStackTrace();
            AlertUtils.showError("Navigation Error", "Failed to load module: " + module + "\n" + e.getMessage());
        }
    }

    private static final java.util.List<String> SECURITY_QUESTIONS = java.util.List.of(
        "What was the name of your first pet?",
        "What is your mother's maiden name?",
        "What was the name of your primary school?",
        "What was your childhood nickname?",
        "In what city were you born?",
        "What is your oldest sibling's middle name?",
        "What was the model of your first car?",
        "What street did you grow up on?"
    );

    @FXML
    private void handleMyAccount() {
        int userId = SessionManager.getInstance().getCurrentUser().getId();

        Dialog<String[]> dialog = new Dialog<>();
        dialog.setTitle("My Account");
        dialog.setHeaderText("Change Password and/or set a Security Question.\nCurrent password is required to save any change.");
        dialog.getDialogPane().setPrefWidth(520);

        ButtonType saveBtn = new ButtonType("Save Changes", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(10); grid.setPadding(new Insets(20));

        PasswordField currentPassField  = new PasswordField();
        PasswordField newPassField      = new PasswordField();
        PasswordField confirmPassField  = new PasswordField();
        newPassField.setPromptText("Leave blank to keep current password");
        confirmPassField.setPromptText("Repeat new password");

        ComboBox<String> questionBox = new ComboBox<>(FXCollections.observableArrayList(SECURITY_QUESTIONS));
        questionBox.setPromptText("Select a question…");
        questionBox.setPrefWidth(320);
        PasswordField answerField = new PasswordField();
        answerField.setPromptText("Your answer (case-insensitive)");

        Label pwSection = new Label("— Change Password ————————");
        pwSection.setStyle("-fx-font-weight: bold; -fx-text-fill: #555;");
        Label sqSection = new Label("— Security Question ——————");
        sqSection.setStyle("-fx-font-weight: bold; -fx-text-fill: #555;");

        grid.addRow(0, new Label("Current Password:*"), currentPassField);
        grid.addRow(1, pwSection);
        grid.addRow(2, new Label("New Password:"),      newPassField);
        grid.addRow(3, new Label("Confirm Password:"),  confirmPassField);
        grid.addRow(4, sqSection);
        grid.addRow(5, new Label("Security Question:"),  questionBox);
        grid.addRow(6, new Label("Answer:"),             answerField);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> btn == saveBtn
            ? new String[]{ currentPassField.getText(), newPassField.getText(),
                            confirmPassField.getText(), questionBox.getValue(), answerField.getText() }
            : null);

        dialog.showAndWait().ifPresent(data -> {
            String err = authService.saveAccountSettings(
                userId, data[0], data[1], data[2], data[3], data[4]);
            if (err == null) AlertUtils.showSuccess("Account settings saved successfully.");
            else AlertUtils.showError("Save Failed", err);
        });
    }

    @FXML
    private void handleLogout() {
        if (AlertUtils.showConfirmation("Logout", "Are you sure you want to logout?")) {
            authService.logout();
            NavigationManager.getInstance().navigateToLogin();
        }
    }
}
