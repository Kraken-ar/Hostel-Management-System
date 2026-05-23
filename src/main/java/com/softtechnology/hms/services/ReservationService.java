package com.softtechnology.hms.services;

import com.softtechnology.hms.models.Reservation;
import com.softtechnology.hms.models.Room;
import com.softtechnology.hms.repositories.ReservationRepository;
import com.softtechnology.hms.repositories.RoomRepository;
import com.softtechnology.hms.utils.DateUtils;
import java.util.List;
import java.util.Optional;

public class ReservationService {

    private final ReservationRepository reservationRepository = new ReservationRepository();
    private final RoomRepository roomRepository = new RoomRepository();

    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    public List<Reservation> getReservationsByStatus(String status) {
        if (status == null || status.equals("ALL")) return getAllReservations();
        if (status.equals("ACTIVE")) return reservationRepository.findActive();
        return reservationRepository.findByStatus(status);
    }

    public List<Reservation> getReservationsByStatusAndPeriod(String status, String from, String to) {
        return reservationRepository.findByStatusInDateRange(status, from, to);
    }

    public List<Reservation> searchReservations(String keyword) {
        if (keyword == null || keyword.isBlank()) return getAllReservations();
        return reservationRepository.search(keyword.trim());
    }

    public List<Reservation> getReservationsByGuest(int guestId) {
        return reservationRepository.findByGuestId(guestId);
    }

    public List<Reservation> getCheckInsToday() {
        return reservationRepository.findCheckInsToday(DateUtils.today());
    }

    public List<Reservation> getCheckOutsToday() {
        return reservationRepository.findCheckOutsToday(DateUtils.today());
    }

    public Optional<Reservation> getReservationById(int id) {
        return reservationRepository.findById(id);
    }

    public String createReservation(Reservation reservation) {
        String validationError = validate(reservation);
        if (validationError != null) return validationError;

        if (reservationRepository.hasConflict(reservation.getRoomId(),
                reservation.getCheckInDate(), reservation.getCheckOutDate(), 0)) {
            return "Room is not available for the selected dates";
        }

        long nights = DateUtils.daysBetween(reservation.getCheckInDate(), reservation.getCheckOutDate());
        Optional<Room> roomOpt = roomRepository.findById(reservation.getRoomId());
        if (roomOpt.isEmpty()) return "Room not found";

        double total = roomOpt.get().getPricePerNight() * nights;
        reservation.setTotalAmount(total);
        reservation.setStatus("CONFIRMED");

        int id = reservationRepository.save(reservation);
        if (id <= 0) return "Failed to create reservation";

        roomRepository.updateStatus(reservation.getRoomId(), "RESERVED");
        return null;
    }

    public String updateReservation(Reservation reservation) {
        String validationError = validate(reservation);
        if (validationError != null) return validationError;

        if (reservationRepository.hasConflict(reservation.getRoomId(),
                reservation.getCheckInDate(), reservation.getCheckOutDate(), reservation.getId())) {
            return "Room is not available for the selected dates";
        }

        long nights = DateUtils.daysBetween(reservation.getCheckInDate(), reservation.getCheckOutDate());
        Optional<Room> roomOpt = roomRepository.findById(reservation.getRoomId());
        if (roomOpt.isEmpty()) return "Room not found";

        double total = roomOpt.get().getPricePerNight() * nights;
        reservation.setTotalAmount(total);

        reservationRepository.save(reservation);
        return null;
    }

    public String checkIn(int reservationId) {
        Optional<Reservation> resOpt = reservationRepository.findById(reservationId);
        if (resOpt.isEmpty()) return "Reservation not found";

        Reservation res = resOpt.get();
        if (!res.getStatus().equals("CONFIRMED")) {
            return "Only confirmed reservations can be checked in";
        }

        reservationRepository.updateStatus(reservationId, "CHECKED_IN");
        roomRepository.updateStatus(res.getRoomId(), "OCCUPIED");
        return null;
    }

    public String checkOut(int reservationId) {
        Optional<Reservation> resOpt = reservationRepository.findById(reservationId);
        if (resOpt.isEmpty()) return "Reservation not found";

        Reservation res = resOpt.get();
        if (!res.getStatus().equals("CHECKED_IN")) {
            return "Only checked-in reservations can be checked out";
        }

        reservationRepository.updateStatus(reservationId, "CHECKED_OUT");
        roomRepository.updateStatus(res.getRoomId(), "CLEANING");
        return null;
    }

    public String cancelReservation(int reservationId) {
        Optional<Reservation> resOpt = reservationRepository.findById(reservationId);
        if (resOpt.isEmpty()) return "Reservation not found";

        Reservation res = resOpt.get();
        if (res.getStatus().equals("CHECKED_OUT") || res.getStatus().equals("CANCELLED")) {
            return "Cannot cancel a completed or already cancelled reservation";
        }

        reservationRepository.updateStatus(reservationId, "CANCELLED");
        if (res.getStatus().equals("RESERVED") || res.getStatus().equals("CONFIRMED")
                || res.getStatus().equals("CHECKED_IN")) {
            roomRepository.updateStatus(res.getRoomId(), "AVAILABLE");
        }
        return null;
    }

    public String markNoShow(int reservationId) {
        Optional<Reservation> resOpt = reservationRepository.findById(reservationId);
        if (resOpt.isEmpty()) return "Reservation not found";
        Reservation res = resOpt.get();
        reservationRepository.updateStatus(reservationId, "NO_SHOW");
        roomRepository.updateStatus(res.getRoomId(), "AVAILABLE");
        return null;
    }

    public int countByStatus(String status) {
        return reservationRepository.countByStatus(status);
    }

    public double sumMonthlyRevenue(String yearMonth) {
        return reservationRepository.sumRevenueForMonth(yearMonth);
    }

    private String validate(Reservation res) {
        if (res.getGuestId() <= 0) return "Guest is required";
        if (res.getRoomId() <= 0) return "Room is required";
        if (res.getCheckInDate() == null || res.getCheckInDate().isBlank()) return "Check-in date is required";
        if (res.getCheckOutDate() == null || res.getCheckOutDate().isBlank()) return "Check-out date is required";
        if (!DateUtils.isValidDateRange(res.getCheckInDate(), res.getCheckOutDate())) {
            return "Check-out date must be after check-in date";
        }
        if (res.getAdults() <= 0) return "At least one adult is required";
        return null;
    }
}
