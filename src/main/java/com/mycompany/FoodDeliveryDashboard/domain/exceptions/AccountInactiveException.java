package com.mycompany.FoodDeliveryDashboard.domain.exceptions;

/**
 * Custom runtime exception thrown when an authentication attempt is made
 * on an inactive or disabled user account within the Food Delivery Dashboard application.
 */
public class AccountInactiveException extends IllegalArgumentException {

    /**
     * Constructs a new AccountInactiveException with the specified detail message.
     *
     * @param message The detail message explaining the reason for the inactive account exception.
     */
    public AccountInactiveException(String message) {
        super(message);
    }
}