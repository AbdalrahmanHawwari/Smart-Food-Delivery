
package com.mycompany.FoodDeliveryDashboard.domain.entities;

public class UserCredentials {

    private final int userId;
    private final String passwordHash;
    private final String status;
    private final String role;
    private final String accountType;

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

    public int getUserId() {
        return userId;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getStatus() {
        return status;
    }

    public String getRole() {
        return role;
    }

    public String getAccountType() {
        return accountType;
    }
}
