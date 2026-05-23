package com.softtechnology.hms.services;

import com.softtechnology.hms.models.Guest;
import com.softtechnology.hms.repositories.GuestRepository;
import java.util.List;
import java.util.Optional;

public class GuestService {

    private final GuestRepository guestRepository = new GuestRepository();

    public List<Guest> getAllGuests() {
        return guestRepository.findAll();
    }

    /** Returns up to 100 guests ordered by most-recent reservation activity. */
    public List<Guest> getRecentGuests() {
        return guestRepository.findRecentlyActive(100);
    }

    public List<Guest> searchGuests(String keyword) {
        if (keyword == null || keyword.isBlank()) return getRecentGuests();
        return guestRepository.search(keyword.trim());
    }

    public List<Guest> getVipGuests() {
        return guestRepository.findVipGuests();
    }

    public Optional<Guest> getGuestById(int id) {
        return guestRepository.findById(id);
    }

    public String saveGuest(Guest guest) {
        if (guest.getFirstName() == null || guest.getFirstName().isBlank()) {
            return "First name is required";
        }
        if (guest.getLastName() == null || guest.getLastName().isBlank()) {
            return "Last name is required";
        }
        if (guest.getPhone() == null || guest.getPhone().isBlank()) {
            return "Phone number is required";
        }
        guest.setFirstName(guest.getFirstName().trim());
        guest.setLastName(guest.getLastName().trim());
        guest.setPhone(guest.getPhone().trim());

        int id = guestRepository.save(guest);
        return id > 0 ? null : "Failed to save guest";
    }

    public String deleteGuest(int guestId) {
        guestRepository.delete(guestId);
        return null;
    }

    public void toggleVipStatus(int guestId) {
        guestRepository.findById(guestId).ifPresent(guest -> {
            guest.setVipStatus(!guest.isVipStatus());
            guestRepository.save(guest);
        });
    }

    public int getTotalGuests() {
        return guestRepository.countTotal();
    }
}
