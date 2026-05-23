package com.softtechnology.hms.repositories;

import com.softtechnology.hms.database.DatabaseManager;
import com.softtechnology.hms.models.Room;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RoomRepository {

    private Connection getConn() {
        return DatabaseManager.getInstance().getConnection();
    }

    private Room mapRow(ResultSet rs) throws SQLException {
        return new Room(
            rs.getInt("id"),
            rs.getString("room_number"),
            rs.getInt("floor"),
            rs.getString("type"),
            rs.getInt("capacity"),
            rs.getDouble("price_per_night"),
            rs.getString("status"),
            rs.getString("amenities"),
            rs.getString("notes"),
            rs.getString("created_at")
        );
    }

    public Optional<Room> findById(int id) {
        String sql = "SELECT * FROM rooms WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return Optional.empty();
    }

    public Optional<Room> findByRoomNumber(String roomNumber) {
        String sql = "SELECT * FROM rooms WHERE room_number = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, roomNumber);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return Optional.empty();
    }

    public List<Room> findAll() {
        List<Room> list = new ArrayList<>();
        String sql = "SELECT * FROM rooms ORDER BY floor, room_number";
        try (Statement stmt = getConn().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Room> findByStatus(String status) {
        List<Room> list = new ArrayList<>();
        String sql = "SELECT * FROM rooms WHERE status = ? ORDER BY floor, room_number";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Room> findAvailableRooms(String checkIn, String checkOut) {
        List<Room> list = new ArrayList<>();
        String sql = """
            SELECT r.* FROM rooms r
            WHERE r.status = 'AVAILABLE'
            AND r.id NOT IN (
                SELECT res.room_id FROM reservations res
                WHERE res.status NOT IN ('CANCELLED','CHECKED_OUT','NO_SHOW')
                AND res.check_in_date < ? AND res.check_out_date > ?
            )
            ORDER BY r.floor, r.room_number
            """;
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, checkOut);
            ps.setString(2, checkIn);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Room> search(String keyword) {
        List<Room> list = new ArrayList<>();
        String sql = "SELECT * FROM rooms WHERE room_number LIKE ? OR type LIKE ? OR status LIKE ? ORDER BY floor, room_number";
        String kw = "%" + keyword + "%";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, kw);
            ps.setString(2, kw);
            ps.setString(3, kw);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int save(Room room) {
        if (room.getId() == 0) return insert(room);
        else { update(room); return room.getId(); }
    }

    private int insert(Room room) {
        String sql = "INSERT INTO rooms (room_number, floor, type, capacity, price_per_night, status, amenities, notes) VALUES (?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, room.getRoomNumber());
            ps.setInt(2, room.getFloor());
            ps.setString(3, room.getType());
            ps.setInt(4, room.getCapacity());
            ps.setDouble(5, room.getPricePerNight());
            ps.setString(6, room.getStatus() != null ? room.getStatus() : "AVAILABLE");
            ps.setString(7, room.getAmenities());
            ps.setString(8, room.getNotes());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    private void update(Room room) {
        String sql = "UPDATE rooms SET room_number=?, floor=?, type=?, capacity=?, price_per_night=?, status=?, amenities=?, notes=? WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, room.getRoomNumber());
            ps.setInt(2, room.getFloor());
            ps.setString(3, room.getType());
            ps.setInt(4, room.getCapacity());
            ps.setDouble(5, room.getPricePerNight());
            ps.setString(6, room.getStatus());
            ps.setString(7, room.getAmenities());
            ps.setString(8, room.getNotes());
            ps.setInt(9, room.getId());
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void updateStatus(int roomId, String status) {
        String sql = "UPDATE rooms SET status = ? WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, roomId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void delete(int id) {
        String sql = "DELETE FROM rooms WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public int countByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM rooms WHERE status = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public int countTotal() {
        String sql = "SELECT COUNT(*) FROM rooms";
        try (Statement stmt = getConn().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public boolean roomNumberExists(String roomNumber, int excludeId) {
        String sql = "SELECT COUNT(*) FROM rooms WHERE room_number = ? AND id != ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, roomNumber);
            ps.setInt(2, excludeId);
            ResultSet rs = ps.executeQuery();
            return rs.getInt(1) > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }
}
