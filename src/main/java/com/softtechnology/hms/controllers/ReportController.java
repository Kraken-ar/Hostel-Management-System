package com.softtechnology.hms.controllers;

import com.softtechnology.hms.services.ReportService;
import com.softtechnology.hms.utils.DateUtils;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.MapValueFactory;
import javafx.scene.layout.VBox;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class ReportController {

    @FXML private BarChart<String, Number> revenueChart;
    @FXML private PieChart bookingPieChart;
    @FXML private CategoryAxis revenueXAxis;
    @FXML private NumberAxis revenueYAxis;

    @FXML private Label occupancyRateLabel;
    @FXML private Label monthlyRevenueLabel;
    @FXML private Label totalBookingsLabel;
    @FXML private Label totalRoomsLabel;

    @FXML private TableView<Map> topRoomsTable;
    @FXML private TableColumn<Map, String> colRoomNum;
    @FXML private TableColumn<Map, String> colRoomType;
    @FXML private TableColumn<Map, Integer> colRoomBookings;
    @FXML private TableColumn<Map, Double> colRoomRevenue;

    @FXML private TableView<Map> dailyReportTable;
    @FXML private TableColumn<Map, String> colDay;
    @FXML private TableColumn<Map, Integer> colTransactions;
    @FXML private TableColumn<Map, Double> colDailyRevenue;

    @FXML private ComboBox<Integer> yearFilter;
    @FXML private DatePicker fromDatePicker;
    @FXML private DatePicker toDatePicker;
    @FXML private VBox summaryBox;

    private final ReportService reportService = new ReportService();

    @FXML
    public void initialize() {
        setupYearFilter();
        setupTopRoomsTable();
        setupDailyReportTable();
        loadSummaryStats();
        loadRevenueChart(LocalDate.now().getYear());
        loadBookingPieChart();
        loadTopRooms();

        fromDatePicker.setValue(LocalDate.now().minusDays(30));
        toDatePicker.setValue(LocalDate.now());
    }

    private void setupYearFilter() {
        int currentYear = LocalDate.now().getYear();
        yearFilter.setItems(FXCollections.observableArrayList(
            currentYear, currentYear - 1, currentYear - 2));
        yearFilter.setValue(currentYear);
        yearFilter.setOnAction(e -> loadRevenueChart(yearFilter.getValue()));
    }

    private void setupTopRoomsTable() {
        colRoomNum.setCellValueFactory(new MapValueFactory<>("roomNumber"));
        colRoomType.setCellValueFactory(new MapValueFactory<>("type"));
        colRoomBookings.setCellValueFactory(new MapValueFactory<>("bookings"));
        colRoomRevenue.setCellValueFactory(new MapValueFactory<>("revenue"));
    }

    private void setupDailyReportTable() {
        colDay.setCellValueFactory(new MapValueFactory<>("date"));
        colTransactions.setCellValueFactory(new MapValueFactory<>("transactions"));
        colDailyRevenue.setCellValueFactory(new MapValueFactory<>("revenue"));
    }

    private void loadSummaryStats() {
        Map<String, Object> stats = reportService.getSummaryStats();
        occupancyRateLabel.setText(String.format("%.1f%%", (Double) stats.get("occupancyRate")));
        monthlyRevenueLabel.setText("$" + String.format("%,.2f", (Double) stats.get("monthlyRevenue")));
        totalBookingsLabel.setText(String.valueOf(stats.get("totalBookings")));
        totalRoomsLabel.setText(stats.get("availableRooms") + " / " + stats.get("totalRooms"));
    }

    private void loadRevenueChart(int year) {
        revenueChart.getData().clear();
        Map<String, Double> data = reportService.getMonthlyRevenueMap(year);
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Revenue " + year);
        data.forEach((month, revenue) -> series.getData().add(new XYChart.Data<>(month, revenue)));
        revenueChart.getData().add(series);
    }

    private void loadBookingPieChart() {
        bookingPieChart.getData().clear();
        Map<String, Integer> data = reportService.getRoomTypeBookingMap();
        data.forEach((type, count) -> {
            if (count > 0) bookingPieChart.getData().add(new PieChart.Data(type + " (" + count + ")", count));
        });
    }

    private void loadTopRooms() {
        List<Map<String, Object>> rooms = reportService.getTopRooms(10);
        topRoomsTable.getItems().setAll(rooms);
    }

    @FXML
    private void handleGenerateDailyReport() {
        LocalDate from = fromDatePicker.getValue();
        LocalDate to = toDatePicker.getValue();
        if (from == null || to == null || from.isAfter(to)) {
            return;
        }
        List<Map<String, Object>> report = reportService.getDailyRevenueReport(
            DateUtils.fromLocalDate(from), DateUtils.fromLocalDate(to));
        dailyReportTable.getItems().setAll(report);
    }

    @FXML
    private void handleRefresh() {
        loadSummaryStats();
        loadRevenueChart(yearFilter.getValue());
        loadBookingPieChart();
        loadTopRooms();
    }
}
