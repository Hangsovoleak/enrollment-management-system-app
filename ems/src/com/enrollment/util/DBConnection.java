package com.enrollment.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Utility class to establish connection with MySQL Database.
 */
public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/enrollment_management_system";
    private static final String USER = "root";
    private static final String PASSWORD = "Root@1234"; // Adjust based on your local MySQL credentials
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";

    private static Connection connection = null;

    /**
     * Gets a connection to the database.
     */
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName(DRIVER);
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Database connection established successfully!");
            }
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found. Ensure driver jar is in the build path.");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("Failed to establish database connection. Verify URL, credentials, and state of MySQL Server.");
            e.printStackTrace();
        }
        return connection;
    }

    /**
     * Utility method to close connection safely.
     */
    public static void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                    System.out.println("Database connection closed.");
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
