package com.autodrive.dao;

import com.autodrive.models.Customer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

      public List<Customer> findAll() throws SQLException {
            String sql = "SELECT Customer_ID, National_ID, Full_Name, Phone_Number, " +
                    "License_Number FROM customers ORDER BY Customer_ID DESC";
            List<Customer> customers = new ArrayList<>();

            try (Connection conn = DatabaseConnection.getConnection()) {
                  if (conn == null) {
                        throw new SQLException("Unable to connect to the database.");
                  }
                  try (PreparedStatement stmt = conn.prepareStatement(sql);
                       ResultSet rs = stmt.executeQuery()) {
                        while (rs.next()) {
                              customers.add(new Customer(
                                      rs.getInt("Customer_ID"),
                                      rs.getString("National_ID"),
                                      rs.getString("Full_Name"),
                                      rs.getString("Phone_Number"),
                                      rs.getString("License_Number")));
                        }
                  }
            }
            return customers;
      }

      // Method to add a new customer to the database
      public boolean addCustomer(Customer customer) {

            String sql = "INSERT INTO CUSTOMERS (National_ID, Full_Name, Phone_Number, License_Number) VALUES (?, ?, ?, ?)";
            try (Connection conn = DatabaseConnection.getConnection()) {

                  // Defensive check
                  if (conn == null) {
                        System.out.println("Error: no database connection.");
                        return false;
                  }

                  try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                        stmt.setString(1, customer.getNationalId());
                        stmt.setString(2, customer.getFullName());
                        stmt.setString(3, customer.getPhone());
                        stmt.setString(4, customer.getLicenseNumber());

                        return stmt.executeUpdate() > 0;
                  }

            } catch (SQLException e) {
                  System.out.println("Error saving customer: " + e.getMessage());
                  return false;
            }
      }
}