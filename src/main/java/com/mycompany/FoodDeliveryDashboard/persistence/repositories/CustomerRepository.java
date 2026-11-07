package com.mycompany.FoodDeliveryDashboard.persistence.repositories;

import com.mycompany.FoodDeliveryDashboard.domain.entities.Customer;
import java.util.List;
import java.util.Optional;

/**
 * Represents the repository interface for data access operations related to customer entities.
 * Defines persistence contracts for creating, updating, deleting, status-toggling, and querying customer records in the database.
 */
public interface CustomerRepository {

    /**
     * Inserts a new customer record into the persistence store.
     * 
     * @param customer the customer entity containing details to add
     * @return the generated unique identifier (ID) of the newly created customer
     */
    int add(Customer customer);

    /**
     * Updates an existing customer record in the persistence store.
     * 
     * @param customer the customer entity containing updated field values
     */
    void update(Customer customer);

    /**
     * Permanently deletes a customer record from the database based on their unique identifier.
     * 
     * @param customerId the unique identifier of the customer to delete
     */
    void delete(int customerId);

    /**
     * Updates a customer's account status to inactive.
     * 
     * @param customerId the unique identifier of the customer to deactivate
     */
    void deactivate(int customerId);

    /**
     * Updates a customer's account status back to active.
     * 
     * @param customerId the unique identifier of the customer to reactivate
     */
    void reactivate(int customerId);

    /**
     * Retrieves a list of all customer records stored in the database.
     * 
     * @return a list containing all customer entities
     */
    List<Customer> findAll();

    /**
     * Searches for customer records matching optional filter criteria (ID, first name, last name, email, and status).
     * 
     * @param customerId optional customer ID filter
     * @param firstName optional first name query string
     * @param lastName optional last name query string
     * @param email optional email query string
     * @param status optional account status filter (e.g., active, inactive)
     * @return a list of customer entities matching the specified search parameters
     */
    List<Customer> search(
            Integer customerId,
            String firstName,
            String lastName,
            String email,
            String status
    );

    /**
     * Finds and retrieves a specific customer entity by its unique identifier.
     * 
     * @param customerId the unique identifier of the customer to locate
     * @return an Optional containing the customer entity if found, or empty otherwise
     */
    Optional<Customer> findById(int customerId);
}