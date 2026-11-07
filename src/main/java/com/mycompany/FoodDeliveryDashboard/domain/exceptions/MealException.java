package com.mycompany.FoodDeliveryDashboard.domain.exceptions;

public class MealException extends RuntimeException {

    public MealException(String message) {
        super(message);
    }

    public MealException(String message, Throwable cause) {
        super(message, cause);
    }
}
