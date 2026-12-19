package com.mycompany.FoodDeliveryDashboard.domain.entities;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for the simple data entities {@link Customer}, {@link UserCredentials}
 * and {@link UserProfile}.
 */
class SimpleEntitiesTest {

    @Test
    void customerStoresAllFieldsAndSettersWork() {
        Customer c = new Customer(1, "Ali", "Saleh", "ali@mail.com", "0599", "M", "hash", "active");

        assertEquals(1, c.getCustomerId());
        assertEquals("Ali", c.getFirstName());
        assertEquals("Saleh", c.getLastName());
        assertEquals("ali@mail.com", c.getEmail());
        assertEquals("0599", c.getPhone());
        assertEquals("M", c.getGender());
        assertEquals("hash", c.getPasswordHash());
        assertEquals("active", c.getStatus());

        c.setCustomerId(2);
        c.setPasswordHash("newHash");
        c.setStatus("inactive");

        assertEquals(2, c.getCustomerId());
        assertEquals("newHash", c.getPasswordHash());
        assertEquals("inactive", c.getStatus());
    }

    @Test
    void userCredentialsStoresAllFields() {
        UserCredentials u = new UserCredentials(4, "hash", "active", "ADMIN", "EMPLOYEE");

        assertEquals(4, u.getUserId());
        assertEquals("hash", u.getPasswordHash());
        assertEquals("active", u.getStatus());
        assertEquals("ADMIN", u.getRole());
        assertEquals("EMPLOYEE", u.getAccountType());
    }

    @Test
    void userProfileStoresFields() {
        UserProfile p = new UserProfile(3, "Sara Omar", "CUSTOMER");

        assertEquals(3, p.getUserId());
        assertEquals("Sara Omar", p.getFullName());
        assertEquals("CUSTOMER", p.getAccountType());
    }

    @Test
    void userProfileRejectsInvalidValues() {
        assertThrows(IllegalArgumentException.class, () -> new UserProfile(0, "Name", "CUSTOMER"));
        assertThrows(IllegalArgumentException.class, () -> new UserProfile(1, null, "CUSTOMER"));
        assertThrows(IllegalArgumentException.class, () -> new UserProfile(1, "  ", "CUSTOMER"));
    }
}
