package com.softtechnology.hms.controllers;

import com.softtechnology.hms.models.Guest;
import com.softtechnology.hms.services.GuestService;
import com.softtechnology.hms.utils.AlertUtils;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import java.util.List;
import java.util.Optional;

public class GuestController {

    @FXML private TableView<Guest> guestTable;
    @FXML private TableColumn<Guest, String> colName;
    @FXML private TableColumn<Guest, String> colEmail;
    @FXML private TableColumn<Guest, String> colPhone;
    @FXML private TableColumn<Guest, String> colNationality;
    @FXML private TableColumn<Guest, String> colIdType;
    @FXML private TableColumn<Guest, String> colIdNumber;
    @FXML private TableColumn<Guest, String> colVip;
    @FXML private TableColumn<Guest, String> colCreated;

    @FXML private TextField searchField;
    @FXML private CheckBox vipOnlyCheck;
    @FXML private Label totalLabel;
    @FXML private Label vipLabel;

    private final GuestService guestService = new GuestService();

    @FXML
    public void initialize() {
        setupTable();
        setupFilters();
        loadData();
    }

    private void setupTable() {
        colName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colNationality.setCellValueFactory(new PropertyValueFactory<>("nationality"));
        colIdType.setCellValueFactory(new PropertyValueFactory<>("idType"));
        colIdNumber.setCellValueFactory(new PropertyValueFactory<>("idNumber"));
        colVip.setCellValueFactory(new PropertyValueFactory<>("vipStatusDisplay"));
        colCreated.setCellValueFactory(new PropertyValueFactory<>("createdAt"));

        colVip.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String vip, boolean empty) {
                super.updateItem(vip, empty);
                if (empty || vip == null) { setText(null); setStyle(""); return; }
                setText(vip);
                setStyle(vip.equals("VIP") ? "-fx-text-fill: #c8a400; -fx-font-weight: bold;" : "");
            }
        });

        guestTable.setRowFactory(tv -> {
            TableRow<Guest> row = new TableRow<>();
            row.setOnMouseClicked(e -> { if (e.getClickCount() == 2 && !row.isEmpty()) handleEdit(); });
            return row;
        });
    }

    private void setupFilters() {
        searchField.textProperty().addListener((obs, old, val) -> {
            if (val.isBlank() && !vipOnlyCheck.isSelected()) loadData();
            else filterData();
        });
        vipOnlyCheck.setOnAction(e -> filterData());
    }

    private void filterData() {
        // When VIP unchecked and search is empty, just fall back to the normal recent view
        if (!vipOnlyCheck.isSelected() && searchField.getText().isBlank()) {
            loadData();
            return;
        }
        List<Guest> guests;
        if (vipOnlyCheck.isSelected()) guests = guestService.getVipGuests();
        else guests = guestService.searchGuests(searchField.getText());
        guestTable.setItems(FXCollections.observableArrayList(guests));
        updateStats();
    }

    private void loadData() {
        // Show the 100 most-recently-active guests by default — fast and relevant.
        // Staff can search to find any guest in the full database.
        List<Guest> guests = guestService.getRecentGuests();
        guestTable.setItems(FXCollections.observableArrayList(guests));
        updateStats();
    }

    private void updateStats() {
        int total = guestService.getTotalGuests();
        int showing = guestTable.getItems().size();
        if (showing < total && searchField.getText().isBlank() && !vipOnlyCheck.isSelected()) {
            totalLabel.setText("Total Guests: " + total + "  (showing recent " + showing + " · search to find any)");
        } else {
            totalLabel.setText("Total Guests: " + total);
        }
        vipLabel.setText("VIP Guests: " + guestService.getVipGuests().size());
    }

    @FXML private void handleAdd() { showGuestDialog(null); }

    @FXML
    private void handleEdit() {
        Guest sel = guestTable.getSelectionModel().getSelectedItem();
        if (sel == null) { AlertUtils.showWarning("No Selection", "Please select a guest."); return; }
        showGuestDialog(sel);
    }

    @FXML
    private void handleDelete() {
        Guest sel = guestTable.getSelectionModel().getSelectedItem();
        if (sel == null) { AlertUtils.showWarning("No Selection", "Please select a guest."); return; }
        if (AlertUtils.showDeleteConfirmation(sel.getFullName())) {
            String err = guestService.deleteGuest(sel.getId());
            if (err == null) { AlertUtils.showSuccess("Guest deleted"); loadData(); }
            else AlertUtils.showError(err);
        }
    }

    @FXML
    private void handleToggleVip() {
        Guest sel = guestTable.getSelectionModel().getSelectedItem();
        if (sel == null) { AlertUtils.showWarning("No Selection", "Please select a guest."); return; }
        guestService.toggleVipStatus(sel.getId());
        loadData();
    }

    @FXML private void handleRefresh() { loadData(); }

    private void showGuestDialog(Guest guest) {
        boolean isNew = (guest == null);
        Guest editGuest = isNew ? new Guest() : guest;

        Dialog<Guest> dialog = new Dialog<>();
        dialog.setTitle(isNew ? "Add New Guest" : "Edit Guest");
        dialog.setHeaderText(isNew ? "Enter guest information" : "Edit " + guest.getFullName());
        dialog.getDialogPane().setPrefWidth(600);

        ButtonType saveBtn = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(10); grid.setPadding(new Insets(20));

        TextField firstNameField = new TextField(editGuest.getFirstName() != null ? editGuest.getFirstName() : "");
        TextField lastNameField = new TextField(editGuest.getLastName() != null ? editGuest.getLastName() : "");
        TextField emailField = new TextField(editGuest.getEmail() != null ? editGuest.getEmail() : "");
        TextField phoneField = new TextField(editGuest.getPhone() != null ? editGuest.getPhone() : "");
        ComboBox<String> idTypeBox = new ComboBox<>(FXCollections.observableArrayList(
            "PASSPORT","NATIONAL_ID","DRIVERS_LICENSE","OTHER"));
        idTypeBox.setValue(editGuest.getIdType() != null ? editGuest.getIdType() : "PASSPORT");
        TextField idNumberField = new TextField(editGuest.getIdNumber() != null ? editGuest.getIdNumber() : "");
        TextField nationalityField = new TextField(editGuest.getNationality() != null ? editGuest.getNationality() : "");
        TextArea addressArea = new TextArea(editGuest.getAddress() != null ? editGuest.getAddress() : "");
        addressArea.setPrefRowCount(2);
        CheckBox vipCheck = new CheckBox("VIP Guest");
        vipCheck.setSelected(editGuest.isVipStatus());
        TextArea notesArea = new TextArea(editGuest.getNotes() != null ? editGuest.getNotes() : "");
        notesArea.setPrefRowCount(2);

        grid.addRow(0, new Label("First Name:*"), firstNameField);
        grid.addRow(1, new Label("Last Name:*"), lastNameField);
        grid.addRow(2, new Label("Email:"), emailField);
        grid.addRow(3, new Label("Phone:*"), phoneField);
        grid.addRow(4, new Label("ID Type:"), idTypeBox);
        grid.addRow(5, new Label("ID Number:"), idNumberField);
        grid.addRow(6, new Label("Nationality:"), nationalityField);
        grid.addRow(7, new Label("Address:"), addressArea);
        grid.addRow(8, new Label("Status:"), vipCheck);
        grid.addRow(9, new Label("Notes:"), notesArea);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == saveBtn) {
                editGuest.setFirstName(firstNameField.getText().trim());
                editGuest.setLastName(lastNameField.getText().trim());
                editGuest.setEmail(emailField.getText().trim());
                editGuest.setPhone(phoneField.getText().trim());
                editGuest.setIdType(idTypeBox.getValue());
                editGuest.setIdNumber(idNumberField.getText().trim());
                editGuest.setNationality(nationalityField.getText().trim());
                editGuest.setAddress(addressArea.getText().trim());
                editGuest.setVipStatus(vipCheck.isSelected());
                editGuest.setNotes(notesArea.getText().trim());
                return editGuest;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(g -> {
            String err = guestService.saveGuest(g);
            if (err == null) { AlertUtils.showSuccess("Guest saved successfully"); loadData(); }
            else AlertUtils.showError("Validation Error", err);
        });
    }
}
