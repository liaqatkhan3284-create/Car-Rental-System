package com.carrental.model;

public class LuxuryCar extends Vehicle {
    private boolean chauffeurIncluded;

    public LuxuryCar(int id, String brand, String model, double dailyRate, boolean available, int rentalsSinceService, boolean chauffeurIncluded) {
        super(id, brand, model, dailyRate, available, rentalsSinceService);
        this.chauffeurIncluded = chauffeurIncluded;
    }

    public boolean isChauffeurIncluded() { return chauffeurIncluded; }

    @Override
    public String getVehicleType() { return "Luxury"; }

    @Override
    public String getSpecificDetail() { return chauffeurIncluded ? "With Chauffeur" : "Self-Drive VIP"; }

    @Override
    public double calculatePrice(int days) {
        // 20% luxury insurance surcharge + optional €50/day chauffeur
        double chauffeurFee = chauffeurIncluded ? (50.0 * days) : 0.0;
        return (getDailyRate() * days * 1.20) + chauffeurFee;
    }

    @Override
    public String showInformation() {
        return super.showInformation() + " | Package: " + getSpecificDetail();
    }
}
