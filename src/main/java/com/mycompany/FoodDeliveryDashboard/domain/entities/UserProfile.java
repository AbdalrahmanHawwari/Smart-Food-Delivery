
package com.mycompany.FoodDeliveryDashboard.domain.entities;

//Represents the basic profile information of an authenticated user.
 
public class UserProfile {

    private final int userId;
    private final String fullName;
    private final String accountType;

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

    public int getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getAccountType() {
        return accountType;
    }
}
