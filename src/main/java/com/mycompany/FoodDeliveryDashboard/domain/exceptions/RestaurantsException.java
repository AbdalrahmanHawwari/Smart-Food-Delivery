package com.mycompany.FoodDeliveryDashboard.domain.exceptions;

/**
 * Custom runtime exception class for handling restaurant-related errors and business rule violations
 * within the Food Delivery Dashboard application.
 * 
 * @author Abdalrahman Hawwari
 */
public class RestaurantsException extends RuntimeException {

    /**
     * Constructs a new RestaurantsException with the specified detail message.
     *
     * @param message The detail message explaining the cause of the exception.
     */
    public RestaurantsException(String message) {
        super(message);
    }

    /**
     * Constructs a new RestaurantsException with the specified detail message and cause.
     *
     * @param message The detail message explaining the cause of the exception.
     * @param cause   The underlying cause (e.g., SQLException) that triggered this exception.
     */
    public RestaurantsException(String message, Throwable cause) {
        super(message, cause);
    }
}