package com.softtechnology.hms.models;

public class Payment {

    public enum Method {
        CASH, CREDIT_CARD, DEBIT_CARD, BANK_TRANSFER, ONLINE, OTHER;

        public String getDisplayName() {
            return switch (this) {
                case CASH -> "Cash";
                case CREDIT_CARD -> "Credit Card";
                case DEBIT_CARD -> "Debit Card";
                case BANK_TRANSFER -> "Bank Transfer";
                case ONLINE -> "Online Payment";
                case OTHER -> "Other";
            };
        }
    }

    public enum Status {
        PENDING, COMPLETED, FAILED, REFUNDED;

        public String getDisplayName() {
            return switch (this) {
                case PENDING -> "Pending";
                case COMPLETED -> "Completed";
                case FAILED -> "Failed";
                case REFUNDED -> "Refunded";
            };
        }
    }

    private int id;
    private int invoiceId;
    private double amount;
    private String paymentDate;
    private String paymentMethod;
    private String referenceNumber;
    private String status;
    private String notes;
    private String createdAt;

    // Display fields
    private String guestName;
    private String invoiceNumber;

    public Payment() {}

    public Payment(int id, int invoiceId, double amount, String paymentDate, String paymentMethod,
                   String referenceNumber, String status, String notes, String createdAt) {
        this.id = id;
        this.invoiceId = invoiceId;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.paymentMethod = paymentMethod;
        this.referenceNumber = referenceNumber;
        this.status = status;
        this.notes = notes;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getInvoiceId() { return invoiceId; }
    public void setInvoiceId(int invoiceId) { this.invoiceId = invoiceId; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getPaymentDate() { return paymentDate; }
    public void setPaymentDate(String paymentDate) { this.paymentDate = paymentDate; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getReferenceNumber() { return referenceNumber; }
    public void setReferenceNumber(String referenceNumber) { this.referenceNumber = referenceNumber; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getGuestName() { return guestName; }
    public void setGuestName(String guestName) { this.guestName = guestName; }

    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }

    public String getAmountFormatted() { return String.format("$%.2f", amount); }

    @Override
    public String toString() {
        return "Payment #" + id + " - $" + String.format("%.2f", amount);
    }
}
