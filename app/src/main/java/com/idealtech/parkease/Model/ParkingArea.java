package com.idealtech.parkease.Model;

public class ParkingArea {
    private String parkingId;
    private String name;
    private String address;
    private int carCharges;
    private int bikeCharges;
    private int slots;

    public ParkingArea() {
        // Required empty constructor for Firebase
    }

    public ParkingArea(String parkingId, String name, String address, int carCharges, int bikeCharges, int slots) {
        this.parkingId = parkingId;
        this.name = name;
        this.address = address;
        this.carCharges = carCharges;
        this.bikeCharges = bikeCharges;
        this.slots = slots;
    }

    public String getParkingId() {
        return parkingId;
    }

    public void setParkingId(String parkingId) {
        this.parkingId = parkingId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public int getCarCharges() {
        return carCharges;
    }

    public void setCarCharges(int carCharges) {
        this.carCharges = carCharges;
    }

    public int getBikeCharges() {
        return bikeCharges;
    }

    public void setBikeCharges(int bikeCharges) {
        this.bikeCharges = bikeCharges;
    }

    public int getSlots() {
        return slots;
    }

    public void setSlots(int slots) {
        this.slots = slots;
    }
}
