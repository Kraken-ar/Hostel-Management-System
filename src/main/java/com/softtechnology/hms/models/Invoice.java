package com.softtechnology.hms.models;

public class Invoice {

    public enum Status {
        PENDING, PAID, PARTIALLY_PAID, OVERDUE, CANCELLED, REFUNDED;

        public String getDisplayName() {
            return switch (this) {
                case PENDING -> "Pending";
                case PAID -> "Paid";
                case PARTIALLY_PAID -> "Partially Paid";
                case OVERDUE -> "Overdue";
                case CANCELLED -> "Cancelled";
                case REFUNDED -> "Refunded";
            };
        }
    }

    private int id;
    private int reservationId;
    private int guestId;
    private String issueDate;
    private String dueDate;
    private double subtotal;
    private double taxAmount;
    private double discountAmount;
    private double extraCharges;
    private double totalAmount;
    private String status;
    private String notes;
    private String createdAt;

    // Display fields
    private String guestName;
    private String roomNumber;

    public Invoice() {}

    public Invoice(int id, int reservationId, int guestId, String issueDate, String dueDate,
                   double subtotal, double taxAmount, double discountAmount, double extraCharges,
                   double totalAmount, String status, String notes, String createdAt) {
        this.id = id;
        this.reservationId = reservationId;
        this.guestId = guestId;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.subtotal = subtotal;
        this.taxAmount = taxAmount;
        this.discountAmount = discountAmount;
        this.extraCharges = extraCharges;
        this.totalAmount = totalAmount;
        this.status = status;
        this.notes = notes;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getReservationId() { return reservationId; }
    public void setReservationId(int reservationId) { this.reservationId = reservationId; }

    public int getGuestId() { return guestId; }
    public void setGuestId(int guestId) { this.guestId = guestId; }

    public String getIssueDate() { return issueDate; }
    public void setIssueDate(String issueDate) { this.issueDate = issueDate; }

    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }

    public double getTaxAmount() { return taxAmount; }
    public void setTaxAmount(double taxAmount) { this.taxAmount = taxAmount; }

    public double getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(double discountAmount) { this.discountAmount = discountAmount; }

    public double getExtraCharges() { return extraCharges; }
    public void setExtraCharges(double extraCharges) { this.extraCharges = extraCharges; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getGuestName() { return guestName; }
    public void setGuestName(String guestName) { this.guestName = guestName; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public String getTotalAmountFormatted() { return String.format("$%.2f", totalAmount); }
    public String getSubtotalFormatted() { return String.format("$%.2f", subtotal); }
    public String getTaxFormatted() { return String.format("$%.2f", taxAmount); }
    public String getDiscountFormatted() { return String.format("$%.2f", discountAmount); }
    public String getExtraChargesFormatted() { return String.format("$%.2f", extraCharges); }
    public String getInvoiceNumber() { return String.format("INV-%05d", id); }

    @Override
    public String toString() {
        return getInvoiceNumber() + " - " + guestName;
    }
}
