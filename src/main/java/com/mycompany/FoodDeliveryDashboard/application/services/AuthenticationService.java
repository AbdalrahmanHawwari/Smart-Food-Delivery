
package com.mycompany.FoodDeliveryDashboard.application.services;

import com.mycompany.FoodDeliveryDashboard.domain.entities.AuthenticatedUser;
import com.mycompany.FoodDeliveryDashboard.domain.interfaces.UserRepository;

import java.util.Optional;

public class AuthenticationService {

    private final UserRepository userRepository;

    public AuthenticationService(UserRepository userRepository) {

        if (userRepository == null) {
            throw new IllegalArgumentException(
                    "UserRepository cannot be null."
            );
        }

        this.userRepository = userRepository;
    }

    public AuthenticatedUser login(
            String email,
            String password) {

        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Email is required."
            );
        }

        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException(
                    "Password is required."
            );
        }

        String cleanEmail = email.trim();

        Optional<AuthenticatedUser> authenticatedUser =
                userRepository.authenticate(
                        cleanEmail,
                        password
                );

        if (authenticatedUser.isPresent()) {
            return authenticatedUser.get();
        }

        throw new IllegalArgumentException(
                "Email or password is incorrect."
        );
    }
}
