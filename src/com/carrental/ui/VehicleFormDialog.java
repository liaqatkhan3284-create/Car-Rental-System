package com.carrental.ui;

import com.carrental.model.*;
import com.carrental.service.RentalService;

import javax.swing.*;
import java.awt.*;

public class VehicleFormDialog extends JDialog {
    private final RentalService service;
    private final Vehicle existingVehicle;
    private JTextField txtBrand, txtModel, txtRate, txtSpec;
    private JComboBox<String> cmbType;
    private JCheckBox chkAvailable;

    public VehicleFormDialog(Frame owner, RentalService service, Vehicle existingVehicle) {
        super(owner, existingVehicle == null ? "Add New Vehicle" : "Edit Vehicle", true);
        this.service = service;
        this.existingVehicle = existingVehicle;
        setSize(400, 320);
        setLocationRelativeTo(owner);
        initUI();
    }

    private void initUI() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Vehicle Type:"), gbc);
        cmbType = new JComboBox<>(new String[]{"Economy", "SUV", "Luxury"});
        gbc.gridx = 1; panel.add(cmbType, gbc);

        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Brand:"), gbc);
        txtBrand = new JTextField(15);
        gbc.gridx = 1; panel.add(txtBrand, gbc);

        gbc.gridx = 0; gbc.gridy = 2; panel.add(new JLabel("Model:"), gbc);
        txtModel = new JTextField(15);
        gbc.gridx = 1; panel.add(txtModel, gbc);

        gbc.gridx = 0; gbc.gridy = 3; panel.add(new JLabel("Daily Rate (€):"), gbc);
        txtRate = new JTextField(15);
        gbc.gridx = 1; panel.add(txtRate, gbc);

        gbc.gridx = 0; gbc.gridy = 4; panel.add(new JLabel("Spec (Fuel / 4WD / Chauffeur):"), gbc);
        txtSpec = new JTextField("5.0", 15);
        gbc.gridx = 1; panel.add(txtSpec, gbc);

        gbc.gridx = 0; gbc.gridy = 5; panel.add(new JLabel("Available:"), gbc);
        chkAvailable = new JCheckBox("", true);
        gbc.gridx = 1; panel.add(chkAvailable, gbc);

        if (existingVehicle != null) {
            cmbType.setSelectedItem(existingVehicle.getVehicleType());
            cmbType.setEnabled(false);
            txtBrand.setText(existingVehicle.getBrand());
            txtModel.setText(existingVehicle.getModel());
            txtRate.setText(String.valueOf(existingVehicle.getDailyRate()));
            chkAvailable.setSelected(existingVehicle.isAvailable());
            if (existingVehicle instanceof EconomyCar) txtSpec.setText(String.valueOf(((EconomyCar) existingVehicle).getFuelEfficiency()));
            else if (existingVehicle instanceof SUV) txtSpec.setText(String.valueOf(((SUV) existingVehicle).isFourWheelDrive()));
            else if (existingVehicle instanceof LuxuryCar) txtSpec.setText(String.valueOf(((LuxuryCar) existingVehicle).isChauffeurIncluded()));
        }

        JButton btnSave = new JButton("Save Vehicle");
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        panel.add(btnSave, gbc);

        btnSave.addActionListener(e -> save());
        add(panel);
    }

    private void save() {
        try {
            String type = (String) cmbType.getSelectedItem();
            String brand = txtBrand.getText();
            String model = txtModel.getText();
            double rate = Double.parseDouble(txtRate.getText());
            boolean avail = chkAvailable.isSelected();
            int id = existingVehicle == null ? 0 : existingVehicle.getId();
            int serviceCount = existingVehicle == null ? 0 : existingVehicle.getRentalsSinceService();

            Vehicle v;
            if ("Economy".equals(type)) {
                v = new EconomyCar(id, brand, model, rate, avail, serviceCount, Double.parseDouble(txtSpec.getText()));
            } else if ("SUV".equals(type)) {
                v = new SUV(id, brand, model, rate, avail, serviceCount, Boolean.parseBoolean(txtSpec.getText()));
            } else {
                v = new LuxuryCar(id, brand, model, rate, avail, serviceCount, Boolean.parseBoolean(txtSpec.getText()));
            }

            service.saveVehicle(v, existingVehicle == null);
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Validation/Save Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
