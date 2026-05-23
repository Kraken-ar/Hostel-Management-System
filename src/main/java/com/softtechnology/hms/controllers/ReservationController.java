package com.softtechnology.hms.controllers;

import com.softtechnology.hms.models.Guest;
import com.softtechnology.hms.models.Reservation;
import com.softtechnology.hms.models.Room;
import com.softtechnology.hms.services.GuestService;
import com.softtechnology.hms.services.ReservationService;
import com.softtechnology.hms.services.RoomService;
import com.softtechnology.hms.utils.AlertUtils;
import com.softtechnology.hms.utils.DateUtils;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class ReservationController {

    @FXML private TableView<Reservation> reservationTable;
    @FXML private TableColumn<Reservation, Integer> colId;
    @FXML private TableColumn<Reservation, String> colGuest;
    @FXML private TableColumn<Reservation, String> colRoom;
    @FXML private TableColumn<Reservation, String> colCheckIn;
    @FXML private TableColumn<Reservation, String> colCheckOut;
    @FXML private TableColumn<Reservation, String> colStatus;
    @FXML private TableColumn<Reservation, String> colTotal;
    @FXML private TableColumn<Reservation, String> colGuests;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusFilter;
    @FXML private ComboBox<String> periodFilter;
    @FXML private Label periodLabel;
    @FXML private Label totalLabel;
    @FXML private Label checkInsTodayLabel;
    @FXML private Label checkOutsTodayLabel;

    private final ReservationService reservationService = new ReservationService();
    private final GuestService guestService = new GuestService();
    private final RoomService roomService = new RoomService();

    @FXML
    public void initialize() {
        setupTable();
        setupFilters();
        loadData();
    }

    private void setupTable() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colGuest.setCellValueFactory(new PropertyValueFactory<>("guestName"));
        colRoom.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        colCheckIn.setCellValueFactory(new PropertyValueFactory<>("checkInDate"));
        colCheckOut.setCellValueFactory(new PropertyValueFactory<>("checkOutDate"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalAmountFormatted"));
        colGuests.setCellValueFactory(new PropertyValueFactory<>("guestsDisplay"));

        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) { setText(null); setStyle(""); return; }
                setText(status);
                setStyle(switch (status) {
                    case "CONFIRMED" -> "-fx-text-fill: #1565c0; -fx-font-weight: bold;";
                    case "CHECKED_IN" -> "-fx-text-fill: #2e7d32; -fx-font-weight: bold;";
                    case "CHECKED_OUT" -> "-fx-text-fill: #757575; -fx-font-weight: bold;";
                    case "CANCELLED" -> "-fx-text-fill: #c62828; -fx-font-weight: bold;";
                    case "PENDING" -> "-fx-text-fill: #e65100; -fx-font-weight: bold;";
                    case "NO_SHOW" -> "-fx-text-fill: #6a1b9a; -fx-font-weight: bold;";
                    default -> "";
                });
            }
        });

        reservationTable.setRowFactory(tv -> {
            TableRow<Reservation> row = new TableRow<>();
            row.setOnMouseClicked(e -> { if (e.getClickCount() == 2 && !row.isEmpty()) handleEdit(); });
            return row;
        });
    }

    // Statuses that are inherently small/bounded — period filter is irrelevant for these
    private static final java.util.Set<String> ACTIVE_STATUSES =
        java.util.Set.of("ACTIVE", "CONFIRMED", "CHECKED_IN", "PENDING");

    private void setupFilters() {
        statusFilter.setItems(FXCollections.observableArrayList(
            "ACTIVE","ALL","PENDING","CONFIRMED","CHECKED_IN","CHECKED_OUT","CANCELLED","NO_SHOW"
        ));
        statusFilter.setValue("ACTIVE");
        statusFilter.setOnAction(e -> { updatePeriodState(); loadData(); });

        periodFilter.setItems(FXCollections.observableArrayList(
            "Last 7 days","Last 30 days","Last 90 days","This year","All time"
        ));
        periodFilter.setValue("Last 30 days");
        periodFilter.setOnAction(e -> loadData());

        updatePeriodState(); // set initial enabled/disabled state

        searchField.textProperty().addListener((obs, old, val) -> {
            if (val.isBlank()) loadData();
            else reservationTable.setItems(FXCollections.observableArrayList(
                reservationService.searchReservations(val)));
        });
    }

    /** Enables the period picker only when viewing a historically-unbounded status. */
    private void updatePeriodState() {
        boolean historical = !ACTIVE_STATUSES.contains(statusFilter.getValue());
        periodFilter.setDisable(!historical);
        periodLabel.setDisable(!historical);
    }

    private String periodFrom() {
        return switch (periodFilter.getValue()) {
            case "Last 7 days"  -> DateUtils.daysAgo(7);
            case "Last 30 days" -> DateUtils.daysAgo(30);
            case "Last 90 days" -> DateUtils.daysAgo(90);
            case "This year"    -> DateUtils.startOfYear();
            default             -> "2000-01-01"; // All time
        };
    }

    private void loadData() {
        String status = statusFilter.getValue();
        List<Reservation> list;
        if (ACTIVE_STATUSES.contains(status)) {
            list = reservationService.getReservationsByStatus(status);
        } else {
            list = reservationService.getReservationsByStatusAndPeriod(status, periodFrom(), DateUtils.today());
        }
        reservationTable.setItems(FXCollections.observableArrayList(list));

        totalLabel.setText("Total: " + list.size());
        checkInsTodayLabel.setText("Check-ins Today: " + reservationService.getCheckInsToday().size());
        checkOutsTodayLabel.setText("Check-outs Today: " + reservationService.getCheckOutsToday().size());
    }

    @FXML
    private void handleNew() {
        showReservationDialog(null);
    }

    @FXML
    private void handleEdit() {
        Reservation sel = reservationTable.getSelectionModel().getSelectedItem();
        if (sel == null) { AlertUtils.showWarning("No Selection", "Please select a reservation."); return; }
        showReservationDialog(sel);
    }

    @FXML
    private void handleCheckIn() {
        Reservation sel = reservationTable.getSelectionModel().getSelectedItem();
        if (sel == null) { AlertUtils.showWarning("No Selection", "Select a reservation to check in."); return; }
        if (AlertUtils.showConfirmation("Check In", "Check in guest " + sel.getGuestName() + "?")) {
            String err = reservationService.checkIn(sel.getId());
            if (err == null) { AlertUtils.showSuccess("Guest checked in successfully"); loadData(); }
            else AlertUtils.showError(err);
        }
    }

    @FXML
    private void handleCheckOut() {
        Reservation sel = reservationTable.getSelectionModel().getSelectedItem();
        if (sel == null) { AlertUtils.showWarning("No Selection", "Select a reservation to check out."); return; }
        if (AlertUtils.showConfirmation("Check Out", "Check out guest " + sel.getGuestName() + "?")) {
            String err = reservationService.checkOut(sel.getId());
            if (err == null) { AlertUtils.showSuccess("Guest checked out successfully"); loadData(); }
            else AlertUtils.showError(err);
        }
    }

    @FXML
    private void handleCancel() {
        Reservation sel = reservationTable.getSelectionModel().getSelectedItem();
        if (sel == null) { AlertUtils.showWarning("No Selection", "Select a reservation to cancel."); return; }
        if (AlertUtils.showConfirmation("Cancel Reservation", "Cancel reservation for " + sel.getGuestName() + "?")) {
            String err = reservationService.cancelReservation(sel.getId());
            if (err == null) { AlertUtils.showSuccess("Reservation cancelled"); loadData(); }
            else AlertUtils.showError(err);
        }
    }

    @FXML
    private void handleNoShow() {
        Reservation sel = reservationTable.getSelectionModel().getSelectedItem();
        if (sel == null) { AlertUtils.showWarning("No Selection", "Select a reservation."); return; }
        if (AlertUtils.showConfirmation("Mark No-Show", "Mark this reservation as No-Show?")) {
            String err = reservationService.markNoShow(sel.getId());
            if (err == null) { AlertUtils.showSuccess("Marked as no-show"); loadData(); }
            else AlertUtils.showError(err);
        }
    }

    @FXML
    private void handleRefresh() { loadData(); }

    private void showReservationDialog(Reservation res) {
        boolean isNew = (res == null);
        Reservation editRes = isNew ? new Reservation() : res;

        Dialog<Reservation> dialog = new Dialog<>();
        dialog.setTitle(isNew ? "New Reservation" : "Edit Reservation #" + res.getId());
        dialog.setHeaderText(isNew ? "Create a new reservation" : "Edit reservation details");
        dialog.getDialogPane().setPrefWidth(600);

        ButtonType saveBtn = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(10); grid.setPadding(new Insets(20));

        // Guest selector
        ComboBox<Guest> guestBox = new ComboBox<>(FXCollections.observableArrayList(guestService.getAllGuests()));
        guestBox.setPromptText("Select Guest");
        guestBox.setPrefWidth(280);
        if (!isNew) guestService.getGuestById(editRes.getGuestId()).ifPresent(guestBox::setValue);

        // Check-in / Check-out
        DatePicker checkInPicker = new DatePicker();
        DatePicker checkOutPicker = new DatePicker();
        if (!isNew && editRes.getCheckInDate() != null) checkInPicker.setValue(DateUtils.parseDate(editRes.getCheckInDate()));
        if (!isNew && editRes.getCheckOutDate() != null) checkOutPicker.setValue(DateUtils.parseDate(editRes.getCheckOutDate()));
        else { checkInPicker.setValue(LocalDate.now()); checkOutPicker.setValue(LocalDate.now().plusDays(1)); }

        // Room selector (updated when dates change)
        ComboBox<Room> roomBox = new ComboBox<>();
        roomBox.setPromptText("Select Room");
        roomBox.setPrefWidth(280);

        Runnable updateRooms = () -> {
            if (checkInPicker.getValue() != null && checkOutPicker.getValue() != null) {
                String ci = DateUtils.fromLocalDate(checkInPicker.getValue());
                String co = DateUtils.fromLocalDate(checkOutPicker.getValue());
                List<Room> available = roomService.getAvailableRoomsForDates(ci, co);
                roomBox.setItems(FXCollections.observableArrayList(available));
                if (!isNew) roomService.getRoomById(editRes.getRoomId()).ifPresent(room -> {
                    if (!roomBox.getItems().contains(room)) roomBox.getItems().add(0, room);
                    roomBox.setValue(room);
                });
            }
        };
        checkInPicker.setOnAction(e -> updateRooms.run());
        checkOutPicker.setOnAction(e -> updateRooms.run());
        updateRooms.run();

        Spinner<Integer> adultsSpinner = new Spinner<>(1, 10, Math.max(1, editRes.getAdults()));
        Spinner<Integer> childrenSpinner = new Spinner<>(0, 10, editRes.getChildren());
        TextField specialRequestsField = new TextField(editRes.getSpecialRequests() != null ? editRes.getSpecialRequests() : "");
        TextArea notesArea = new TextArea(editRes.getNotes() != null ? editRes.getNotes() : "");
        notesArea.setPrefRowCount(2);

        grid.addRow(0, new Label("Guest:*"), guestBox);
        grid.addRow(1, new Label("Check-In:*"), checkInPicker);
        grid.addRow(2, new Label("Check-Out:*"), checkOutPicker);
        grid.addRow(3, new Label("Room:*"), roomBox);
        grid.addRow(4, new Label("Adults:"), adultsSpinner);
        grid.addRow(5, new Label("Children:"), childrenSpinner);
        grid.addRow(6, new Label("Special Requests:"), specialRequestsField);
        grid.addRow(7, new Label("Notes:"), notesArea);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == saveBtn) {
                if (guestBox.getValue() != null) editRes.setGuestId(guestBox.getValue().getId());
                if (roomBox.getValue() != null) editRes.setRoomId(roomBox.getValue().getId());
                if (checkInPicker.getValue() != null) editRes.setCheckInDate(DateUtils.fromLocalDate(checkInPicker.getValue()));
                if (checkOutPicker.getValue() != null) editRes.setCheckOutDate(DateUtils.fromLocalDate(checkOutPicker.getValue()));
                editRes.setAdults(adultsSpinner.getValue());
                editRes.setChildren(childrenSpinner.getValue());
                editRes.setSpecialRequests(specialRequestsField.getText().trim());
                editRes.setNotes(notesArea.getText().trim());
                return editRes;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(r -> {
            String err = isNew ? reservationService.createReservation(r) : reservationService.updateReservation(r);
            if (err == null) { AlertUtils.showSuccess("Reservation saved successfully"); loadData(); }
            else AlertUtils.showError("Error", err);
        });
    }
}
