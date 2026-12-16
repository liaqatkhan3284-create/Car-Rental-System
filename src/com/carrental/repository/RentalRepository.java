package com.carrental.repository;

import com.carrental.exception.DatabaseOperationException;
import com.carrental.interfaces.IDataRepository;
import com.carrental.model.Rental;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RentalRepository implements IDataRepository<Rental> {

    @Override
    public void add(Rental r) throws DatabaseOperationException {
        String sql = "INSERT INTO rentals (user_id, vehicle_id, days, total_price, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, r.getUserId());
            ps.setInt(2, r.getVehicleId());
            ps.setInt(3, r.getDays());
            ps.setDouble(4, r.getTotalPrice());
            ps.setString(5, r.getStatus());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to create rental record.", e);
        }
    }

    @Override
    public void update(Rental r) throws DatabaseOperationException {
        String sql = "UPDATE rentals SET status=? WHERE id=?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, r.getStatus());
            ps.setInt(2, r.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to update rental status.", e);
        }
    }

    @Override
    public void delete(int id) throws DatabaseOperationException {
        String sql = "DELETE FROM rentals WHERE id=?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to delete rental.", e);
        }
    }

    @Override
    public Rental getById(int id) throws DatabaseOperationException {
        return null;
    }

    @Override
    public List<Rental> getAll() throws DatabaseOperationException {
        return getRentalsByUserId(-1);
    }

    public List<Rental> getRentalsByUserId(int userId) throws DatabaseOperationException {
        List<Rental> list = new ArrayList<>();
        String sql = "SELECT r.id, r.user_id, r.vehicle_id, (v.brand || ' ' || v.model) AS vname, r.days, r.total_price, r.status " +
                     "FROM rentals r JOIN vehicles v ON r.vehicle_id = v.id" +
                     (userId > 0 ? " WHERE r.user_id = ?" : "");
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (userId > 0) ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Rental(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getInt("vehicle_id"),
                        rs.getString("vname"),
                        rs.getInt("days"),
                        rs.getDouble("total_price"),
                        rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to fetch rentals.", e);
        }
        return list;
    }
}
