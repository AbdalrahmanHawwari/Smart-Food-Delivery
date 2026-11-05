
package com.mycompany.FoodDeliveryDashboard.domain.exceptions;

public class AccountInactiveException extends IllegalArgumentException {

    public AccountInactiveException(String message) {
        super(message);
    }
}
