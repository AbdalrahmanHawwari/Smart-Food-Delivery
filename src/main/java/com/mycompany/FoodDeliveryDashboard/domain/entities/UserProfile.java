package com.mycompany.FoodDeliveryDashboard.domain.entities;

/**
 * Represents the basic profile information of an authenticated user
 * within the Food Delivery Dashboard application.
 * Encapsulates user identification, full name, and account type details.
 */
public class UserProfile {

    /** Unique identifier for the user. */
    private final int userId;
    
    /** Full name of the user. */
    private final String fullName;
    
    /** Type of account associated with the user. */
    private final String accountType;

    /**
     * Constructs a new UserProfile instance.
     * Validates that the user ID is positive and the full name is not null or empty.
     *
     * @param userId      The unique user identifier (must be greater than zero).
     * @param fullName    The full name of the user.
     * @param accountType The account type of the user.
     * @throws IllegalArgumentException if userId <= 0 or fullName is null/empty.
     */
    public UserProfile(int userId, String fullName, String accountType) {
        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name cannot be empty.");
        }

        this.userId = userId;
        this.fullName = fullName;
        this.accountType = accountType;
    }

    /** @return The unique user ID. */
    public int getUserId() {
        return userId;
    }

    /** @return The full name of the user. */
    public String getFullName() {
        return fullName;
    }

    /** @return The account type. */
    public String getAccountType() {
        return accountType;
    }
}