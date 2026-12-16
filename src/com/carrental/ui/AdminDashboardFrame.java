package com.carrental.ui;

import com.carrental.model.*;
import com.carrental.service.RentalService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminDashboardFrame extends JFrame {
    private final RentalService service;
    private final Administrator admin;
    private DefaultTableModel userModel, vehicleModel, rentalModel;

    public AdminDashboardFrame(RentalService service, Administrator admin) {
        this.service = service;
        this.admin = admin;
        setTitle(admin.getDashboardTitle());
        setSize(850, 520);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
        refreshAll();
    }

    private void initUI() {
        JTabbedPane tabs = new JTabbedPane();

        // Tab 1: Users Management
        JPanel userPanel = new JPanel(new BorderLayout());
        userModel = new DefaultTableModel(new String[]{"ID", "First Name", "Last Name", "Username", "Role"}, 0);
        JTable userTable = new JTable(userModel);
        userPanel.add(new JScrollPane(userTable), BorderLayout.CENTER);

        JPanel userBtns = new JPanel();
        JButton btnAddUser = new JButton("Register Manager/User");
        JButton btnDelUser = new JButton("Delete Selected User");
        userBtns.add(btnAddUser);
        userBtns.add(btnDelUser);
        userPanel.add(userBtns, BorderLayout.SOUTH);

        btnAddUser.addActionListener(e -> {
            new RegisterDialog(this, service).setVisible(true);
            refreshAll();
        });
        btnDelUser.addActionListener(e -> {
            int row = userTable.getSelectedRow();
            if (row >= 0) {
                int id = (int) userModel.getValueAt(row, 0);
                if (id == admin.getId()) {
                    JOptionPane.showMessageDialog(this, "Cannot delete currently logged-in admin.");
                    return;
                }
                try {
                    service.deleteUser(id);
                    refreshAll();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage());
                }
            }
        });

        // Tab 2: Fleet Management
        JPanel vehiclePanel = new JPanel(new BorderLayout());
        vehicleModel = new DefaultTableModel(new String[]{"ID", "Type", "Brand", "Model", "Rate (€)", "Available", "Details"}, 0);
        JTable vehicleTable = new JTable(vehicleModel);
        vehiclePanel.add(new JScrollPane(vehicleTable), BorderLayout.CENTER);

        JPanel vBtns = new JPanel();
        JButton btnAddV = new JButton("Add Vehicle");
        JButton btnEditV = new JButton("Edit Vehicle");
        JButton btnDelV = new JButton("Delete Vehicle");
        vBtns.add(btnAddV); vBtns.add(btnEditV); vBtns.add(btnDelV);
        vehiclePanel.add(vBtns, BorderLayout.SOUTH);

        btnAddV.addActionListener(e -> {
            new VehicleFormDialog(this, service, null).setVisible(true);
            refreshAll();
        });
        btnEditV.addActionListener(e -> {
            int row = vehicleTable.getSelectedRow();
            if (row >= 0) {
                int id = (int) vehicleModel.getValueAt(row, 0);
                try {
                    for (Vehicle v : service.searchVehicles("", "ALL", false)) {
                        if (v.getId() == id) {
                            new VehicleFormDialog(this, service, v).setVisible(true);
                            refreshAll();
                            break;
                        }
                    }
                } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
            }
        });
        btnDelV.addActionListener(e -> {
            int row = vehicleTable.getSelectedRow();
            if (row >= 0) {
                try {
                    service.deleteVehicle((int) vehicleModel.getValueAt(row, 0));
                    refreshAll();
                } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
            }
        });

        // Tab 3: All Rentals
        JPanel rentalPanel = new JPanel(new BorderLayout());
        rentalModel = new DefaultTableModel(new String[]{"Rental ID", "User ID", "Vehicle", "Days", "Total (€)", "Status"}, 0);
        rentalPanel.add(new JScrollPane(new JTable(rentalModel)), BorderLayout.CENTER);

        tabs.addTab("Users & Roles", userPanel);
        tabs.addTab("Fleet Inventory", vehiclePanel);
        tabs.addTab("All Rentals", rentalPanel);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        topBar.add(new JLabel("Logged in: " + admin.showInformation()), BorderLayout.WEST);
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> { dispose(); new LoginDialog(service).setVisible(true); });
        topBar.add(btnLogout, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    private void refreshAll() {
        try {
            userModel.setRowCount(0);
            for (User u : service.getAllUsers()) {
                userModel.addRow(new Object[]{u.getId(), u.getFirstName(), u.getLastName(), u.getUsername(), u.getRole()});
            }
            vehicleModel.setRowCount(0);
            for (Vehicle v : service.searchVehicles("", "ALL", false)) {
                vehicleModel.addRow(new Object[]{v.getId(), v.getVehicleType(), v.getBrand(), v.getModel(), v.getDailyRate(), v.isAvailable(), v.getSpecificDetail()});
            }
            rentalModel.setRowCount(0);
            for (Rental r : service.getAllRentals()) {
                rentalModel.addRow(new Object[]{r.getId(), r.getUserId(), r.getVehicleSummary(), r.getDays(), String.format("%.2f", r.getTotalPrice()), r.getStatus()});
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
}
