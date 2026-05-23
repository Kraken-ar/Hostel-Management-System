package com.softtechnology.hms.models;

public class Room {

    public enum Type {
        SINGLE, DOUBLE, TWIN, SUITE, DELUXE, PRESIDENTIAL;

        public String getDisplayName() {
            return switch (this) {
                case SINGLE -> "Single";
                case DOUBLE -> "Double";
                case TWIN -> "Twin";
                case SUITE -> "Suite";
                case DELUXE -> "Deluxe";
                case PRESIDENTIAL -> "Presidential";
            };
        }
    }

    public enum Status {
        AVAILABLE, OCCUPIED, RESERVED, MAINTENANCE, CLEANING;

        public String getDisplayName() {
            return switch (this) {
                case AVAILABLE -> "Available";
                case OCCUPIED -> "Occupied";
                case RESERVED -> "Reserved";
                case MAINTENANCE -> "Maintenance";
                case CLEANING -> "Cleaning";
            };
        }

        public String getCssClass() {
            return switch (this) {
                case AVAILABLE -> "status-available";
                case OCCUPIED -> "status-occupied";
                case RESERVED -> "status-reserved";
                case MAINTENANCE -> "status-maintenance";
                case CLEANING -> "status-cleaning";
            };
        }
    }

    private int id;
    private String roomNumber;
    private int floor;
    private String type;
    private int capacity;
    private double pricePerNight;
    private String status;
    private String amenities;
    private String notes;
    private String createdAt;

    public Room() {}

    public Room(int id, String roomNumber, int floor, String type, int capacity,
                double pricePerNight, String status, String amenities, String notes, String createdAt) {
        this.id = id;
        this.roomNumber = roomNumber;
        this.floor = floor;
        this.type = type;
        this.capacity = capacity;
        this.pricePerNight = pricePerNight;
        this.status = status;
        this.amenities = amenities;
        this.notes = notes;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public int getFloor() { return floor; }
    public void setFloor(int floor) { this.floor = floor; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public double getPricePerNight() { return pricePerNight; }
    public void setPricePerNight(double pricePerNight) { this.pricePerNight = pricePerNight; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getAmenities() { return amenities; }
    public void setAmenities(String amenities) { this.amenities = amenities; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getFloorStr() { return "Floor " + floor; }
    public String getPriceFormatted() { return String.format("$%.2f", pricePerNight); }

    @Override
    public String toString() {
        return "Room " + roomNumber + " (" + type + ")";
    }
}
