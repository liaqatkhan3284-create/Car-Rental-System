package com.carrental;

import com.carrental.repository.DatabaseManager;
import com.carrental.repository.RentalRepository;
import com.carrental.repository.UserRepository;
import com.carrental.repository.VehicleRepository;
import com.carrental.service.RentalService;
import com.carrental.ui.LoginDialog;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Initialize SQLite database and seed initial data
        DatabaseManager.initializeDatabase();

        // Dependency Injection following SOLID principles
        UserRepository userRepo = new UserRepository();
        VehicleRepository vehicleRepo = new VehicleRepository();
        RentalRepository rentalRepo = new RentalRepository();
        RentalService rentalService = new RentalService(userRepo, vehicleRepo, rentalRepo);

        // Register Observer/Event listener for maintenance threshold alerts
        rentalService.addMaintenanceAlertListener(alertMsg ->
                SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(null, alertMsg, "Maintenance Alert Event", JOptionPane.WARNING_MESSAGE)
                )
        );

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new LoginDialog(rentalService).setVisible(true);
        });
    }
}
