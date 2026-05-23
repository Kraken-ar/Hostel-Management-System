package com.softtechnology.hms.repositories;

import com.softtechnology.hms.database.DatabaseManager;
import com.softtechnology.hms.models.Guest;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GuestRepository {

    private Connection getConn() {
        return DatabaseManager.getInstance().getConnection();
    }

    private Guest mapRow(ResultSet rs) throws SQLException {
        return new Guest(
            rs.getInt("id"),
            rs.getString("first_name"),
            rs.getString("last_name"),
            rs.getString("email"),
            rs.getString("phone"),
            rs.getString("id_type"),
            rs.getString("id_number"),
            rs.getString("nationality"),
            rs.getString("address"),
            rs.getInt("vip_status") == 1,
            rs.getString("notes"),
            rs.getString("created_at")
        );
    }

    public Optional<Guest> findById(int id) {
        String sql = "SELECT * FROM guests WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return Optional.empty();
    }

    public List<Guest> findAll() {
        List<Guest> list = new ArrayList<>();
        String sql = "SELECT * FROM guests ORDER BY last_name, first_name";
        try (Statement stmt = getConn().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Guest> search(String keyword) {
        List<Guest> list = new ArrayList<>();
        String sql = """
            SELECT * FROM guests
            WHERE first_name LIKE ? OR last_name LIKE ? OR email LIKE ? OR phone LIKE ? OR id_number LIKE ?
            ORDER BY last_name, first_name
            LIMIT 150
            """;
        String kw = "%" + keyword + "%";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            for (int i = 1; i <= 5; i++) ps.setString(i, kw);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /**
     * Returns guests ordered by most-recent reservation activity, capped at {@code limit}.
     * Guests who have never stayed are ordered by creation date after those who have.
     */
    public List<Guest> findRecentlyActive(int limit) {
        List<Guest> list = new ArrayList<>();
        String sql = """
            SELECT g.* FROM guests g
            LEFT JOIN (
                SELECT guest_id, MAX(check_in_date) AS last_stay
                FROM reservations
                GROUP BY guest_id
            ) lr ON g.id = lr.guest_id
            ORDER BY COALESCE(lr.last_stay, g.created_at) DESC
            LIMIT ?
            """;
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Guest> findVipGuests() {
        List<Guest> list = new ArrayList<>();
        String sql = "SELECT * FROM guests WHERE vip_status = 1 ORDER BY last_name, first_name";
        try (Statement stmt = getConn().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int save(Guest guest) {
        if (guest.getId() == 0) return insert(guest);
        else { update(guest); return guest.getId(); }
    }

    private int insert(Guest guest) {
        String sql = "INSERT INTO guests (first_name, last_name, email, phone, id_type, id_number, nationality, address, vip_status, notes) VALUES (?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, guest.getFirstName());
            ps.setString(2, guest.getLastName());
            ps.setString(3, guest.getEmail());
            ps.setString(4, guest.getPhone());
            ps.setString(5, guest.getIdType());
            ps.setString(6, guest.getIdNumber());
            ps.setString(7, guest.getNationality());
            ps.setString(8, guest.getAddress());
            ps.setInt(9, guest.isVipStatus() ? 1 : 0);
            ps.setString(10, guest.getNotes());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    private void update(Guest guest) {
        String sql = "UPDATE guests SET first_name=?, last_name=?, email=?, phone=?, id_type=?, id_number=?, nationality=?, address=?, vip_status=?, notes=? WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, guest.getFirstName());
            ps.setString(2, guest.getLastName());
            ps.setString(3, guest.getEmail());
            ps.setString(4, guest.getPhone());
            ps.setString(5, guest.getIdType());
            ps.setString(6, guest.getIdNumber());
            ps.setString(7, guest.getNationality());
            ps.setString(8, guest.getAddress());
            ps.setInt(9, guest.isVipStatus() ? 1 : 0);
            ps.setString(10, guest.getNotes());
            ps.setInt(11, guest.getId());
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void delete(int id) {
        String sql = "DELETE FROM guests WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public int countTotal() {
        String sql = "SELECT COUNT(*) FROM guests";
        try (Statement stmt = getConn().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
}
