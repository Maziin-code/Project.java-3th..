package com.autodrive;

import com.autodrive.utils.PasswordHasher;

import javax.swing.*;
import java.awt.*;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public final class DatabaseSetup {
    private DatabaseSetup() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(DatabaseSetup::configure);
    }

    private static void configure() {
        String username = JOptionPane.showInputDialog(null,
                "Choose the username you will use to sign in to AutoDrive:",
                "Set up AutoDrive database", JOptionPane.QUESTION_MESSAGE);
        if (username == null) {
            return;
        }
        username = username.trim();
        if (username.isEmpty()) {
            showError("Username cannot be empty.");
            return;
        }

        JPasswordField password = new JPasswordField(20);
        JPasswordField confirmation = new JPasswordField(20);
        JPanel form = new JPanel(new GridLayout(0, 1, 0, 6));
        form.add(new JLabel("Choose a password (at least 8 characters):"));
        form.add(password);
        form.add(new JLabel("Confirm password:"));
        form.add(confirmation);
        if (JOptionPane.showConfirmDialog(null, form, "Create AutoDrive account",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }

        char[] passwordChars = password.getPassword();
        char[] confirmationChars = confirmation.getPassword();
        try {
            String plainPassword = new String(passwordChars);
            if (plainPassword.length() < 8) {
                showError("Choose a password with at least 8 characters.");
                return;
            }
            if (plainPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
                showError("Password must be 72 UTF-8 bytes or fewer.");
                return;
            }
            if (!plainPassword.equals(new String(confirmationChars))) {
                showError("The passwords do not match.");
                return;
            }
            initializeDatabase(username, plainPassword);
            JOptionPane.showMessageDialog(null,
                    "Database and tables are ready.\nYou can now sign in to AutoDrive as "
                            + username + ".",
                    "AutoDrive setup complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            showError(databaseError(ex));
        } catch (RuntimeException ex) {
            showError("Setup failed: " + ex.getMessage());
        } finally {
            java.util.Arrays.fill(passwordChars, '\0');
            java.util.Arrays.fill(confirmationChars, '\0');
            password.setText("");
            confirmation.setText("");
        }
    }

    private static void initializeDatabase(String username, String password) throws SQLException {
        String host = environment("DB_HOST", "localhost");
        String port = environment("DB_PORT", "3306");
        String database = environment("DB_NAME", "autodrive");
        String dbUser = environment("DB_USER", "root");
        String dbPassword = environment("DB_PASSWORD", "");
        if (!database.matches("[A-Za-z0-9_]+")) {
            throw new SQLException("DB_NAME may contain only letters, numbers, and underscores.");
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException("The MySQL JDBC driver was not found. Compile and run with the project libraries.",
                    ex);
        }

        String serverUrl = "jdbc:mysql://" + host + ":" + port + "/";
        try (Connection connection = DriverManager.getConnection(serverUrl, dbUser, dbPassword);
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + database
                    + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        }

        String databaseUrl = serverUrl + database;
        try (Connection connection = DriverManager.getConnection(databaseUrl, dbUser, dbPassword)) {
            for (String ddl : tableDefinitions()) {
                try (Statement statement = connection.createStatement()) {
                    statement.executeUpdate(ddl);
                }
            }

            String insertUser = "INSERT INTO users (Username, Password_Hash, Role) VALUES (?, ?, 'Admin')";
            try (PreparedStatement statement = connection.prepareStatement(insertUser)) {
                statement.setString(1, username);
                statement.setString(2, PasswordHasher.hashPassword(password));
                statement.executeUpdate();
            } catch (SQLException ex) {
                if (ex.getErrorCode() == 1062) {
                    throw new SQLException("That username already exists. Run setup again with a different username.",
                            ex);
                }
                throw ex;
            }
        }
    }

    private static List<String> tableDefinitions() {
        List<String> ddl = new ArrayList<>();
        ddl.add("CREATE TABLE IF NOT EXISTS users (" +
                "User_ID INT NOT NULL AUTO_INCREMENT PRIMARY KEY, " +
                "Username VARCHAR(80) NOT NULL UNIQUE, " +
                "Password_Hash VARCHAR(100) NOT NULL, " +
                "Role VARCHAR(30) NOT NULL) ENGINE=InnoDB");
        ddl.add("CREATE TABLE IF NOT EXISTS cars (" +
                "Car_ID INT NOT NULL AUTO_INCREMENT PRIMARY KEY, " +
                "Plate_Number VARCHAR(30) NOT NULL UNIQUE, " +
                "Brand_Model VARCHAR(120) NOT NULL, " +
                "Daily_Rate DECIMAL(10,2) NOT NULL, " +
                "Current_Mileage INT NOT NULL DEFAULT 0, " +
                "Status VARCHAR(20) NOT NULL DEFAULT 'Available') ENGINE=InnoDB");
        ddl.add("CREATE TABLE IF NOT EXISTS customers (" +
                "Customer_ID INT NOT NULL AUTO_INCREMENT PRIMARY KEY, " +
                "National_ID CHAR(14) NOT NULL UNIQUE, " +
                "Full_Name VARCHAR(150) NOT NULL, " +
                "Phone_Number VARCHAR(20) NOT NULL, " +
                "License_Number VARCHAR(60) NOT NULL UNIQUE) ENGINE=InnoDB");
        ddl.add("CREATE TABLE IF NOT EXISTS rentals (" +
                "Rental_ID INT NOT NULL AUTO_INCREMENT PRIMARY KEY, " +
                "Customer_ID INT NOT NULL, Car_ID INT NOT NULL, User_ID INT NOT NULL, " +
                "Planned_Pickup_At DATE NOT NULL, Planned_Return_At DATE NOT NULL, " +
                "Actual_Pickup_At DATE NULL, Actual_Return_At DATE NULL, " +
                "Start_Mileage INT NOT NULL, End_Mileage INT NULL, " +
                "Agreed_Daily_Rate DECIMAL(10,2) NOT NULL, " +
                "Rental_Status VARCHAR(20) NOT NULL DEFAULT 'Active', " +
                "INDEX idx_rentals_customer (Customer_ID), INDEX idx_rentals_car (Car_ID), " +
                "INDEX idx_rentals_user (User_ID), " +
                "CONSTRAINT fk_rentals_customer FOREIGN KEY (Customer_ID) REFERENCES customers(Customer_ID), " +
                "CONSTRAINT fk_rentals_car FOREIGN KEY (Car_ID) REFERENCES cars(Car_ID), " +
                "CONSTRAINT fk_rentals_user FOREIGN KEY (User_ID) REFERENCES users(User_ID)) ENGINE=InnoDB");
        ddl.add("CREATE TABLE IF NOT EXISTS payments (" +
                "Payment_ID INT NOT NULL AUTO_INCREMENT PRIMARY KEY, " +
                "Rental_ID INT NOT NULL, Amount DECIMAL(10,2) NOT NULL, " +
                "Late_Fee DECIMAL(10,2) NOT NULL DEFAULT 0, Payment_Date DATE NOT NULL, " +
                "Payment_Method VARCHAR(20) NOT NULL, Payment_Status VARCHAR(20) NOT NULL, " +
                "INDEX idx_payments_rental (Rental_ID), " +
                "CONSTRAINT fk_payments_rental FOREIGN KEY (Rental_ID) REFERENCES rentals(Rental_ID)) ENGINE=InnoDB");
        return ddl;
    }

    private static String environment(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.trim().isEmpty() ? fallback : value.trim();
    }

    private static String databaseError(SQLException ex) {
        String message = ex.getMessage();
        if (ex.getErrorCode() == 1045) {
            return "MySQL rejected the DB_USER/DB_PASSWORD credentials. For XAMPP defaults, "
                    + "DB_USER is root and DB_PASSWORD is empty. Configure DB_PASSWORD if you set one.\n\n"
                    + message;
        }
        if (ex.getErrorCode() == 0 || ex.getErrorCode() == 2002 || ex.getErrorCode() == 2003) {
            return "Could not connect to MySQL at " + environment("DB_HOST", "localhost") + ":"
                    + environment("DB_PORT", "3306")
                    + ". Start MySQL in the XAMPP Control Panel and check the port.\n\n" + message;
        }
        return "Database setup failed: " + message;
    }

    private static void showError(String message) {
        JOptionPane.showMessageDialog(null, message, "AutoDrive setup failed", JOptionPane.ERROR_MESSAGE);
    }
}
