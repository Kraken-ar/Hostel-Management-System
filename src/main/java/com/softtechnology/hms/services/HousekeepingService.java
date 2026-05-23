package com.softtechnology.hms.services;

import com.softtechnology.hms.models.HousekeepingTask;
import com.softtechnology.hms.repositories.HousekeepingRepository;
import com.softtechnology.hms.repositories.RoomRepository;
import com.softtechnology.hms.utils.DateUtils;
import java.util.List;
import java.util.Optional;

public class HousekeepingService {

    private final HousekeepingRepository housekeepingRepository = new HousekeepingRepository();
    private final RoomRepository roomRepository = new RoomRepository();

    public List<HousekeepingTask> getAllTasks() {
        return housekeepingRepository.findAll();
    }

    public List<HousekeepingTask> getTasksByStatus(String status) {
        if (status == null || status.equals("ALL")) return getAllTasks();
        return housekeepingRepository.findByStatus(status);
    }

    public List<HousekeepingTask> getTodaysTasks() {
        return housekeepingRepository.findByDate(DateUtils.today());
    }

    public List<HousekeepingTask> getTasksByDate(String date) {
        return housekeepingRepository.findByDate(date);
    }

    public List<HousekeepingTask> getTasksByUser(int userId) {
        return housekeepingRepository.findByAssignedUser(userId);
    }

    public Optional<HousekeepingTask> getTaskById(int id) {
        return housekeepingRepository.findById(id);
    }

    public String createTask(HousekeepingTask task) {
        if (task.getRoomId() <= 0) return "Room is required";
        if (task.getTaskType() == null || task.getTaskType().isBlank()) return "Task type is required";
        if (task.getScheduledDate() == null || task.getScheduledDate().isBlank()) return "Scheduled date is required";

        task.setStatus("PENDING");
        int id = housekeepingRepository.save(task);
        return id > 0 ? null : "Failed to create task";
    }

    public String updateTask(HousekeepingTask task) {
        if (task.getId() <= 0) return "Invalid task";
        housekeepingRepository.save(task);
        return null;
    }

    public String startTask(int taskId) {
        Optional<HousekeepingTask> taskOpt = housekeepingRepository.findById(taskId);
        if (taskOpt.isEmpty()) return "Task not found";
        housekeepingRepository.updateStatus(taskId, "IN_PROGRESS", null);
        return null;
    }

    public String completeTask(int taskId) {
        Optional<HousekeepingTask> taskOpt = housekeepingRepository.findById(taskId);
        if (taskOpt.isEmpty()) return "Task not found";

        HousekeepingTask task = taskOpt.get();
        housekeepingRepository.updateStatus(taskId, "COMPLETED", DateUtils.today());

        // If it was a cleaning task, mark the room as available
        if (task.getTaskType().equals("CLEANING") || task.getTaskType().equals("DEEP_CLEAN")) {
            roomRepository.findById(task.getRoomId()).ifPresent(room -> {
                if (room.getStatus().equals("CLEANING")) {
                    roomRepository.updateStatus(room.getId(), "AVAILABLE");
                }
            });
        }
        return null;
    }

    public String skipTask(int taskId) {
        housekeepingRepository.updateStatus(taskId, "SKIPPED", null);
        return null;
    }

    public String deleteTask(int taskId) {
        housekeepingRepository.delete(taskId);
        return null;
    }

    public int countPendingTasks() {
        return housekeepingRepository.countByStatus("PENDING");
    }

    public int countInProgressTasks() {
        return housekeepingRepository.countByStatus("IN_PROGRESS");
    }

    public int countCompletedTasks() {
        return housekeepingRepository.countByStatus("COMPLETED");
    }
}
