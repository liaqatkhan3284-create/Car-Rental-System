package com.carrental.ui;

import com.carrental.model.*;
import com.carrental.service.RentalService;

import javax.swing.*;
import java.awt.*;

public class LoginDialog extends JFrame {
    private final RentalService service;
    private JTextField txtUsername;
    private JPasswordField txtPassword;

    public LoginDialog(RentalService service) {
        this.service = service;
        setTitle("Car Rental System - Login");
        setSize(400, 250);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblHeader = new JLabel("Car Rental Management System", SwingConstants.CENTER);
        lblHeader.setFont(new Font("SansSerif", Font.BOLD, 16));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(lblHeader, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1; gbc.gridx = 0;
        panel.add(new JLabel("Username (First Name):"), gbc);
        txtUsername = new JTextField(15);
        gbc.gridx = 1;
        panel.add(txtUsername, gbc);

        gbc.gridy = 2; gbc.gridx = 0;
        panel.add(new JLabel("Password (Last Name):"), gbc);
        txtPassword = new JPasswordField(15);
        gbc.gridx = 1;
        panel.add(txtPassword, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        JButton btnLogin = new JButton("Login");
        JButton btnRegister = new JButton("Register New Account");
        btnPanel.add(btnLogin);
        btnPanel.add(btnRegister);

        gbc.gridy = 3; gbc.gridx = 0; gbc.gridwidth = 2;
        panel.add(btnPanel, gbc);

        btnLogin.addActionListener(e -> handleLogin());
        btnRegister.addActionListener(e -> new RegisterDialog(this, service).setVisible(true));

        add(panel);
    }

    private void handleLogin() {
        try {
            User user = service.login(txtUsername.getText(), new String(txtPassword.getPassword()));
            dispose();
            if (user instanceof Administrator) {
                new AdminDashboardFrame(service, (Administrator) user).setVisible(true);
            } else if (user instanceof Manager) {
                new ManagerDashboardFrame(service, (Manager) user).setVisible(true);
            } else if (user instanceof Customer) {
                new CustomerDashboardFrame(service, (Customer) user).setVisible(true);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Login Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
