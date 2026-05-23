package com.softtechnology.hms.models;

public class HousekeepingTask {

    public enum TaskType {
        CLEANING, TURNDOWN, DEEP_CLEAN, INSPECTION, RESTOCKING;

        public String getDisplayName() {
            return switch (this) {
                case CLEANING -> "Room Cleaning";
                case TURNDOWN -> "Turndown Service";
                case DEEP_CLEAN -> "Deep Clean";
                case INSPECTION -> "Inspection";
                case RESTOCKING -> "Restocking";
            };
        }
    }

    public enum Status {
        PENDING, IN_PROGRESS, COMPLETED, SKIPPED;

        public String getDisplayName() {
            return switch (this) {
                case PENDING -> "Pending";
                case IN_PROGRESS -> "In Progress";
                case COMPLETED -> "Completed";
                case SKIPPED -> "Skipped";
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
    private Integer assignedUserId;
    private String taskType;
    private String scheduledDate;
    private String completedDate;
    private String status;
    private String priority;
    private String notes;
    private String createdAt;

    // Display fields
    private String roomNumber;
    private String assignedUserName;

    public HousekeepingTask() {}

    public HousekeepingTask(int id, int roomId, Integer assignedUserId, String taskType,
                            String scheduledDate, String completedDate, String status,
                            String priority, String notes, String createdAt) {
        this.id = id;
        this.roomId = roomId;
        this.assignedUserId = assignedUserId;
        this.taskType = taskType;
        this.scheduledDate = scheduledDate;
        this.completedDate = completedDate;
        this.status = status;
        this.priority = priority;
        this.notes = notes;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }

    public Integer getAssignedUserId() { return assignedUserId; }
    public void setAssignedUserId(Integer assignedUserId) { this.assignedUserId = assignedUserId; }

    public String getTaskType() { return taskType; }
    public void setTaskType(String taskType) { this.taskType = taskType; }

    public String getScheduledDate() { return scheduledDate; }
    public void setScheduledDate(String scheduledDate) { this.scheduledDate = scheduledDate; }

    public String getCompletedDate() { return completedDate; }
    public void setCompletedDate(String completedDate) { this.completedDate = completedDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public String getAssignedUserName() { return assignedUserName != null ? assignedUserName : "Unassigned"; }
    public void setAssignedUserName(String assignedUserName) { this.assignedUserName = assignedUserName; }

    @Override
    public String toString() {
        return taskType + " - Room " + roomNumber;
    }
}
