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

/**
 * Service class managing user authentication and login logic in the Food Delivery Dashboard application.
 * Handles credential verification for both employees and customers, password hash checking,
 * account status validation, and role-based access checks.
 */
public class AuthenticationService {

    /** Repository instance for user credentials and account retrieval. */
    private final UserRepository userRepository;

    /**
     * Constructs a new AuthenticationService.
     * Validates that the provided user repository is not null.
     *
     * @param userRepository The UserRepository instance.
     * @throws IllegalArgumentException if userRepository is null.
     */
    public AuthenticationService(UserRepository userRepository) {

        if (userRepository == null) {
            throw new IllegalArgumentException(
                    "UserRepository cannot be null."
            );
        }

        this.userRepository = userRepository;
    }

    /**
     * Authenticates a user by email and password.
     * Searches employee accounts first, then customer accounts if no employee is found.
     *
     * @param email    The user's email address.
     * @param password The raw password string.
     * @return An AuthenticatedUser object representing the successfully authenticated session.
     * @throws IllegalArgumentException   if email or password is null/empty.
     * @throws EmailNotFoundException     if no account matches the given email.
     * @throws InvalidPasswordException   if password verification fails.
     * @throws AccountInactiveException   if the account status is inactive.
     * @throws IllegalStateException      if an employee account has an unsupported role.
     */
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

    /**
     * Helper method to authenticate a user credentials record by verifying the password hash,
     * account activity status, and validating employee roles.
     *
     * @param credentials The UserCredentials record found.
     * @param password    The raw password to verify.
     * @return An AuthenticatedUser object upon successful validation.
     * @throws InvalidPasswordException   if password verification fails.
     * @throws AccountInactiveException   if the account is inactive.
     * @throws IllegalStateException      if employee role is neither ADMIN nor DRIVER.
     */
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