package com.carrental.model;

import com.carrental.interfaces.IChargeable;
import com.carrental.interfaces.IMaintainable;

public abstract class Vehicle implements IChargeable, IMaintainable {
    private int id;
    private String brand;
    private String model;
    private double dailyRate;
    private boolean available;
    private int rentalsSinceService;

    public Vehicle(int id, String brand, String model, double dailyRate, boolean available, int rentalsSinceService) {
        this.id = id;
        this.brand = brand;
        this.model = model;
        setDailyRate(dailyRate);
        this.available = available;
        this.rentalsSinceService = rentalsSinceService;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) {
        if (brand == null || brand.trim().isEmpty()) {
            throw new IllegalArgumentException("Brand cannot be empty.");
        }
        this.brand = brand.trim();
    }

    public String getModel() { return model; }
    public void setModel(String model) {
        if (model == null || model.trim().isEmpty()) {
            throw new IllegalArgumentException("Model cannot be empty.");
        }
        this.model = model.trim();
    }

    public double getDailyRate() { return dailyRate; }
    public void setDailyRate(double dailyRate) {
        if (dailyRate <= 0) {
            throw new IllegalArgumentException("Daily rate must be greater than zero.");
        }
        this.dailyRate = dailyRate;
    }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    public int getRentalsSinceService() { return rentalsSinceService; }
    public void setRentalsSinceService(int rentalsSinceService) { this.rentalsSinceService = rentalsSinceService; }

    public abstract String getVehicleType();
    public abstract String getSpecificDetail();

    @Override
    public void performMaintenance() {
        this.rentalsSinceService = 0;
        this.available = true;
    }

    @Override
    public boolean needsService() {
        return this.rentalsSinceService >= 5;
    }

    public String showInformation() {
        return String.format("[%s] %s %s | Rate: €%.2f/day | Available: %s",
                getVehicleType(), brand, model, dailyRate, available ? "Yes" : "No");
    }
}
