
//Represents the user who has successfully logged in.


package com.mycompany.FoodDeliveryDashboard.domain.entities;

import java.util.Locale;

public final class AuthenticatedUser {

    private final int userId;
    private final String role;
    private final String accountType;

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

    public int getUserId() {
        return userId;
    }

    public String getRole() {
        return role;
    }

    public String getAccountType() {
        return accountType;
    }

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }

    public boolean isDriver() {
        return "DRIVER".equals(role);
    }

    public boolean isCustomer() {
        return "CUSTOMER".equals(accountType);
    }

    public boolean isEmployee() {
        return "EMPLOYEE".equals(accountType);
    }
}
