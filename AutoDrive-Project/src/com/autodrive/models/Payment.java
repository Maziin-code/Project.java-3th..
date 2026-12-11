package com.autodrive.models;

import java.math.BigDecimal;
import java.sql.Date;

public class Payment {

      public enum PaymentMethod {
            CASH, CARD, TRANSFER
      }

      public enum PaymentStatus {
            PENDING, PAID, REFUNDED
      }

      private int paymentId;
      private int rentalId;
      private BigDecimal amount;
      private BigDecimal lateFee;
      private Date paymentDate;
      private PaymentMethod paymentMethod;
      private PaymentStatus paymentStatus;

      // For creating a NEW payment
      public Payment(int rentalId, BigDecimal amount, BigDecimal lateFee,
                  Date paymentDate, PaymentMethod paymentMethod, PaymentStatus paymentStatus) {
            setRentalId(rentalId);
            setAmount(amount);
            setLateFee(lateFee);
            setPaymentDate(paymentDate);
            setPaymentMethod(paymentMethod);
            setPaymentStatus(paymentStatus);
      }

      // For loading a Payment from the DB (with ID)
      public Payment(int paymentId, int rentalId, BigDecimal amount, BigDecimal lateFee,
                  Date paymentDate, PaymentMethod paymentMethod, PaymentStatus paymentStatus) {
            this(rentalId, amount, lateFee, paymentDate, paymentMethod, paymentStatus);
            this.paymentId = paymentId;
      }

      // Getters & Setters
      public int getPaymentId() {
            return paymentId;
      }

      public void setPaymentId(int paymentId) {
            this.paymentId = paymentId;
      }

      public int getRentalId() {
            return rentalId;
      }

      public void setRentalId(int rentalId) {
            if (rentalId <= 0) {
                  throw new IllegalArgumentException("Rental ID must be greater than zero.");
            }
            this.rentalId = rentalId;
      }

      public BigDecimal getAmount() {
            return amount;
      }

      public void setAmount(BigDecimal amount) {
            if (amount == null || amount.signum() <= 0) {
                  throw new IllegalArgumentException("Amount is required and must be greater than zero.");
            }
            this.amount = amount;
      }

      public BigDecimal getLateFee() {
            return lateFee;
      }

      public void setLateFee(BigDecimal lateFee) {
            if (lateFee != null && lateFee.signum() < 0) {
                  throw new IllegalArgumentException("Late fee cannot be negative.");
            }
            this.lateFee = lateFee != null ? lateFee : BigDecimal.ZERO;
      }

      public Date getPaymentDate() {
            return paymentDate;
      }

      public void setPaymentDate(Date paymentDate) {
            if (paymentDate == null) {
                  throw new IllegalArgumentException("Payment date is required.");
            }
            this.paymentDate = paymentDate;
      }

      public PaymentMethod getPaymentMethod() {
            return paymentMethod;
      }

      public void setPaymentMethod(PaymentMethod paymentMethod) {
            if (paymentMethod == null) {
                  throw new IllegalArgumentException("Payment method is required.");
            }
            this.paymentMethod = paymentMethod;
      }

      public PaymentStatus getPaymentStatus() {
            return paymentStatus;
      }

      public void setPaymentStatus(PaymentStatus paymentStatus) {
            if (paymentStatus == null) {
                  throw new IllegalArgumentException("Payment status is required.");
            }
            this.paymentStatus = paymentStatus;
      }
}