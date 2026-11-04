
package com.mycompany.FoodDeliveryDashboard.application.services;

import com.mycompany.FoodDeliveryDashboard.domain.entities.UserProfile;
import com.mycompany.FoodDeliveryDashboard.domain.interfaces.UserProfileRepository;

import java.util.Optional;

//Handles application operations related to user profiles.
 
public class UserProfileService {

    private final UserProfileRepository userProfileRepository;

    public UserProfileService(UserProfileRepository userProfileRepository) {

        if (userProfileRepository == null) {
            throw new IllegalArgumentException(
                    "UserProfileRepository cannot be null."
            );
        }

        this.userProfileRepository = userProfileRepository;
    }

    /**
     * Retrieves the full name of a user.
     *
     * @param userId the user's ID
     * @param accountType the user's account type
     * @return the user's full name, or "User" if no profile is found
     */
    public String getDisplayName(int userId, String accountType) {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        if (accountType == null || accountType.trim().isEmpty()) {
            throw new IllegalArgumentException("Account type is required.");
        }

        Optional<UserProfile> profile =
                userProfileRepository.findById(userId, accountType.trim());

        if (profile.isPresent()) {
            return profile.get().getFullName();
        }

        return "User";
    }
}
