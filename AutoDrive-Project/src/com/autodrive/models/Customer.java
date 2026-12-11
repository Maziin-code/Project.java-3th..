package com.autodrive.models;

public class Customer {
    private int customerId;
    private String nationalId;
    private String fullName;
    private String phone;
    private String licenseNumber;

    // Constructor for creating a new Customer
    public Customer(String nationalId, String fullName, String phone, String licenseNumber) {
        setNationalId(nationalId);
        setFullName(fullName);
        setPhone(phone);
        setLicenseNumber(licenseNumber);
    }

    public Customer(int customerId, String nationalId, String fullName, String phone,
                    String licenseNumber) {
        this(nationalId, fullName, phone, licenseNumber);
        this.customerId = customerId;
    }

    // Getters
    public int getCustomerId() { return customerId; }
    public String getNationalId() { return nationalId; }
    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public String getLicenseNumber() { return licenseNumber; }

    private void setNationalId(String nationalId) {
        if (isBlank(nationalId) || !nationalId.matches("\\d{14}")) {
            throw new IllegalArgumentException("National ID must be exactly 14 digits.");
        }
        this.nationalId = nationalId;
    }

    public void setFullName(String fullName) {
        if (isBlank(fullName)) {
            throw new IllegalArgumentException("Full name is required.");
        }
        this.fullName = fullName.trim();
    }

    public void setPhone(String phone) {
        if (isBlank(phone) || !phone.matches("01\\d{9}")) {
            throw new IllegalArgumentException("Phone must be 11 digits starting with 01.");
        }
        this.phone = phone.trim();
    }

    public void setLicenseNumber(String licenseNumber) {
        if (isBlank(licenseNumber)) {
            throw new IllegalArgumentException("License number is required.");
        }
        this.licenseNumber = licenseNumber.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}