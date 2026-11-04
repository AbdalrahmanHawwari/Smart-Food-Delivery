package com.mycompany.FoodDeliveryDashboard.persistence.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DataBase {

    private static final String URL =
            "jdbc:postgresql://localhost:5432/postgres";

    private static final String USER = "jafar";
    private static final String PASS = "159753";

    private DataBase() {
        // Prevent object creation
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}