package com.mycompany.FoodDeliveryDashboard.domain.exceptions;

/**
 * Custom runtime exception class representing domain-specific errors and validation failures 
 * encountered during customer management operations.
 */
public class CustomerException extends RuntimeException {

    /**
     * Constructs a new CustomerException with the specified detail message.
     * 
     * @param message the detail message explaining the reason for the exception
     */
    public CustomerException(String message) {
        super(message);
    }

    /**
     * Constructs a new CustomerException with the specified detail message and underlying cause.
     * 
     * @param message the detail message explaining the reason for the exception
     * @param cause the underlying throwable cause (e.g., SQLException or validation failure)
     */
    public CustomerException(String message, Throwable cause) {
        super(message, cause);
    }
}