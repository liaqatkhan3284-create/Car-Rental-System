package com.carrental.ui;

import com.carrental.model.User;
import com.carrental.service.RentalService;

import javax.swing.*;
import java.awt.*;

public class RegisterDialog extends JDialog {
    private final RentalService service;
    private JTextField txtFirstName, txtLastName, txtExtra;
    private JComboBox<String> cmbRole;

    public RegisterDialog(Frame owner, RentalService service) {
        super(owner, "Register Account (Auto Credentials)", true);
        this.service = service;
        setSize(420, 280);
        setLocationRelativeTo(owner);
        initUI();
    }

    private void initUI() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("First Name (Login):"), gbc);
        txtFirstName = new JTextField(15);
        gbc.gridx = 1;
        panel.add(txtFirstName, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Last Name (Password):"), gbc);
        txtLastName = new JTextField(15);
        gbc.gridx = 1;
        panel.add(txtLastName, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Account Role:"), gbc);
        cmbRole = new JComboBox<>(new String[]{"CUSTOMER", "MANAGER"});
        gbc.gridx = 1;
        panel.add(cmbRole, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("License / Category:"), gbc);
        txtExtra = new JTextField("B-STANDARD", 15);
        gbc.gridx = 1;
        panel.add(txtExtra, gbc);

        JLabel lblNote = new JLabel("<html><i>Note: Username = First Name, Password = Last Name automatically.</i></html>");
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        panel.add(lblNote, gbc);

        JButton btnSubmit = new JButton("Create Account");
        gbc.gridy = 5;
        panel.add(btnSubmit, gbc);

        btnSubmit.addActionListener(e -> handleRegister());
        add(panel);
    }

    private void handleRegister() {
        try {
            User created = service.registerUser(
                    txtFirstName.getText(),
                    txtLastName.getText(),
                    (String) cmbRole.getSelectedItem(),
                    txtExtra.getText()
            );
            JOptionPane.showMessageDialog(this,
                    "Registration successful!\n" +
                            "Login Username: " + created.getUsername() + "\n" +
                            "Generated Password: " + created.getPassword(),
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Registration Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
