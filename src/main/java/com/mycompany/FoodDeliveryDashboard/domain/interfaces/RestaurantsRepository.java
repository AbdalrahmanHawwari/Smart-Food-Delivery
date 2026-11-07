package com.mycompany.FoodDeliveryDashboard.domain.interfaces;

import com.mycompany.FoodDeliveryDashboard.domain.entities.Restaurants;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface defining data access operations for Restaurants.
 * Implements the Repository pattern to decouple business logic from data storage mechanisms.
 * 
 * @author Abdalrahman Hawwari
 */
public interface RestaurantsRepository {

    /**
     * Inserts a new restaurant record into the data store.
     *
     * @param restaurant The restaurant entity to add.
     * @return The generated unique identifier (ID) of the newly added restaurant.
     */
    int add(Restaurants restaurant);

    /**
     * Updates an existing restaurant record in the data store.
     *
     * @param restaurant The restaurant entity containing updated values.
     */
    void update(Restaurants restaurant);

    /**
     * Deletes a restaurant record by its unique ID.
     *
     * @param restaurantId The ID of the restaurant to delete.
     */
    void delete(int restaurantId);

    /**
     * Deactivates a restaurant, updating its operational status and mode accordingly.
     *
     * @param restaurantId The ID of the restaurant to deactivate.
     */
    void deactivate(int restaurantId);

    /**
     * Updates the status and operational mode for a specific restaurant.
     *
     * @param restaurantId The ID of the restaurant.
     * @param status       The new status string (e.g., Active, Inactive).
     * @param mode         The new mode string (e.g., Open, Closed).
     */
    void updateStatus(int restaurantId, String status, String mode);

    /**
     * Updates only the operational mode for a specific restaurant.
     *
     * @param restaurantId The ID of the restaurant.
     * @param mode         The new mode string (e.g., Open, Closed).
     */
    void updateMode(int restaurantId, String mode);

    /**
     * Finds and retrieves a restaurant by its unique ID.
     *
     * @param restaurantId The ID of the restaurant to find.
     * @return An Optional containing the restaurant entity if found, or empty otherwise.
     */
    Optional<Restaurants> findById(int restaurantId);

    /**
     * Retrieves a list of all restaurant records in the system.
     *
     * @return A list containing all restaurants.
     */
    List<Restaurants> findAll();

    /**
     * Searches for restaurants matching optional filter criteria.
     *
     * @param restaurantId     Optional restaurant ID to filter by.
     * @param restaurantName   Optional restaurant name keyword to filter by.
     * @param restaurantStatus Optional restaurant status to filter by.
     * @return A list of restaurants matching the search criteria.
     */
    List<Restaurants> search(Integer restaurantId, String restaurantName, String restaurantStatus);

    /**
     * Retrieves all restaurants that are currently active and open for customer orders.
     *
     * @return A list of available restaurant entities.
     */
    List<Restaurants> findActiveAndOpen();
}