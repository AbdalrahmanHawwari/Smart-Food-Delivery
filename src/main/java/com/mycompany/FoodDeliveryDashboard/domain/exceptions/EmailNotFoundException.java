package com.mycompany.FoodDeliveryDashboard.domain.exceptions;

/**
 * Custom runtime exception thrown when a search or authentication attempt
 * fails to find a user account associated with the provided email address
 * within the Food Delivery Dashboard application.
 */
public class EmailNotFoundException extends RuntimeException {

    /**
     * Constructs a new EmailNotFoundException with the specified detail message.
     *
     * @param message The detail message explaining the reason for the exception.
     */
    public EmailNotFoundException(String message) {
        super(message);
    }
}