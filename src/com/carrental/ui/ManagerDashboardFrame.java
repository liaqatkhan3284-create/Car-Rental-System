package com.carrental.ui;

import com.carrental.model.Manager;
import com.carrental.model.Vehicle;
import com.carrental.service.RentalService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ManagerDashboardFrame extends JFrame {
    private final RentalService service;
    private final Manager manager;
    private DefaultTableModel model;
    private JTextField txtSearch;
    private JComboBox<String> cmbType;

    public ManagerDashboardFrame(RentalService service, Manager manager) {
        this.service = service;
        this.manager = manager;
        setTitle(manager.getDashboardTitle());
        setSize(820, 480);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
        loadVehicles();
    }

    private void initUI() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Search:"));
        txtSearch = new JTextField(12);
        top.add(txtSearch);

        top.add(new JLabel("Category:"));
        cmbType = new JComboBox<>(new String[]{"ALL", "Economy", "SUV", "Luxury"});
        top.add(cmbType);

        JButton btnFilter = new JButton("Search / Filter");
        top.add(btnFilter);

        JButton btnLogout = new JButton("Logout");
        top.add(btnLogout);

        model = new DefaultTableModel(new String[]{"ID", "Type", "Brand", "Model", "Daily Rate (€)", "Available", "Rentals Since Service", "Needs Service"}, 0);
        JTable table = new JTable(model);

        JPanel bottom = new JPanel();
        JButton btnEditRate = new JButton("Adjust Price / Details");
        JButton btnService = new JButton("Perform Maintenance");
        bottom.add(btnEditRate);
        bottom.add(btnService);

        btnFilter.addActionListener(e -> loadVehicles());
        btnLogout.addActionListener(e -> { dispose(); new LoginDialog(service).setVisible(true); });

        btnEditRate.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                int id = (int) model.getValueAt(row, 0);
                try {
                    for (Vehicle v : service.searchVehicles("", "ALL", false)) {
                        if (v.getId() == id) {
                            new VehicleFormDialog(this, service, v).setVisible(true);
                            loadVehicles();
                            break;
                        }
                    }
                } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
            }
        });

        btnService.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                int id = (int) model.getValueAt(row, 0);
                String notes = JOptionPane.showInputDialog(this, "Enter maintenance description:", "Oil change & inspection");
                if (notes != null) {
                    try {
                        for (Vehicle v : service.searchVehicles("", "ALL", false)) {
                            if (v.getId() == id) {
                                service.serviceVehicle(v, notes, 75.0);
                                JOptionPane.showMessageDialog(this, "Maintenance completed and logged!");
                                loadVehicles();
                                break;
                            }
                        }
                    } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
                }
            }
        });

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    private void loadVehicles() {
        try {
            model.setRowCount(0);
            for (Vehicle v : service.searchVehicles(txtSearch.getText(), (String) cmbType.getSelectedItem(), false)) {
                model.addRow(new Object[]{
                        v.getId(), v.getVehicleType(), v.getBrand(), v.getModel(),
                        v.getDailyRate(), v.isAvailable(), v.getRentalsSinceService(),
                        v.needsService() ? "YES - REQUIRED" : "OK"
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
}
