package com.mycompany.FoodDeliveryDashboard.domain.entities;

/**
 * Represents user credentials and account details required for authentication
 * within the Food Delivery Dashboard application.
 * Encapsulates user identification, password hashes, account status, roles, and account types.
 */
public class UserCredentials {

    /** Unique identifier for the user. */
    private final int userId;
    
    /** Hashed password string used for secure verification. */
    private final String passwordHash;
    
    /** Operational status of the user account (e.g., active, inactive). */
    private final String status;
    
    /** Role assigned to the user (e.g., ADMIN, DRIVER, CUSTOMER). */
    private final String role;
    
    /** Type of account associated with the user (e.g., EMPLOYEE, CUSTOMER). */
    private final String accountType;

    /**
     * Constructs a new UserCredentials instance with all required attributes.
     *
     * @param userId       The unique user identifier.
     * @param passwordHash The hashed password string.
     * @param status       The account status.
     * @param role         The user role.
     * @param accountType  The account type.
     */
    public UserCredentials(
            int userId,
            String passwordHash,
            String status,
            String role,
            String accountType) {

        this.userId = userId;
        this.passwordHash = passwordHash;
        this.status = status;
        this.role = role;
        this.accountType = accountType;
    }

    /** @return The unique user ID. */
    public int getUserId() {
        return userId;
    }

    /** @return The password hash string. */
    public String getPasswordHash() {
        return passwordHash;
    }

    /** @return The account status. */
    public String getStatus() {
        return status;
    }

    /** @return The user role. */
    public String getRole() {
        return role;
    }

    /** @return The account type. */
    public String getAccountType() {
        return accountType;
    }
}