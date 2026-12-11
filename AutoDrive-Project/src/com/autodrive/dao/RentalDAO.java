package com.autodrive.dao;

import com.autodrive.models.Rental;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;

public class RentalDAO {

    // ========== Create a rental contract ==========
    public boolean createRental(Rental rental) {

        // Only rent the car if it is still AVAILABLE (prevents double booking)
        String updateCarSql =
                "UPDATE cars SET Status = 'Rented' WHERE Car_ID = ? AND Status = 'Available'";

        String insertRentalSql =
                "INSERT INTO rentals " +
                "(Customer_ID, Car_ID, User_ID, Planned_Pickup_At, Planned_Return_At, " +
                "Actual_Pickup_At, Start_Mileage, End_Mileage, Agreed_Daily_Rate, Rental_Status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();

            if (conn == null) {
                System.out.println("Error: no database connection.");
                return false;
            }

            conn.setAutoCommit(false);

            try (PreparedStatement stmtCar = conn.prepareStatement(updateCarSql);
                 PreparedStatement stmtRental = conn.prepareStatement(
                         insertRentalSql, Statement.RETURN_GENERATED_KEYS)) {

                // 1. Update the car first (fail fast)
                stmtCar.setInt(1, rental.getCarId());
                if (stmtCar.executeUpdate() == 0) {
                    System.out.println("Transaction aborted: Car is not available or does not exist.");
                    conn.rollback();
                    return false;
                }

                // 2. Insert the rental
                stmtRental.setInt(1, rental.getCustomerId());
                stmtRental.setInt(2, rental.getCarId());
                stmtRental.setInt(3, rental.getUserId());
                stmtRental.setDate(4, rental.getPlannedPickupAt());
                stmtRental.setDate(5, rental.getPlannedReturnAt());
                stmtRental.setDate(6, rental.getPlannedPickupAt());   // Actual pickup = now
                stmtRental.setInt(7, rental.getStartMileage());
                stmtRental.setNull(8, Types.INTEGER);                 // End mileage unknown yet
                stmtRental.setBigDecimal(9,
                        rental.getAgreedDailyRate() != null ? rental.getAgreedDailyRate() : BigDecimal.ZERO);
                stmtRental.setString(10, "Active");

                if (stmtRental.executeUpdate() > 0) {
                    try (ResultSet keys = stmtRental.getGeneratedKeys()) {
                        if (keys.next()) {
                            rental.setRentalId(keys.getInt(1));
                        }
                    }
                    conn.commit();
                    return true;
                }

                conn.rollback();
                return false;
            }

        } catch (SQLException e) {
            System.out.println("Transaction failed. Rolling back... " + e.getMessage());
            rollbackQuietly(conn);
            return false;
        } finally {
            closeQuietly(conn);
        }
    }

    // ========== Close a rental and return the car ==========
    public boolean closeRental(int rentalId, int endMileage, Date actualReturnDate) {
        if (actualReturnDate == null) {
            System.out.println("Transaction aborted: Actual return date is required.");
            return false;
        }

        String checkSql =
                "SELECT r.Car_ID, r.Rental_Status, r.Start_Mileage, r.Actual_Pickup_At, " +
                "r.Planned_Pickup_At, r.Planned_Return_At, c.Status AS Car_Status " +
                "FROM rentals r JOIN cars c ON c.Car_ID = r.Car_ID " +
                "WHERE r.Rental_ID = ? FOR UPDATE";

        String updateRentalSql =
                "UPDATE rentals SET End_Mileage = ?, Actual_Return_At = ?, Rental_Status = 'Completed' " +
                "WHERE Rental_ID = ? AND Rental_Status = 'Active'";

        String updateCarSql =
                "UPDATE cars SET Status = 'Available', Current_Mileage = ? " +
                "WHERE Car_ID = ? AND Status = 'Rented'";

        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();

            if (conn == null) {
                System.out.println("Error: no database connection.");
                return false;
            }

            conn.setAutoCommit(false);

            int carId;
            int startMileage;
            Date actualPickupDate;
            Date plannedPickupDate;
            Date plannedReturnDate;
            String carStatus;
            String rentalStatus;

            // 1. Check that the contract exists and is still active
            try (PreparedStatement stmtCheck = conn.prepareStatement(checkSql)) {
                stmtCheck.setInt(1, rentalId);

                try (ResultSet rs = stmtCheck.executeQuery()) {
                    if (!rs.next()) {
                        System.out.println("Transaction aborted: Rental contract NOT FOUND!");
                        conn.rollback();
                        return false;
                    }

                    if ("Completed".equalsIgnoreCase(rs.getString("Rental_Status"))) {
                        System.out.println("Transaction aborted: Rental contract is already CLOSED!");
                        conn.rollback();
                        return false;
                    }

                    carId = rs.getInt("Car_ID");
                    startMileage = rs.getInt("Start_Mileage");
                    actualPickupDate = rs.getDate("Actual_Pickup_At");
                    plannedPickupDate = rs.getDate("Planned_Pickup_At");
                    plannedReturnDate = rs.getDate("Planned_Return_At");
                    carStatus = rs.getString("Car_Status");
                    rentalStatus = rs.getString("Rental_Status");
                }
            }

            if (!"Active".equalsIgnoreCase(rentalStatus)) {
                System.out.println("Transaction aborted: Rental contract is not active.");
                conn.rollback();
                return false;
            }

            if (!"Rented".equalsIgnoreCase(carStatus)) {
                System.out.println("Transaction aborted: Rental car status does not match ACTIVE rental.");
                conn.rollback();
                return false;
            }

            if (plannedPickupDate == null || plannedReturnDate == null ||
                    plannedReturnDate.before(plannedPickupDate)) {
                System.out.println("Transaction aborted: Invalid planned rental date range.");
                conn.rollback();
                return false;
            }

            if (actualPickupDate != null &&
                    actualReturnDate.before(actualPickupDate)) {
                System.out.println("Transaction aborted: Actual return cannot be before pickup.");
                conn.rollback();
                return false;
            }

            if (actualReturnDate.toLocalDate().isAfter(LocalDate.now())) {
                System.out.println("Transaction aborted: Actual return date cannot be in the future.");
                conn.rollback();
                return false;
            }

            // 3. Mileage sanity check
            if (endMileage < startMileage) {
                System.out.println("Transaction aborted: End mileage (" + endMileage
                        + ") cannot be less than start mileage (" + startMileage + ")!");
                conn.rollback();
                return false;
            }

            // 3. Close the rental
            try (PreparedStatement stmtRental = conn.prepareStatement(updateRentalSql)) {
                stmtRental.setInt(1, endMileage);
                stmtRental.setDate(2, actualReturnDate);
                stmtRental.setInt(3, rentalId);

                if (stmtRental.executeUpdate() == 0) {
                    System.out.println("Transaction aborted: Failed to update rental (maybe already closed).");
                    conn.rollback();
                    return false;
                }
            }

            // 4. Make the car available again
            try (PreparedStatement stmtCar = conn.prepareStatement(updateCarSql)) {
                stmtCar.setInt(1, endMileage);
                stmtCar.setInt(2, carId);

                if (stmtCar.executeUpdate() == 0) {
                    System.out.println("Transaction aborted: Failed to update car status.");
                    conn.rollback();
                    return false;
                }
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            System.out.println("Transaction failed: " + e.getMessage());
            rollbackQuietly(conn);
            return false;
        } finally {
            closeQuietly(conn);
        }
    }

    // ========== Helpers ==========
    private void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                System.out.println("Rollback failed: " + ex.getMessage());
            }
        }
    }

    private void closeQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ex) {
                System.out.println("Error restoring auto-commit: " + ex.getMessage());
            }
            try {
                conn.close();
            } catch (SQLException ex) {
                System.out.println("Error closing connection: " + ex.getMessage());
            }
        }
    }
}