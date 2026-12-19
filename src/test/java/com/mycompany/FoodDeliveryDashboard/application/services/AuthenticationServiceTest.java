package com.mycompany.FoodDeliveryDashboard.application.services;

import com.mycompany.FoodDeliveryDashboard.domain.entities.AuthenticatedUser;
import com.mycompany.FoodDeliveryDashboard.domain.entities.UserCredentials;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.AccountInactiveException;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.EmailNotFoundException;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.InvalidPasswordException;
import com.mycompany.FoodDeliveryDashboard.domain.interfaces.UserRepository;
import com.mycompany.FoodDeliveryDashboard.infrastructure.security.PasswordHasher;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link AuthenticationService} (US1.1 - Customer/Manager login).
 * The {@link UserRepository} is mocked with Mockito so no database is needed.
 */
class AuthenticationServiceTest {

    private static final String PASSWORD = "Correct#123";
    private static String hash;

    private UserRepository repository;
    private AuthenticationService service;

    @BeforeAll
    static void createHash() {
        hash = PasswordHasher.hash(PASSWORD);
    }

    @BeforeEach
    void setUp() {
        repository = mock(UserRepository.class);
        service = new AuthenticationService(repository);
    }

    @Test
    void constructorRejectsNullRepository() {
        assertThrows(IllegalArgumentException.class, () -> new AuthenticationService(null));
    }

    @Test
    void managerLoginWithValidCredentialsSucceeds() {
        when(repository.findEmployeeByEmail("admin@food.com"))
                .thenReturn(Optional.of(new UserCredentials(1, hash, "Active", "admin", "employee")));

        AuthenticatedUser user = service.login("  admin@food.com ", PASSWORD);

        assertEquals(1, user.getUserId());
        assertTrue(user.isAdmin());
        verify(repository, never()).findCustomerByEmail(anyString());
    }

    @Test
    void driverLoginWithValidCredentialsSucceeds() {
        when(repository.findEmployeeByEmail("driver@food.com"))
                .thenReturn(Optional.of(new UserCredentials(2, hash, "active", "DRIVER", "EMPLOYEE")));

        assertTrue(service.login("driver@food.com", PASSWORD).isDriver());
    }

    @Test
    void customerLoginWithValidCredentialsSucceeds() {
        when(repository.findEmployeeByEmail("cust@food.com")).thenReturn(Optional.empty());
        when(repository.findCustomerByEmail("cust@food.com"))
                .thenReturn(Optional.of(new UserCredentials(10, hash, "active", "CUSTOMER", "CUSTOMER")));

        AuthenticatedUser user = service.login("cust@food.com", PASSWORD);

        assertEquals(10, user.getUserId());
        assertTrue(user.isCustomer());
    }

    @Test
    void invalidPasswordShowsErrorMessage() {
        when(repository.findEmployeeByEmail("admin@food.com"))
                .thenReturn(Optional.of(new UserCredentials(1, hash, "active", "ADMIN", "EMPLOYEE")));

        InvalidPasswordException ex = assertThrows(InvalidPasswordException.class,
                () -> service.login("admin@food.com", "wrong-pass"));
        assertEquals("The password you entered is incorrect.", ex.getMessage());
    }

    @Test
    void unknownEmailShowsErrorMessage() {
        when(repository.findEmployeeByEmail("nobody@food.com")).thenReturn(Optional.empty());
        when(repository.findCustomerByEmail("nobody@food.com")).thenReturn(Optional.empty());

        assertThrows(EmailNotFoundException.class, () -> service.login("nobody@food.com", PASSWORD));
    }

    @Test
    void inactiveAccountIsRejected() {
        when(repository.findEmployeeByEmail("old@food.com"))
                .thenReturn(Optional.of(new UserCredentials(3, hash, "inactive", "ADMIN", "EMPLOYEE")));

        assertThrows(AccountInactiveException.class, () -> service.login("old@food.com", PASSWORD));
    }

    @Test
    void unsupportedEmployeeRoleIsRejected() {
        when(repository.findEmployeeByEmail("chef@food.com"))
                .thenReturn(Optional.of(new UserCredentials(4, hash, "active", "CHEF", "EMPLOYEE")));

        assertThrows(IllegalStateException.class, () -> service.login("chef@food.com", PASSWORD));
    }

    @Test
    void missingEmailOrPasswordIsRejectedWithoutTouchingRepository() {
        assertThrows(IllegalArgumentException.class, () -> service.login(null, PASSWORD));
        assertThrows(IllegalArgumentException.class, () -> service.login("   ", PASSWORD));
        assertThrows(IllegalArgumentException.class, () -> service.login("a@b.com", null));
        assertThrows(IllegalArgumentException.class, () -> service.login("a@b.com", ""));
        verifyNoInteractions(repository);
    }
}
