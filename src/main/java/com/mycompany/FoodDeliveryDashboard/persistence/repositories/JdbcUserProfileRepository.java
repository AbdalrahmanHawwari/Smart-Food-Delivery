
package com.mycompany.FoodDeliveryDashboard.persistence.repositories;

import com.mycompany.FoodDeliveryDashboard.persistence.database.DataBase;
import com.mycompany.FoodDeliveryDashboard.domain.entities.UserProfile;
import com.mycompany.FoodDeliveryDashboard.domain.interfaces.UserProfileRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * PostgreSQL implementation of UserProfileRepository.
 */
public class JdbcUserProfileRepository implements UserProfileRepository {

    @Override
    public Optional<UserProfile> findById(int userId, String accountType) {

        String sql;

        if ("CUSTOMER".equalsIgnoreCase(accountType)) {

            sql = "SELECT first_name || ' ' || last_name AS full_name "
                    + "FROM Customer WHERE customer_id = ?";

        } else {

            sql = "SELECT first_name || ' ' || last_name AS full_name "
                    + "FROM Employee WHERE employee_id = ?";
        }

        try (Connection con = DataBase.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, userId);

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {

                    UserProfile profile = new UserProfile(
                            userId,
                            rs.getString("full_name"),
                            accountType.toUpperCase()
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
