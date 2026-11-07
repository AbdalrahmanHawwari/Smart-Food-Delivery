package com.mycompany.FoodDeliveryDashboard.infrastructure;

import com.mycompany.FoodDeliveryDashboard.application.services.AuthenticationService;
import com.mycompany.FoodDeliveryDashboard.application.services.UserProfileService;

import com.mycompany.FoodDeliveryDashboard.persistence.repositories.JdbcUserRepository;
import com.mycompany.FoodDeliveryDashboard.persistence.repositories.JdbcUserProfileRepository;

/**
 * Factory class implementing the Factory design pattern for instantiating
 * application services and wiring them with their respective persistence implementations
 * within the Food Delivery Dashboard application.
 */
public final class ApplicationFactory {

    /**
     * Private constructor to prevent instantiation of this utility factory class.
     */
    private ApplicationFactory() {
        // Prevent object creation.
    }

    /**
     * Creates and configures an instance of AuthenticationService
     * wired with a JDBC-based user repository implementation.
     *
     * @return A fully initialized AuthenticationService instance.
     */
    public static AuthenticationService createAuthenticationService() {

        return new AuthenticationService(
                new JdbcUserRepository()
        );
    }

    /**
     * Creates and configures an instance of UserProfileService
     * wired with a JDBC-based user profile repository implementation.
     *
     * @return A fully initialized UserProfileService instance.
     */
    public static UserProfileService createUserProfileService() {

        return new UserProfileService(
                new JdbcUserProfileRepository()
        );
    }
}