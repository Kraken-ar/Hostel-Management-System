package com.softtechnology.hms.models;

public class Guest {

    public enum IdType {
        PASSPORT, NATIONAL_ID, DRIVERS_LICENSE, OTHER;

        public String getDisplayName() {
            return switch (this) {
                case PASSPORT -> "Passport";
                case NATIONAL_ID -> "National ID";
                case DRIVERS_LICENSE -> "Driver's License";
                case OTHER -> "Other";
            };
        }
    }

    private int id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String idType;
    private String idNumber;
    private String nationality;
    private String address;
    private boolean vipStatus;
    private String notes;
    private String createdAt;

    public Guest() {}

    public Guest(int id, String firstName, String lastName, String email, String phone,
                 String idType, String idNumber, String nationality, String address,
                 boolean vipStatus, String notes, String createdAt) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.idType = idType;
        this.idNumber = idNumber;
        this.nationality = nationality;
        this.address = address;
        this.vipStatus = vipStatus;
        this.notes = notes;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getFullName() { return firstName + " " + lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getIdType() { return idType; }
    public void setIdType(String idType) { this.idType = idType; }

    public String getIdNumber() { return idNumber; }
    public void setIdNumber(String idNumber) { this.idNumber = idNumber; }

    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public boolean isVipStatus() { return vipStatus; }
    public void setVipStatus(boolean vipStatus) { this.vipStatus = vipStatus; }
    public String getVipStatusDisplay() { return vipStatus ? "VIP" : "Regular"; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return getFullName() + (vipStatus ? " ★" : "");
    }
}
