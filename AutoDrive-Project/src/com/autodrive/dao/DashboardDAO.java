package com.autodrive.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DashboardDAO {

    public record Summary(int cars, int availableCars, int customers, int activeRentals,
                          BigDecimal paidRevenue) { }

    public record RentalRow(int id, String customer, String car, String pickup,
                            String due, String status, int startMileage) { }

    public record PaymentRow(int id, int rentalId, BigDecimal amount, BigDecimal lateFee,
                             String date, String method, String status) { }

    public Summary getSummary() throws SQLException {
        String sql = "SELECT " +
                "(SELECT COUNT(*) FROM cars) AS car_count, " +
                "(SELECT COUNT(*) FROM cars WHERE Status = 'Available') AS available_count, " +
                "(SELECT COUNT(*) FROM customers) AS customer_count, " +
                "(SELECT COUNT(*) FROM rentals WHERE Rental_Status = 'Active') AS active_count, " +
                "(SELECT COALESCE(SUM(Amount + Late_Fee), 0) FROM payments " +
                "WHERE Payment_Status = 'PAID') AS revenue";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (!rs.next()) {
                throw new SQLException("Unable to load dashboard summary.");
            }
            return new Summary(rs.getInt("car_count"), rs.getInt("available_count"),
                    rs.getInt("customer_count"), rs.getInt("active_count"),
                    rs.getBigDecimal("revenue"));
        }
    }

    public List<RentalRow> getRentals() throws SQLException {
        String sql = "SELECT r.Rental_ID, c.Full_Name, v.Brand_Model, " +
                "r.Planned_Pickup_At, r.Planned_Return_At, r.Rental_Status, r.Start_Mileage " +
                "FROM rentals r JOIN customers c ON c.Customer_ID = r.Customer_ID " +
                "JOIN cars v ON v.Car_ID = r.Car_ID ORDER BY r.Rental_ID DESC";
        List<RentalRow> rows = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                rows.add(new RentalRow(rs.getInt("Rental_ID"), rs.getString("Full_Name"),
                        rs.getString("Brand_Model"),
                        rs.getDate("Planned_Pickup_At").toString(),
                        rs.getDate("Planned_Return_At").toString(),
                        rs.getString("Rental_Status"), rs.getInt("Start_Mileage")));
            }
        }
        return rows;
    }

    public List<PaymentRow> getPayments() throws SQLException {
        String sql = "SELECT Payment_ID, Rental_ID, Amount, Late_Fee, Payment_Date, " +
                "Payment_Method, Payment_Status FROM payments ORDER BY Payment_ID DESC";
        List<PaymentRow> rows = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                rows.add(new PaymentRow(rs.getInt("Payment_ID"), rs.getInt("Rental_ID"),
                        rs.getBigDecimal("Amount"), rs.getBigDecimal("Late_Fee"),
                        rs.getDate("Payment_Date").toString(),
                        rs.getString("Payment_Method"), rs.getString("Payment_Status")));
            }
        }
        return rows;
    }

    private Connection getConnection() throws SQLException {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) {
            throw new SQLException("Unable to connect to the database.");
        }
        return conn;
    }
}
