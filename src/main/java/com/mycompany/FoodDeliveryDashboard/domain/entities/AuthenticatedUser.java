
//Represents the user who has successfully logged in.

package com.mycompany.FoodDeliveryDashboard.domain.entities;

public class AuthenticatedUser {

    private final int userId;
    private final String role;
    private final String accountType;

    public AuthenticatedUser(int userId, String role, String accountType) {
        this.userId = userId;
        this.role = role;
        this.accountType = accountType;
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
}