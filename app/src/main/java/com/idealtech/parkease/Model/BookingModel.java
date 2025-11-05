package com.idealtech.parkease.Model;

public class BookingModel {
    private String bookingId;
    private String userId;
    private String parkingAddress;
    private String vehicle;
    private String city;
    private String dateTime;
    private int duration;
    private double amount;
    private String paymentStatus; // ✅ add this

    public BookingModel() {
        // Empty constructor required for Firebase
    }

    public BookingModel(String bookingId, String userId, String parkingAddress,
                        String vehicle, String city, String dateTime,
                        int duration, double amount, String paymentStatus) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.parkingAddress = parkingAddress;
        this.vehicle = vehicle;
        this.city = city;
        this.dateTime = dateTime;
        this.duration = duration;
        this.amount = amount;
        this.paymentStatus = paymentStatus;
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getParkingAddress() {
        return parkingAddress;
    }

    public void setParkingAddress(String parkingAddress) {
        this.parkingAddress = parkingAddress;
    }

    public String getVehicle() {
        return vehicle;
    }

    public void setVehicle(String vehicle) {
        this.vehicle = vehicle;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getDateTime() {
        return dateTime;
    }

    public void setDateTime(String dateTime) {
        this.dateTime = dateTime;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
}
