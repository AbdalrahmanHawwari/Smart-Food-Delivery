package com.mycompany.FoodDeliveryDashboard.domain.entities;

import java.util.Locale;

/**
 * Represents the user who has successfully logged in within the Food Delivery Dashboard application.
 * Encapsulates user identification, normalized roles, account types, and permission verification checks.
 */
public final class AuthenticatedUser {

    /** Unique identifier for the user. */
    private final int userId;
    
    /** Normalized role of the user (e.g., ADMIN, DRIVER, CUSTOMER). */
    private final String role;
    
    /** Normalized account type of the user (e.g., EMPLOYEE, CUSTOMER). */
    private final String accountType;

    /**
     * Constructs a new AuthenticatedUser instance.
     * Validates user ID, role, and account type, normalizes string inputs,
     * and ensures proper employee role constraints and account type support.
     *
     * @param userId      The unique user identifier (must be positive).
     * @param role        The role assigned to the user.
     * @param accountType The account type of the user.
     * @throws IllegalArgumentException if validation fails for ID, role, account type, or business rules.
     */
    public AuthenticatedUser(
            int userId,
            String role,
            String accountType) {

        if (userId <= 0) {
            throw new IllegalArgumentException(
                    "User ID must be greater than zero."
            );
        }

        if (role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "User role is required."
            );
        }

        if (accountType == null || accountType.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Account type is required."
            );
        }

        String normalizedAccountType =
                accountType.trim().toUpperCase(Locale.ROOT);

        String normalizedRole =
                role.trim().toUpperCase(Locale.ROOT);

        if ("EMPLOYEE".equals(normalizedAccountType)) {

            if (!"ADMIN".equals(normalizedRole)
                    && !"DRIVER".equals(normalizedRole)) {

                throw new IllegalArgumentException(
                        "Employee role must be ADMIN or DRIVER."
                );
            }

        } else if ("CUSTOMER".equals(normalizedAccountType)) {

            normalizedRole = "CUSTOMER";

        } else {

            throw new IllegalArgumentException(
                    "Unsupported account type."
            );
        }

        this.userId = userId;
        this.role = normalizedRole;
        this.accountType = normalizedAccountType;
    }

    /** @return The unique user ID. */
    public int getUserId() {
        return userId;
    }

    /** @return The normalized user role. */
    public String getRole() {
        return role;
    }

    /** @return The normalized account type. */
    public String getAccountType() {
        return accountType;
    }

    /**
     * Checks if the authenticated user has an ADMIN role.
     *
     * @return true if the user is an admin, false otherwise.
     */
    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }

    /**
     * Checks if the authenticated user has a DRIVER role.
     *
     * @return true if the user is a driver, false otherwise.
     */
    public boolean isDriver() {
        return "DRIVER".equals(role);
    }

    /**
     * Checks if the authenticated user has a CUSTOMER account type.
     *
     * @return true if the user is a customer, false otherwise.
     */
    public boolean isCustomer() {
        return "CUSTOMER".equals(accountType);
    }

    /**
     * Checks if the authenticated user has an EMPLOYEE account type.
     *
     * @return true if the user is an employee, false otherwise.
     */
    public boolean isEmployee() {
        return "EMPLOYEE".equals(accountType);
    }
}