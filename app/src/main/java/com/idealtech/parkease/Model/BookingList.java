package com.idealtech.parkease.Model;

public class BookingList {
    private String city, parkingAddress, vehicle, paymentStatus, dateTime, userName, remark, userMobile;
    private int duration, amount;

    public BookingList() {} // Required for Firebase

    public BookingList(String city, String parkingAddress, String vehicle, String paymentStatus,
                       String dateTime, String userName, String remark, String userMobile, int duration, int amount) {
        this.city = city;
        this.parkingAddress = parkingAddress;
        this.vehicle = vehicle;
        this.paymentStatus = paymentStatus;
        this.dateTime = dateTime;
        this.userName = userName;
        this.userMobile = userMobile;
        this.remark=remark;
        this.duration = duration;
        this.amount = amount;
    }

    // Getters and setters
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getParkingAddress() { return parkingAddress; }
    public void setParkingAddress(String parkingAddress) { this.parkingAddress = parkingAddress; }

    public String getVehicle() { return vehicle; }
    public void setVehicle(String vehicle) { this.vehicle = vehicle; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public String getDateTime() { return dateTime; }
    public void setDateTime(String dateTime) { this.dateTime = dateTime; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getUserMobile() { return userMobile; }
    public void setUserMobile(String userMobile) { this.userMobile = userMobile; }

    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }

    public int getAmount() { return amount; }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public void setAmount(int amount) { this.amount = amount; }
}
