package com.autodrive.models;

import java.math.BigDecimal;
import java.sql.Date;

public class Rental {

    public enum RentalStatus {
        ACTIVE, COMPLETED
    }

    private int rentalId;
    private int customerId;
    private int carId;
    private int userId;
    private Date plannedPickupAt;
    private Date plannedReturnAt;
    private Date actualReturnAt;
    private int startMileage;
    private Integer endMileage;          // null until the car is returned
    private BigDecimal agreedDailyRate;
    private RentalStatus status;

    // For creating a NEW contract (ACTIVE)
    public Rental(int customerId, int carId, int userId,
                  Date plannedPickupAt, Date plannedReturnAt,
                  int startMileage, BigDecimal agreedDailyRate) {
        this.customerId = customerId;
        this.carId = carId;
        this.userId = userId;
        this.plannedPickupAt = plannedPickupAt;
        this.plannedReturnAt = plannedReturnAt;
        this.startMileage = startMileage;
        this.endMileage = null;
        this.agreedDailyRate = agreedDailyRate;
        this.status = RentalStatus.ACTIVE;
    }

    // Getters
    public int getRentalId() { return rentalId; }
    public int getCustomerId() { return customerId; }
    public int getCarId() { return carId; }
    public int getUserId() { return userId; }
    public Date getPlannedPickupAt() { return plannedPickupAt; }
    public Date getPlannedReturnAt() { return plannedReturnAt; }
    public Date getActualReturnAt() { return actualReturnAt; }
    public int getStartMileage() { return startMileage; }
    public Integer getEndMileage() { return endMileage; }
    public BigDecimal getAgreedDailyRate() { return agreedDailyRate; }
    public RentalStatus getStatus() { return status; }

    // Setters
    public void setRentalId(int rentalId) { this.rentalId = rentalId; }
    public void setActualReturnAt(Date actualReturnAt) { this.actualReturnAt = actualReturnAt; }
    public void setEndMileage(Integer endMileage) { this.endMileage = endMileage; }
    public void setStatus(RentalStatus status) { this.status = status; }
}