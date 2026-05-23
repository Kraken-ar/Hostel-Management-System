package com.softtechnology.hms.services;

import com.softtechnology.hms.database.DatabaseManager;
import com.softtechnology.hms.repositories.InvoiceRepository;
import com.softtechnology.hms.repositories.PaymentRepository;
import com.softtechnology.hms.repositories.ReservationRepository;
import com.softtechnology.hms.repositories.RoomRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReportService {

    private final ReservationRepository reservationRepository = new ReservationRepository();
    private final InvoiceRepository invoiceRepository = new InvoiceRepository();
    private final PaymentRepository paymentRepository = new PaymentRepository();
    private final RoomRepository roomRepository = new RoomRepository();

    public Map<String, Double> getMonthlyRevenueMap(int year) {
        Map<String, Double> data = new LinkedHashMap<>();
        String[] months = {"Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"};
        Connection conn = DatabaseManager.getInstance().getConnection();
        String sql = """
            SELECT strftime('%m', payment_date) AS month, COALESCE(SUM(amount),0) AS revenue
            FROM payments
            WHERE status='COMPLETED' AND strftime('%Y', payment_date) = ?
            GROUP BY month ORDER BY month
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, String.valueOf(year));
            ResultSet rs = ps.executeQuery();
            for (String m : months) data.put(m, 0.0);
            while (rs.next()) {
                int monthIdx = Integer.parseInt(rs.getString("month")) - 1;
                data.put(months[monthIdx], rs.getDouble("revenue"));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return data;
    }

    public Map<String, Integer> getRoomTypeBookingMap() {
        Map<String, Integer> data = new LinkedHashMap<>();
        Connection conn = DatabaseManager.getInstance().getConnection();
        String sql = """
            SELECT rm.type, COUNT(r.id) AS bookings
            FROM reservations r
            JOIN rooms rm ON r.room_id = rm.id
            WHERE r.status NOT IN ('CANCELLED','NO_SHOW')
            GROUP BY rm.type ORDER BY bookings DESC
            """;
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) data.put(rs.getString("type"), rs.getInt("bookings"));
        } catch (Exception e) { e.printStackTrace(); }
        return data;
    }

    public Map<String, Integer> getReservationStatusBreakdown() {
        Map<String, Integer> data = new LinkedHashMap<>();
        String[] statuses = {"PENDING","CONFIRMED","CHECKED_IN","CHECKED_OUT","CANCELLED","NO_SHOW"};
        for (String s : statuses) data.put(s, reservationRepository.countByStatus(s));
        return data;
    }

    public double getOccupancyRate() {
        int total = roomRepository.countTotal();
        if (total == 0) return 0;
        int occupied = roomRepository.countByStatus("OCCUPIED") + roomRepository.countByStatus("RESERVED");
        return (double) occupied / total * 100;
    }

    public List<Map<String, Object>> getTopRooms(int limit) {
        List<Map<String, Object>> list = new ArrayList<>();
        Connection conn = DatabaseManager.getInstance().getConnection();
        String sql = """
            SELECT rm.room_number, rm.type, COUNT(r.id) AS bookings, COALESCE(SUM(r.total_amount),0) AS revenue
            FROM reservations r
            JOIN rooms rm ON r.room_id = rm.id
            WHERE r.status IN ('CHECKED_IN','CHECKED_OUT')
            GROUP BY rm.id ORDER BY bookings DESC LIMIT ?
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("roomNumber", rs.getString("room_number"));
                row.put("type", rs.getString("type"));
                row.put("bookings", rs.getInt("bookings"));
                row.put("revenue", rs.getDouble("revenue"));
                list.add(row);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public List<Map<String, Object>> getDailyRevenueReport(String fromDate, String toDate) {
        List<Map<String, Object>> list = new ArrayList<>();
        Connection conn = DatabaseManager.getInstance().getConnection();
        String sql = """
            SELECT date(payment_date) AS day, COUNT(*) AS transactions, SUM(amount) AS revenue
            FROM payments WHERE status='COMPLETED' AND date(payment_date) BETWEEN ? AND ?
            GROUP BY day ORDER BY day
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fromDate);
            ps.setString(2, toDate);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("date", rs.getString("day"));
                row.put("transactions", rs.getInt("transactions"));
                row.put("revenue", rs.getDouble("revenue"));
                list.add(row);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public Map<String, Object> getSummaryStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalRooms", roomRepository.countTotal());
        stats.put("availableRooms", roomRepository.countByStatus("AVAILABLE"));
        stats.put("occupiedRooms", roomRepository.countByStatus("OCCUPIED"));
        stats.put("occupancyRate", getOccupancyRate());
        stats.put("monthlyRevenue", paymentRepository.sumMonthlyRevenue(getCurrentMonth()));
        stats.put("totalBookings", reservationRepository.countByStatus("CONFIRMED") + reservationRepository.countByStatus("CHECKED_IN"));
        return stats;
    }

    private String getCurrentMonth() {
        return java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM"));
    }
}
