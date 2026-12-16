package com.carrental.repository;

import com.carrental.exception.DatabaseOperationException;
import com.carrental.interfaces.IDataRepository;
import com.carrental.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehicleRepository implements IDataRepository<Vehicle> {

    private Vehicle mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String brand = rs.getString("brand");
        String model = rs.getString("model");
        String type = rs.getString("type");
        double rate = rs.getDouble("daily_rate");
        boolean avail = rs.getInt("available") == 1;
        int serviceCount = rs.getInt("rentals_since_service");
        String spec = rs.getString("spec_detail");

        switch (type) {
            case "Economy":
                double fuel = 5.0;
                try { fuel = Double.parseDouble(spec); } catch (Exception ignored) {}
                return new EconomyCar(id, brand, model, rate, avail, serviceCount, fuel);
            case "SUV":
                boolean fwd = Boolean.parseBoolean(spec);
                return new SUV(id, brand, model, rate, avail, serviceCount, fwd);
            default:
                boolean chauffeur = Boolean.parseBoolean(spec);
                return new LuxuryCar(id, brand, model, rate, avail, serviceCount, chauffeur);
        }
    }

    @Override
    public void add(Vehicle v) throws DatabaseOperationException {
        String sql = "INSERT INTO vehicles (brand, model, type, daily_rate, available, rentals_since_service, spec_detail) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, v.getBrand());
            ps.setString(2, v.getModel());
            ps.setString(3, v.getVehicleType());
            ps.setDouble(4, v.getDailyRate());
            ps.setInt(5, v.isAvailable() ? 1 : 0);
            ps.setInt(6, v.getRentalsSinceService());
            ps.setString(7, extractRawSpec(v));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to add vehicle.", e);
        }
    }

    private String extractRawSpec(Vehicle v) {
        if (v instanceof EconomyCar) return String.valueOf(((EconomyCar) v).getFuelEfficiency());
        if (v instanceof SUV) return String.valueOf(((SUV) v).isFourWheelDrive());
        if (v instanceof LuxuryCar) return String.valueOf(((LuxuryCar) v).isChauffeurIncluded());
        return "";
    }

    @Override
    public void update(Vehicle v) throws DatabaseOperationException {
        String sql = "UPDATE vehicles SET brand=?, model=?, type=?, daily_rate=?, available=?, rentals_since_service=?, spec_detail=? WHERE id=?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, v.getBrand());
            ps.setString(2, v.getModel());
            ps.setString(3, v.getVehicleType());
            ps.setDouble(4, v.getDailyRate());
            ps.setInt(5, v.isAvailable() ? 1 : 0);
            ps.setInt(6, v.getRentalsSinceService());
            ps.setString(7, extractRawSpec(v));
            ps.setInt(8, v.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to update vehicle.", e);
        }
    }

    @Override
    public void delete(int id) throws DatabaseOperationException {
        String sql = "DELETE FROM vehicles WHERE id=?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to delete vehicle.", e);
        }
    }

    @Override
    public Vehicle getById(int id) throws DatabaseOperationException {
        String sql = "SELECT * FROM vehicles WHERE id=?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? mapRow(rs) : null;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to fetch vehicle.", e);
        }
    }

    @Override
    public List<Vehicle> getAll() throws DatabaseOperationException {
        List<Vehicle> list = new ArrayList<>();
        String sql = "SELECT * FROM vehicles";
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to retrieve vehicles.", e);
        }
        return list;
    }

    public List<Vehicle> searchAndFilter(String keyword, String typeFilter, boolean onlyAvailable) throws DatabaseOperationException {
        List<Vehicle> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM vehicles WHERE 1=1");
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND (LOWER(brand) LIKE ? OR LOWER(model) LIKE ?)");
        }
        if (typeFilter != null && !typeFilter.equals("ALL")) {
            sql.append(" AND type = ?");
        }
        if (onlyAvailable) {
            sql.append(" AND available = 1");
        }

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (keyword != null && !keyword.trim().isEmpty()) {
                String pattern = "%" + keyword.trim().toLowerCase() + "%";
                ps.setString(idx++, pattern);
                ps.setString(idx++, pattern);
            }
            if (typeFilter != null && !typeFilter.equals("ALL")) {
                ps.setString(idx++, typeFilter);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Search query failed.", e);
        }
        return list;
    }

    public void logMaintenance(int vehicleId, String desc, double cost) throws DatabaseOperationException {
        String sql = "INSERT INTO maintenance_logs (vehicle_id, description, cost, log_date) VALUES (?, ?, ?, DATE('now'))";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, vehicleId);
            ps.setString(2, desc);
            ps.setDouble(3, cost);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to log maintenance.", e);
        }
    }
}
