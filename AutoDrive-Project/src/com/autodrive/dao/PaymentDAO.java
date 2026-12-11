package com.autodrive.dao;

import com.autodrive.models.Payment;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class PaymentDAO {

    public boolean processPayment(Payment payment) {
        String rentalSql =
                "SELECT Rental_Status, Actual_Pickup_At, Planned_Return_At, " +
                "Agreed_Daily_Rate FROM rentals WHERE Rental_ID = ? FOR UPDATE";
        String totalsSql =
                "SELECT COALESCE(SUM(CASE WHEN Payment_Status = 'PAID' THEN Amount ELSE 0 END), 0) AS Paid_Amount, " +
                "COALESCE(SUM(CASE WHEN Payment_Status = 'PAID' THEN Late_Fee ELSE 0 END), 0) AS Paid_Late_Fee " +
                "FROM payments WHERE Rental_ID = ?";
        String duplicateSql =
                "SELECT 1 FROM payments WHERE Rental_ID = ? AND Amount = ? AND Late_Fee = ? " +
                "AND Payment_Date = ? AND Payment_Method = ? AND Payment_Status = ? LIMIT 1";
        String insertSql = "INSERT INTO payments " +
                "(Rental_ID, Amount, Late_Fee, Payment_Date, Payment_Method, Payment_Status) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();

            if (conn == null) {
                System.out.println("Error: no database connection.");
                return false;
            }

            conn.setAutoCommit(false);

            try (PreparedStatement rentalStmt = conn.prepareStatement(rentalSql)) {
                rentalStmt.setInt(1, payment.getRentalId());

                try (ResultSet rental = rentalStmt.executeQuery()) {
                    if (!rental.next()) {
                        System.out.println("Transaction aborted: Rental contract not found.");
                        conn.rollback();
                        return false;
                    }

                    if (!"Active".equalsIgnoreCase(rental.getString("Rental_Status"))) {
                        System.out.println("Transaction aborted: Rental contract is not active.");
                        conn.rollback();
                        return false;
                    }

                    Date pickupDate = rental.getDate("Actual_Pickup_At");
                    Date plannedReturnDate = rental.getDate("Planned_Return_At");
                    BigDecimal dailyRate = rental.getBigDecimal("Agreed_Daily_Rate");

                    if (payment.getPaymentDate().toLocalDate().isAfter(LocalDate.now())) {
                        System.out.println("Transaction aborted: Payment date cannot be in the future.");
                        conn.rollback();
                        return false;
                    }
                    if (pickupDate != null &&
                            payment.getPaymentDate().before(pickupDate)) {
                        System.out.println("Transaction aborted: Payment date cannot be before pickup.");
                        conn.rollback();
                        return false;
                    }

                    long rentalDays = 1;
                    if (pickupDate != null && plannedReturnDate != null) {
                        long elapsed = ChronoUnit.DAYS.between(
                                pickupDate.toLocalDate(), plannedReturnDate.toLocalDate());
                        rentalDays = Math.max(1, elapsed);
                    }
                    BigDecimal rentalCharge = dailyRate != null
                            ? dailyRate.multiply(BigDecimal.valueOf(rentalDays))
                            : BigDecimal.ZERO;

                    try (PreparedStatement totalsStmt = conn.prepareStatement(totalsSql);
                         PreparedStatement duplicateStmt = conn.prepareStatement(duplicateSql)) {
                        totalsStmt.setInt(1, payment.getRentalId());

                        BigDecimal paidAmount = BigDecimal.ZERO;
                        BigDecimal paidLateFee = BigDecimal.ZERO;
                        try (ResultSet totals = totalsStmt.executeQuery()) {
                            if (totals.next()) {
                                paidAmount = totals.getBigDecimal("Paid_Amount");
                                paidLateFee = totals.getBigDecimal("Paid_Late_Fee");
                                if (paidAmount == null) {
                                    paidAmount = BigDecimal.ZERO;
                                }
                                if (paidLateFee == null) {
                                    paidLateFee = BigDecimal.ZERO;
                                }
                            }
                        }

                        duplicateStmt.setInt(1, payment.getRentalId());
                        duplicateStmt.setBigDecimal(2, payment.getAmount());
                        duplicateStmt.setBigDecimal(3, payment.getLateFee());
                        duplicateStmt.setDate(4, payment.getPaymentDate());
                        duplicateStmt.setString(5, payment.getPaymentMethod().name());
                        duplicateStmt.setString(6, payment.getPaymentStatus().name());

                        try (ResultSet duplicate = duplicateStmt.executeQuery()) {
                            if (duplicate.next()) {
                                System.out.println("Transaction aborted: Duplicate payment detected.");
                                conn.rollback();
                                return false;
                            }
                        }

                        if ("PAID".equals(payment.getPaymentStatus().name())) {
                            BigDecimal totalPaid =
                                    paidAmount.add(paidLateFee).add(payment.getAmount()).add(payment.getLateFee());
                            BigDecimal totalDue =
                                    rentalCharge.add(paidLateFee).add(payment.getLateFee());
                            if (totalPaid.compareTo(totalDue) > 0) {
                                System.out.println("Transaction aborted: Payment exceeds the rental balance.");
                                conn.rollback();
                                return false;
                            }
                        }
                    }
                }
            }

            try (PreparedStatement stmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setInt(1, payment.getRentalId());
                stmt.setBigDecimal(2, payment.getAmount());
                stmt.setBigDecimal(3, payment.getLateFee());
                stmt.setDate(4, payment.getPaymentDate());
                stmt.setString(5, payment.getPaymentMethod().name());
                stmt.setString(6, payment.getPaymentStatus().name());

                if (stmt.executeUpdate() <= 0) {
                    conn.rollback();
                    return false;
                }

                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        payment.setPaymentId(keys.getInt(1));
                    }
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            rollbackQuietly(conn);
            System.out.println("Payment processing failed.");
            return false;
        } finally {
            closeQuietly(conn);
        }
    }

    private void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                System.out.println("Rollback failed.");
            }
        }
    }

    private void closeQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ex) {
                System.out.println("Failed to restore auto-commit.");
            }
            try {
                conn.close();
            } catch (SQLException ex) {
                System.out.println("Failed to close database connection.");
            }
        }
    }
}