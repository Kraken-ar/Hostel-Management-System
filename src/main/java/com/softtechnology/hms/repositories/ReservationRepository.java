package com.softtechnology.hms.repositories;

import com.softtechnology.hms.database.DatabaseManager;
import com.softtechnology.hms.models.Reservation;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ReservationRepository {

    private Connection getConn() {
        return DatabaseManager.getInstance().getConnection();
    }

    private Reservation mapRow(ResultSet rs) throws SQLException {
        Reservation r = new Reservation(
            rs.getInt("id"),
            rs.getInt("guest_id"),
            rs.getInt("room_id"),
            rs.getString("check_in_date"),
            rs.getString("check_out_date"),
            rs.getString("status"),
            rs.getInt("adults"),
            rs.getInt("children"),
            rs.getDouble("total_amount"),
            rs.getString("special_requests"),
            rs.getString("notes"),
            rs.getString("created_at"),
            rs.getString("updated_at")
        );
        try { r.setGuestName(rs.getString("guest_name")); } catch (SQLException ignored) {}
        try { r.setRoomNumber(rs.getString("room_number")); } catch (SQLException ignored) {}
        try { r.setRoomType(rs.getString("room_type")); } catch (SQLException ignored) {}
        return r;
    }

    private static final String SELECT_WITH_JOIN = """
        SELECT r.*, (g.first_name || ' ' || g.last_name) AS guest_name,
               rm.room_number, rm.type AS room_type
        FROM reservations r
        JOIN guests g ON r.guest_id = g.id
        JOIN rooms rm ON r.room_id = rm.id
        """;

    public Optional<Reservation> findById(int id) {
        String sql = SELECT_WITH_JOIN + "WHERE r.id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return Optional.empty();
    }

    public List<Reservation> findAll() {
        List<Reservation> list = new ArrayList<>();
        String sql = SELECT_WITH_JOIN + "ORDER BY r.check_in_date DESC";
        try (Statement stmt = getConn().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Reservation> findByStatus(String status) {
        List<Reservation> list = new ArrayList<>();
        String sql = SELECT_WITH_JOIN + "WHERE r.status = ? ORDER BY r.check_in_date DESC";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Reservation> findActive() {
        List<Reservation> list = new ArrayList<>();
        String sql = SELECT_WITH_JOIN + "WHERE r.status IN ('CONFIRMED','CHECKED_IN') ORDER BY r.check_in_date";
        try (Statement stmt = getConn().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /**
     * Returns reservations whose check_in_date falls within [from, to].
     * Pass status="ALL" to include every status.
     */
    public List<Reservation> findByStatusInDateRange(String status, String from, String to) {
        List<Reservation> list = new ArrayList<>();
        String where = "ALL".equals(status)
            ? "WHERE r.check_in_date BETWEEN ? AND ?"
            : "WHERE r.status = ? AND r.check_in_date BETWEEN ? AND ?";
        String sql = SELECT_WITH_JOIN + where + " ORDER BY r.check_in_date DESC";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            if ("ALL".equals(status)) { ps.setString(1, from); ps.setString(2, to); }
            else { ps.setString(1, status); ps.setString(2, from); ps.setString(3, to); }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Reservation> findByGuestId(int guestId) {
        List<Reservation> list = new ArrayList<>();
        String sql = SELECT_WITH_JOIN + "WHERE r.guest_id = ? ORDER BY r.check_in_date DESC";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, guestId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Reservation> findActiveToday(String today) {
        List<Reservation> list = new ArrayList<>();
        String sql = SELECT_WITH_JOIN + """
            WHERE r.status IN ('CONFIRMED','CHECKED_IN')
            AND r.check_in_date <= ? AND r.check_out_date >= ?
            ORDER BY r.check_in_date
            """;
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, today);
            ps.setString(2, today);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Reservation> findCheckInsToday(String today) {
        List<Reservation> list = new ArrayList<>();
        String sql = SELECT_WITH_JOIN + "WHERE r.check_in_date = ? AND r.status = 'CONFIRMED' ORDER BY r.id";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, today);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Reservation> findCheckOutsToday(String today) {
        List<Reservation> list = new ArrayList<>();
        String sql = SELECT_WITH_JOIN + "WHERE r.check_out_date = ? AND r.status = 'CHECKED_IN' ORDER BY r.id";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, today);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Reservation> search(String keyword) {
        List<Reservation> list = new ArrayList<>();
        String sql = SELECT_WITH_JOIN + """
            WHERE g.first_name LIKE ? OR g.last_name LIKE ? OR rm.room_number LIKE ? OR r.status LIKE ?
            ORDER BY r.check_in_date DESC
            """;
        String kw = "%" + keyword + "%";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) ps.setString(i, kw);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean hasConflict(int roomId, String checkIn, String checkOut, int excludeReservationId) {
        String sql = """
            SELECT COUNT(*) FROM reservations
            WHERE room_id = ? AND id != ?
            AND status NOT IN ('CANCELLED','CHECKED_OUT','NO_SHOW')
            AND check_in_date < ? AND check_out_date > ?
            """;
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, roomId);
            ps.setInt(2, excludeReservationId);
            ps.setString(3, checkOut);
            ps.setString(4, checkIn);
            ResultSet rs = ps.executeQuery();
            return rs.getInt(1) > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public int save(Reservation res) {
        if (res.getId() == 0) return insert(res);
        else { update(res); return res.getId(); }
    }

    private int insert(Reservation res) {
        String sql = """
            INSERT INTO reservations (guest_id, room_id, check_in_date, check_out_date, status, adults, children, total_amount, special_requests, notes)
            VALUES (?,?,?,?,?,?,?,?,?,?)
            """;
        try (PreparedStatement ps = getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, res.getGuestId());
            ps.setInt(2, res.getRoomId());
            ps.setString(3, res.getCheckInDate());
            ps.setString(4, res.getCheckOutDate());
            ps.setString(5, res.getStatus() != null ? res.getStatus() : "PENDING");
            ps.setInt(6, res.getAdults());
            ps.setInt(7, res.getChildren());
            ps.setDouble(8, res.getTotalAmount());
            ps.setString(9, res.getSpecialRequests());
            ps.setString(10, res.getNotes());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    private void update(Reservation res) {
        String sql = """
            UPDATE reservations SET guest_id=?, room_id=?, check_in_date=?, check_out_date=?, status=?,
            adults=?, children=?, total_amount=?, special_requests=?, notes=?, updated_at=datetime('now')
            WHERE id=?
            """;
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, res.getGuestId());
            ps.setInt(2, res.getRoomId());
            ps.setString(3, res.getCheckInDate());
            ps.setString(4, res.getCheckOutDate());
            ps.setString(5, res.getStatus());
            ps.setInt(6, res.getAdults());
            ps.setInt(7, res.getChildren());
            ps.setDouble(8, res.getTotalAmount());
            ps.setString(9, res.getSpecialRequests());
            ps.setString(10, res.getNotes());
            ps.setInt(11, res.getId());
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void updateStatus(int id, String status) {
        String sql = "UPDATE reservations SET status=?, updated_at=datetime('now') WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void delete(int id) {
        updateStatus(id, "CANCELLED");
    }

    public int countByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM reservations WHERE status = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public double sumRevenueForMonth(String yearMonth) {
        String sql = """
            SELECT COALESCE(SUM(total_amount),0) FROM reservations
            WHERE status IN ('CHECKED_OUT','CHECKED_IN')
            AND strftime('%Y-%m', check_in_date) = ?
            """;
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, yearMonth);
            ResultSet rs = ps.executeQuery();
            return rs.getDouble(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
}
