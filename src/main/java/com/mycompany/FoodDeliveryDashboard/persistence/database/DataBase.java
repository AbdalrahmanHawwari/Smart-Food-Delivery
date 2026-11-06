  
package com.mycompany.FoodDeliveryDashboard.persistence.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DataBase {

    private static final String URL =
            System.getenv().getOrDefault(
                    "FOOD_DB_URL",
                    "jdbc:postgresql://localhost:5432/postgres"
            );

    private static final String USER =
            System.getenv("FOOD_DB_USER");

    private static final String PASSWORD =
            System.getenv("FOOD_DB_PASSWORD");

    private DataBase() {
    }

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
