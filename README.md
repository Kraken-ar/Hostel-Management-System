# SoftTechnology Hotel Management System

Enterprise-level Hotel Management System built with JavaFX 22, SQLite, and Maven.

## Tech Stack

| Layer        | Technology            |
|:-------------|:----------------------|
| UI Framework | JavaFX 22 + FXML      |
| Language     | Java 22               |
| Database     | SQLite (embedded)     |
| JDBC         | sqlite-jdbc 3.45      |
| Security     | BCrypt (jbcrypt)      |
| Build Tool   | Maven                 |
| Architecture | MVC                   |

## Prerequisites

- Java 22 JDK installed
- Maven 3.8+ installed
- Internet connection (for first Maven dependency download)

## How to Run

```bash
# Set JAVA_HOME to your JDK 21 installation (adjust path as needed)
export JAVA_HOME="C:/Program Files/openlogic-openjdk-21.0.3+9-windows-x64"
export PATH="$JAVA_HOME/bin:$PATH"

# Run directly with Maven JavaFX plugin
cd "Hostel manager"
mvn javafx:run
```

**Windows (CMD):**
```cmd
set "JAVA_HOME=C:\Program Files\openlogic-openjdk-21.0.3+9-windows-x64"
set "PATH=%JAVA_HOME%\bin;%PATH%"
cd "Hostel manager"
mvn javafx:run
```

**IntelliJ IDEA (recommended):** Open the folder, set Project SDK to JDK 21, then run `MainApp` directly.

## Default Login Credentials

| Username      | Password     | Role          |
|:--------------|:-------------|:--------------|
| admin         | admin123     | Administrator |
| manager       | manager123   | Manager       |
| receptionist  | recept123    | Receptionist  |
| accountant    | account123   | Accountant    |
| housekeeper   | house123     | Housekeeping  |

The SQLite database is automatically created at:
- **Windows**: `%USERPROFILE%\.softtechnology-hms\hms.db`
- **macOS/Linux**: `~/.softtechnology-hms/hms.db`

## Project Structure

```
src/main/java/com/softtechnology/hms/
├── MainApp.java                    # Application entry point
├── app/
│   └── SessionManager.java         # Session state singleton
├── config/
│   └── AppConfig.java              # App-wide constants
├── database/
│   ├── DatabaseManager.java        # JDBC connection singleton
│   └── DatabaseInitializer.java    # Schema creation + seed data
├── models/                         # Domain model POJOs
│   ├── User.java
│   ├── Room.java
│   ├── Guest.java
│   ├── Reservation.java
│   ├── Invoice.java
│   ├── Payment.java
│   ├── HousekeepingTask.java
│   └── MaintenanceLog.java
├── repositories/                   # JDBC data access layer
│   ├── UserRepository.java
│   ├── RoomRepository.java
│   ├── GuestRepository.java
│   ├── ReservationRepository.java
│   ├── InvoiceRepository.java
│   ├── PaymentRepository.java
│   ├── HousekeepingRepository.java
│   └── MaintenanceRepository.java
├── services/                       # Business logic layer
│   ├── AuthService.java
│   ├── RoomService.java
│   ├── GuestService.java
│   ├── ReservationService.java
│   ├── BillingService.java
│   ├── HousekeepingService.java
│   ├── MaintenanceService.java
│   ├── UserService.java
│   └── ReportService.java
├── controllers/                    # JavaFX controllers (MVC)
│   ├── LoginController.java
│   ├── MainController.java
│   ├── DashboardController.java
│   ├── RoomController.java
│   ├── ReservationController.java
│   ├── GuestController.java
│   ├── BillingController.java
│   ├── HousekeepingController.java
│   ├── MaintenanceController.java
│   └── ReportController.java
└── utils/
    ├── AlertUtils.java
    ├── DateUtils.java
    ├── NavigationManager.java
    ├── PasswordUtils.java
    └── ValidationUtils.java

src/main/resources/
├── fxml/                           # JavaFX FXML layouts
│   ├── login.fxml
│   ├── main.fxml
│   ├── dashboard.fxml
│   ├── rooms.fxml
│   ├── reservations.fxml
│   ├── guests.fxml
│   ├── billing.fxml
│   ├── housekeeping.fxml
│   ├── maintenance.fxml
│   └── reports.fxml
└── css/
    ├── main.css                    # Main app stylesheet
    └── login.css                   # Login screen stylesheet
```

## Features

### Authentication
- BCrypt password hashing
- Role-based access control (5 roles)
- Session management

### Dashboard
- Real-time hotel statistics
- Room occupancy grid (color-coded)
- Recent reservations table
- Today's check-ins/check-outs
- Revenue metrics

### Room Management
- Full CRUD for rooms
- 6 room types (Single → Presidential)
- 5 status states
- Search & filter
- Double-click to edit

### Reservation Management
- Create/edit reservations
- Date conflict prevention (SQL-level)
- One-click check-in / check-out
- Status: Pending → Confirmed → Checked-In → Checked-Out
- Cancel & No-Show tracking

### Guest Management
- Guest profiles with ID verification
- VIP status tracking
- Search across all fields
- Visit history via reservations

### Billing & Payments
- Auto-generate invoices from reservations
- Tax calculation (10%)
- Discounts & extra charges
- Multiple payment methods
- Payment history per invoice

### Housekeeping
- Task assignment to staff
- Priority levels (Low → Urgent)
- Status tracking (Pending → In Progress → Completed)
- Auto-updates room status on completion

### Maintenance
- Issue reporting with type classification
- Technician assignment
- Cost tracking
- Auto-sets room status to Maintenance

### Reports
- Monthly revenue bar chart (per year)
- Booking distribution pie chart (by room type)
- Top performing rooms table
- Daily revenue reports with date range
- Occupancy rate

## Opening in IntelliJ IDEA

1. **File → Open** → select the `Hostel manager` folder
2. IntelliJ will detect the Maven project automatically
3. Wait for dependencies to download
4. Run via **Run → Run 'MainApp'** or use the Maven toolbar: `javafx:run`

## Keyboard Shortcuts (within tables)
- **Double-click row** → Edit selected record
- **Enter** → Submit login form
