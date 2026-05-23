package com.softtechnology.hms.controllers;

import com.softtechnology.hms.models.User;
import com.softtechnology.hms.services.AuthService;
import com.softtechnology.hms.services.UserService;
import com.softtechnology.hms.utils.AlertUtils;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import java.util.List;

public class UserManagementController {

    @FXML private TableView<User> userTable;
    @FXML private TableColumn<User, Integer> colId;
    @FXML private TableColumn<User, String>  colFullName;
    @FXML private TableColumn<User, String>  colUsername;
    @FXML private TableColumn<User, String>  colRole;
    @FXML private TableColumn<User, String>  colEmail;
    @FXML private TableColumn<User, String>  colStatus;
    @FXML private TableColumn<User, String>  colSecQ;
    @FXML private TableColumn<User, String>  colLastLogin;

    @FXML private ComboBox<String> roleFilter;
    @FXML private Label totalUsersLabel;
    @FXML private Label activeUsersLabel;
    @FXML private Label adminUsersLabel;

    private final UserService  userService  = new UserService();
    private final AuthService  authService  = new AuthService();

    private static final List<String> SECURITY_QUESTIONS = List.of(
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
    public void initialize() {
        setupTable();
        setupFilters();
        loadData();
    }

    private void setupTable() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colFullName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colRole.setCellValueFactory(new PropertyValueFactory<>("role"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("activeStatus"));
        colLastLogin.setCellValueFactory(new PropertyValueFactory<>("lastLogin"));

        // Security question column — shows ✓ or ✗
        colSecQ.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setText(null); setStyle(""); return;
                }
                User u = (User) getTableRow().getItem();
                boolean has = u.hasSecurityQuestion();
                setText(has ? "✓ Set" : "✗ None");
                setStyle(has ? "-fx-text-fill: #2e7d32; -fx-font-weight: bold;"
                             : "-fx-text-fill: #c62828;");
            }
        });

        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setText(null); setStyle(""); return; }
                setText(s);
                setStyle(s.equals("Active")
                    ? "-fx-text-fill: #2e7d32; -fx-font-weight: bold;"
                    : "-fx-text-fill: #c62828;");
            }
        });

        userTable.setRowFactory(tv -> {
            TableRow<User> row = new TableRow<>();
            row.setOnMouseClicked(e -> { if (e.getClickCount() == 2 && !row.isEmpty()) handleEditUser(); });
            return row;
        });
    }

    private void setupFilters() {
        roleFilter.setItems(FXCollections.observableArrayList(
            "ALL","ADMIN","MANAGER","RECEPTIONIST","ACCOUNTANT","HOUSEKEEPING"
        ));
        roleFilter.setValue("ALL");
        roleFilter.setOnAction(e -> loadData());
    }

    private void loadData() {
        String role = roleFilter.getValue();
        List<User> users = role.equals("ALL") ? userService.getAllUsers() : userService.getUsersByRole(role);
        userTable.setItems(FXCollections.observableArrayList(users));

        List<User> all = userService.getAllUsers();
        totalUsersLabel.setText("Total: " + all.size());
        activeUsersLabel.setText("Active: " + all.stream().filter(User::isActive).count());
        adminUsersLabel.setText("Admins: " + all.stream().filter(u -> "ADMIN".equals(u.getRole())).count());
    }

    @FXML
    private void handleNewUser() {
        showUserDialog(null);
    }

    @FXML
    private void handleEditUser() {
        User sel = userTable.getSelectionModel().getSelectedItem();
        if (sel == null) { AlertUtils.showWarning("No Selection", "Please select a user."); return; }
        showUserDialog(sel);
    }

    @FXML
    private void handleResetPassword() {
        User sel = userTable.getSelectionModel().getSelectedItem();
        if (sel == null) { AlertUtils.showWarning("No Selection", "Please select a user."); return; }

        Dialog<String[]> dialog = new Dialog<>();
        dialog.setTitle("Reset Password");
        dialog.setHeaderText("Reset password for: " + sel.getFullName() + " (" + sel.getUsername() + ")");
        dialog.getDialogPane().setPrefWidth(420);

        ButtonType resetBtn = new ButtonType("Reset", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(resetBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(10); grid.setPadding(new Insets(20));

        PasswordField newPassField     = new PasswordField();
        PasswordField confirmPassField = new PasswordField();
        newPassField.setPromptText("Minimum 6 characters");

        grid.addRow(0, new Label("New Password:"),     newPassField);
        grid.addRow(1, new Label("Confirm Password:"), confirmPassField);
        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> btn == resetBtn
            ? new String[]{ newPassField.getText(), confirmPassField.getText() } : null);

        dialog.showAndWait().ifPresent(data -> {
            if (!data[0].equals(data[1])) { AlertUtils.showError("Passwords do not match"); return; }
            String err = userService.resetPassword(sel.getId(), data[0]);
            if (err == null) AlertUtils.showSuccess("Password reset for " + sel.getFullName());
            else AlertUtils.showError(err);
        });
    }

    @FXML
    private void handleToggleActive() {
        User sel = userTable.getSelectionModel().getSelectedItem();
        if (sel == null) { AlertUtils.showWarning("No Selection", "Please select a user."); return; }
        String action = sel.isActive() ? "deactivate" : "activate";
        if (AlertUtils.showConfirmation("Confirm", "Are you sure you want to " + action + " " + sel.getFullName() + "?")) {
            userService.deactivateUser(sel.getId()); // toggles active flag
            loadData();
        }
    }

    @FXML private void handleRefresh() { loadData(); }

    private void showUserDialog(User user) {
        boolean isNew = (user == null);
        User editUser = isNew ? new User() : user;

        Dialog<String[]> dialog = new Dialog<>();
        dialog.setTitle(isNew ? "New User" : "Edit User — " + user.getUsername());
        dialog.setHeaderText(isNew ? "Create a new system user" : "Edit user details (use Reset Password to change password)");
        dialog.getDialogPane().setPrefWidth(500);

        ButtonType saveBtn = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(10); grid.setPadding(new Insets(20));

        TextField fullNameField = new TextField(editUser.getFullName() != null ? editUser.getFullName() : "");
        TextField usernameField = new TextField(editUser.getUsername() != null ? editUser.getUsername() : "");
        TextField emailField    = new TextField(editUser.getEmail()    != null ? editUser.getEmail()    : "");
        TextField phoneField    = new TextField(editUser.getPhone()    != null ? editUser.getPhone()    : "");

        ComboBox<String> roleBox = new ComboBox<>(FXCollections.observableArrayList(
            "ADMIN","MANAGER","RECEPTIONIST","ACCOUNTANT","HOUSEKEEPING"
        ));
        roleBox.setValue(editUser.getRole() != null ? editUser.getRole() : "RECEPTIONIST");

        // Password fields only shown for new users
        PasswordField passField    = new PasswordField();
        PasswordField confirmField = new PasswordField();
        passField.setPromptText("Minimum 6 characters");

        grid.addRow(0, new Label("Full Name:*"),  fullNameField);
        grid.addRow(1, new Label("Username:*"),   usernameField);
        grid.addRow(2, new Label("Role:*"),        roleBox);
        grid.addRow(3, new Label("Email:"),        emailField);
        grid.addRow(4, new Label("Phone:"),        phoneField);
        if (isNew) {
            grid.addRow(5, new Label("Password:*"),  passField);
            grid.addRow(6, new Label("Confirm:*"),   confirmField);
        }
        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == saveBtn) {
                return new String[]{
                    fullNameField.getText().trim(),
                    usernameField.getText().trim(),
                    roleBox.getValue(),
                    emailField.getText().trim(),
                    phoneField.getText().trim(),
                    passField.getText(),
                    confirmField.getText()
                };
            }
            return null;
        });

        dialog.showAndWait().ifPresent(data -> {
            if (data[0].isBlank()) { AlertUtils.showError("Full name is required"); return; }
            if (data[1].isBlank()) { AlertUtils.showError("Username is required"); return; }

            editUser.setFullName(data[0]);
            editUser.setUsername(data[1]);
            editUser.setRole(data[2]);
            editUser.setEmail(data[3]);
            editUser.setPhone(data[4]);

            String err;
            if (isNew) {
                if (!data[5].equals(data[6])) { AlertUtils.showError("Passwords do not match"); return; }
                err = userService.createUser(editUser, data[5]);
            } else {
                err = userService.updateUser(editUser);
            }

            if (err == null) { AlertUtils.showSuccess("User saved successfully"); loadData(); }
            else AlertUtils.showError(err);
        });
    }
}
