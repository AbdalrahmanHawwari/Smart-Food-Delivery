package com.mycompany.FoodDeliveryDashboard.persistence.repositories;

import com.mycompany.FoodDeliveryDashboard.domain.entities.UserCredentials;
import com.mycompany.FoodDeliveryDashboard.domain.interfaces.UserRepository;
import com.mycompany.FoodDeliveryDashboard.persistence.database.DataBase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * JDBC-based implementation of the UserRepository interface
 * within the Food Delivery Dashboard application.
 * Handles database queries to retrieve authentication credentials for employees and customers by email.
 */
public class JdbcUserRepository implements UserRepository {

    /**
     * Searches for an employee user credentials record in the database by email address,
     * performing a case-insensitive match on the email field.
     *
     * @param email The email address to search for.
     * @return An Optional containing the UserCredentials if found, or empty otherwise.
     * @throws IllegalStateException if a database access error occurs during employee lookup.
     */
    @Override
    public Optional<UserCredentials> findEmployeeByEmail(String email) {

        String sql =
                "SELECT employee_id, job, status, password "
                + "FROM public.employee1 "
                + "WHERE LOWER(email) = LOWER(?)";

        try (Connection connection = DataBase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet result = statement.executeQuery()) {

                if (!result.next()) {
                    return Optional.empty();
                }

                return Optional.of(
                        new UserCredentials(
                                result.getInt("employee_id"),
                                result.getString("password"),
                                result.getString("status"),
                                result.getString("job"),
                                "EMPLOYEE"
                        )
                );
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to access employee authentication data.",
                    e
            );
        }
    }

    /**
     * Searches for a customer user credentials record in the database by email address,
     * performing a case-insensitive match on the email field.
     *
     * @param email The email address to search for.
     * @return An Optional containing the UserCredentials if found, or empty otherwise.
     * @throws IllegalStateException if a database access error occurs during customer lookup.
     */
    @Override
    public Optional<UserCredentials> findCustomerByEmail(String email) {

        String sql =
                "SELECT customer_id, status, password "
                + "FROM public.customer1 "
                + "WHERE LOWER(email) = LOWER(?)";

        try (Connection connection = DataBase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet result = statement.executeQuery()) {

                if (!result.next()) {
                    return Optional.empty();
                }

                return Optional.of(
                        new UserCredentials(
                                result.getInt("customer_id"),
                                result.getString("password"),
                                result.getString("status"),
                                "CUSTOMER",
                                "CUSTOMER"
                        )
                );
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to access customer authentication data.",
                    e
            );
        }
    }
}