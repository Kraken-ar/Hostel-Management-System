package com.softtechnology.hms.controllers;

import com.softtechnology.hms.models.Invoice;
import com.softtechnology.hms.models.Payment;
import com.softtechnology.hms.models.Reservation;
import com.softtechnology.hms.services.BillingService;
import com.softtechnology.hms.services.ReservationService;
import com.softtechnology.hms.utils.AlertUtils;
import com.softtechnology.hms.utils.DateUtils;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import java.util.List;
import java.util.Optional;

public class BillingController {

    @FXML private TableView<Invoice> invoiceTable;
    @FXML private TableColumn<Invoice, String> colInvNumber;
    @FXML private TableColumn<Invoice, String> colGuest;
    @FXML private TableColumn<Invoice, String> colRoom;
    @FXML private TableColumn<Invoice, String> colIssueDate;
    @FXML private TableColumn<Invoice, String> colSubtotal;
    @FXML private TableColumn<Invoice, String> colTax;
    @FXML private TableColumn<Invoice, String> colTotal;
    @FXML private TableColumn<Invoice, String> colStatus;

    @FXML private TableView<Payment> paymentTable;
    @FXML private TableColumn<Payment, String> colPayDate;
    @FXML private TableColumn<Payment, String> colPayAmount;
    @FXML private TableColumn<Payment, String> colPayMethod;
    @FXML private TableColumn<Payment, String> colPayRef;
    @FXML private TableColumn<Payment, String> colPayStatus;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusFilter;
    @FXML private ComboBox<String> periodFilter;
    @FXML private Label periodLabel;
    @FXML private Label totalRevenueLabel;
    @FXML private Label monthlyRevenueLabel;
    @FXML private Label pendingInvoicesLabel;

    private final BillingService billingService = new BillingService();
    private final ReservationService reservationService = new ReservationService();

    @FXML
    public void initialize() {
        setupInvoiceTable();
        setupPaymentTable();
        setupFilters();
        loadData();

        invoiceTable.getSelectionModel().selectedItemProperty().addListener((obs, old, inv) -> {
            if (inv != null) loadPayments(inv.getId());
            else paymentTable.getItems().clear();
        });
    }

    private void setupInvoiceTable() {
        colInvNumber.setCellValueFactory(new PropertyValueFactory<>("invoiceNumber"));
        colGuest.setCellValueFactory(new PropertyValueFactory<>("guestName"));
        colRoom.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        colIssueDate.setCellValueFactory(new PropertyValueFactory<>("issueDate"));
        colSubtotal.setCellValueFactory(new PropertyValueFactory<>("subtotalFormatted"));
        colTax.setCellValueFactory(new PropertyValueFactory<>("taxFormatted"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalAmountFormatted"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) { setText(null); setStyle(""); return; }
                setText(status);
                setStyle(switch (status) {
                    case "PAID" -> "-fx-text-fill: #2e7d32; -fx-font-weight: bold;";
                    case "PENDING" -> "-fx-text-fill: #e65100; -fx-font-weight: bold;";
                    case "OVERDUE" -> "-fx-text-fill: #c62828; -fx-font-weight: bold;";
                    case "PARTIALLY_PAID" -> "-fx-text-fill: #1565c0; -fx-font-weight: bold;";
                    default -> "";
                });
            }
        });
    }

    private void setupPaymentTable() {
        colPayDate.setCellValueFactory(new PropertyValueFactory<>("paymentDate"));
        colPayAmount.setCellValueFactory(new PropertyValueFactory<>("amountFormatted"));
        colPayMethod.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));
        colPayRef.setCellValueFactory(new PropertyValueFactory<>("referenceNumber"));
        colPayStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
    }

    // Statuses that are inherently bounded — no period filter needed
    private static final java.util.Set<String> ACTIVE_STATUSES =
        java.util.Set.of("UNPAID", "PENDING", "PARTIALLY_PAID");

    private void setupFilters() {
        statusFilter.setItems(FXCollections.observableArrayList(
            "UNPAID","ALL","PENDING","PAID","PARTIALLY_PAID","OVERDUE","CANCELLED","REFUNDED"
        ));
        statusFilter.setValue("UNPAID");
        statusFilter.setOnAction(e -> { updatePeriodState(); loadData(); });

        periodFilter.setItems(FXCollections.observableArrayList(
            "Last 7 days","Last 30 days","Last 90 days","This year","All time"
        ));
        periodFilter.setValue("Last 30 days");
        periodFilter.setOnAction(e -> loadData());

        updatePeriodState();

        searchField.textProperty().addListener((obs, old, val) -> {
            if (val.isBlank()) loadData();
            else invoiceTable.setItems(FXCollections.observableArrayList(billingService.searchInvoices(val)));
        });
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
        List<Invoice> invoices;
        if (ACTIVE_STATUSES.contains(status)) {
            invoices = billingService.getInvoicesByStatus(status);
        } else {
            invoices = billingService.getInvoicesByStatusAndPeriod(status, periodFrom(), DateUtils.today());
        }
        invoiceTable.setItems(FXCollections.observableArrayList(invoices));
        updateStats();
    }

    private void loadPayments(int invoiceId) {
        List<Payment> payments = billingService.getPaymentsByInvoice(invoiceId);
        paymentTable.setItems(FXCollections.observableArrayList(payments));
    }

    private void updateStats() {
        totalRevenueLabel.setText("Daily: $" + String.format("%,.2f", billingService.getDailyRevenue()));
        monthlyRevenueLabel.setText("Monthly: $" + String.format("%,.2f", billingService.getMonthlyRevenue()));
        long actionRequired = invoiceTable.getItems().stream()
            .filter(i -> !i.getStatus().equals("PAID") && !i.getStatus().equals("CANCELLED") && !i.getStatus().equals("REFUNDED"))
            .count();
        pendingInvoicesLabel.setText("Need Action: " + actionRequired);
    }

    @FXML
    private void handleGenerateInvoice() {
        List<Reservation> checkedIn = reservationService.getReservationsByStatus("CHECKED_IN");
        if (checkedIn.isEmpty()) { AlertUtils.showInfo("No Active Stays", "No checked-in reservations to invoice."); return; }

        ChoiceDialog<Reservation> choiceDialog = new ChoiceDialog<>(checkedIn.get(0), checkedIn);
        choiceDialog.setTitle("Generate Invoice");
        choiceDialog.setHeaderText("Select a reservation to invoice:");
        choiceDialog.setContentText("Reservation:");

        choiceDialog.showAndWait().ifPresent(res -> {
            Optional<Invoice> existingInv = billingService.getInvoiceByReservation(res.getId());
            if (existingInv.isPresent()) {
                AlertUtils.showInfo("Invoice Exists", "An invoice already exists for this reservation (INV-" +
                    String.format("%05d", existingInv.get().getId()) + ")");
                return;
            }

            Dialog<double[]> paramDialog = new Dialog<>();
            paramDialog.setTitle("Invoice Details");
            paramDialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

            GridPane grid = new GridPane();
            grid.setHgap(12); grid.setVgap(10); grid.setPadding(new Insets(20));

            TextField discountField = new TextField("0.00");
            TextField extraField = new TextField("0.00");
            javafx.scene.control.CheckBox taxCheck = new javafx.scene.control.CheckBox(
                "Apply Tax (" + (int)(com.softtechnology.hms.config.AppConfig.TAX_RATE * 100) + "%)");
            taxCheck.setSelected(false);
            TextArea notesArea = new TextArea();
            notesArea.setPrefRowCount(2);

            grid.addRow(0, new Label("Discount ($):"), discountField);
            grid.addRow(1, new Label("Extra Charges ($):"), extraField);
            grid.addRow(2, new Label("Tax:"), taxCheck);
            grid.addRow(3, new Label("Notes:"), notesArea);
            paramDialog.getDialogPane().setContent(grid);

            paramDialog.setResultConverter(btn -> {
                if (btn == ButtonType.OK) {
                    try {
                        return new double[]{
                            Double.parseDouble(discountField.getText()),
                            Double.parseDouble(extraField.getText()),
                            taxCheck.isSelected() ? 1.0 : 0.0
                        };
                    } catch (Exception e) { return new double[]{0, 0, 0}; }
                }
                return null;
            });

            paramDialog.showAndWait().ifPresent(params -> {
                boolean applyTax = params[2] == 1.0;
                Invoice inv = billingService.generateInvoice(res.getId(), params[0], params[1], notesArea.getText().trim(), applyTax);
                if (inv != null) { AlertUtils.showSuccess("Invoice " + inv.getInvoiceNumber() + " generated"); loadData(); }
                else AlertUtils.showError("Failed to generate invoice");
            });
        });
    }

    @FXML
    private void handleRecordPayment() {
        Invoice sel = invoiceTable.getSelectionModel().getSelectedItem();
        if (sel == null) { AlertUtils.showWarning("No Selection", "Please select an invoice."); return; }
        if (sel.getStatus().equals("PAID")) { AlertUtils.showInfo("Already Paid", "This invoice is already fully paid."); return; }

        // Compute balance BEFORE opening the dialog so the default and header are accurate
        double alreadyPaid = sel.getTotalAmount() - billingService.getRemainingBalance(sel.getId());
        double remaining   = billingService.getRemainingBalance(sel.getId());

        Dialog<String[]> dialog = new Dialog<>();
        dialog.setTitle("Record Payment - " + sel.getInvoiceNumber());
        dialog.setHeaderText(String.format(
            "Invoice total:  $%.2f\nAlready paid:   $%.2f\nRemaining due:  $%.2f",
            sel.getTotalAmount(), alreadyPaid, remaining));
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(10); grid.setPadding(new Insets(20));

        // Default to the exact remaining balance — not the full invoice total
        TextField amountField = new TextField(String.format("%.2f", remaining));
        ComboBox<String> methodBox = new ComboBox<>(FXCollections.observableArrayList(
            "CASH","CREDIT_CARD","DEBIT_CARD","BANK_TRANSFER","ONLINE","OTHER"));
        methodBox.setValue("CASH");
        TextField refField = new TextField();
        TextArea notesArea = new TextArea();
        notesArea.setPrefRowCount(2);

        grid.addRow(0, new Label("Amount ($):"), amountField);
        grid.addRow(1, new Label("Method:"), methodBox);
        grid.addRow(2, new Label("Reference #:"), refField);
        grid.addRow(3, new Label("Notes:"), notesArea);
        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                return new String[]{
                    amountField.getText().trim(),
                    methodBox.getValue(),
                    refField.getText().trim(),
                    notesArea.getText().trim()
                };
            }
            return null;
        });

        dialog.showAndWait().ifPresent(data -> {
            try {
                double amount = Double.parseDouble(data[0]);
                String err = billingService.processPayment(sel.getId(), amount, data[1], data[2], data[3]);
                if (err == null) { AlertUtils.showSuccess("Payment recorded successfully"); loadData(); }
                else AlertUtils.showError(err);
            } catch (NumberFormatException ex) {
                AlertUtils.showError("Invalid amount");
            }
        });
    }

    @FXML private void handleRefresh() { loadData(); }
}
