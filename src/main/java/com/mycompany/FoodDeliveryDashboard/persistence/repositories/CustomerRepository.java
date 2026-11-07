package com.mycompany.FoodDeliveryDashboard.persistence.repositories;

import com.mycompany.FoodDeliveryDashboard.domain.entities.Customer;
import java.util.List;
import java.util.Optional;

public interface CustomerRepository {

    int add(Customer customer);

    void update(Customer customer);

    void delete(int customerId);

    void deactivate(int customerId);

    void reactivate(int customerId);

    List<Customer> findAll();

    List<Customer> search(
            Integer customerId,
            String firstName,
            String lastName,
            String email,
            String status
    );

    Optional<Customer> findById(int customerId);
}