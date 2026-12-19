package com.mycompany.FoodDeliveryDashboard.domain.exceptions;

public class RestaurantsException extends RuntimeException {

    public RestaurantsException(String message) {
        super(message);
    }

    public RestaurantsException(String message, Throwable cause) {
        super(message, cause);
    }
}
