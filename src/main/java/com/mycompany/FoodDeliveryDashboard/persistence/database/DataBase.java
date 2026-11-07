package com.mycompany.FoodDeliveryDashboard.persistence.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Utility class responsible for managing database connections and configuration
 * within the Food Delivery Dashboard application using JDBC.
 * Retrieves connection parameters securely from environment variables.
 */
public final class DataBase {

    /** The database connection URL, retrieved from environment variables with a default PostgreSQL fallback. */
    private static final String URL =
            System.getenv().getOrDefault(
                    "FOOD_DB_URL",
                    "jdbc:postgresql://localhost:5432/postgres"
            );

    /** The database username retrieved from the FOOD_DB_USER environment variable. */
    private static final String USER =
            System.getenv("FOOD_DB_USER");

    /** The database password retrieved from the FOOD_DB_PASSWORD environment variable. */
    private static final String PASSWORD =
            System.getenv("FOOD_DB_PASSWORD");

    /**
     * Private constructor to prevent instantiation of this utility database connection class.
     */
    private DataBase() {
    }

    /**
     * Establishes and returns a new active connection to the database.
     * Validates that required database user and password credentials are configured in the environment.
     *
     * @return A JDBC Connection object to the database.
     * @throws SQLException if database credentials are missing or connection establishment fails.
     */
    public static Connection getConnection() throws SQLException {

        if (USER == null || USER.trim().isEmpty()
                || PASSWORD == null || PASSWORD.isEmpty()) {

            throw new SQLException(
                    "Database credentials are not configured. "
                    + "Please configure FOOD_DB_USER and "
                    + "FOOD_DB_PASSWORD."
            );
        }

        return DriverManager.getConnection(
                URL,
                USER,
                PASSWORD
        );
    }
}