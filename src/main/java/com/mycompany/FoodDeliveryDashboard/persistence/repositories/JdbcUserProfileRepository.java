package com.mycompany.FoodDeliveryDashboard.persistence.repositories;

import com.mycompany.FoodDeliveryDashboard.domain.entities.UserProfile;
import com.mycompany.FoodDeliveryDashboard.domain.interfaces.UserProfileRepository;
import com.mycompany.FoodDeliveryDashboard.persistence.database.DataBase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * JDBC-based implementation of the UserProfileRepository interface
 * within the Food Delivery Dashboard application.
 * Handles database queries to retrieve customer and employee profile information by ID.
 */
public class JdbcUserProfileRepository
        implements UserProfileRepository {

    /**
     * Retrieves a user profile by unique user identifier and account type.
     * Queries the appropriate database table (customer1 or employee1) depending on the account type.
     *
     * @param userId      The unique user identifier (must be positive).
     * @param accountType The account type of the user (e.g., CUSTOMER, EMPLOYEE).
     * @return An Optional containing the UserProfile if found, or empty otherwise.
     * @throws IllegalArgumentException if userId is invalid or accountType is null, empty, or unsupported.
     * @throws RuntimeException         if a database access error occurs during profile retrieval.
     */
    @Override
    public Optional<UserProfile> findById(
            int userId,
            String accountType) {

        if (userId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid user ID."
            );
        }

        if (accountType == null
                || accountType.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Account type is required."
            );
        }

        String normalizedType =
                accountType.trim().toUpperCase();

        final String sql;

        if ("CUSTOMER".equals(normalizedType)) {

            sql = "SELECT first_name || ' ' || last_name AS full_name "
                    + "FROM public.customer1 "
                    + "WHERE customer_id = ?";

        } else if ("EMPLOYEE".equals(normalizedType)) {

            sql = "SELECT first_name || ' ' || last_name AS full_name "
                    + "FROM public.employee1 "
                    + "WHERE employee_id = ?";

        } else {

            throw new IllegalArgumentException(
                    "Unsupported account type: " + normalizedType
            );
        }

        try (Connection con = DataBase.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, userId);

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {

                    String fullName =
                            rs.getString("full_name");

                    if (fullName == null
                            || fullName.trim().isEmpty()) {

                        fullName = "User";
                    }

                    UserProfile profile = new UserProfile(
                            userId,
                            fullName,
                            normalizedType
                    );

                    return Optional.of(profile);
                }
            }

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Failed to retrieve user profile from database.",
                    e
            );
        }

        return Optional.empty();
    }
}