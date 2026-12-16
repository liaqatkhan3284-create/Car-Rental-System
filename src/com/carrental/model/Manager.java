package com.carrental.model;

public class Manager extends User {
    private String assignedCategory;

    public Manager(int id, String firstName, String lastName, String username, String password, String assignedCategory) {
        super(id, firstName, lastName, username, password, "MANAGER");
        this.assignedCategory = assignedCategory == null ? "ALL" : assignedCategory;
    }

    public String getAssignedCategory() { return assignedCategory; }
    public void setAssignedCategory(String assignedCategory) { this.assignedCategory = assignedCategory; }

    @Override
    public String getDashboardTitle() {
        return "Fleet Manager Portal - Category: " + assignedCategory;
    }
}
