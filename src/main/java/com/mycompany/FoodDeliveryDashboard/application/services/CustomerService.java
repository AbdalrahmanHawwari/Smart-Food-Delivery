
package com.mycompany.FoodDeliveryDashboard.application.services;

import com.mycompany.FoodDeliveryDashboard.application.dto.CustomerDTO;
import com.mycompany.FoodDeliveryDashboard.domain.entities.Customer;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.CustomerException;
import com.mycompany.FoodDeliveryDashboard.infrastructure.security.PasswordHasher;
import com.mycompany.FoodDeliveryDashboard.persistence.repositories.CustomerRepository;

import java.util.ArrayList;
import java.util.List;

public class CustomerService {

    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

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

    public void deleteCustomer(int customerId) {

        if (customerId <= 0) {
            throw new CustomerException("Invalid customer ID.");
        }

        repository.delete(customerId);
    }

    public void deactivateCustomer(int customerId) {

        if (customerId <= 0) {
            throw new CustomerException("Invalid customer ID.");
        }

        repository.deactivate(customerId);
    }

    public void reactivateCustomer(int customerId) {

        if (customerId <= 0) {
            throw new CustomerException("Invalid customer ID.");
        }

        repository.reactivate(customerId);
    }

    public List<CustomerDTO> getAllCustomers() {
        return convert(repository.findAll());
    }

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

    private void validatePassword(String password) {

        if (password == null || password.length() < 8) {

            throw new CustomerException(
                    "Password must contain at least 8 characters."
            );
        }
    }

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
