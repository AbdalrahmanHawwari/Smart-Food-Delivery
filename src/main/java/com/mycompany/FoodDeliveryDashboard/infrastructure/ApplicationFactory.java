
package com.mycompany.FoodDeliveryDashboard.infrastructure;

import com.mycompany.FoodDeliveryDashboard.application.services.AuthenticationService;
import com.mycompany.FoodDeliveryDashboard.application.services.UserProfileService;

import com.mycompany.FoodDeliveryDashboard.persistence.repositories.JdbcUserRepository;
import com.mycompany.FoodDeliveryDashboard.persistence.repositories.JdbcUserProfileRepository;

public final class ApplicationFactory {

    private ApplicationFactory() {
        // Prevent object creation.
    }

    /**
     * Creates the authentication service.
     */
    public static AuthenticationService createAuthenticationService() {

        return new AuthenticationService(
                new JdbcUserRepository()
        );
    }

    /**
     * Creates the user profile service.
     */
    public static UserProfileService createUserProfileService() {

        return new UserProfileService(
                new JdbcUserProfileRepository()
        );
    }
}
