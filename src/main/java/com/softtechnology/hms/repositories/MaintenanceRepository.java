package com.softtechnology.hms.repositories;

import com.softtechnology.hms.database.DatabaseManager;
import com.softtechnology.hms.models.MaintenanceLog;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MaintenanceRepository {

    private Connection getConn() {
        return DatabaseManager.getInstance().getConnection();
    }

    private MaintenanceLog mapRow(ResultSet rs) throws SQLException {
        MaintenanceLog log = new MaintenanceLog(
            rs.getInt("id"),
            rs.getInt("room_id"),
            rs.getInt("reported_by_user_id"),
            rs.getObject("assigned_to_user_id") != null ? rs.getInt("assigned_to_user_id") : null,
            rs.getString("issue_type"),
            rs.getString("description"),
            rs.getString("reported_date"),
            rs.getString("completed_date"),
            rs.getString("status"),
            rs.getString("priority"),
            rs.getDouble("cost"),
            rs.getString("notes"),
            rs.getString("created_at")
        );
        try { log.setRoomNumber(rs.getString("room_number")); } catch (SQLException ignored) {}
        try { log.setReportedByName(rs.getString("reported_by_name")); } catch (SQLException ignored) {}
        try { log.setAssignedToName(rs.getString("assigned_to_name")); } catch (SQLException ignored) {}
        return log;
    }

    private static final String SELECT_WITH_JOIN = """
        SELECT ml.*, r.room_number,
               u1.full_name AS reported_by_name,
               u2.full_name AS assigned_to_name
        FROM maintenance_logs ml
        JOIN rooms r ON ml.room_id = r.id
        JOIN users u1 ON ml.reported_by_user_id = u1.id
        LEFT JOIN users u2 ON ml.assigned_to_user_id = u2.id
        """;

    public Optional<MaintenanceLog> findById(int id) {
        String sql = SELECT_WITH_JOIN + "WHERE ml.id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return Optional.empty();
    }

    public List<MaintenanceLog> findAll() {
        List<MaintenanceLog> list = new ArrayList<>();
        String sql = SELECT_WITH_JOIN + "ORDER BY ml.reported_date DESC";
        try (Statement stmt = getConn().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<MaintenanceLog> findByStatus(String status) {
        List<MaintenanceLog> list = new ArrayList<>();
        String sql = SELECT_WITH_JOIN + "WHERE ml.status = ? ORDER BY ml.priority DESC, ml.reported_date DESC";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<MaintenanceLog> findActive() {
        List<MaintenanceLog> list = new ArrayList<>();
        String sql = SELECT_WITH_JOIN + "WHERE ml.status IN ('REPORTED','IN_PROGRESS') ORDER BY ml.priority DESC, ml.reported_date DESC";
        try (Statement stmt = getConn().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /**
     * Returns maintenance logs whose reported_date falls within [from, to].
     * Pass status="ALL" to include every status.
     */
    public List<MaintenanceLog> findByStatusInDateRange(String status, String from, String to) {
        List<MaintenanceLog> list = new ArrayList<>();
        String where = "ALL".equals(status)
            ? "WHERE ml.reported_date BETWEEN ? AND ?"
            : "WHERE ml.status = ? AND ml.reported_date BETWEEN ? AND ?";
        String sql = SELECT_WITH_JOIN + where + " ORDER BY ml.reported_date DESC";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            if ("ALL".equals(status)) { ps.setString(1, from); ps.setString(2, to); }
            else { ps.setString(1, status); ps.setString(2, from); ps.setString(3, to); }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<MaintenanceLog> findByRoomId(int roomId) {
        List<MaintenanceLog> list = new ArrayList<>();
        String sql = SELECT_WITH_JOIN + "WHERE ml.room_id = ? ORDER BY ml.reported_date DESC";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, roomId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int save(MaintenanceLog log) {
        if (log.getId() == 0) return insert(log);
        else { update(log); return log.getId(); }
    }

    private int insert(MaintenanceLog log) {
        String sql = """
            INSERT INTO maintenance_logs (room_id, reported_by_user_id, assigned_to_user_id, issue_type, description, reported_date, status, priority, cost, notes)
            VALUES (?,?,?,?,?,?,?,?,?,?)
            """;
        try (PreparedStatement ps = getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, log.getRoomId());
            ps.setInt(2, log.getReportedByUserId());
            if (log.getAssignedToUserId() != null) ps.setInt(3, log.getAssignedToUserId());
            else ps.setNull(3, Types.INTEGER);
            ps.setString(4, log.getIssueType());
            ps.setString(5, log.getDescription());
            ps.setString(6, log.getReportedDate());
            ps.setString(7, log.getStatus() != null ? log.getStatus() : "REPORTED");
            ps.setString(8, log.getPriority() != null ? log.getPriority() : "NORMAL");
            ps.setDouble(9, log.getCost());
            ps.setString(10, log.getNotes());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    private void update(MaintenanceLog log) {
        String sql = """
            UPDATE maintenance_logs SET room_id=?, assigned_to_user_id=?, issue_type=?, description=?,
            completed_date=?, status=?, priority=?, cost=?, notes=? WHERE id=?
            """;
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, log.getRoomId());
            if (log.getAssignedToUserId() != null) ps.setInt(2, log.getAssignedToUserId());
            else ps.setNull(2, Types.INTEGER);
            ps.setString(3, log.getIssueType());
            ps.setString(4, log.getDescription());
            ps.setString(5, log.getCompletedDate());
            ps.setString(6, log.getStatus());
            ps.setString(7, log.getPriority());
            ps.setDouble(8, log.getCost());
            ps.setString(9, log.getNotes());
            ps.setInt(10, log.getId());
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void updateStatus(int id, String status, String completedDate) {
        String sql = "UPDATE maintenance_logs SET status=?, completed_date=? WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, completedDate);
            ps.setInt(3, id);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void delete(int id) {
        String sql = "DELETE FROM maintenance_logs WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public int countByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM maintenance_logs WHERE status = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
}
