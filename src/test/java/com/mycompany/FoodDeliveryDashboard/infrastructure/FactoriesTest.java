package com.mycompany.FoodDeliveryDashboard.infrastructure;

import com.mycompany.FoodDeliveryDashboard.domain.exceptions.AccountInactiveException;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.CustomerException;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.EmailNotFoundException;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.EmployeeException;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.InvalidPasswordException;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.MealException;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.OrderException;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.RestaurantsException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Unit tests for the service factories and the custom exceptions.
 * Creating the services does not open a database connection.
 */
class FactoriesTest {

    @Test
    void factoriesCreateServices() {
        assertNotNull(ApplicationFactory.createAuthenticationService());
        assertNotNull(ApplicationFactory.createUserProfileService());
        assertNotNull(CustomerServiceFactory.create());
    }

    @Test
    void exceptionsKeepMessageAndCause() {
        Throwable cause = new IllegalStateException("root");

        assertEquals("c", new CustomerException("c").getMessage());
        assertSame(cause, new CustomerException("c", cause).getCause());
        assertEquals("r", new RestaurantsException("r").getMessage());
        assertSame(cause, new RestaurantsException("r", cause).getCause());
        assertEquals("i", new AccountInactiveException("i").getMessage());
        assertEquals("e", new EmployeeException("e").getMessage());
        assertSame(cause, new EmployeeException("e", cause).getCause());
        assertEquals("m", new MealException("m").getMessage());
        assertSame(cause, new MealException("m", cause).getCause());
        assertEquals("o", new OrderException("o").getMessage());
        assertSame(cause, new OrderException("o", cause).getCause());
        assertEquals("n", new EmailNotFoundException("n").getMessage());
        assertEquals("p", new InvalidPasswordException("p").getMessage());
    }
}
