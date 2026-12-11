package com.autodrive.services;

import com.autodrive.dao.CarDAO;
import com.autodrive.models.Car;
import com.autodrive.models.Car.CarStatus;

import java.sql.SQLException;
import java.util.List;

public class CarService {

    private final CarDAO carDAO = new CarDAO();

    public List<Car> getCars() throws SQLException {
        return carDAO.findAll();
    }

    public boolean addCar(Car car) {
        if (car == null) {
            System.out.println("[SERVICE Error] Car object cannot be null.");
            return false;
        }
        if (car.getPlateNumber() == null || car.getPlateNumber().trim().isEmpty()) {
            System.out.println("[SERVICE Error] Plate number is required.");
            return false;
        }
        if (car.getBrandModel() == null || car.getBrandModel().trim().isEmpty()) {
            System.out.println("[SERVICE Error] Car brand/model is required.");
            return false;
        }
        if (car.getDailyRate() == null || car.getDailyRate().signum() <= 0) {
            System.out.println("[SERVICE Error] Daily rate must be greater than zero.");
            return false;
        }
        if (car.getCurrentMileage() < 0) {
            System.out.println("[SERVICE Error] Initial mileage cannot be negative.");
            return false;
        }
        if (car.getStatus() == null) {
            System.out.println("[SERVICE Error] Car status is required.");
            return false;
        }

        boolean added = carDAO.addCar(car);
        if (added) {
            System.out.println("[SERVICE Success] Car added to the fleet.");
        }
        return added;
    }

    public boolean updateCarStatus(int carId, CarStatus newStatus) {
        if (carId <= 0) {
            System.out.println("[SERVICE Error] Invalid Car ID.");
            return false;
        }
        if (newStatus == null) {
            System.out.println("[SERVICE Error] Status is required.");
            return false;
        }

        boolean updated = carDAO.updateCarStatus(carId, newStatus);
        if (updated) {
            System.out.println("[SERVICE Success] Car status updated to: " + newStatus);
        } else {
            System.out.println("[SERVICE Error] Failed to update car status (car not found?).");
        }
        return updated;
    }
}