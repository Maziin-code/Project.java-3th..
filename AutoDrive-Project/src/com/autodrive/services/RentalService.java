package com.autodrive.services;

import com.autodrive.dao.RentalDAO;
import com.autodrive.models.Rental;

import java.math.BigDecimal;
import java.sql.Date;

public class RentalService {

    private final RentalDAO rentalDAO = new RentalDAO();

    /**
     * Create a new rental after validating business rules.
     */
    public boolean createNewRental(int customerId, int carId, int userId,
                                   int startMileage, BigDecimal dailyRate,
                                   Date pickupDate, Date plannedReturnDate) {

        // ===== Validation =====

        if (customerId <= 0 || carId <= 0 || userId <= 0) {
            System.out.println("[SERVICE Error] Customer, Car and User IDs must be positive.");
            return false;
        }

        if (dailyRate == null || dailyRate.signum() <= 0) {
            System.out.println("[SERVICE Error] Daily rate must be greater than zero.");
            return false;
        }

        if (startMileage < 0) {
            System.out.println("[SERVICE Error] Start mileage cannot be negative.");
            return false;
        }

        if (pickupDate == null || plannedReturnDate == null) {
            System.out.println("[SERVICE Error] Pickup and planned return dates are required.");
            return false;
        }

        if (plannedReturnDate.before(pickupDate)) {
            System.out.println("[SERVICE Error] Planned return date cannot be before pickup date.");
            return false;
        }

        // ===== Create Rental Object =====

        Rental rental = new Rental(
                customerId,
                carId,
                userId,
                pickupDate,
                plannedReturnDate,
                startMileage,
                dailyRate
        );

        // ===== Save Rental =====

        boolean created = rentalDAO.createRental(rental);

        if (created) {
            System.out.println(
                    "[SERVICE Success] Rental created successfully. Rental ID: "
                            + rental.getRentalId()
            );
        } else {
            System.out.println("[SERVICE Error] Failed to create rental.");
        }

        return created;
    }

    /**
     * Close an active rental after validating return information.
     */
    public boolean closeRentalContract(int rentalId, int endMileage,
                                       Date actualReturnDate) {

        // ===== Validation =====

        if (rentalId <= 0) {
            System.out.println("[SERVICE Error] Rental ID must be positive.");
            return false;
        }

        if (endMileage < 0) {
            System.out.println("[SERVICE Error] End mileage cannot be negative.");
            return false;
        }

        if (actualReturnDate == null) {
            System.out.println("[SERVICE Error] Actual return date is required.");
            return false;
        }

        // ===== Close Rental =====
        // DAO must verify that:
        // 1. The rental exists and is ACTIVE.
        // 2. End mileage >= Start mileage.
        // 3. Actual return date is valid.
        // 4. Rental and car updates happen in one transaction.

        boolean closed = rentalDAO.closeRental(
                rentalId,
                endMileage,
                actualReturnDate
        );

        if (closed) {
            System.out.println(
                    "[SERVICE Success] Rental closed successfully. Car status updated."
            );
        } else {
            System.out.println("[SERVICE Error] Failed to close rental.");
        }

        return closed;
    }
}