package com.carrental.model;

public class Rental {
    private int id;
    private int userId;
    private int vehicleId;
    private String vehicleSummary;
    private int days;
    private double totalPrice;
    private String status;

    public Rental(int id, int userId, int vehicleId, String vehicleSummary, int days, double totalPrice, String status) {
        this.id = id;
        this.userId = userId;
        this.vehicleId = vehicleId;
        this.vehicleSummary = vehicleSummary;
        this.days = days;
        this.totalPrice = totalPrice;
        this.status = status;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public int getVehicleId() { return vehicleId; }
    public String getVehicleSummary() { return vehicleSummary; }
    public int getDays() { return days; }
    public double getTotalPrice() { return totalPrice; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
