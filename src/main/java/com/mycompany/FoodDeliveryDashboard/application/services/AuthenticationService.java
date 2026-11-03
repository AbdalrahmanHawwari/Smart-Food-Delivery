package com.mycompany.FoodDeliveryDashboard.application.services;



import com.mycompany.FoodDeliveryDashboard.domain.entities.AuthenticatedUser;
import com.mycompany.FoodDeliveryDashboard.domain.interfaces.UserRepository;

import java.util.Optional;

public class AuthenticationService {

    private final UserRepository userRepository;

    public AuthenticationService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public AuthenticatedUser login(String email, String password) {

        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required.");
        }

        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password is required.");
        }

        String cleanEmail = email.trim();
        String cleanPassword = password.trim();

        Optional<AuthenticatedUser> employee =
                userRepository.findEmployeeByCredentials(
                        cleanEmail, cleanPassword);

        if (employee.isPresent()) {
            return employee.get();
        }

        Optional<AuthenticatedUser> customer =
                userRepository.findCustomerByCredentials(
                        cleanEmail, cleanPassword);

        if (customer.isPresent()) {
            return customer.get();
        }

        throw new IllegalArgumentException(
                "Email or Password incorrect");
    }
}