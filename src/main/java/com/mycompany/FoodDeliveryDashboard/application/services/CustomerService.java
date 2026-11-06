package com.mycompany.FoodDeliveryDashboard.application.services;

import com.mycompany.FoodDeliveryDashboard.application.dto.CustomerDTO;
import com.mycompany.FoodDeliveryDashboard.domain.entities.Customer;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.CustomerException;
import com.mycompany.FoodDeliveryDashboard.infrastructure.security.PasswordHasher;
import com.mycompany.FoodDeliveryDashboard.persistence.repositories.CustomerRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * Service layer component responsible for executing business logic, validation rules,
 * security hashing, and transactional coordination for customer operations.
 */
public class CustomerService {

    private final CustomerRepository repository;

    /**
     * Constructs a new CustomerService with the specified customer repository dependency.
     * 
     * @param repository the data access repository for customer persistence
     */
    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    /**
     * Validates input parameters and credentials, hashes the password, and creates a new active customer record.
     * 
     * @param firstName the customer's first name
     * @param lastName the customer's last name
     * @param email the customer's email address
     * @param phone the customer's phone number
     * @param gender the customer's gender ("M" or "F")
     * @param password the raw plaintext password
     * @return the generated unique identifier of the newly created customer
     */
    public int addCustomer(
            String firstName,
            String lastName,
            String email,
            String phone,
            String gender,
            String password) {

        validate(firstName, lastName, email, phone, gender);
        validatePassword(password);

        // Hash the password using PBKDF2.
        String passwordHash = PasswordHasher.hash(password);

        Customer customer = new Customer(
                0,
                firstName.trim(),
                lastName.trim(),
                email.trim(),
                phone.trim(),
                gender,
                passwordHash,
                "active"
        );

        return repository.add(customer);
    }

    /**
     * Updates an existing customer's profile details, optionally hashing and updating their password if a new one is provided.
     * 
     * @param customerId the unique identifier of the customer to update
     * @param firstName the updated first name
     * @param lastName the updated last name
     * @param email the updated email address
     * @param phone the updated phone number
     * @param gender the customer's gender
     * @param newPassword the new plaintext password, or null/empty to preserve the existing password
     */
    public void updateCustomer(
            int customerId,
            String firstName,
            String lastName,
            String email,
            String phone,
            String gender,
            String newPassword) {

        if (customerId <= 0) {
            throw new CustomerException("Invalid customer ID.");
        }

        validate(firstName, lastName, email, phone, gender);

        Customer oldCustomer = repository.findById(customerId)
                .orElseThrow(() ->
                        new CustomerException("Customer not found."));

        String passwordHash = null;

        // Update the password only when a new password is provided.
        if (newPassword != null && !newPassword.isEmpty()) {

            validatePassword(newPassword);

            passwordHash = PasswordHasher.hash(newPassword);
        }

        Customer updated = new Customer(
                customerId,
                firstName.trim(),
                lastName.trim(),
                email.trim(),
                phone.trim(),
                gender,
                passwordHash,
                oldCustomer.getStatus()
        );

        repository.update(updated);
    }

    /**
     * Deletes a customer record by ID after verifying ID validity and dependency constraints.
     * 
     * @param customerId the unique identifier of the customer to delete
     */
    public void deleteCustomer(int customerId) {

        if (customerId <= 0) {
            throw new CustomerException("Invalid customer ID.");
        }

        repository.delete(customerId);
    }

    /**
     * Deactivates a customer account by ID after validating order statuses.
     * 
     * @param customerId the unique identifier of the customer to deactivate
     */
    public void deactivateCustomer(int customerId) {

        if (customerId <= 0) {
            throw new CustomerException("Invalid customer ID.");
        }

        repository.deactivate(customerId);
    }

    /**
     * Reactivates a customer account by ID, setting its status back to active.
     * 
     * @param customerId the unique identifier of the customer to reactivate
     */
    public void reactivateCustomer(int customerId) {

        if (customerId <= 0) {
            throw new CustomerException("Invalid customer ID.");
        }

        repository.reactivate(customerId);
    }

    /**
     * Retrieves all customer records converted into presentation-ready DTOs.
     * 
     * @return a list of all CustomerDTO objects
     */
    public List<CustomerDTO> getAllCustomers() {
        return convert(repository.findAll());
    }

    /**
     * Searches for customer records matching optional dynamic criteria and returns them as DTOs.
     * 
     * @param id optional customer ID filter
     * @param firstName optional first name filter
     * @param lastName optional last name filter
     * @param email optional email filter
     * @param status optional status filter
     * @return a list of matching CustomerDTO objects
     */
    public List<CustomerDTO> searchCustomers(
            Integer id,
            String firstName,
            String lastName,
            String email,
            String status) {

        return convert(repository.search(
                id,
                firstName,
                lastName,
                email,
                status
        ));
    }

    /**
     * Converts a list of Customer domain entities into a list of CustomerDTO transfer objects.
     * 
     * @param customers the list of customer domain entities
     * @return the corresponding list of CustomerDTOs
     */
    private List<CustomerDTO> convert(List<Customer> customers) {

        List<CustomerDTO> result = new ArrayList<>();

        for (Customer customer : customers) {

            result.add(new CustomerDTO(
                    customer.getCustomerId(),
                    customer.getFirstName(),
                    customer.getLastName(),
                    customer.getEmail(),
                    customer.getPhone(),
                    customer.getGender(),
                    customer.getStatus()
            ));
        }

        return result;
    }

    /**
     * Validates that a password meets security criteria (minimum 8 characters).
     * 
     * @param password the plaintext password to validate
     */
    private void validatePassword(String password) {

        if (password == null || password.length() < 8) {

            throw new CustomerException(
                    "Password must contain at least 8 characters."
            );
        }
    }

    /**
     * Validates customer demographic attributes, name length constraints, email format, phone digits, and gender selection.
     * 
     * @param firstName the customer's first name
     * @param lastName the customer's last name
     * @param email the customer's email address
     * @param phone the customer's phone number
     * @param gender the customer's gender
     */
    private void validate(
            String firstName,
            String lastName,
            String email,
            String phone,
            String gender) {

        if (firstName == null
                || firstName.trim().isEmpty()
                || firstName.trim().length() > 15) {

            throw new CustomerException(
                    "First name is required and must not exceed 15 characters."
            );
        }

        if (lastName == null
                || lastName.trim().isEmpty()
                || lastName.trim().length() > 15) {

            throw new CustomerException(
                    "Last name is required and must not exceed 15 characters."
            );
        }

        if (email == null
                || email.trim().isEmpty()
                || email.trim().length() > 50
                || !email.trim().matches(
                        "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            throw new CustomerException(
                    "Please enter a valid email."
            );
        }

        if (phone == null
                || phone.trim().isEmpty()
                || phone.trim().length() > 15
                || !phone.trim().matches("[0-9]+")) {

            throw new CustomerException(
                    "Phone must contain digits only and not exceed 15 digits."
            );
        }

        if (!"M".equals(gender) && !"F".equals(gender)) {

            throw new CustomerException(
                    "Please select a gender."
            );
        }
    }
}