
package com.mycompany.FoodDeliveryDashboard.application.session;

import com.mycompany.FoodDeliveryDashboard.domain.entities.AuthenticatedUser;

public final class UserSession {

    private static volatile AuthenticatedUser currentUser;

    private UserSession() {
    }

    public static AuthenticatedUser getCurrentUser() {
        return currentUser;
    }

    public static void setUser(AuthenticatedUser user) {

        if (user == null) {
            throw new IllegalArgumentException(
                    "Authenticated user cannot be null."
            );
        }

        currentUser = user;
    }

    public static int getUserId() {

        AuthenticatedUser user = currentUser;

        return user == null ? 0 : user.getUserId();
    }

    public static String getRole() {

        AuthenticatedUser user = currentUser;

        return user == null ? null : user.getRole();
    }

    public static String getAccountType() {

        AuthenticatedUser user = currentUser;

        return user == null ? null : user.getAccountType();
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static boolean isAdmin() {

        AuthenticatedUser user = currentUser;

        return user != null && user.isAdmin();
    }

    public static boolean isDriver() {

        AuthenticatedUser user = currentUser;

        return user != null && user.isDriver();
    }

    public static boolean isCustomer() {

        AuthenticatedUser user = currentUser;

        return user != null && user.isCustomer();
    }

    public static void clear() {
        currentUser = null;
    }
}
