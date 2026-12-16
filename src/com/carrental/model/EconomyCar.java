package com.carrental.model;

public class EconomyCar extends Vehicle {
    private double fuelEfficiencyLPer100Km;

    public EconomyCar(int id, String brand, String model, double dailyRate, boolean available, int rentalsSinceService, double fuelEfficiency) {
        super(id, brand, model, dailyRate, available, rentalsSinceService);
        this.fuelEfficiencyLPer100Km = fuelEfficiency;
    }

    public double getFuelEfficiency() { return fuelEfficiencyLPer100Km; }

    @Override
    public String getVehicleType() { return "Economy"; }

    @Override
    public String getSpecificDetail() { return fuelEfficiencyLPer100Km + " L/100km"; }

    @Override
    public double calculatePrice(int days) {
        double base = getDailyRate() * days;
        // 10% eco-discount for rentals of 7 days or longer
        return days >= 7 ? base * 0.90 : base;
    }

    @Override
    public String showInformation() {
        return super.showInformation() + String.format(" | Fuel: %.1f L/100km", fuelEfficiencyLPer100Km);
    }
}
