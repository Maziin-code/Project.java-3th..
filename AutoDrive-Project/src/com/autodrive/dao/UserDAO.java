package com.autodrive.dao;

import com.autodrive.models.User;
import com.autodrive.utils.PasswordHasher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    // Method to add a new user to the database
    public boolean addUser(User user) {

        String sql = "INSERT INTO USERS (Username, Password_Hash, Role) VALUES (?, ?, ?)";

        // try-with-resources: automatically closes connection and statement
        try (Connection conn = DatabaseConnection.getConnection()) {

            if (conn == null) {
                System.out.println("Error: no database connection.");
                return false;
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, user.getUsername().trim());
                stmt.setString(2, user.getPasswordHash());
                stmt.setString(3, user.getRole()); // 'Admin' or 'Employee'

                return stmt.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error saving user: " + e.getMessage());
            return false;
        }
    }

    public User authenticate(String username, String plainPassword) throws SQLException {
        if (username == null || username.trim().isEmpty() ||
                plainPassword == null || plainPassword.isEmpty()) {
            return null;
        }

        String sql =
                "SELECT User_ID, Username, Password_Hash, Role FROM users WHERE Username = ?";

        try (Connection conn = DatabaseConnection.getConnectionOrThrow()) {
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, username.trim());

                try (ResultSet rs = stmt.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }

                    String passwordHash = rs.getString("Password_Hash");
                    if (!PasswordHasher.verifyPassword(plainPassword, passwordHash)) {
                        return null;
                    }

                    User user = new User(
                            rs.getString("Username"),
                            passwordHash,
                            rs.getString("Role"));
                    user.setId(rs.getInt("User_ID"));
                    return user;
                }
            }
        }
    }
}