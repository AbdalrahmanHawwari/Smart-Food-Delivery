package com.mycompany.FoodDeliveryDashboard.persistence.repositories;


import com.mycompany.FoodDeliveryDashboard.domain.entities.AuthenticatedUser;
import com.mycompany.FoodDeliveryDashboard.domain.interfaces.UserRepository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class JdbcUserRepository implements UserRepository {

    private static final String URL =
            "jdbc:postgresql://localhost:5432/postgres";

    private static final String DB_USER = "jafar";

    private static final String DB_PASSWORD = "159753";

   
    public Optional<AuthenticatedUser> findEmployeeByCredentials(
            String email, String password) {

        String sql = "SELECT employee_id, job, status "
                   + "FROM employee WHERE email=? AND password=?";

        try (Connection con = getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, email);
            pst.setString(2, password);

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {

                    String status = rs.getString("status");

                    if (!"active".equalsIgnoreCase(status)) {
                        throw new IllegalStateException(
                                "Your employee account is inactive. "
                                + "You cannot login.");
                    }

                    AuthenticatedUser user = new AuthenticatedUser(
                            rs.getInt("employee_id"),
                            rs.getString("job"),
                            "EMPLOYEE"
                    );

                    return Optional.of(user);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error accessing employee database.", e);
        }

        return Optional.empty();
    }

 
    public Optional<AuthenticatedUser> findCustomerByCredentials(
            String email, String password) {

        String sql = "SELECT customer_id, status "
                   + "FROM Customer WHERE email=? AND password=?";

        try (Connection con = getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, email);
            pst.setString(2, password);

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {

                    String status = rs.getString("status");

                    if (!"active".equalsIgnoreCase(status)) {
                        throw new IllegalStateException(
                                "Your customer account is inactive. "
                                + "You cannot login.");
                    }

                    AuthenticatedUser user = new AuthenticatedUser(
                            rs.getInt("customer_id"),
                            "CUSTOMER",
                            "CUSTOMER"
                    );

                    return Optional.of(user);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error accessing customer database.", e);
        }

        return Optional.empty();
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                URL, DB_USER, DB_PASSWORD);
    }
}