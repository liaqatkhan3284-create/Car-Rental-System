package com.carrental.model;

public class SUV extends Vehicle {
    private boolean fourWheelDrive;

    public SUV(int id, String brand, String model, double dailyRate, boolean available, int rentalsSinceService, boolean fourWheelDrive) {
        super(id, brand, model, dailyRate, available, rentalsSinceService);
        this.fourWheelDrive = fourWheelDrive;
    }

    public boolean isFourWheelDrive() { return fourWheelDrive; }

    @Override
    public String getVehicleType() { return "SUV"; }

    @Override
    public String getSpecificDetail() { return fourWheelDrive ? "4WD" : "2WD"; }

    @Override
    public double calculatePrice(int days) {
        // Includes €15 flat off-road insurance fee
        return (getDailyRate() * days) + 15.0;
    }

    @Override
    public String showInformation() {
        return super.showInformation() + " | Drive: " + (fourWheelDrive ? "4WD" : "2WD");
    }
}
