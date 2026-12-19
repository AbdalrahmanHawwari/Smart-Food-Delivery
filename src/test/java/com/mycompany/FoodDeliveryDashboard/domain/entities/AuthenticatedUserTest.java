package com.mycompany.FoodDeliveryDashboard.domain.entities;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link AuthenticatedUser}: validation, normalization and role checks.
 */
class AuthenticatedUserTest {

    @Test
    void adminEmployeeIsNormalizedAndRecognized() {
        AuthenticatedUser user = new AuthenticatedUser(5, "  admin ", " employee ");

        assertEquals(5, user.getUserId());
        assertEquals("ADMIN", user.getRole());
        assertEquals("EMPLOYEE", user.getAccountType());
        assertTrue(user.isAdmin());
        assertTrue(user.isEmployee());
        assertFalse(user.isDriver());
        assertFalse(user.isCustomer());
    }

    @Test
    void driverEmployeeIsRecognized() {
        AuthenticatedUser user = new AuthenticatedUser(7, "Driver", "EMPLOYEE");

        assertTrue(user.isDriver());
        assertFalse(user.isAdmin());
    }

    @Test
    void customerRoleIsAlwaysForcedToCustomer() {
        AuthenticatedUser user = new AuthenticatedUser(9, "anything", "customer");

        assertEquals("CUSTOMER", user.getRole());
        assertTrue(user.isCustomer());
        assertFalse(user.isEmployee());
    }

    @Test
    void rejectsNonPositiveId() {
        assertThrows(IllegalArgumentException.class,
                () -> new AuthenticatedUser(0, "ADMIN", "EMPLOYEE"));
    }

    @Test
    void rejectsMissingRole() {
        assertThrows(IllegalArgumentException.class,
                () -> new AuthenticatedUser(1, null, "EMPLOYEE"));
        assertThrows(IllegalArgumentException.class,
                () -> new AuthenticatedUser(1, "  ", "EMPLOYEE"));
    }

    @Test
    void rejectsMissingAccountType() {
        assertThrows(IllegalArgumentException.class,
                () -> new AuthenticatedUser(1, "ADMIN", null));
        assertThrows(IllegalArgumentException.class,
                () -> new AuthenticatedUser(1, "ADMIN", ""));
    }

    @Test
    void rejectsUnsupportedEmployeeRole() {
        assertThrows(IllegalArgumentException.class,
                () -> new AuthenticatedUser(1, "CHEF", "EMPLOYEE"));
    }

    @Test
    void rejectsUnsupportedAccountType() {
        assertThrows(IllegalArgumentException.class,
                () -> new AuthenticatedUser(1, "ADMIN", "GUEST"));
    }
}
