package com.softtechnology.hms.database;

import com.softtechnology.hms.utils.PasswordUtils;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {

    public static void initialize() throws SQLException {
        createTables();
        runMigrations();
        seedDefaultData();
    }

    private static void createTables() throws SQLException {
        Connection conn = DatabaseManager.getInstance().getConnection();
        try (Statement stmt = conn.createStatement()) {

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT NOT NULL UNIQUE,
                    password_hash TEXT NOT NULL,
                    full_name TEXT NOT NULL,
                    role TEXT NOT NULL CHECK(role IN ('ADMIN','MANAGER','RECEPTIONIST','ACCOUNTANT','HOUSEKEEPING')),
                    email TEXT,
                    phone TEXT,
                    active INTEGER NOT NULL DEFAULT 1,
                    last_login TEXT,
                    created_at TEXT NOT NULL DEFAULT (datetime('now'))
                )
                """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS rooms (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    room_number TEXT NOT NULL UNIQUE,
                    floor INTEGER NOT NULL,
                    type TEXT NOT NULL CHECK(type IN ('SINGLE','DOUBLE','TWIN','SUITE','DELUXE','PRESIDENTIAL')),
                    capacity INTEGER NOT NULL DEFAULT 1,
                    price_per_night REAL NOT NULL,
                    status TEXT NOT NULL DEFAULT 'AVAILABLE' CHECK(status IN ('AVAILABLE','OCCUPIED','RESERVED','MAINTENANCE','CLEANING')),
                    amenities TEXT,
                    notes TEXT,
                    created_at TEXT NOT NULL DEFAULT (datetime('now'))
                )
                """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS guests (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    first_name TEXT NOT NULL,
                    last_name TEXT NOT NULL,
                    email TEXT,
                    phone TEXT NOT NULL,
                    id_type TEXT CHECK(id_type IN ('PASSPORT','NATIONAL_ID','DRIVERS_LICENSE','OTHER')),
                    id_number TEXT,
                    nationality TEXT,
                    address TEXT,
                    vip_status INTEGER NOT NULL DEFAULT 0,
                    notes TEXT,
                    created_at TEXT NOT NULL DEFAULT (datetime('now'))
                )
                """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS reservations (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    guest_id INTEGER NOT NULL,
                    room_id INTEGER NOT NULL,
                    check_in_date TEXT NOT NULL,
                    check_out_date TEXT NOT NULL,
                    status TEXT NOT NULL DEFAULT 'PENDING' CHECK(status IN ('PENDING','CONFIRMED','CHECKED_IN','CHECKED_OUT','CANCELLED','NO_SHOW')),
                    adults INTEGER NOT NULL DEFAULT 1,
                    children INTEGER NOT NULL DEFAULT 0,
                    total_amount REAL NOT NULL DEFAULT 0,
                    special_requests TEXT,
                    notes TEXT,
                    created_at TEXT NOT NULL DEFAULT (datetime('now')),
                    updated_at TEXT NOT NULL DEFAULT (datetime('now')),
                    FOREIGN KEY (guest_id) REFERENCES guests(id) ON DELETE RESTRICT,
                    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE RESTRICT
                )
                """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS invoices (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    reservation_id INTEGER NOT NULL,
                    guest_id INTEGER NOT NULL,
                    issue_date TEXT NOT NULL DEFAULT (date('now')),
                    due_date TEXT,
                    subtotal REAL NOT NULL DEFAULT 0,
                    tax_amount REAL NOT NULL DEFAULT 0,
                    discount_amount REAL NOT NULL DEFAULT 0,
                    extra_charges REAL NOT NULL DEFAULT 0,
                    total_amount REAL NOT NULL DEFAULT 0,
                    status TEXT NOT NULL DEFAULT 'PENDING' CHECK(status IN ('PENDING','PAID','PARTIALLY_PAID','OVERDUE','CANCELLED','REFUNDED')),
                    notes TEXT,
                    created_at TEXT NOT NULL DEFAULT (datetime('now')),
                    FOREIGN KEY (reservation_id) REFERENCES reservations(id) ON DELETE RESTRICT,
                    FOREIGN KEY (guest_id) REFERENCES guests(id) ON DELETE RESTRICT
                )
                """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS payments (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    invoice_id INTEGER NOT NULL,
                    amount REAL NOT NULL,
                    payment_date TEXT NOT NULL DEFAULT (datetime('now')),
                    payment_method TEXT NOT NULL CHECK(payment_method IN ('CASH','CREDIT_CARD','DEBIT_CARD','BANK_TRANSFER','ONLINE','OTHER')),
                    reference_number TEXT,
                    status TEXT NOT NULL DEFAULT 'COMPLETED' CHECK(status IN ('PENDING','COMPLETED','FAILED','REFUNDED')),
                    notes TEXT,
                    created_at TEXT NOT NULL DEFAULT (datetime('now')),
                    FOREIGN KEY (invoice_id) REFERENCES invoices(id) ON DELETE RESTRICT
                )
                """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS housekeeping_tasks (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    room_id INTEGER NOT NULL,
                    assigned_user_id INTEGER,
                    task_type TEXT NOT NULL CHECK(task_type IN ('CLEANING','TURNDOWN','DEEP_CLEAN','INSPECTION','RESTOCKING')),
                    scheduled_date TEXT NOT NULL,
                    completed_date TEXT,
                    status TEXT NOT NULL DEFAULT 'PENDING' CHECK(status IN ('PENDING','IN_PROGRESS','COMPLETED','SKIPPED')),
                    priority TEXT NOT NULL DEFAULT 'NORMAL' CHECK(priority IN ('LOW','NORMAL','HIGH','URGENT')),
                    notes TEXT,
                    created_at TEXT NOT NULL DEFAULT (datetime('now')),
                    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE RESTRICT,
                    FOREIGN KEY (assigned_user_id) REFERENCES users(id) ON DELETE SET NULL
                )
                """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS maintenance_logs (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    room_id INTEGER NOT NULL,
                    reported_by_user_id INTEGER NOT NULL,
                    assigned_to_user_id INTEGER,
                    issue_type TEXT NOT NULL CHECK(issue_type IN ('PLUMBING','ELECTRICAL','HVAC','FURNITURE','APPLIANCE','STRUCTURAL','OTHER')),
                    description TEXT NOT NULL,
                    reported_date TEXT NOT NULL DEFAULT (datetime('now')),
                    completed_date TEXT,
                    status TEXT NOT NULL DEFAULT 'REPORTED' CHECK(status IN ('REPORTED','IN_PROGRESS','COMPLETED','CANCELLED')),
                    priority TEXT NOT NULL DEFAULT 'NORMAL' CHECK(priority IN ('LOW','NORMAL','HIGH','URGENT')),
                    cost REAL DEFAULT 0,
                    notes TEXT,
                    created_at TEXT NOT NULL DEFAULT (datetime('now')),
                    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE RESTRICT,
                    FOREIGN KEY (reported_by_user_id) REFERENCES users(id) ON DELETE RESTRICT,
                    FOREIGN KEY (assigned_to_user_id) REFERENCES users(id) ON DELETE SET NULL
                )
                """);

            // Indexes
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_reservations_guest_id ON reservations(guest_id)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_reservations_room_id ON reservations(room_id)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_reservations_dates ON reservations(check_in_date, check_out_date)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_reservations_status ON reservations(status)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_rooms_status ON rooms(status)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_invoices_reservation ON invoices(reservation_id)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_payments_invoice ON payments(invoice_id)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_housekeeping_room ON housekeeping_tasks(room_id)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_maintenance_room ON maintenance_logs(room_id)");
        }
    }

    /**
     * Idempotent schema migrations — safe to run every startup.
     * Catching the exception is the standard SQLite way to do "ADD COLUMN IF NOT EXISTS".
     */
    private static void runMigrations() {
        Connection conn = DatabaseManager.getInstance().getConnection();
        // v1.1 — security question recovery for users
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("ALTER TABLE users ADD COLUMN security_question TEXT");
        } catch (SQLException ignored) {} // column already exists
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("ALTER TABLE users ADD COLUMN security_answer_hash TEXT");
        } catch (SQLException ignored) {}
    }

    private static void seedDefaultData() throws SQLException {
        Connection conn = DatabaseManager.getInstance().getConnection();

        // Check if users already exist
        try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM users");
             ResultSet rs = ps.executeQuery()) {
            if (rs.getInt(1) > 0) return;
        }

        // Seed users
        String[] usernames = {"admin", "manager", "receptionist", "accountant", "housekeeper"};
        String[] passwords = {"admin123", "manager123", "recept123", "account123", "house123"};
        String[] fullNames = {"System Administrator", "John Manager", "Jane Receptionist", "Bob Accountant", "Alice Housekeeper"};
        String[] roles = {"ADMIN", "MANAGER", "RECEPTIONIST", "ACCOUNTANT", "HOUSEKEEPING"};
        String[] emails = {"admin@hotel.com", "manager@hotel.com", "reception@hotel.com", "accounts@hotel.com", "housekeeping@hotel.com"};

        String insertUser = "INSERT INTO users (username, password_hash, full_name, role, email) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(insertUser)) {
            for (int i = 0; i < usernames.length; i++) {
                ps.setString(1, usernames[i]);
                ps.setString(2, PasswordUtils.hash(passwords[i]));
                ps.setString(3, fullNames[i]);
                ps.setString(4, roles[i]);
                ps.setString(5, emails[i]);
                ps.executeUpdate();
            }
        }

        // Seed rooms
        Object[][] rooms = {
            {"101", 1, "SINGLE", 1, 89.99, "WiFi, TV, AC, Mini-Bar"},
            {"102", 1, "SINGLE", 1, 89.99, "WiFi, TV, AC"},
            {"103", 1, "DOUBLE", 2, 129.99, "WiFi, TV, AC, Mini-Bar, Bathtub"},
            {"104", 1, "DOUBLE", 2, 129.99, "WiFi, TV, AC, Bathtub"},
            {"105", 1, "TWIN", 2, 119.99, "WiFi, TV, AC, Mini-Bar"},
            {"201", 2, "SINGLE", 1, 99.99, "WiFi, TV, AC, City View"},
            {"202", 2, "SINGLE", 1, 99.99, "WiFi, TV, AC, City View"},
            {"203", 2, "DOUBLE", 2, 149.99, "WiFi, TV, AC, City View, Bathtub"},
            {"204", 2, "DOUBLE", 2, 149.99, "WiFi, TV, AC, City View, Mini-Bar"},
            {"205", 2, "TWIN", 2, 139.99, "WiFi, TV, AC, City View"},
            {"301", 3, "DELUXE", 2, 199.99, "WiFi, TV, AC, Ocean View, Jacuzzi, Mini-Bar"},
            {"302", 3, "DELUXE", 2, 199.99, "WiFi, TV, AC, Ocean View, Jacuzzi"},
            {"303", 3, "SUITE", 4, 299.99, "WiFi, TV, AC, Ocean View, Jacuzzi, Mini-Bar, Living Room"},
            {"304", 3, "SUITE", 4, 299.99, "WiFi, TV, AC, Ocean View, Jacuzzi, Living Room"},
            {"401", 4, "SUITE", 4, 349.99, "WiFi, TV, AC, Panoramic View, Jacuzzi, Living Room, Kitchen"},
            {"402", 4, "SUITE", 4, 349.99, "WiFi, TV, AC, Panoramic View, Jacuzzi, Living Room"},
            {"501", 5, "PRESIDENTIAL", 6, 599.99, "WiFi, TV, AC, Panoramic View, Private Pool, Butler, Kitchen, Dining Room"},
            {"502", 5, "PRESIDENTIAL", 6, 549.99, "WiFi, TV, AC, Panoramic View, Jacuzzi, Butler, Kitchen, Dining Room"},
            {"601", 6, "PRESIDENTIAL", 8, 799.99, "WiFi, TV, AC, Panoramic View, Private Pool, Butler, Kitchen, 2 Bedrooms"},
            {"602", 6, "DELUXE", 2, 249.99, "WiFi, TV, AC, Panoramic View, Jacuzzi, Mini-Bar"}
        };

        String insertRoom = "INSERT INTO rooms (room_number, floor, type, capacity, price_per_night, amenities) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(insertRoom)) {
            for (Object[] room : rooms) {
                ps.setString(1, (String) room[0]);
                ps.setInt(2, (Integer) room[1]);
                ps.setString(3, (String) room[2]);
                ps.setInt(4, (Integer) room[3]);
                ps.setDouble(5, (Double) room[4]);
                ps.setString(6, (String) room[5]);
                ps.executeUpdate();
            }
        }

        // Seed sample guests
        Object[][] guests = {
            {"James", "Wilson", "james.wilson@email.com", "+1-555-0101", "PASSPORT", "P12345678", "American", "123 Oak Street, New York, NY", 1},
            {"Emma", "Thompson", "emma.t@email.com", "+1-555-0102", "NATIONAL_ID", "N98765432", "British", "45 Baker Street, London, UK", 1},
            {"Carlos", "Rodriguez", "carlos.r@email.com", "+1-555-0103", "PASSPORT", "P87654321", "Spanish", "Calle Mayor 12, Madrid, Spain", 0},
            {"Yuki", "Tanaka", "yuki.t@email.com", "+1-555-0104", "PASSPORT", "P11223344", "Japanese", "2-1-1 Shibuya, Tokyo, Japan", 0},
            {"Amara", "Okafor", "amara.o@email.com", "+1-555-0105", "NATIONAL_ID", "N55667788", "Nigerian", "15 Victoria Island, Lagos, Nigeria", 0}
        };

        String insertGuest = "INSERT INTO guests (first_name, last_name, email, phone, id_type, id_number, nationality, address, vip_status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(insertGuest)) {
            for (Object[] guest : guests) {
                ps.setString(1, (String) guest[0]);
                ps.setString(2, (String) guest[1]);
                ps.setString(3, (String) guest[2]);
                ps.setString(4, (String) guest[3]);
                ps.setString(5, (String) guest[4]);
                ps.setString(6, (String) guest[5]);
                ps.setString(7, (String) guest[6]);
                ps.setString(8, (String) guest[7]);
                ps.setInt(9, (Integer) guest[8]);
                ps.executeUpdate();
            }
        }
    }
}
