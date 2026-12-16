package com.carrental.repository;

import com.carrental.exception.DatabaseOperationException;
import com.carrental.interfaces.IDataRepository;
import com.carrental.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserRepository implements IDataRepository<User> {

    private User mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String fn = rs.getString("first_name");
        String ln = rs.getString("last_name");
        String un = rs.getString("username");
        String pw = rs.getString("password");
        String role = rs.getString("role");
        String extra = rs.getString("extra_info");

        switch (role) {
            case "ADMIN":
                return new Administrator(id, fn, ln, un, pw);
            case "MANAGER":
                return new Manager(id, fn, ln, un, pw, extra);
            default:
                return new Customer(id, fn, ln, un, pw, extra);
        }
    }

    public User authenticate(String username, String password) throws DatabaseOperationException {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Authentication database query failed.", e);
        }
    }

    @Override
    public void add(User user) throws DatabaseOperationException {
        String sql = "INSERT INTO users (first_name, last_name, username, password, role, extra_info) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getFirstName());
            ps.setString(2, user.getLastName());
            ps.setString(3, user.getUsername());
            ps.setString(4, user.getPassword());
            ps.setString(5, user.getRole());
            String extra = "";
            if (user instanceof Manager) extra = ((Manager) user).getAssignedCategory();
            else if (user instanceof Customer) extra = ((Customer) user).getDriverLicense();
            ps.setString(6, extra);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to register user (username may already exist).", e);
        }
    }

    @Override
    public void update(User user) throws DatabaseOperationException {
        String sql = "UPDATE users SET first_name=?, last_name=?, username=?, password=?, role=? WHERE id=?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getFirstName());
            ps.setString(2, user.getLastName());
            ps.setString(3, user.getUsername());
            ps.setString(4, user.getPassword());
            ps.setString(5, user.getRole());
            ps.setInt(6, user.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to update user.", e);
        }
    }

    @Override
    public void delete(int id) throws DatabaseOperationException {
        String sql = "DELETE FROM users WHERE id=?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to delete user.", e);
        }
    }

    @Override
    public User getById(int id) throws DatabaseOperationException {
        String sql = "SELECT * FROM users WHERE id=?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? mapRow(rs) : null;
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error fetching user by ID.", e);
        }
    }

    @Override
    public List<User> getAll() throws DatabaseOperationException {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users";
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Error retrieving users.", e);
        }
        return list;
    }
}
