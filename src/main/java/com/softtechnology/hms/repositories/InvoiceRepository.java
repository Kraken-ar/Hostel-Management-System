package com.softtechnology.hms.repositories;

import com.softtechnology.hms.database.DatabaseManager;
import com.softtechnology.hms.models.Invoice;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InvoiceRepository {

    private Connection getConn() {
        return DatabaseManager.getInstance().getConnection();
    }

    private Invoice mapRow(ResultSet rs) throws SQLException {
        Invoice inv = new Invoice(
            rs.getInt("id"),
            rs.getInt("reservation_id"),
            rs.getInt("guest_id"),
            rs.getString("issue_date"),
            rs.getString("due_date"),
            rs.getDouble("subtotal"),
            rs.getDouble("tax_amount"),
            rs.getDouble("discount_amount"),
            rs.getDouble("extra_charges"),
            rs.getDouble("total_amount"),
            rs.getString("status"),
            rs.getString("notes"),
            rs.getString("created_at")
        );
        try { inv.setGuestName(rs.getString("guest_name")); } catch (SQLException ignored) {}
        try { inv.setRoomNumber(rs.getString("room_number")); } catch (SQLException ignored) {}
        return inv;
    }

    private static final String SELECT_WITH_JOIN = """
        SELECT i.*, (g.first_name || ' ' || g.last_name) AS guest_name, rm.room_number
        FROM invoices i
        JOIN guests g ON i.guest_id = g.id
        JOIN reservations r ON i.reservation_id = r.id
        JOIN rooms rm ON r.room_id = rm.id
        """;

    public Optional<Invoice> findById(int id) {
        String sql = SELECT_WITH_JOIN + "WHERE i.id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return Optional.empty();
    }

    public Optional<Invoice> findByReservationId(int reservationId) {
        String sql = SELECT_WITH_JOIN + "WHERE i.reservation_id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, reservationId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return Optional.empty();
    }

    public List<Invoice> findAll() {
        List<Invoice> list = new ArrayList<>();
        String sql = SELECT_WITH_JOIN + "ORDER BY i.created_at DESC";
        try (Statement stmt = getConn().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Invoice> findByStatus(String status) {
        List<Invoice> list = new ArrayList<>();
        String sql = SELECT_WITH_JOIN + "WHERE i.status = ? ORDER BY i.created_at DESC";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Invoice> findUnpaid() {
        List<Invoice> list = new ArrayList<>();
        String sql = SELECT_WITH_JOIN + "WHERE i.status IN ('PENDING','PARTIALLY_PAID','OVERDUE') ORDER BY i.created_at DESC";
        try (Statement stmt = getConn().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /**
     * Returns invoices whose issue_date falls within [from, to].
     * Pass status="ALL" to include every status.
     */
    public List<Invoice> findByStatusInDateRange(String status, String from, String to) {
        List<Invoice> list = new ArrayList<>();
        String where = "ALL".equals(status)
            ? "WHERE i.issue_date BETWEEN ? AND ?"
            : "WHERE i.status = ? AND i.issue_date BETWEEN ? AND ?";
        String sql = SELECT_WITH_JOIN + where + " ORDER BY i.created_at DESC";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            if ("ALL".equals(status)) { ps.setString(1, from); ps.setString(2, to); }
            else { ps.setString(1, status); ps.setString(2, from); ps.setString(3, to); }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Invoice> findByGuestId(int guestId) {
        List<Invoice> list = new ArrayList<>();
        String sql = SELECT_WITH_JOIN + "WHERE i.guest_id = ? ORDER BY i.created_at DESC";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, guestId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Invoice> search(String keyword) {
        List<Invoice> list = new ArrayList<>();
        String sql = SELECT_WITH_JOIN + "WHERE g.first_name LIKE ? OR g.last_name LIKE ? OR i.status LIKE ? ORDER BY i.created_at DESC";
        String kw = "%" + keyword + "%";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, kw); ps.setString(2, kw); ps.setString(3, kw);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int save(Invoice invoice) {
        if (invoice.getId() == 0) return insert(invoice);
        else { update(invoice); return invoice.getId(); }
    }

    private int insert(Invoice invoice) {
        String sql = """
            INSERT INTO invoices (reservation_id, guest_id, issue_date, due_date, subtotal, tax_amount, discount_amount, extra_charges, total_amount, status, notes)
            VALUES (?,?,?,?,?,?,?,?,?,?,?)
            """;
        try (PreparedStatement ps = getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, invoice.getReservationId());
            ps.setInt(2, invoice.getGuestId());
            ps.setString(3, invoice.getIssueDate());
            ps.setString(4, invoice.getDueDate());
            ps.setDouble(5, invoice.getSubtotal());
            ps.setDouble(6, invoice.getTaxAmount());
            ps.setDouble(7, invoice.getDiscountAmount());
            ps.setDouble(8, invoice.getExtraCharges());
            ps.setDouble(9, invoice.getTotalAmount());
            ps.setString(10, invoice.getStatus() != null ? invoice.getStatus() : "PENDING");
            ps.setString(11, invoice.getNotes());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    private void update(Invoice invoice) {
        String sql = "UPDATE invoices SET subtotal=?, tax_amount=?, discount_amount=?, extra_charges=?, total_amount=?, status=?, notes=? WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setDouble(1, invoice.getSubtotal());
            ps.setDouble(2, invoice.getTaxAmount());
            ps.setDouble(3, invoice.getDiscountAmount());
            ps.setDouble(4, invoice.getExtraCharges());
            ps.setDouble(5, invoice.getTotalAmount());
            ps.setString(6, invoice.getStatus());
            ps.setString(7, invoice.getNotes());
            ps.setInt(8, invoice.getId());
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void updateStatus(int id, String status) {
        String sql = "UPDATE invoices SET status = ? WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public double sumRevenue(String fromDate, String toDate) {
        String sql = "SELECT COALESCE(SUM(total_amount),0) FROM invoices WHERE status='PAID' AND issue_date BETWEEN ? AND ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, fromDate);
            ps.setString(2, toDate);
            ResultSet rs = ps.executeQuery();
            return rs.getDouble(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public double sumMonthlyRevenue(String yearMonth) {
        String sql = "SELECT COALESCE(SUM(total_amount),0) FROM invoices WHERE status='PAID' AND strftime('%Y-%m', issue_date) = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, yearMonth);
            ResultSet rs = ps.executeQuery();
            return rs.getDouble(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
}
