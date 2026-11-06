
package com.mycompany.FoodDeliveryDashboard.application.services;

import com.mycompany.FoodDeliveryDashboard.domain.entities.AuthenticatedUser;
import com.mycompany.FoodDeliveryDashboard.domain.entities.UserCredentials;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.AccountInactiveException;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.EmailNotFoundException;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.InvalidPasswordException;
import com.mycompany.FoodDeliveryDashboard.domain.interfaces.UserRepository;
import com.mycompany.FoodDeliveryDashboard.infrastructure.security.PasswordHasher;

import java.util.Locale;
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

    public AuthenticatedUser login(String email, String password) {

        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required.");
        }

        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password is required.");
        }

        String cleanEmail = email.trim();

        // Search employee accounts first.
        Optional<UserCredentials> employee =
                userRepository.findEmployeeByEmail(cleanEmail);

        if (employee.isPresent()) {
            return authenticateAccount(employee.get(), password);
        }

        // If no employee exists, search customer accounts.
        Optional<UserCredentials> customer =
                userRepository.findCustomerByEmail(cleanEmail);

        if (customer.isPresent()) {
            return authenticateAccount(customer.get(), password);
        }

        throw new EmailNotFoundException(
                "No account was found with this email address."
        );
    }

    private AuthenticatedUser authenticateAccount(
            UserCredentials credentials,
            String password) {

        if (!PasswordHasher.verify(
                password,
                credentials.getPasswordHash())) {

            throw new InvalidPasswordException(
                    "The password you entered is incorrect."
            );
        }

        if (!"active".equalsIgnoreCase(credentials.getStatus())) {

            throw new AccountInactiveException(
                    "Your account is inactive. Please contact the administrator."
            );
        }

        String role = credentials.getRole()
                .trim()
                .toUpperCase(Locale.ROOT);

        String accountType = credentials.getAccountType()
                .trim()
                .toUpperCase(Locale.ROOT);

        if ("EMPLOYEE".equals(accountType)
                && !"ADMIN".equals(role)
                && !"DRIVER".equals(role)) {

            throw new IllegalStateException(
                    "Unsupported employee role: " + role
            );
        }

        return new AuthenticatedUser(
                credentials.getUserId(),
                role,
                accountType
        );
    }
}
