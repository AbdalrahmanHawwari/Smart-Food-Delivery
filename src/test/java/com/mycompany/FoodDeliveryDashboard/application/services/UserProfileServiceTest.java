package com.mycompany.FoodDeliveryDashboard.application.services;

import com.mycompany.FoodDeliveryDashboard.domain.entities.UserProfile;
import com.mycompany.FoodDeliveryDashboard.domain.interfaces.UserProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link UserProfileService}. The repository is mocked with Mockito.
 */
class UserProfileServiceTest {

    private UserProfileRepository repository;
    private UserProfileService service;

    @BeforeEach
    void setUp() {
        repository = mock(UserProfileRepository.class);
        service = new UserProfileService(repository);
    }

    @Test
    void constructorRejectsNullRepository() {
        assertThrows(IllegalArgumentException.class, () -> new UserProfileService(null));
    }

    @Test
    void returnsFullNameWhenProfileExists() {
        when(repository.findById(1, "CUSTOMER"))
                .thenReturn(Optional.of(new UserProfile(1, "Sara Omar", "CUSTOMER")));

        assertEquals("Sara Omar", service.getDisplayName(1, " CUSTOMER "));
        verify(repository).findById(1, "CUSTOMER");
    }

    @Test
    void returnsDefaultNameWhenProfileMissing() {
        when(repository.findById(2, "EMPLOYEE")).thenReturn(Optional.empty());

        assertEquals("User", service.getDisplayName(2, "EMPLOYEE"));
    }

    @Test
    void rejectsInvalidArguments() {
        assertThrows(IllegalArgumentException.class, () -> service.getDisplayName(0, "CUSTOMER"));
        assertThrows(IllegalArgumentException.class, () -> service.getDisplayName(1, null));
        assertThrows(IllegalArgumentException.class, () -> service.getDisplayName(1, " "));
    }
}
