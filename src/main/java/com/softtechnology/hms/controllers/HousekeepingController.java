package com.softtechnology.hms.controllers;

import com.softtechnology.hms.models.HousekeepingTask;
import com.softtechnology.hms.models.Room;
import com.softtechnology.hms.models.User;
import com.softtechnology.hms.repositories.UserRepository;
import com.softtechnology.hms.services.HousekeepingService;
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
import java.util.stream.Collectors;

public class HousekeepingController {

    @FXML private TableView<HousekeepingTask> taskTable;
    @FXML private TableColumn<HousekeepingTask, Integer> colId;
    @FXML private TableColumn<HousekeepingTask, String> colRoom;
    @FXML private TableColumn<HousekeepingTask, String> colTaskType;
    @FXML private TableColumn<HousekeepingTask, String> colAssigned;
    @FXML private TableColumn<HousekeepingTask, String> colScheduled;
    @FXML private TableColumn<HousekeepingTask, String> colCompleted;
    @FXML private TableColumn<HousekeepingTask, String> colStatus;
    @FXML private TableColumn<HousekeepingTask, String> colPriority;

    @FXML private DatePicker datePicker;
    @FXML private ComboBox<String> statusFilter;
    @FXML private Label pendingLabel;
    @FXML private Label inProgressLabel;
    @FXML private Label completedLabel;

    private final HousekeepingService housekeepingService = new HousekeepingService();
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
        colTaskType.setCellValueFactory(new PropertyValueFactory<>("taskType"));
        colAssigned.setCellValueFactory(new PropertyValueFactory<>("assignedUserName"));
        colScheduled.setCellValueFactory(new PropertyValueFactory<>("scheduledDate"));
        colCompleted.setCellValueFactory(new PropertyValueFactory<>("completedDate"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colPriority.setCellValueFactory(new PropertyValueFactory<>("priority"));

        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null) { setText(null); setStyle(""); return; }
                setText(s);
                setStyle(switch (s) {
                    case "COMPLETED" -> "-fx-text-fill: #2e7d32; -fx-font-weight: bold;";
                    case "IN_PROGRESS" -> "-fx-text-fill: #1565c0; -fx-font-weight: bold;";
                    case "PENDING" -> "-fx-text-fill: #e65100; -fx-font-weight: bold;";
                    case "SKIPPED" -> "-fx-text-fill: #757575;";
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

    private void setupFilters() {
        // Date picker defaults to today; navigating to another date re-loads the table
        datePicker.setValue(LocalDate.now());
        datePicker.setOnAction(e -> loadData());

        statusFilter.setItems(FXCollections.observableArrayList("ALL","PENDING","IN_PROGRESS","COMPLETED","SKIPPED"));
        statusFilter.setValue("ALL");
        statusFilter.setOnAction(e -> loadData());
    }

    private void loadData() {
        String date = datePicker.getValue() != null
            ? DateUtils.fromLocalDate(datePicker.getValue())
            : DateUtils.today();

        // Fetch all tasks for the chosen date in one query, then filter in-memory by status.
        // A single day's task list is never large enough to justify a second DB round-trip.
        List<HousekeepingTask> allDay = housekeepingService.getTasksByDate(date);

        String status = statusFilter.getValue();
        List<HousekeepingTask> displayed = "ALL".equals(status)
            ? allDay
            : allDay.stream().filter(t -> status.equals(t.getStatus())).collect(Collectors.toList());

        taskTable.setItems(FXCollections.observableArrayList(displayed));

        // Stats always reflect the full-day picture, regardless of status filter
        long pending   = allDay.stream().filter(t -> "PENDING".equals(t.getStatus())).count();
        long inProg    = allDay.stream().filter(t -> "IN_PROGRESS".equals(t.getStatus())).count();
        long completed = allDay.stream().filter(t -> "COMPLETED".equals(t.getStatus())).count();
        pendingLabel.setText("Pending: " + pending);
        inProgressLabel.setText("In Progress: " + inProg);
        completedLabel.setText("Completed: " + completed);
    }

    @FXML private void handlePrevDay() {
        if (datePicker.getValue() != null) datePicker.setValue(datePicker.getValue().minusDays(1));
        loadData();
    }

    @FXML private void handleNextDay() {
        if (datePicker.getValue() != null) datePicker.setValue(datePicker.getValue().plusDays(1));
        loadData();
    }

    @FXML private void handleToday() {
        datePicker.setValue(LocalDate.now());
        loadData();
    }

    @FXML
    private void handleNewTask() {
        HousekeepingTask task = new HousekeepingTask();
        showTaskDialog(task, true);
    }

    @FXML
    private void handleEditTask() {
        HousekeepingTask sel = taskTable.getSelectionModel().getSelectedItem();
        if (sel == null) { AlertUtils.showWarning("No Selection", "Please select a task."); return; }
        showTaskDialog(sel, false);
    }

    @FXML
    private void handleStartTask() {
        HousekeepingTask sel = taskTable.getSelectionModel().getSelectedItem();
        if (sel == null) { AlertUtils.showWarning("No Selection", "Please select a task."); return; }
        String err = housekeepingService.startTask(sel.getId());
        if (err == null) loadData(); else AlertUtils.showError(err);
    }

    @FXML
    private void handleCompleteTask() {
        HousekeepingTask sel = taskTable.getSelectionModel().getSelectedItem();
        if (sel == null) { AlertUtils.showWarning("No Selection", "Please select a task."); return; }
        if (AlertUtils.showConfirmation("Complete Task", "Mark this task as completed?")) {
            String err = housekeepingService.completeTask(sel.getId());
            if (err == null) { AlertUtils.showSuccess("Task completed"); loadData(); }
            else AlertUtils.showError(err);
        }
    }

    @FXML
    private void handleSkipTask() {
        HousekeepingTask sel = taskTable.getSelectionModel().getSelectedItem();
        if (sel == null) { AlertUtils.showWarning("No Selection", "Please select a task."); return; }
        housekeepingService.skipTask(sel.getId());
        loadData();
    }

    @FXML
    private void handleDeleteTask() {
        HousekeepingTask sel = taskTable.getSelectionModel().getSelectedItem();
        if (sel == null) { AlertUtils.showWarning("No Selection", "Please select a task."); return; }
        if (AlertUtils.showDeleteConfirmation("Task #" + sel.getId())) {
            housekeepingService.deleteTask(sel.getId());
            loadData();
        }
    }

    @FXML private void handleRefresh() { loadData(); }

    private void showTaskDialog(HousekeepingTask task, boolean isNew) {
        Dialog<HousekeepingTask> dialog = new Dialog<>();
        dialog.setTitle(isNew ? "New Housekeeping Task" : "Edit Task #" + task.getId());
        dialog.getDialogPane().setPrefWidth(600);

        ButtonType saveBtn = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(10); grid.setPadding(new Insets(20));

        ComboBox<Room> roomBox = new ComboBox<>(FXCollections.observableArrayList(roomService.getAllRooms()));
        roomBox.setPromptText("Select Room");
        roomBox.setPrefWidth(260);
        if (!isNew) roomService.getRoomById(task.getRoomId()).ifPresent(roomBox::setValue);

        ComboBox<String> typeBox = new ComboBox<>(FXCollections.observableArrayList(
            "CLEANING","TURNDOWN","DEEP_CLEAN","INSPECTION","RESTOCKING"));
        typeBox.setValue(task.getTaskType() != null ? task.getTaskType() : "CLEANING");

        List<User> staff = userRepository.findHousekeepingStaff();
        ComboBox<User> staffBox = new ComboBox<>(FXCollections.observableArrayList(staff));
        staffBox.setPromptText("Unassigned");
        if (!isNew && task.getAssignedUserId() != null)
            staff.stream().filter(u -> u.getId() == task.getAssignedUserId()).findFirst().ifPresent(staffBox::setValue);

        DatePicker scheduledPicker = new DatePicker(LocalDate.now());
        if (!isNew && task.getScheduledDate() != null) scheduledPicker.setValue(DateUtils.parseDate(task.getScheduledDate()));

        ComboBox<String> priorityBox = new ComboBox<>(FXCollections.observableArrayList("LOW","NORMAL","HIGH","URGENT"));
        priorityBox.setValue(task.getPriority() != null ? task.getPriority() : "NORMAL");

        TextArea notesArea = new TextArea(task.getNotes() != null ? task.getNotes() : "");
        notesArea.setPrefRowCount(2);

        grid.addRow(0, new Label("Room:*"), roomBox);
        grid.addRow(1, new Label("Task Type:*"), typeBox);
        grid.addRow(2, new Label("Assign To:"), staffBox);
        grid.addRow(3, new Label("Scheduled Date:*"), scheduledPicker);
        grid.addRow(4, new Label("Priority:"), priorityBox);
        grid.addRow(5, new Label("Notes:"), notesArea);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == saveBtn) {
                if (roomBox.getValue() != null) task.setRoomId(roomBox.getValue().getId());
                task.setTaskType(typeBox.getValue());
                task.setAssignedUserId(staffBox.getValue() != null ? staffBox.getValue().getId() : null);
                if (scheduledPicker.getValue() != null) task.setScheduledDate(DateUtils.fromLocalDate(scheduledPicker.getValue()));
                task.setPriority(priorityBox.getValue());
                task.setNotes(notesArea.getText().trim());
                return task;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(t -> {
            String err = isNew ? housekeepingService.createTask(t) : housekeepingService.updateTask(t);
            if (err == null) { AlertUtils.showSuccess("Task saved"); loadData(); }
            else AlertUtils.showError(err);
        });
    }
}
