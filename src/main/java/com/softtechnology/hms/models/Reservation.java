package com.softtechnology.hms.models;

public class Reservation {

    public enum Status {
        PENDING, CONFIRMED, CHECKED_IN, CHECKED_OUT, CANCELLED, NO_SHOW;

        public String getDisplayName() {
            return switch (this) {
                case PENDING -> "Pending";
                case CONFIRMED -> "Confirmed";
                case CHECKED_IN -> "Checked In";
                case CHECKED_OUT -> "Checked Out";
                case CANCELLED -> "Cancelled";
                case NO_SHOW -> "No Show";
            };
        }

        public String getCssClass() {
            return switch (this) {
                case PENDING -> "status-pending";
                case CONFIRMED -> "status-confirmed";
                case CHECKED_IN -> "status-checkedin";
                case CHECKED_OUT -> "status-checkedout";
                case CANCELLED -> "status-cancelled";
                case NO_SHOW -> "status-noshow";
            };
        }
    }

    private int id;
    private int guestId;
    private int roomId;
    private String checkInDate;
    private String checkOutDate;
    private String status;
    private int adults;
    private int children;
    private double totalAmount;
    private String specialRequests;
    private String notes;
    private String createdAt;
    private String updatedAt;

    // Display-only fields (joined from other tables)
    private String guestName;
    private String roomNumber;
    private String roomType;

    public Reservation() {}

    public Reservation(int id, int guestId, int roomId, String checkInDate, String checkOutDate,
                       String status, int adults, int children, double totalAmount,
                       String specialRequests, String notes, String createdAt, String updatedAt) {
        this.id = id;
        this.guestId = guestId;
        this.roomId = roomId;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.status = status;
        this.adults = adults;
        this.children = children;
        this.totalAmount = totalAmount;
        this.specialRequests = specialRequests;
        this.notes = notes;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getGuestId() { return guestId; }
    public void setGuestId(int guestId) { this.guestId = guestId; }

    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }

    public String getCheckInDate() { return checkInDate; }
    public void setCheckInDate(String checkInDate) { this.checkInDate = checkInDate; }

    public String getCheckOutDate() { return checkOutDate; }
    public void setCheckOutDate(String checkOutDate) { this.checkOutDate = checkOutDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getAdults() { return adults; }
    public void setAdults(int adults) { this.adults = adults; }

    public int getChildren() { return children; }
    public void setChildren(int children) { this.children = children; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public String getSpecialRequests() { return specialRequests; }
    public void setSpecialRequests(String specialRequests) { this.specialRequests = specialRequests; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

    public String getGuestName() { return guestName; }
    public void setGuestName(String guestName) { this.guestName = guestName; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }

    public String getTotalAmountFormatted() { return String.format("$%.2f", totalAmount); }
    public String getGuestsDisplay() { return adults + " adults" + (children > 0 ? ", " + children + " children" : ""); }

    @Override
    public String toString() {
        return "Reservation #" + id + " - " + guestName;
    }
}
