package com.softtechnology.hms.services;

import com.softtechnology.hms.models.Room;
import com.softtechnology.hms.repositories.RoomRepository;
import java.util.List;
import java.util.Optional;

public class RoomService {

    private final RoomRepository roomRepository = new RoomRepository();

    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    public List<Room> getAvailableRooms() {
        return roomRepository.findByStatus("AVAILABLE");
    }

    public List<Room> getAvailableRoomsForDates(String checkIn, String checkOut) {
        return roomRepository.findAvailableRooms(checkIn, checkOut);
    }

    public List<Room> searchRooms(String keyword) {
        if (keyword == null || keyword.isBlank()) return getAllRooms();
        return roomRepository.search(keyword.trim());
    }

    public List<Room> getRoomsByStatus(String status) {
        if (status == null || status.equals("ALL")) return getAllRooms();
        return roomRepository.findByStatus(status);
    }

    public Optional<Room> getRoomById(int id) {
        return roomRepository.findById(id);
    }

    public String saveRoom(Room room) {
        if (room.getRoomNumber() == null || room.getRoomNumber().isBlank()) {
            return "Room number is required";
        }
        if (room.getFloor() <= 0) {
            return "Floor must be a positive number";
        }
        if (room.getPricePerNight() <= 0) {
            return "Price per night must be positive";
        }
        if (room.getCapacity() <= 0) {
            return "Capacity must be at least 1";
        }
        if (roomRepository.roomNumberExists(room.getRoomNumber().trim(), room.getId())) {
            return "Room number already exists";
        }
        room.setRoomNumber(room.getRoomNumber().trim());
        if (room.getStatus() == null) room.setStatus("AVAILABLE");
        int id = roomRepository.save(room);
        return id > 0 ? null : "Failed to save room";
    }

    public String updateRoomStatus(int roomId, String newStatus) {
        Optional<Room> roomOpt = roomRepository.findById(roomId);
        if (roomOpt.isEmpty()) return "Room not found";
        roomRepository.updateStatus(roomId, newStatus);
        return null;
    }

    public String deleteRoom(int roomId) {
        roomRepository.delete(roomId);
        return null;
    }

    public int getTotalRooms() { return roomRepository.countTotal(); }
    public int getAvailableCount() { return roomRepository.countByStatus("AVAILABLE"); }
    public int getOccupiedCount() { return roomRepository.countByStatus("OCCUPIED"); }
    public int getReservedCount() { return roomRepository.countByStatus("RESERVED"); }
    public int getMaintenanceCount() { return roomRepository.countByStatus("MAINTENANCE"); }
    public int getCleaningCount() { return roomRepository.countByStatus("CLEANING"); }
}
