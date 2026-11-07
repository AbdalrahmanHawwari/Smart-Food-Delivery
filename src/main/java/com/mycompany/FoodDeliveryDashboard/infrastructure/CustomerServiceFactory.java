package com.mycompany.FoodDeliveryDashboard.infrastructure;

import com.mycompany.FoodDeliveryDashboard.application.services.CustomerService;
import com.mycompany.FoodDeliveryDashboard.persistence.repositories.JdbcCustomerRepository;

/**
 * Factory class responsible for instantiating and configuring {@link CustomerService} instances 
 * along with their required persistence infrastructure dependencies within the Food Delivery Dashboard application.
 */
public final class CustomerServiceFactory {

    /**
     * Private constructor to prevent instantiation of this utility factory class.
     */
    private CustomerServiceFactory() {
    }

    /**
     * Creates and returns a fully initialized {@link CustomerService} instance 
     * wired with a {@link JdbcCustomerRepository} data access implementation.
     * 
     * @return a configured CustomerService instance.
     */
    public static CustomerService create() {
        return new CustomerService(new JdbcCustomerRepository());
    }
}