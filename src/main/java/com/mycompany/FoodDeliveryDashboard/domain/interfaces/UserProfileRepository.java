package com.mycompany.FoodDeliveryDashboard.domain.interfaces;

import com.mycompany.FoodDeliveryDashboard.domain.entities.UserProfile;
import java.util.Optional;

/**
 * Repository interface defining data access operations for User Profiles.
 * Implements the Repository pattern to retrieve user profile information based on user ID and account type.
 * 
 */
public interface UserProfileRepository {

    /**
     * Finds and retrieves a user profile by their unique user ID and account type.
     *
     * @param userId      The unique identifier of the user.
     * @param accountType The type of account (e.g., EMPLOYEE, CUSTOMER).
     * @return An Optional containing the UserProfile entity if found, or empty otherwise.
     */
    Optional<UserProfile> findById(int userId, String accountType);
}