package com.autodrive.dao;

import com.autodrive.models.Car;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CarDAO {

      public List<Car> findAll() throws SQLException {
            String sql = "SELECT Car_ID, Plate_Number, Brand_Model, Daily_Rate, " +
                    "Current_Mileage, Status FROM cars ORDER BY Car_ID DESC";
            List<Car> cars = new ArrayList<>();

            try (Connection conn = DatabaseConnection.getConnection()) {
                  if (conn == null) {
                        throw new SQLException("Unable to connect to the database.");
                  }
                  try (PreparedStatement stmt = conn.prepareStatement(sql);
                       ResultSet rs = stmt.executeQuery()) {
                        while (rs.next()) {
                              cars.add(new Car(
                                      rs.getInt("Car_ID"),
                                      rs.getString("Plate_Number"),
                                      rs.getString("Brand_Model"),
                                      rs.getBigDecimal("Daily_Rate"),
                                      rs.getInt("Current_Mileage"),
                                      fromDatabaseStatus(rs.getString("Status"))));
                        }
                  }
            }
            return cars;
      }

      // Method to add a new car to the fleet
      public boolean addCar(Car car) {

            String sql = "INSERT INTO CARS (Plate_Number, Brand_Model, Daily_Rate, Current_Mileage, Status) VALUES (?, ?, ?, ?, ?)";

            try (Connection conn = DatabaseConnection.getConnection()) {

                  // Your defensive check
                  if (conn == null) {
                        System.out.println("Error: no database connection.");
                        return false;
                  }

                  try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                        stmt.setString(1, car.getPlateNumber());
                        stmt.setString(2, car.getBrandModel());
                        stmt.setBigDecimal(3, car.getDailyRate());
                        stmt.setInt(4, car.getCurrentMileage());

                        // Converting Enum to String for MySQL compatibility
                        stmt.setString(5, toDatabaseStatus(car.getStatus()));
                        return stmt.executeUpdate() > 0;
                  }

            } catch (SQLException e) {
                  System.out.println("Error saving car: " + e.getMessage());
                  return false;
            }
      }

      public boolean updateCarStatus(int carId, Car.CarStatus newStatus) {
            String sql = "UPDATE cars SET Status = ? WHERE Car_ID = ?";

            try (Connection conn = DatabaseConnection.getConnection()) {
                  if (conn == null) {
                        System.out.println("Error: no database connection.");
                        return false;
                  }

                  try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                        stmt.setString(1, toDatabaseStatus(newStatus));
                        stmt.setInt(2, carId);
                        return stmt.executeUpdate() > 0;
                  }
            } catch (SQLException e) {
                  System.out.println("Error updating car status: " + e.getMessage());
                  return false;
            }
      }

      private String toDatabaseStatus(Car.CarStatus status) {
            switch (status) {
                  case AVAILABLE:
                        return "Available";
                  case RENTED:
                        return "Rented";
                  case MAINTENANCE:
                        return "Maintenance";
                  case RETIRED:
                        return "Retired";
                  default:
                        throw new IllegalArgumentException("Unknown car status.");
            }
      }

      private Car.CarStatus fromDatabaseStatus(String status) throws SQLException {
            if (status == null) {
                  throw new SQLException("A car has an unknown status.");
            }
            switch (status.trim().toLowerCase()) {
                  case "available":
                        return Car.CarStatus.AVAILABLE;
                  case "rented":
                        return Car.CarStatus.RENTED;
                  case "maintenance":
                        return Car.CarStatus.MAINTENANCE;
                  case "retired":
                        return Car.CarStatus.RETIRED;
                  default:
                        throw new SQLException("Unknown car status: " + status);
            }
      }
}