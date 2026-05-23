package com.softtechnology.hms.controllers;

import com.softtechnology.hms.models.Room;
import com.softtechnology.hms.services.RoomService;
import com.softtechnology.hms.utils.AlertUtils;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import java.util.List;
import java.util.Optional;

public class RoomController {

    @FXML private TableView<Room> roomTable;
    @FXML private TableColumn<Room, String> colRoomNumber;
    @FXML private TableColumn<Room, String> colFloor;
    @FXML private TableColumn<Room, String> colType;
    @FXML private TableColumn<Room, Integer> colCapacity;
    @FXML private TableColumn<Room, String> colPrice;
    @FXML private TableColumn<Room, String> colStatus;
    @FXML private TableColumn<Room, String> colAmenities;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusFilter;
    @FXML private Label totalRoomsLabel;
    @FXML private Label availableLabel;
    @FXML private Label occupiedLabel;

    private final RoomService roomService = new RoomService();

    @FXML
    public void initialize() {
        setupTable();
        setupFilters();
        loadData();
    }

    private void setupTable() {
        colRoomNumber.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        colFloor.setCellValueFactory(new PropertyValueFactory<>("floorStr"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colCapacity.setCellValueFactory(new PropertyValueFactory<>("capacity"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("priceFormatted"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colAmenities.setCellValueFactory(new PropertyValueFactory<>("amenities"));

        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) { setText(null); setStyle(""); return; }
                setText(status);
                setStyle(switch (status) {
                    case "AVAILABLE" -> "-fx-text-fill: #2e7d32; -fx-font-weight: bold;";
                    case "OCCUPIED" -> "-fx-text-fill: #c62828; -fx-font-weight: bold;";
                    case "RESERVED" -> "-fx-text-fill: #1565c0; -fx-font-weight: bold;";
                    case "MAINTENANCE" -> "-fx-text-fill: #e65100; -fx-font-weight: bold;";
                    case "CLEANING" -> "-fx-text-fill: #6a1b9a; -fx-font-weight: bold;";
                    default -> "";
                });
            }
        });

        roomTable.setRowFactory(tv -> {
            TableRow<Room> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) handleEditRoom();
            });
            return row;
        });
    }

    private void setupFilters() {
        statusFilter.setItems(FXCollections.observableArrayList(
            "ALL", "AVAILABLE", "OCCUPIED", "RESERVED", "MAINTENANCE", "CLEANING"
        ));
        statusFilter.setValue("ALL");
        statusFilter.setOnAction(e -> loadData());

        searchField.textProperty().addListener((obs, old, newVal) -> {
            if (newVal.isBlank()) loadData();
            else roomTable.setItems(FXCollections.observableArrayList(
                roomService.searchRooms(newVal)));
        });
    }

    private void loadData() {
        List<Room> rooms = roomService.getRoomsByStatus(statusFilter.getValue());
        roomTable.setItems(FXCollections.observableArrayList(rooms));
        updateStats();
    }

    private void updateStats() {
        totalRoomsLabel.setText("Total: " + roomService.getTotalRooms());
        availableLabel.setText("Available: " + roomService.getAvailableCount());
        occupiedLabel.setText("Occupied: " + roomService.getOccupiedCount());
    }

    @FXML
    private void handleAddRoom() {
        showRoomDialog(null);
    }

    @FXML
    private void handleEditRoom() {
        Room selected = roomTable.getSelectionModel().getSelectedItem();
        if (selected == null) { AlertUtils.showWarning("No Selection", "Please select a room to edit."); return; }
        showRoomDialog(selected);
    }

    @FXML
    private void handleDeleteRoom() {
        Room selected = roomTable.getSelectionModel().getSelectedItem();
        if (selected == null) { AlertUtils.showWarning("No Selection", "Please select a room to delete."); return; }
        if (AlertUtils.showDeleteConfirmation("Room " + selected.getRoomNumber())) {
            String err = roomService.deleteRoom(selected.getId());
            if (err == null) { AlertUtils.showSuccess("Room deleted successfully"); loadData(); }
            else AlertUtils.showError(err);
        }
    }

    @FXML
    private void handleChangeStatus() {
        Room selected = roomTable.getSelectionModel().getSelectedItem();
        if (selected == null) { AlertUtils.showWarning("No Selection", "Please select a room."); return; }

        List<String> choices = List.of("AVAILABLE", "OCCUPIED", "RESERVED", "MAINTENANCE", "CLEANING");
        ChoiceDialog<String> dialog = new ChoiceDialog<>(selected.getStatus(), choices);
        dialog.setTitle("Change Room Status");
        dialog.setHeaderText("Room " + selected.getRoomNumber());
        dialog.setContentText("New Status:");
        dialog.showAndWait().ifPresent(status -> {
            String err = roomService.updateRoomStatus(selected.getId(), status);
            if (err == null) { AlertUtils.showSuccess("Room status updated"); loadData(); }
            else AlertUtils.showError(err);
        });
    }

    @FXML
    private void handleRefresh() { loadData(); }

    private void showRoomDialog(Room room) {
        boolean isNew = (room == null);
        Room editRoom = isNew ? new Room() : room;

        Dialog<Room> dialog = new Dialog<>();
        dialog.setTitle(isNew ? "Add New Room" : "Edit Room");
        dialog.setHeaderText(isNew ? "Enter room details" : "Edit Room " + room.getRoomNumber());

        ButtonType saveBtn = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField roomNumField = new TextField(editRoom.getRoomNumber() != null ? editRoom.getRoomNumber() : "");
        TextField floorField = new TextField(editRoom.getFloor() > 0 ? String.valueOf(editRoom.getFloor()) : "");
        ComboBox<String> typeBox = new ComboBox<>(FXCollections.observableArrayList(
            "SINGLE","DOUBLE","TWIN","SUITE","DELUXE","PRESIDENTIAL"));
        typeBox.setValue(editRoom.getType() != null ? editRoom.getType() : "SINGLE");
        TextField capacityField = new TextField(editRoom.getCapacity() > 0 ? String.valueOf(editRoom.getCapacity()) : "1");
        TextField priceField = new TextField(editRoom.getPricePerNight() > 0 ? String.valueOf(editRoom.getPricePerNight()) : "");
        ComboBox<String> statusBox = new ComboBox<>(FXCollections.observableArrayList(
            "AVAILABLE","OCCUPIED","RESERVED","MAINTENANCE","CLEANING"));
        statusBox.setValue(editRoom.getStatus() != null ? editRoom.getStatus() : "AVAILABLE");
        TextField amenitiesField = new TextField(editRoom.getAmenities() != null ? editRoom.getAmenities() : "");
        TextArea notesArea = new TextArea(editRoom.getNotes() != null ? editRoom.getNotes() : "");
        notesArea.setPrefRowCount(2);

        grid.addRow(0, new Label("Room Number:*"), roomNumField);
        grid.addRow(1, new Label("Floor:*"), floorField);
        grid.addRow(2, new Label("Type:*"), typeBox);
        grid.addRow(3, new Label("Capacity:*"), capacityField);
        grid.addRow(4, new Label("Price/Night ($):*"), priceField);
        grid.addRow(5, new Label("Status:"), statusBox);
        grid.addRow(6, new Label("Amenities:"), amenitiesField);
        grid.addRow(7, new Label("Notes:"), notesArea);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == saveBtn) {
                editRoom.setRoomNumber(roomNumField.getText().trim());
                try { editRoom.setFloor(Integer.parseInt(floorField.getText().trim())); } catch (Exception e) { editRoom.setFloor(0); }
                editRoom.setType(typeBox.getValue());
                try { editRoom.setCapacity(Integer.parseInt(capacityField.getText().trim())); } catch (Exception e) { editRoom.setCapacity(1); }
                try { editRoom.setPricePerNight(Double.parseDouble(priceField.getText().trim())); } catch (Exception e) { editRoom.setPricePerNight(0); }
                editRoom.setStatus(statusBox.getValue());
                editRoom.setAmenities(amenitiesField.getText().trim());
                editRoom.setNotes(notesArea.getText().trim());
                return editRoom;
            }
            return null;
        });

        Optional<Room> result = dialog.showAndWait();
        result.ifPresent(r -> {
            String err = roomService.saveRoom(r);
            if (err == null) { AlertUtils.showSuccess("Room saved successfully"); loadData(); }
            else AlertUtils.showError("Validation Error", err);
        });
    }
}
