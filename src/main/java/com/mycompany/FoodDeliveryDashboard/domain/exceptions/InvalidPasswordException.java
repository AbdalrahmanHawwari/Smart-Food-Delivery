package com.mycompany.FoodDeliveryDashboard.domain.exceptions;

/**
 * Custom runtime exception thrown when a user enters an incorrect password
 * during the authentication and login process within the Food Delivery Dashboard application.
 */
public class InvalidPasswordException extends RuntimeException {

    /**
     * Constructs a new InvalidPasswordException with the specified detail message.
     *
     * @param message The detail message explaining the reason for the invalid password exception.
     */
    public InvalidPasswordException(String message) {
        super(message);
    }
}