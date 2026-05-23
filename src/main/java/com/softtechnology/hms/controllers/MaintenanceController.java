package com.softtechnology.hms.controllers;

import com.softtechnology.hms.models.MaintenanceLog;
import com.softtechnology.hms.models.Room;
import com.softtechnology.hms.models.User;
import com.softtechnology.hms.repositories.UserRepository;
import com.softtechnology.hms.services.MaintenanceService;
import com.softtechnology.hms.services.RoomService;
import com.softtechnology.hms.utils.AlertUtils;
import com.softtechnology.hms.utils.DateUtils;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import java.util.List;

public class MaintenanceController {

    @FXML private TableView<MaintenanceLog> maintenanceTable;
    @FXML private TableColumn<MaintenanceLog, Integer> colId;
    @FXML private TableColumn<MaintenanceLog, String> colRoom;
    @FXML private TableColumn<MaintenanceLog, String> colIssueType;
    @FXML private TableColumn<MaintenanceLog, String> colDescription;
    @FXML private TableColumn<MaintenanceLog, String> colReportedBy;
    @FXML private TableColumn<MaintenanceLog, String> colAssignedTo;
    @FXML private TableColumn<MaintenanceLog, String> colReportedDate;
    @FXML private TableColumn<MaintenanceLog, String> colStatus;
    @FXML private TableColumn<MaintenanceLog, String> colPriority;
    @FXML private TableColumn<MaintenanceLog, String> colCost;

    @FXML private ComboBox<String> statusFilter;
    @FXML private ComboBox<String> periodFilter;
    @FXML private Label periodLabel;
    @FXML private Label reportedLabel;
    @FXML private Label inProgressLabel;
    @FXML private Label completedLabel;

    private final MaintenanceService maintenanceService = new MaintenanceService();
    private final RoomService roomService = new RoomService();
    private final UserRepository userRepository = new UserRepository();

    @FXML
    public void initialize() {
        setupTable();
        setupFilters();
        loadData();
    }

    private void setupTable() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colRoom.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        colIssueType.setCellValueFactory(new PropertyValueFactory<>("issueType"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colReportedBy.setCellValueFactory(new PropertyValueFactory<>("reportedByName"));
        colAssignedTo.setCellValueFactory(new PropertyValueFactory<>("assignedToName"));
        colReportedDate.setCellValueFactory(new PropertyValueFactory<>("reportedDate"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colPriority.setCellValueFactory(new PropertyValueFactory<>("priority"));
        colCost.setCellValueFactory(new PropertyValueFactory<>("costFormatted"));

        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setText(null); setStyle(""); return; }
                setText(s);
                setStyle(switch (s) {
                    case "REPORTED" -> "-fx-text-fill: #e65100; -fx-font-weight: bold;";
                    case "IN_PROGRESS" -> "-fx-text-fill: #1565c0; -fx-font-weight: bold;";
                    case "COMPLETED" -> "-fx-text-fill: #2e7d32; -fx-font-weight: bold;";
                    case "CANCELLED" -> "-fx-text-fill: #757575;";
                    default -> "";
                });
            }
        });

        colPriority.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String p, boolean empty) {
                super.updateItem(p, empty);
                if (empty || p == null) { setText(null); setStyle(""); return; }
                setText(p);
                setStyle(switch (p) {
                    case "URGENT" -> "-fx-text-fill: #c62828; -fx-font-weight: bold;";
                    case "HIGH" -> "-fx-text-fill: #e65100; -fx-font-weight: bold;";
                    default -> "";
                });
            }
        });
    }

    // Statuses that are inherently bounded — period filter is irrelevant
    private static final java.util.Set<String> ACTIVE_STATUSES =
        java.util.Set.of("ACTIVE", "REPORTED", "IN_PROGRESS");

    private void setupFilters() {
        statusFilter.setItems(FXCollections.observableArrayList(
            "ACTIVE","ALL","REPORTED","IN_PROGRESS","COMPLETED","CANCELLED"
        ));
        statusFilter.setValue("ACTIVE");
        statusFilter.setOnAction(e -> { updatePeriodState(); loadData(); });

        periodFilter.setItems(FXCollections.observableArrayList(
            "Last 7 days","Last 30 days","Last 90 days","This year","All time"
        ));
        periodFilter.setValue("Last 30 days");
        periodFilter.setOnAction(e -> loadData());

        updatePeriodState();
    }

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
            default             -> "2000-01-01";
        };
    }

    private void loadData() {
        String status = statusFilter.getValue();
        List<MaintenanceLog> logs;
        if (ACTIVE_STATUSES.contains(status)) {
            logs = maintenanceService.getLogsByStatus(status);
        } else {
            logs = maintenanceService.getLogsByStatusAndPeriod(status, periodFrom(), DateUtils.today());
        }
        maintenanceTable.setItems(FXCollections.observableArrayList(logs));
        reportedLabel.setText("Reported: " + maintenanceService.countByStatus("REPORTED"));
        inProgressLabel.setText("In Progress: " + maintenanceService.countByStatus("IN_PROGRESS"));
        completedLabel.setText("Completed: " + maintenanceService.countByStatus("COMPLETED"));
    }

    @FXML
    private void handleReportIssue() {
        MaintenanceLog log = new MaintenanceLog();
        showMaintenanceDialog(log, true);
    }

    @FXML
    private void handleEdit() {
        MaintenanceLog sel = maintenanceTable.getSelectionModel().getSelectedItem();
        if (sel == null) { AlertUtils.showWarning("No Selection", "Select a maintenance log."); return; }
        showMaintenanceDialog(sel, false);
    }

    @FXML
    private void handleStartWork() {
        MaintenanceLog sel = maintenanceTable.getSelectionModel().getSelectedItem();
        if (sel == null) { AlertUtils.showWarning("No Selection", "Select a log."); return; }
        String err = maintenanceService.startWork(sel.getId());
        if (err == null) loadData(); else AlertUtils.showError(err);
    }

    @FXML
    private void handleCompleteWork() {
        MaintenanceLog sel = maintenanceTable.getSelectionModel().getSelectedItem();
        if (sel == null) { AlertUtils.showWarning("No Selection", "Select a log."); return; }

        TextInputDialog costDialog = new TextInputDialog("0.00");
        costDialog.setTitle("Complete Maintenance");
        costDialog.setHeaderText("Enter repair cost:");
        costDialog.setContentText("Cost ($):");

        costDialog.showAndWait().ifPresent(costStr -> {
            try {
                double cost = Double.parseDouble(costStr);
                sel.setCost(cost);
                maintenanceService.updateLog(sel);
                String err = maintenanceService.completeWork(sel.getId());
                if (err == null) { AlertUtils.showSuccess("Maintenance completed"); loadData(); }
                else AlertUtils.showError(err);
            } catch (NumberFormatException e) {
                AlertUtils.showError("Invalid cost value");
            }
        });
    }

    @FXML
    private void handleCancelLog() {
        MaintenanceLog sel = maintenanceTable.getSelectionModel().getSelectedItem();
        if (sel == null) { AlertUtils.showWarning("No Selection", "Select a log."); return; }
        if (AlertUtils.showConfirmation("Cancel", "Cancel this maintenance log?")) {
            String err = maintenanceService.cancelLog(sel.getId());
            if (err == null) loadData(); else AlertUtils.showError(err);
        }
    }

    @FXML private void handleRefresh() { loadData(); }

    private void showMaintenanceDialog(MaintenanceLog log, boolean isNew) {
        Dialog<MaintenanceLog> dialog = new Dialog<>();
        dialog.setTitle(isNew ? "Report Maintenance Issue" : "Edit Log #" + log.getId());
        dialog.getDialogPane().setPrefWidth(600);

        ButtonType saveBtn = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(10); grid.setPadding(new Insets(20));

        ComboBox<Room> roomBox = new ComboBox<>(FXCollections.observableArrayList(roomService.getAllRooms()));
        roomBox.setPromptText("Select Room");
        roomBox.setPrefWidth(260);
        if (!isNew) roomService.getRoomById(log.getRoomId()).ifPresent(roomBox::setValue);

        ComboBox<String> issueTypeBox = new ComboBox<>(FXCollections.observableArrayList(
            "PLUMBING","ELECTRICAL","HVAC","FURNITURE","APPLIANCE","STRUCTURAL","OTHER"));
        issueTypeBox.setValue(log.getIssueType() != null ? log.getIssueType() : "OTHER");

        TextArea descArea = new TextArea(log.getDescription() != null ? log.getDescription() : "");
        descArea.setPrefRowCount(3);

        List<User> staff = userRepository.findAll().stream()
            .filter(u -> !u.getRole().equals("HOUSEKEEPING")).toList();
        ComboBox<User> assignBox = new ComboBox<>(FXCollections.observableArrayList(staff));
        assignBox.setPromptText("Unassigned");
        if (!isNew && log.getAssignedToUserId() != null)
            staff.stream().filter(u -> u.getId() == log.getAssignedToUserId()).findFirst().ifPresent(assignBox::setValue);

        ComboBox<String> priorityBox = new ComboBox<>(FXCollections.observableArrayList("LOW","NORMAL","HIGH","URGENT"));
        priorityBox.setValue(log.getPriority() != null ? log.getPriority() : "NORMAL");

        TextArea notesArea = new TextArea(log.getNotes() != null ? log.getNotes() : "");
        notesArea.setPrefRowCount(2);

        grid.addRow(0, new Label("Room:*"), roomBox);
        grid.addRow(1, new Label("Issue Type:*"), issueTypeBox);
        grid.addRow(2, new Label("Description:*"), descArea);
        grid.addRow(3, new Label("Assign To:"), assignBox);
        grid.addRow(4, new Label("Priority:"), priorityBox);
        grid.addRow(5, new Label("Notes:"), notesArea);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == saveBtn) {
                if (roomBox.getValue() != null) log.setRoomId(roomBox.getValue().getId());
                log.setIssueType(issueTypeBox.getValue());
                log.setDescription(descArea.getText().trim());
                log.setAssignedToUserId(assignBox.getValue() != null ? assignBox.getValue().getId() : null);
                log.setPriority(priorityBox.getValue());
                log.setNotes(notesArea.getText().trim());
                return log;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(l -> {
            String err = isNew ? maintenanceService.reportIssue(l) : maintenanceService.updateLog(l);
            if (err == null) { AlertUtils.showSuccess("Saved successfully"); loadData(); }
            else AlertUtils.showError(err);
        });
    }
}
