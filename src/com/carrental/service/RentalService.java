package com.carrental.service;

import com.carrental.exception.DatabaseOperationException;
import com.carrental.exception.ValidationException;
import com.carrental.interfaces.IDataRepository;
import com.carrental.model.*;
import com.carrental.repository.RentalRepository;
import com.carrental.repository.UserRepository;
import com.carrental.repository.VehicleRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class RentalService {
    private final IDataRepository<User> userRepo;
    private final IDataRepository<Vehicle> vehicleRepo;
    private final IDataRepository<Rental> rentalRepo;
    private final List<Consumer<String>> maintenanceAlertListeners = new ArrayList<>();

    public RentalService(IDataRepository<User> userRepo, IDataRepository<Vehicle> vehicleRepo, IDataRepository<Rental> rentalRepo) {
        this.userRepo = userRepo;
        this.vehicleRepo = vehicleRepo;
        this.rentalRepo = rentalRepo;
    }

    public void addMaintenanceAlertListener(Consumer<String> listener) {
        maintenanceAlertListeners.add(listener);
    }

    private void notifyMaintenanceAlert(String message) {
        for (Consumer<String> listener : maintenanceAlertListeners) {
            listener.accept(message);
        }
    }

    public User login(String username, String password) throws ValidationException, DatabaseOperationException {
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            throw new ValidationException("Username and password cannot be empty.");
        }
        User user = ((UserRepository) userRepo).authenticate(username.trim(), password.trim());
        if (user == null) {
            throw new ValidationException("Invalid credentials. Please try again.");
        }
        return user;
    }

    /**
     * Requirement: When registering a manager or user, login name = first name, password = last name automatically.
     */
    public User registerUser(String firstName, String lastName, String role, String extraInfo)
            throws ValidationException, DatabaseOperationException {
        if (firstName == null || firstName.trim().isEmpty() || lastName == null || lastName.trim().isEmpty()) {
            throw new ValidationException("First name and last name are mandatory.");
        }
        String fn = firstName.trim();
        String ln = lastName.trim();
        String autoUsername = fn;
        String autoPassword = ln;

        User newUser;
        if ("MANAGER".equalsIgnoreCase(role)) {
            newUser = new Manager(0, fn, ln, autoUsername, autoPassword, extraInfo);
        } else {
            newUser = new Customer(0, fn, ln, autoUsername, autoPassword, extraInfo);
        }
        userRepo.add(newUser);
        return newUser;
    }

    public void bookVehicle(Customer customer, Vehicle vehicle, int days)
            throws ValidationException, DatabaseOperationException {
        if (days <= 0 || days > 90) {
            throw new ValidationException("Rental duration must be between 1 and 90 days.");
        }
        if (!vehicle.isAvailable()) {
            throw new ValidationException("Selected vehicle is currently unavailable.");
        }

        double total = vehicle.calculatePrice(days);
        Rental rental = new Rental(0, customer.getId(), vehicle.getId(),
                vehicle.getBrand() + " " + vehicle.getModel(), days, total, "ACTIVE");
        rentalRepo.add(rental);

        vehicle.setAvailable(false);
        vehicle.setRentalsSinceService(vehicle.getRentalsSinceService() + 1);
        vehicleRepo.update(vehicle);

        if (vehicle.needsService()) {
            notifyMaintenanceAlert("ALERT: Vehicle " + vehicle.getBrand() + " " + vehicle.getModel() +
                    " (ID: " + vehicle.getId() + ") has reached " + vehicle.getRentalsSinceService() +
                    " rentals and requires scheduled maintenance!");
        }
    }

    public void returnVehicle(Rental rental) throws DatabaseOperationException {
        rental.setStatus("COMPLETED");
        rentalRepo.update(rental);

        Vehicle v = vehicleRepo.getById(rental.getVehicleId());
        if (v != null) {
            v.setAvailable(true);
            vehicleRepo.update(v);
        }
    }

    public void serviceVehicle(Vehicle vehicle, String notes, double cost)
            throws ValidationException, DatabaseOperationException {
        if (cost < 0) throw new ValidationException("Service cost cannot be negative.");
        vehicle.performMaintenance();
        vehicleRepo.update(vehicle);
        ((VehicleRepository) vehicleRepo).logMaintenance(vehicle.getId(), notes, cost);
    }

    public List<Vehicle> searchVehicles(String keyword, String type, boolean onlyAvailable) throws DatabaseOperationException {
        return ((VehicleRepository) vehicleRepo).searchAndFilter(keyword, type, onlyAvailable);
    }

    public List<Rental> getCustomerRentals(int userId) throws DatabaseOperationException {
        return ((RentalRepository) rentalRepo).getRentalsByUserId(userId);
    }

    public List<Rental> getAllRentals() throws DatabaseOperationException {
        return rentalRepo.getAll();
    }

    public List<User> getAllUsers() throws DatabaseOperationException {
        return userRepo.getAll();
    }

    public void deleteUser(int id) throws DatabaseOperationException {
        userRepo.delete(id);
    }

    public void saveVehicle(Vehicle v, boolean isNew) throws DatabaseOperationException {
        if (isNew) vehicleRepo.add(v);
        else vehicleRepo.update(v);
    }

    public void deleteVehicle(int id) throws DatabaseOperationException {
        vehicleRepo.delete(id);
    }
}
