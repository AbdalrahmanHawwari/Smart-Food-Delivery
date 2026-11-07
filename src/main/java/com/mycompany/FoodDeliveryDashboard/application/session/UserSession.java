package com.mycompany.FoodDeliveryDashboard.application.session;

import com.mycompany.FoodDeliveryDashboard.domain.entities.AuthenticatedUser;

/**
 * Manages the current user's session state globally across the application.
 * Utilizes thread-safe volatile storage to track logged-in user details, roles, and permissions.
 */
public final class UserSession {

    /** The currently authenticated user instance stored in volatile memory for thread safety. */
    private static volatile AuthenticatedUser currentUser;

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private UserSession() {
    }

    /**
     * Retrieves the currently authenticated user object.
     *
     * @return The AuthenticatedUser instance, or null if no user is logged in.
     */
    public static AuthenticatedUser getCurrentUser() {
        return currentUser;
    }

    /**
     * Sets the currently authenticated user for the active session.
     *
     * @param user The AuthenticatedUser object to set.
     * @throws IllegalArgumentException if user is null.
     */
    public static void setUser(AuthenticatedUser user) {

        if (user == null) {
            throw new IllegalArgumentException(
                    "Authenticated user cannot be null."
            );
        }

        currentUser = user;
    }

    /**
     * Retrieves the unique identifier of the currently logged-in user.
     *
     * @return The user ID integer, or 0 if no user is logged in.
     */
    public static int getUserId() {

        AuthenticatedUser user = currentUser;

        return user == null ? 0 : user.getUserId();
    }

    /**
     * Retrieves the system role of the currently logged-in user.
     *
     * @return The role string (e.g., ADMIN, DRIVER), or null if no user is logged in.
     */
    public static String getRole() {

        AuthenticatedUser user = currentUser;

        return user == null ? null : user.getRole();
    }

    /**
     * Retrieves the account type of the currently logged-in user.
     *
     * @return The account type string, or null if no user is logged in.
     */
    public static String getAccountType() {

        AuthenticatedUser user = currentUser;

        return user == null ? null : user.getAccountType();
    }

    /**
     * Checks whether a user is currently logged in.
     *
     * @return true if a user session is active, false otherwise.
     */
    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    /**
     * Checks whether the current user holds administrative privileges.
     *
     * @return true if logged in and user is an admin, false otherwise.
     */
    public static boolean isAdmin() {

        AuthenticatedUser user = currentUser;

        return user != null && user.isAdmin();
    }

    /**
     * Checks whether the current user holds a driver role.
     *
     * @return true if logged in and user is a driver, false otherwise.
     */
    public static boolean isDriver() {

        AuthenticatedUser user = currentUser;

        return user != null && user.isDriver();
    }

    /**
     * Checks whether the current user is a customer.
     *
     * @return true if logged in and user is a customer, false otherwise.
     */
    public static boolean isCustomer() {

        AuthenticatedUser user = currentUser;

        return user != null && user.isCustomer();
    }

    /**
     * Clears the current user session (logs the user out).
     */
    public static void clear() {
        currentUser = null;
    }
}