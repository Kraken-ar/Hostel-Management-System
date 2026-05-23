package com.softtechnology.hms.models;

public class MaintenanceLog {

    public enum IssueType {
        PLUMBING, ELECTRICAL, HVAC, FURNITURE, APPLIANCE, STRUCTURAL, OTHER;

        public String getDisplayName() {
            return switch (this) {
                case PLUMBING -> "Plumbing";
                case ELECTRICAL -> "Electrical";
                case HVAC -> "HVAC";
                case FURNITURE -> "Furniture";
                case APPLIANCE -> "Appliance";
                case STRUCTURAL -> "Structural";
                case OTHER -> "Other";
            };
        }
    }

    public enum Status {
        REPORTED, IN_PROGRESS, COMPLETED, CANCELLED;

        public String getDisplayName() {
            return switch (this) {
                case REPORTED -> "Reported";
                case IN_PROGRESS -> "In Progress";
                case COMPLETED -> "Completed";
                case CANCELLED -> "Cancelled";
            };
        }
    }

    public enum Priority {
        LOW, NORMAL, HIGH, URGENT;

        public String getDisplayName() {
            return switch (this) {
                case LOW -> "Low";
                case NORMAL -> "Normal";
                case HIGH -> "High";
                case URGENT -> "Urgent";
            };
        }
    }

    private int id;
    private int roomId;
    private int reportedByUserId;
    private Integer assignedToUserId;
    private String issueType;
    private String description;
    private String reportedDate;
    private String completedDate;
    private String status;
    private String priority;
    private double cost;
    private String notes;
    private String createdAt;

    // Display fields
    private String roomNumber;
    private String reportedByName;
    private String assignedToName;

    public MaintenanceLog() {}

    public MaintenanceLog(int id, int roomId, int reportedByUserId, Integer assignedToUserId,
                          String issueType, String description, String reportedDate,
                          String completedDate, String status, String priority,
                          double cost, String notes, String createdAt) {
        this.id = id;
        this.roomId = roomId;
        this.reportedByUserId = reportedByUserId;
        this.assignedToUserId = assignedToUserId;
        this.issueType = issueType;
        this.description = description;
        this.reportedDate = reportedDate;
        this.completedDate = completedDate;
        this.status = status;
        this.priority = priority;
        this.cost = cost;
        this.notes = notes;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }

    public int getReportedByUserId() { return reportedByUserId; }
    public void setReportedByUserId(int reportedByUserId) { this.reportedByUserId = reportedByUserId; }

    public Integer getAssignedToUserId() { return assignedToUserId; }
    public void setAssignedToUserId(Integer assignedToUserId) { this.assignedToUserId = assignedToUserId; }

    public String getIssueType() { return issueType; }
    public void setIssueType(String issueType) { this.issueType = issueType; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getReportedDate() { return reportedDate; }
    public void setReportedDate(String reportedDate) { this.reportedDate = reportedDate; }

    public String getCompletedDate() { return completedDate; }
    public void setCompletedDate(String completedDate) { this.completedDate = completedDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public double getCost() { return cost; }
    public void setCost(double cost) { this.cost = cost; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public String getReportedByName() { return reportedByName; }
    public void setReportedByName(String reportedByName) { this.reportedByName = reportedByName; }

    public String getAssignedToName() { return assignedToName != null ? assignedToName : "Unassigned"; }
    public void setAssignedToName(String assignedToName) { this.assignedToName = assignedToName; }

    public String getCostFormatted() { return String.format("$%.2f", cost); }

    @Override
    public String toString() {
        return issueType + " - Room " + roomNumber + " (" + status + ")";
    }
}
