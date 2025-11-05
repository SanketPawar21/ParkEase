package com.idealtech.parkease.Model;

public class Booking {

    private String bookingId;      // Firebase key
    private String serialNumber;   // For numbering (#01, #02…)
    private String vehicle;
    private String parkingAddress;
    private String dateTime;
    private String userId;
    private int duration;
    private int amount;
    private String paymentStatus;
    private String remark; // ✅ NEW FIELD ADDED

    public Booking() {} // Required for Firebase

    public Booking(String vehicle, String parkingAddress, String dateTime,
                   int duration, int amount, String userId, String paymentStatus) {
        this.vehicle = vehicle;
        this.parkingAddress = parkingAddress;
        this.dateTime = dateTime;
        this.duration = duration;
        this.userId = userId;
        this.amount = amount;
        this.paymentStatus = paymentStatus;
        this.remark = ""; // default empty
    }

    // --- Booking ID ---
    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    // --- Serial Number ---
    public String getSerialNumber() { return serialNumber; }
    public void setSerialNumber(String serialNumber) { this.serialNumber = serialNumber; }

    // --- Vehicle ---
    public String getVehicle() { return vehicle; }
    public void setVehicle(String vehicle) { this.vehicle = vehicle; }

    // --- Parking Address ---
    public String getParkingAddress() { return parkingAddress; }
    public void setParkingAddress(String parkingAddress) { this.parkingAddress = parkingAddress; }

    // --- DateTime ---
    public String getDateTime() { return dateTime; }
    public void setDateTime(String dateTime) { this.dateTime = dateTime; }

    // --- Duration ---
    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }

    // --- Amount ---
    public int getAmount() { return amount; }
    public void setAmount(int amount) { this.amount = amount; }

    // --- User ID ---
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; } // ✅ fixed setter (was wrong earlier)

    // --- Payment Status ---
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    // --- Remark (NEW) ---
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; } // ✅ Now this exists
}
