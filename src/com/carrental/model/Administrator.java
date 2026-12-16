package com.carrental.model;

public class Administrator extends User {
    public Administrator(int id, String firstName, String lastName, String username, String password) {
        super(id, firstName, lastName, username, password, "ADMIN");
    }

    @Override
    public String getDashboardTitle() {
        return "Administrator Control Panel - Full System Access";
    }
}
