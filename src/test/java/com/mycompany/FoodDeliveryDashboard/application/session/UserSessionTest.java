package com.mycompany.FoodDeliveryDashboard.application.session;

import com.mycompany.FoodDeliveryDashboard.domain.entities.AuthenticatedUser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link UserSession}.
 */
class UserSessionTest {

    @AfterEach
    void clearSession() {
        UserSession.clear();
    }

    @Test
    void emptySessionReturnsDefaults() {
        UserSession.clear();

        assertNull(UserSession.getCurrentUser());
        assertEquals(0, UserSession.getUserId());
        assertNull(UserSession.getRole());
        assertNull(UserSession.getAccountType());
        assertFalse(UserSession.isLoggedIn());
        assertFalse(UserSession.isAdmin());
        assertFalse(UserSession.isDriver());
        assertFalse(UserSession.isCustomer());
    }

    @Test
    void storesLoggedInAdmin() {
        AuthenticatedUser admin = new AuthenticatedUser(1, "ADMIN", "EMPLOYEE");

        UserSession.setUser(admin);

        assertSame(admin, UserSession.getCurrentUser());
        assertEquals(1, UserSession.getUserId());
        assertEquals("ADMIN", UserSession.getRole());
        assertEquals("EMPLOYEE", UserSession.getAccountType());
        assertTrue(UserSession.isLoggedIn());
        assertTrue(UserSession.isAdmin());
        assertFalse(UserSession.isDriver());
        assertFalse(UserSession.isCustomer());
    }

    @Test
    void recognizesDriverAndCustomer() {
        UserSession.setUser(new AuthenticatedUser(2, "DRIVER", "EMPLOYEE"));
        assertTrue(UserSession.isDriver());

        UserSession.setUser(new AuthenticatedUser(3, "CUSTOMER", "CUSTOMER"));
        assertTrue(UserSession.isCustomer());
    }

    @Test
    void clearLogsOut() {
        UserSession.setUser(new AuthenticatedUser(1, "ADMIN", "EMPLOYEE"));
        UserSession.clear();

        assertFalse(UserSession.isLoggedIn());
    }

    @Test
    void rejectsNullUser() {
        assertThrows(IllegalArgumentException.class, () -> UserSession.setUser(null));
    }
}
