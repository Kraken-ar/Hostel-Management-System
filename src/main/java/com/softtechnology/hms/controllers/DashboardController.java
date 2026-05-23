package com.softtechnology.hms.controllers;

import com.softtechnology.hms.config.AppConfig;
import com.softtechnology.hms.models.Reservation;
import com.softtechnology.hms.models.Room;
import com.softtechnology.hms.services.*;
import com.softtechnology.hms.utils.DateUtils;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import java.util.List;

public class DashboardController {

    // Stat cards
    @FXML private Label totalRoomsLabel;
    @FXML private Label availableRoomsLabel;
    @FXML private Label occupiedRoomsLabel;
    @FXML private Label todayCheckInsLabel;
    @FXML private Label todayCheckOutsLabel;
    @FXML private Label monthlyRevenueLabel;
    @FXML private Label dailyRevenueLabel;
    @FXML private Label totalGuestsLabel;
    @FXML private Label pendingTasksLabel;
    @FXML private Label maintenanceLabel;
    @FXML private Label occupancyRateLabel;
    @FXML private Label currentDateLabel;

    // Tables
    @FXML private TableView<Reservation> recentReservationsTable;
    @FXML private TableColumn<Reservation, String> resGuestCol;
    @FXML private TableColumn<Reservation, String> resRoomCol;
    @FXML private TableColumn<Reservation, String> resCheckInCol;
    @FXML private TableColumn<Reservation, String> resCheckOutCol;
    @FXML private TableColumn<Reservation, String> resStatusCol;
    @FXML private TableColumn<Reservation, String> resTotalCol;

    @FXML private TableView<Reservation> checkInsTodayTable;
    @FXML private TableColumn<Reservation, String> ciGuestCol;
    @FXML private TableColumn<Reservation, String> ciRoomCol;
    @FXML private TableColumn<Reservation, String> ciStatusCol;

    @FXML private FlowPane roomStatusGrid;

    private final RoomService roomService = new RoomService();
    private final ReservationService reservationService = new ReservationService();
    private final GuestService guestService = new GuestService();
    private final BillingService billingService = new BillingService();
    private final HousekeepingService housekeepingService = new HousekeepingService();
    private final MaintenanceService maintenanceService = new MaintenanceService();

    @FXML
    public void initialize() {
        currentDateLabel.setText("Today: " + DateUtils.toDisplayDate(DateUtils.today()));
        loadStats();
        setupRecentReservationsTable();
        setupCheckInsTodayTable();
        loadRoomStatusGrid();
    }

    private void loadStats() {
        totalRoomsLabel.setText(String.valueOf(roomService.getTotalRooms()));
        availableRoomsLabel.setText(String.valueOf(roomService.getAvailableCount()));
        occupiedRoomsLabel.setText(String.valueOf(roomService.getOccupiedCount()));

        todayCheckInsLabel.setText(String.valueOf(reservationService.getCheckInsToday().size()));
        todayCheckOutsLabel.setText(String.valueOf(reservationService.getCheckOutsToday().size()));

        double monthlyRevenue = billingService.getMonthlyRevenue();
        double dailyRevenue = billingService.getDailyRevenue();
        monthlyRevenueLabel.setText(AppConfig.CURRENCY_SYMBOL + String.format("%,.2f", monthlyRevenue));
        dailyRevenueLabel.setText(AppConfig.CURRENCY_SYMBOL + String.format("%,.2f", dailyRevenue));

        totalGuestsLabel.setText(String.valueOf(guestService.getTotalGuests()));
        pendingTasksLabel.setText(String.valueOf(housekeepingService.countPendingTasks()));
        maintenanceLabel.setText(String.valueOf(maintenanceService.countByStatus("REPORTED") + maintenanceService.countByStatus("IN_PROGRESS")));

        int total = roomService.getTotalRooms();
        int occupied = roomService.getOccupiedCount() + roomService.getReservedCount();
        double rate = total > 0 ? (double) occupied / total * 100 : 0;
        occupancyRateLabel.setText(String.format("%.1f%%", rate));
    }

    private void setupRecentReservationsTable() {
        resGuestCol.setCellValueFactory(new PropertyValueFactory<>("guestName"));
        resRoomCol.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        resCheckInCol.setCellValueFactory(new PropertyValueFactory<>("checkInDate"));
        resCheckOutCol.setCellValueFactory(new PropertyValueFactory<>("checkOutDate"));
        resStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        resTotalCol.setCellValueFactory(new PropertyValueFactory<>("totalAmountFormatted"));

        List<Reservation> all = reservationService.getAllReservations();
        List<Reservation> recent = all.stream().limit(10).toList();
        recentReservationsTable.getItems().setAll(recent);
    }

    private void setupCheckInsTodayTable() {
        ciGuestCol.setCellValueFactory(new PropertyValueFactory<>("guestName"));
        ciRoomCol.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        ciStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        List<Reservation> checkIns = reservationService.getCheckInsToday();
        checkInsTodayTable.getItems().setAll(checkIns);
    }

    private void loadRoomStatusGrid() {
        if (roomStatusGrid == null) return;
        roomStatusGrid.getChildren().clear();
        List<Room> rooms = roomService.getAllRooms();
        for (Room room : rooms) {
            VBox card = createRoomCard(room);
            roomStatusGrid.getChildren().add(card);
        }
    }

    private VBox createRoomCard(Room room) {
        VBox card = new VBox(3);
        card.setPrefWidth(70);
        card.setPrefHeight(55);
        card.getStyleClass().add("room-status-card");
        card.getStyleClass().add(getRoomStatusClass(room.getStatus()));

        Label numLabel = new Label(room.getRoomNumber());
        numLabel.getStyleClass().add("room-card-number");

        Label statusLabel = new Label(room.getStatus().substring(0, Math.min(3, room.getStatus().length())));
        statusLabel.getStyleClass().add("room-card-status");

        Label typeLabel = new Label(room.getType().substring(0, Math.min(3, room.getType().length())));
        typeLabel.getStyleClass().add("room-card-type");

        card.getChildren().addAll(numLabel, statusLabel, typeLabel);
        return card;
    }

    private String getRoomStatusClass(String status) {
        return switch (status) {
            case "AVAILABLE" -> "room-available";
            case "OCCUPIED" -> "room-occupied";
            case "RESERVED" -> "room-reserved";
            case "MAINTENANCE" -> "room-maintenance";
            case "CLEANING" -> "room-cleaning";
            default -> "room-available";
        };
    }

    @FXML
    private void handleRefresh() {
        loadStats();
        setupRecentReservationsTable();
        setupCheckInsTodayTable();
        loadRoomStatusGrid();
    }
}
