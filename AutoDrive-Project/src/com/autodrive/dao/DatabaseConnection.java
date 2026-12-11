package com.autodrive.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    public static Connection getConnection() {
        try {
            return getConnectionOrThrow();
        } catch (SQLException e) {
            System.err.println("Unable to connect to the database: " + e.getMessage());
        }
        return null;
    }

    public static Connection getConnectionOrThrow() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Database driver is unavailable.", e);
        }

        String host = getSetting("DB_HOST", "localhost");
        String port = getSetting("DB_PORT", "3306");
        String database = getSetting("DB_NAME", "autodrive");
        String user = getSetting("DB_USER", "root");
        String password = getSetting("DB_PASSWORD", "");
        String url = "jdbc:mysql://" + host + ":" + port + "/" + database;
        return DriverManager.getConnection(url, user, password);
    }

    public static String getSetting(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.trim().isEmpty()
                ? defaultValue
                : value.trim();
    }
}