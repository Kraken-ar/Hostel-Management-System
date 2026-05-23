package com.softtechnology.hms.services;

import com.softtechnology.hms.app.SessionManager;
import com.softtechnology.hms.models.MaintenanceLog;
import com.softtechnology.hms.repositories.MaintenanceRepository;
import com.softtechnology.hms.repositories.RoomRepository;
import com.softtechnology.hms.utils.DateUtils;
import java.util.List;
import java.util.Optional;

public class MaintenanceService {

    private final MaintenanceRepository maintenanceRepository = new MaintenanceRepository();
    private final RoomRepository roomRepository = new RoomRepository();

    public List<MaintenanceLog> getAllLogs() {
        return maintenanceRepository.findAll();
    }

    public List<MaintenanceLog> getLogsByStatus(String status) {
        if (status == null || status.equals("ALL")) return getAllLogs();
        if (status.equals("ACTIVE")) return maintenanceRepository.findActive();
        return maintenanceRepository.findByStatus(status);
    }

    public List<MaintenanceLog> getLogsByStatusAndPeriod(String status, String from, String to) {
        return maintenanceRepository.findByStatusInDateRange(status, from, to);
    }

    public List<MaintenanceLog> getLogsByRoom(int roomId) {
        return maintenanceRepository.findByRoomId(roomId);
    }

    public Optional<MaintenanceLog> getLogById(int id) {
        return maintenanceRepository.findById(id);
    }

    public String reportIssue(MaintenanceLog log) {
        if (log.getRoomId() <= 0) return "Room is required";
        if (log.getIssueType() == null || log.getIssueType().isBlank()) return "Issue type is required";
        if (log.getDescription() == null || log.getDescription().isBlank()) return "Description is required";

        log.setReportedByUserId(SessionManager.getInstance().getCurrentUser().getId());
        log.setReportedDate(DateUtils.nowDatetime());
        log.setStatus("REPORTED");
        if (log.getPriority() == null) log.setPriority("NORMAL");

        int id = maintenanceRepository.save(log);
        if (id <= 0) return "Failed to create maintenance log";

        // Mark the room as under maintenance if priority is HIGH or URGENT
        if (log.getPriority().equals("HIGH") || log.getPriority().equals("URGENT")) {
            roomRepository.updateStatus(log.getRoomId(), "MAINTENANCE");
        }

        return null;
    }

    public String updateLog(MaintenanceLog log) {
        if (log.getId() <= 0) return "Invalid log";
        maintenanceRepository.save(log);
        return null;
    }

    public String startWork(int logId) {
        Optional<MaintenanceLog> logOpt = maintenanceRepository.findById(logId);
        if (logOpt.isEmpty()) return "Log not found";
        maintenanceRepository.updateStatus(logId, "IN_PROGRESS", null);
        roomRepository.updateStatus(logOpt.get().getRoomId(), "MAINTENANCE");
        return null;
    }

    public String completeWork(int logId) {
        Optional<MaintenanceLog> logOpt = maintenanceRepository.findById(logId);
        if (logOpt.isEmpty()) return "Log not found";

        maintenanceRepository.updateStatus(logId, "COMPLETED", DateUtils.nowDatetime());
        roomRepository.updateStatus(logOpt.get().getRoomId(), "CLEANING");
        return null;
    }

    public String cancelLog(int logId) {
        Optional<MaintenanceLog> logOpt = maintenanceRepository.findById(logId);
        if (logOpt.isEmpty()) return "Log not found";
        maintenanceRepository.updateStatus(logId, "CANCELLED", null);
        roomRepository.updateStatus(logOpt.get().getRoomId(), "AVAILABLE");
        return null;
    }

    public String deleteLog(int logId) {
        maintenanceRepository.delete(logId);
        return null;
    }

    public int countByStatus(String status) {
        return maintenanceRepository.countByStatus(status);
    }
}
