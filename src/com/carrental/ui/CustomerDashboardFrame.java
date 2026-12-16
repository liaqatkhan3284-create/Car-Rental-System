package com.carrental.ui;

import com.carrental.model.*;
import com.carrental.service.RentalService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class CustomerDashboardFrame extends JFrame {
    private final RentalService service;
    private final Customer customer;
    private DefaultTableModel catalogModel, myRentalsModel;
    private JTextField txtSearch, txtDays;
    private JComboBox<String> cmbCategory;

    public CustomerDashboardFrame(RentalService service, Customer customer) {
        this.service = service;
        this.customer = customer;
        setTitle(customer.getDashboardTitle());
        setSize(840, 520);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
        refreshData();
    }

    private void initUI() {
        JTabbedPane tabs = new JTabbedPane();

        // Catalog Tab
        JPanel catalogPanel = new JPanel(new BorderLayout());
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterBar.add(new JLabel("Search Brand/Model:"));
        txtSearch = new JTextField(12);
        filterBar.add(txtSearch);
        filterBar.add(new JLabel("Type:"));
        cmbCategory = new JComboBox<>(new String[]{"ALL", "Economy", "SUV", "Luxury"});
        filterBar.add(cmbCategory);
        JButton btnSearch = new JButton("Filter Available");
        filterBar.add(btnSearch);

        catalogModel = new DefaultTableModel(new String[]{"ID", "Type", "Brand", "Model", "Base Rate (€/day)", "Features"}, 0);
        JTable catalogTable = new JTable(catalogModel);

        JPanel bookBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bookBar.add(new JLabel("Rental Days:"));
        txtDays = new JTextField("3", 5);
        bookBar.add(txtDays);
        JButton btnQuote = new JButton("Calculate Quote");
        JButton btnBook = new JButton("Rent Selected Vehicle");
        bookBar.add(btnQuote);
        bookBar.add(btnBook);

        catalogPanel.add(filterBar, BorderLayout.NORTH);
        catalogPanel.add(new JScrollPane(catalogTable), BorderLayout.CENTER);
        catalogPanel.add(bookBar, BorderLayout.SOUTH);

        // My Rentals Tab
        JPanel rentalsPanel = new JPanel(new BorderLayout());
        myRentalsModel = new DefaultTableModel(new String[]{"Rental ID", "Vehicle", "Days", "Total Cost (€)", "Status"}, 0);
        JTable rentalsTable = new JTable(myRentalsModel);
        JButton btnReturn = new JButton("Return Selected Vehicle");
        rentalsPanel.add(new JScrollPane(rentalsTable), BorderLayout.CENTER);
        rentalsPanel.add(btnReturn, BorderLayout.SOUTH);

        btnSearch.addActionListener(e -> refreshData());

        btnQuote.addActionListener(e -> {
            Vehicle selected = getSelectedCatalogVehicle(catalogTable);
            if (selected != null) {
                try {
                    int days = Integer.parseInt(txtDays.getText());
                    double price = selected.calculatePrice(days);
                    JOptionPane.showMessageDialog(this,
                            String.format("Polymorphic Price Quote for %s %s (%s):\n" +
                                            "Duration: %d days\n" +
                                            "Total Calculated Price: €%.2f",
                                    selected.getBrand(), selected.getModel(), selected.getVehicleType(), days, price),
                            "Price Quote", JOptionPane.INFORMATION_MESSAGE);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Enter a valid integer for days.");
                }
            }
        });

        btnBook.addActionListener(e -> {
            Vehicle selected = getSelectedCatalogVehicle(catalogTable);
            if (selected != null) {
                try {
                    int days = Integer.parseInt(txtDays.getText());
                    service.bookVehicle(customer, selected, days);
                    JOptionPane.showMessageDialog(this, "Vehicle booked successfully!");
                    refreshData();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Booking Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnReturn.addActionListener(e -> {
            int row = rentalsTable.getSelectedRow();
            if (row >= 0) {
                int rentalId = (int) myRentalsModel.getValueAt(row, 0);
                String status = (String) myRentalsModel.getValueAt(row, 4);
                if (!"ACTIVE".equals(status)) {
                    JOptionPane.showMessageDialog(this, "This rental is already completed.");
                    return;
                }
                try {
                    for (Rental r : service.getCustomerRentals(customer.getId())) {
                        if (r.getId() == rentalId) {
                            service.returnVehicle(r);
                            JOptionPane.showMessageDialog(this, "Vehicle returned! Thank you.");
                            refreshData();
                            break;
                        }
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage());
                }
            }
        });

        tabs.addTab("Available Vehicles", catalogPanel);
        tabs.addTab("My Rentals & Cart", rentalsPanel);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        topBar.add(new JLabel("Account: " + customer.showInformation() + " | License: " + customer.getDriverLicense()), BorderLayout.WEST);
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> { dispose(); new LoginDialog(service).setVisible(true); });
        topBar.add(btnLogout, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    private Vehicle getSelectedCatalogVehicle(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a vehicle from the table first.");
            return null;
        }
        int id = (int) catalogModel.getValueAt(row, 0);
        try {
            for (Vehicle v : service.searchVehicles("", "ALL", true)) {
                if (v.getId() == id) return v;
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
        return null;
    }

    private void refreshData() {
        try {
            catalogModel.setRowCount(0);
            for (Vehicle v : service.searchVehicles(txtSearch.getText(), (String) cmbCategory.getSelectedItem(), true)) {
                catalogModel.addRow(new Object[]{
                        v.getId(), v.getVehicleType(), v.getBrand(), v.getModel(), v.getDailyRate(), v.getSpecificDetail()
                });
            }
            myRentalsModel.setRowCount(0);
            for (Rental r : service.getCustomerRentals(customer.getId())) {
                myRentalsModel.addRow(new Object[]{
                        r.getId(), r.getVehicleSummary(), r.getDays(), String.format("%.2f", r.getTotalPrice()), r.getStatus()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
}
