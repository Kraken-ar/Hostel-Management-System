package com.softtechnology.hms.repositories;

import com.softtechnology.hms.database.DatabaseManager;
import com.softtechnology.hms.models.HousekeepingTask;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class HousekeepingRepository {

    private Connection getConn() {
        return DatabaseManager.getInstance().getConnection();
    }

    private HousekeepingTask mapRow(ResultSet rs) throws SQLException {
        HousekeepingTask task = new HousekeepingTask(
            rs.getInt("id"),
            rs.getInt("room_id"),
            rs.getObject("assigned_user_id") != null ? rs.getInt("assigned_user_id") : null,
            rs.getString("task_type"),
            rs.getString("scheduled_date"),
            rs.getString("completed_date"),
            rs.getString("status"),
            rs.getString("priority"),
            rs.getString("notes"),
            rs.getString("created_at")
        );
        try { task.setRoomNumber(rs.getString("room_number")); } catch (SQLException ignored) {}
        try { task.setAssignedUserName(rs.getString("assigned_user_name")); } catch (SQLException ignored) {}
        return task;
    }

    private static final String SELECT_WITH_JOIN = """
        SELECT ht.*, r.room_number, u.full_name AS assigned_user_name
        FROM housekeeping_tasks ht
        JOIN rooms r ON ht.room_id = r.id
        LEFT JOIN users u ON ht.assigned_user_id = u.id
        """;

    public Optional<HousekeepingTask> findById(int id) {
        String sql = SELECT_WITH_JOIN + "WHERE ht.id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return Optional.empty();
    }

    public List<HousekeepingTask> findAll() {
        List<HousekeepingTask> list = new ArrayList<>();
        String sql = SELECT_WITH_JOIN + "ORDER BY ht.scheduled_date DESC, ht.priority DESC";
        try (Statement stmt = getConn().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<HousekeepingTask> findByStatus(String status) {
        List<HousekeepingTask> list = new ArrayList<>();
        String sql = SELECT_WITH_JOIN + "WHERE ht.status = ? ORDER BY ht.scheduled_date, ht.priority DESC";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<HousekeepingTask> findByDate(String date) {
        List<HousekeepingTask> list = new ArrayList<>();
        String sql = SELECT_WITH_JOIN + "WHERE ht.scheduled_date = ? ORDER BY ht.priority DESC";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, date);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<HousekeepingTask> findByAssignedUser(int userId) {
        List<HousekeepingTask> list = new ArrayList<>();
        String sql = SELECT_WITH_JOIN + "WHERE ht.assigned_user_id = ? ORDER BY ht.scheduled_date";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int save(HousekeepingTask task) {
        if (task.getId() == 0) return insert(task);
        else { update(task); return task.getId(); }
    }

    private int insert(HousekeepingTask task) {
        String sql = "INSERT INTO housekeeping_tasks (room_id, assigned_user_id, task_type, scheduled_date, status, priority, notes) VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, task.getRoomId());
            if (task.getAssignedUserId() != null) ps.setInt(2, task.getAssignedUserId());
            else ps.setNull(2, Types.INTEGER);
            ps.setString(3, task.getTaskType());
            ps.setString(4, task.getScheduledDate());
            ps.setString(5, task.getStatus() != null ? task.getStatus() : "PENDING");
            ps.setString(6, task.getPriority() != null ? task.getPriority() : "NORMAL");
            ps.setString(7, task.getNotes());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    private void update(HousekeepingTask task) {
        String sql = "UPDATE housekeeping_tasks SET room_id=?, assigned_user_id=?, task_type=?, scheduled_date=?, completed_date=?, status=?, priority=?, notes=? WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, task.getRoomId());
            if (task.getAssignedUserId() != null) ps.setInt(2, task.getAssignedUserId());
            else ps.setNull(2, Types.INTEGER);
            ps.setString(3, task.getTaskType());
            ps.setString(4, task.getScheduledDate());
            ps.setString(5, task.getCompletedDate());
            ps.setString(6, task.getStatus());
            ps.setString(7, task.getPriority());
            ps.setString(8, task.getNotes());
            ps.setInt(9, task.getId());
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void updateStatus(int id, String status, String completedDate) {
        String sql = "UPDATE housekeeping_tasks SET status=?, completed_date=? WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, completedDate);
            ps.setInt(3, id);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void delete(int id) {
        String sql = "DELETE FROM housekeeping_tasks WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public int countByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM housekeeping_tasks WHERE status = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
}
