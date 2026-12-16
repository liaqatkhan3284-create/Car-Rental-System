package com.carrental.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:car_rental.db";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public static void initializeDatabase() {
        String createUsers = "CREATE TABLE IF NOT EXISTS users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "first_name TEXT NOT NULL," +
                "last_name TEXT NOT NULL," +
                "username TEXT UNIQUE NOT NULL," +
                "password TEXT NOT NULL," +
                "role TEXT NOT NULL," +
                "extra_info TEXT)";

        String createVehicles = "CREATE TABLE IF NOT EXISTS vehicles (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "brand TEXT NOT NULL," +
                "model TEXT NOT NULL," +
                "type TEXT NOT NULL," +
                "daily_rate REAL NOT NULL," +
                "available INTEGER NOT NULL," +
                "rentals_since_service INTEGER DEFAULT 0," +
                "spec_detail TEXT)";

        String createRentals = "CREATE TABLE IF NOT EXISTS rentals (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id INTEGER NOT NULL," +
                "vehicle_id INTEGER NOT NULL," +
                "days INTEGER NOT NULL," +
                "total_price REAL NOT NULL," +
                "status TEXT NOT NULL," +
                "FOREIGN KEY(user_id) REFERENCES users(id)," +
                "FOREIGN KEY(vehicle_id) REFERENCES vehicles(id))";

        String createMaintenance = "CREATE TABLE IF NOT EXISTS maintenance_logs (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "vehicle_id INTEGER NOT NULL," +
                "description TEXT NOT NULL," +
                "cost REAL NOT NULL," +
                "log_date TEXT NOT NULL," +
                "FOREIGN KEY(vehicle_id) REFERENCES vehicles(id))";

        String createPolicies = "CREATE TABLE IF NOT EXISTS pricing_policies (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "vehicle_type TEXT UNIQUE NOT NULL," +
                "discount_pct REAL DEFAULT 0," +
                "tax_pct REAL DEFAULT 21.0)";

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute(createUsers);
            stmt.execute(createVehicles);
            stmt.execute(createRentals);
            stmt.execute(createMaintenance);
            stmt.execute(createPolicies);

            // Seed default users if table is empty
            stmt.execute("INSERT OR IGNORE INTO users (id, first_name, last_name, username, password, role, extra_info) VALUES " +
                    "(1, 'Liaqat', 'Khan', 'Liaqat', 'Khan', 'ADMIN', 'HQ'), " +
                    "(2, 'Saqib', 'Khan', 'Saqib', 'Khan', 'MANAGER', 'ALL'), " +
                    "(3, 'Uzair', 'Ahmad', 'Uzair', 'Ahmad', 'CUSTOMER', 'LT-982341')");

            // Seed default vehicles
            stmt.execute("INSERT OR IGNORE INTO vehicles (id, brand, model, type, daily_rate, available, rentals_since_service, spec_detail) VALUES " +
                    "(1, 'Toyota', 'Corolla', 'Economy', 35.0, 1, 1, '4.8')," +
                    "(2, 'Volkswagen', 'Golf', 'Economy', 38.0, 1, 4, '5.1')," +
                    "(3, 'Toyota', 'RAV4', 'SUV', 65.0, 1, 2, 'true')," +
                    "(4, 'BMW', 'X5', 'SUV', 95.0, 1, 5, 'true')," +
                    "(5, 'Mercedes-Benz', 'S-Class', 'Luxury', 160.0, 1, 0, 'true')");

            // Seed default pricing policies
            stmt.execute("INSERT OR IGNORE INTO pricing_policies (id, vehicle_type, discount_pct, tax_pct) VALUES " +
                    "(1, 'Economy', 10.0, 21.0)," +
                    "(2, 'SUV', 5.0, 21.0)," +
                    "(3, 'Luxury', 0.0, 21.0)");

        } catch (SQLException e) {
            System.err.println("Database initialization error: " + e.getMessage());
        }
    }
}
