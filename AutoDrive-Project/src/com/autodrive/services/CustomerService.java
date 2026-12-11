package com.autodrive.services;

import com.autodrive.dao.CustomerDAO;
import com.autodrive.models.Customer;

import java.sql.SQLException;
import java.util.List;

public class CustomerService {

    private final CustomerDAO customerDAO = new CustomerDAO();

    public List<Customer> getCustomers() throws SQLException {
        return customerDAO.findAll();
    }

    public boolean registerCustomer(Customer customer) {
        if (customer == null) {
            System.out.println("[SERVICE Error] Customer object cannot be null.");
            return false;
        }
        if (isBlank(customer.getFullName())) {
            System.out.println("[SERVICE Error] Customer full name is required.");
            return false;
        }
        if (isBlank(customer.getNationalId()) || !customer.getNationalId().matches("\\d{14}")) {
            System.out.println("[SERVICE Error] National ID must be exactly 14 digits.");
            return false;
        }
        if (isBlank(customer.getPhone()) || !customer.getPhone().matches("01\\d{9}")) {
            System.out.println("[SERVICE Error] Phone must be 11 digits starting with 01.");
            return false;
        }
        if (isBlank(customer.getLicenseNumber())) {
            System.out.println("[SERVICE Error] License number is required.");
            return false;
        }

        boolean registered = customerDAO.addCustomer(customer);
        if (registered) {
            System.out.println("[SERVICE Success] Customer registered successfully.");
        }
        return registered;
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}