package com.mycompany.FoodDeliveryDashboard.infrastructure;

import com.mycompany.FoodDeliveryDashboard.application.services.CustomerService;
import com.mycompany.FoodDeliveryDashboard.persistence.repositories.JdbcCustomerRepository;

public final class CustomerServiceFactory {

    private CustomerServiceFactory() {
    }

    public static CustomerService create() {
        return new CustomerService(new JdbcCustomerRepository());
    }
}