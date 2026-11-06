
package com.mycompany.FoodDeliveryDashboard.domain.exceptions;

public class EmailNotFoundException extends RuntimeException {

    public EmailNotFoundException(String message) {
        super(message);
    }
}
