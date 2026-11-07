package com.mycompany.FoodDeliveryDashboard.domain.interfaces;

import com.mycompany.FoodDeliveryDashboard.domain.entities.UserCredentials;
import java.util.Optional;

/**
 * Repository interface defining data access operations for user credentials
 * within the Food Delivery Dashboard application.
 * Provides methods for retrieving employee and customer accounts by their email addresses.
 */
public interface UserRepository {

    /**
     * Searches for an employee user credentials record by email address.
     *
     * @param email The email address to search for.
     * @return An Optional containing the UserCredentials if found, or empty otherwise.
     */
    Optional<UserCredentials> findEmployeeByEmail(String email);

    /**
     * Searches for a customer user credentials record by email address.
     *
     * @param email The email address to search for.
     * @return An Optional containing the UserCredentials if found, or empty otherwise.
     */
    Optional<UserCredentials> findCustomerByEmail(String email);
}