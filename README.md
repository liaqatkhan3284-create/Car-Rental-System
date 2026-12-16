
# Car-Rental-System

# Car Rental Management System (Java Swing + SQLite)

## Overview
A desktop Java application implementing a three-level role-based Car Rental Management System using Java Swing GUI dialogs, SQLite database persistence, and strict Object-Oriented Programming (OOP) & SOLID principles.

## Project Structure
- `com.carrental.interfaces`: `IChargeable`, `IMaintainable`, `IDataRepository`
- `com.carrental.model`: `Vehicle` (abstract), `EconomyCar`, `SUV`, `LuxuryCar`, `User` (abstract), `Administrator`, `Manager`, `Customer`, `Rental`, `MaintenanceLog`
- `com.carrental.repository`: `DatabaseManager`, `UserRepository`, `VehicleRepository`, `RentalRepository`
- `com.carrental.service`: `RentalService` (business logic, validation, events)
- `com.carrental.exception`: `ValidationException`, `DatabaseOperationException`
- `com.carrental.ui`: `LoginDialog`, `RegisterDialog`, `AdminDashboardFrame`, `ManagerDashboardFrame`, `CustomerDashboardFrame`

## Default Accounts
- **Admin**: Username `admin` | Password `admin`
- **Manager**: Username `Jonas` | Password `Jonaitis`
- **Customer**: Username `Petras` | Password `Petraitis`
*(Note: Any newly registered Manager or Customer automatically gets `username = firstName` and `password = lastName` per project specification.)*

## How to Run
1. Download `sqlite-jdbc-3.45.1.0.jar` (and `slf4j-api` / `slf4j-simple` if needed) into `lib/`.
2. Compile:
   ```bash
   javac -cp "lib/*" -d bin src/com/carrental/**/*.java
   ```
3. Run:
   ```bash
   java -cp "bin:lib/*" com.carrental.Main
   ```

