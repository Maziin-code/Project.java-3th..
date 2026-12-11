
package com.autodrive.services;

import com.autodrive.dao.PaymentDAO;
import com.autodrive.models.Payment;

public class PaymentService {

    private final PaymentDAO paymentDAO = new PaymentDAO();

    /**
     * Process a payment after validating business rules.
     */
    public boolean processPayment(Payment payment) {

        // ===== Validation =====

        if (payment == null) {
            System.out.println("[SERVICE Error] Payment object cannot be null.");
            return false;
        }

        if (payment.getRentalId() <= 0) {
            System.out.println("[SERVICE Error] Rental ID must be positive.");
            return false;
        }

        if (payment.getAmount() == null ||
                payment.getAmount().signum() <= 0) {
            System.out.println("[SERVICE Error] Payment amount must be greater than zero.");
            return false;
        }

        if (payment.getLateFee() == null ||
                payment.getLateFee().signum() < 0) {
            System.out.println("[SERVICE Error] Late fee is required and cannot be negative.");
            return false;
        }

        if (payment.getPaymentDate() == null) {
            System.out.println("[SERVICE Error] Payment date is required.");
            return false;
        }

        if (payment.getPaymentMethod() == null) {
            System.out.println("[SERVICE Error] Payment method is required.");
            return false;
        }

        if (payment.getPaymentStatus() == null) {
            System.out.println("[SERVICE Error] Payment status is required.");
            return false;
        }

        // ===== Process Payment =====

        boolean processed = paymentDAO.processPayment(payment);

        if (processed) {
            System.out.println(
                    "[SERVICE Success] Payment processed successfully. Payment ID: "
                            + payment.getPaymentId()
            );
        } else {
            System.out.println("[SERVICE Error] Failed to process payment.");
        }

        return processed;
    }
}
