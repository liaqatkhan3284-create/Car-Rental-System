package com.carrental.model;

public class Customer extends User {
    private String driverLicense;

    public Customer(int id, String firstName, String lastName, String username, String password, String driverLicense) {
        super(id, firstName, lastName, username, password, "CUSTOMER");
        this.driverLicense = driverLicense == null ? "B-STANDARD" : driverLicense;
    }

    public String getDriverLicense() { return driverLicense; }
    public void setDriverLicense(String driverLicense) { this.driverLicense = driverLicense; }

    @Override
    public String getDashboardTitle() {
        return "Customer Rental Portal - Welcome, " + getFirstName();
    }
}
