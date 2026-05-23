package com.softtechnology.hms.repositories;

import com.softtechnology.hms.database.DatabaseManager;
import com.softtechnology.hms.models.Payment;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PaymentRepository {

    private Connection getConn() {
        return DatabaseManager.getInstance().getConnection();
    }

    private Payment mapRow(ResultSet rs) throws SQLException {
        Payment p = new Payment(
            rs.getInt("id"),
            rs.getInt("invoice_id"),
            rs.getDouble("amount"),
            rs.getString("payment_date"),
            rs.getString("payment_method"),
            rs.getString("reference_number"),
            rs.getString("status"),
            rs.getString("notes"),
            rs.getString("created_at")
        );
        try { p.setGuestName(rs.getString("guest_name")); } catch (SQLException ignored) {}
        try {
            int invId = rs.getInt("invoice_id");
            p.setInvoiceNumber(String.format("INV-%05d", invId));
        } catch (SQLException ignored) {}
        return p;
    }

    public Optional<Payment> findById(int id) {
        String sql = """
            SELECT p.*, (g.first_name || ' ' || g.last_name) AS guest_name
            FROM payments p
            JOIN invoices i ON p.invoice_id = i.id
            JOIN guests g ON i.guest_id = g.id
            WHERE p.id = ?
            """;
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return Optional.empty();
    }

    public List<Payment> findAll() {
        List<Payment> list = new ArrayList<>();
        String sql = """
            SELECT p.*, (g.first_name || ' ' || g.last_name) AS guest_name
            FROM payments p
            JOIN invoices i ON p.invoice_id = i.id
            JOIN guests g ON i.guest_id = g.id
            ORDER BY p.payment_date DESC
            """;
        try (Statement stmt = getConn().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Payment> findByInvoiceId(int invoiceId) {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT p.* FROM payments p WHERE p.invoice_id = ? ORDER BY p.payment_date DESC";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, invoiceId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public double sumPaidForInvoice(int invoiceId) {
        String sql = "SELECT COALESCE(SUM(amount),0) FROM payments WHERE invoice_id=? AND status='COMPLETED'";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, invoiceId);
            ResultSet rs = ps.executeQuery();
            return rs.getDouble(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public int save(Payment payment) {
        if (payment.getId() == 0) return insert(payment);
        else { update(payment); return payment.getId(); }
    }

    private int insert(Payment payment) {
        String sql = "INSERT INTO payments (invoice_id, amount, payment_date, payment_method, reference_number, status, notes) VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, payment.getInvoiceId());
            ps.setDouble(2, payment.getAmount());
            ps.setString(3, payment.getPaymentDate());
            ps.setString(4, payment.getPaymentMethod());
            ps.setString(5, payment.getReferenceNumber());
            ps.setString(6, payment.getStatus() != null ? payment.getStatus() : "COMPLETED");
            ps.setString(7, payment.getNotes());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    private void update(Payment payment) {
        String sql = "UPDATE payments SET amount=?, payment_method=?, reference_number=?, status=?, notes=? WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setDouble(1, payment.getAmount());
            ps.setString(2, payment.getPaymentMethod());
            ps.setString(3, payment.getReferenceNumber());
            ps.setString(4, payment.getStatus());
            ps.setString(5, payment.getNotes());
            ps.setInt(6, payment.getId());
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void delete(int id) {
        String sql = "DELETE FROM payments WHERE id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public double sumDailyRevenue(String date) {
        String sql = "SELECT COALESCE(SUM(amount),0) FROM payments WHERE status='COMPLETED' AND date(payment_date)=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, date);
            ResultSet rs = ps.executeQuery();
            return rs.getDouble(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public double sumMonthlyRevenue(String yearMonth) {
        String sql = "SELECT COALESCE(SUM(amount),0) FROM payments WHERE status='COMPLETED' AND strftime('%Y-%m', payment_date)=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, yearMonth);
            ResultSet rs = ps.executeQuery();
            return rs.getDouble(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
}
