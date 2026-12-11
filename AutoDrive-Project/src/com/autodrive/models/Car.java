package com.autodrive.models;

import java.math.BigDecimal;

public class Car {
    
    // 1. Defining the Enum (Very Important)
    public enum CarStatus { 
        AVAILABLE, RENTED, MAINTENANCE, RETIRED 
    }

    private int carId;
    private String plateNumber;
    private String brandModel;
    private BigDecimal dailyRate;
    private int currentMileage;
    
    // 2. Variable type must be CarStatus, NOT String
    private CarStatus status; 

    // For creating a new Car before inserting into DB
    public Car(String plateNumber, String brandModel, BigDecimal dailyRate,
               int currentMileage, CarStatus status) {
        setPlateNumber(plateNumber);
        setBrandModel(brandModel);
        setDailyRate(dailyRate);
        setCurrentMileage(currentMileage);
        setStatus(status);
    }

    // For loading a Car from the DB (with ID)
    public Car(int carId, String plateNumber, String brandModel,
               BigDecimal dailyRate, int currentMileage, CarStatus status) {
        this(plateNumber, brandModel, dailyRate, currentMileage, status);
        this.carId = carId;
    }

    // Getters
    public int getCarId() { return carId; }
    public String getPlateNumber() { return plateNumber; }
    public String getBrandModel() { return brandModel; }
    public BigDecimal getDailyRate() { return dailyRate; }
    public int getCurrentMileage() { return currentMileage; }
    public CarStatus getStatus() { return status; } // Returns Enum

    // Setters
    public void setCarId(int carId) { this.carId = carId; }
    public void setPlateNumber(String plateNumber) {
        if (plateNumber == null || plateNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Plate number is required.");
        }
        this.plateNumber = plateNumber.trim();
    }
    public void setBrandModel(String brandModel) {
        if (brandModel == null || brandModel.trim().isEmpty()) {
            throw new IllegalArgumentException("Brand/model is required.");
        }
        this.brandModel = brandModel.trim();
    }
    public void setDailyRate(BigDecimal dailyRate) {
        if (dailyRate == null || dailyRate.signum() <= 0) {
            throw new IllegalArgumentException("Daily rate must be greater than zero.");
        }
        this.dailyRate = dailyRate;
    }
    public void setCurrentMileage(int currentMileage) {
        if (currentMileage < 0) {
            throw new IllegalArgumentException("Current mileage cannot be negative.");
        }
        this.currentMileage = currentMileage;
    }
    public void setStatus(CarStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Car status is required.");
        }
        this.status = status;
    }
}