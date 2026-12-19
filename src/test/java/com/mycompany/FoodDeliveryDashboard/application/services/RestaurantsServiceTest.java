package com.mycompany.FoodDeliveryDashboard.application.services;

import com.mycompany.FoodDeliveryDashboard.application.dto.RestaurantsDTO;
import com.mycompany.FoodDeliveryDashboard.domain.entities.Restaurants;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.RestaurantsException;
import com.mycompany.FoodDeliveryDashboard.domain.interfaces.RestaurantsRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link RestaurantsService} (US1.2 - only open restaurants are shown,
 * plus restaurant management and automatic open/closed updates).
 * The repository is mocked with Mockito.
 */
class RestaurantsServiceTest {

    /** A schedule that is open all day except the last minute, so it is open for (almost) any test time. */
    private static final LocalTime ALWAYS_OPEN_FROM = LocalTime.MIDNIGHT;
    private static final LocalTime ALWAYS_OPEN_TO = LocalTime.of(23, 59, 59);

    private RestaurantsRepository repository;
    private RestaurantsService service;

    @BeforeEach
    void setUp() {
        repository = mock(RestaurantsRepository.class);
        service = new RestaurantsService(repository);
    }

    @AfterEach
    void tearDown() {
        service.stopAutomaticModeUpdates();
    }

    private static Restaurants restaurant(int id, LocalTime open, LocalTime close, String status, String mode) {
        return new Restaurants(id, "R" + id, "Street", "Nablus", open, close, status, mode);
    }

    @Test
    void constructorRejectsNullRepository() {
        assertThrows(IllegalArgumentException.class, () -> new RestaurantsService(null));
    }

    @Test
    void addRestaurantWithoutCoordinatesIsRejected() {
        LocalTime t = LocalTime.NOON;
        assertThrows(RestaurantsException.class, () -> service.addRestaurant("Pizza", "Main St", "Nablus", t, t));
        verify(repository, never()).add(any());
    }

    @Test
    void addRestaurantSavesActiveRestaurantWithScheduleMode() {
        when(repository.add(any(Restaurants.class))).thenReturn(7);
        LocalTime open = LocalTime.of(9, 0);
        LocalTime close = LocalTime.of(22, 0);

        int id = service.addRestaurant(" Pizza ", "Main St", "Nablus", 32.22, 35.25, open, close);

        assertEquals(7, id);
        ArgumentCaptor<Restaurants> captor = ArgumentCaptor.forClass(Restaurants.class);
        verify(repository).add(captor.capture());
        Restaurants saved = captor.getValue();
        assertEquals("Pizza", saved.getRestaurantsName());
        assertEquals(32.22, saved.getLatitude());
        assertEquals(35.25, saved.getLongitude());
        assertEquals("Active", saved.getRestaurantStatus());
        assertTrue("Open".equals(saved.getRestaurantMode()) || "Closed".equals(saved.getRestaurantMode()));
    }

    @Test
    void addRestaurantValidatesFields() {
        LocalTime t = LocalTime.NOON;
        assertThrows(RestaurantsException.class, () -> service.addRestaurant(null, "L", "C", 1.0, 1.0, t, t));
        assertThrows(RestaurantsException.class, () -> service.addRestaurant("N", " ", "C", 1.0, 1.0, t, t));
        assertThrows(RestaurantsException.class, () -> service.addRestaurant("N", "L", "", 1.0, 1.0, t, t));
        assertThrows(RestaurantsException.class, () -> service.addRestaurant("N", "L", "C", 1.0, 1.0, null, t));
        assertThrows(RestaurantsException.class, () -> service.addRestaurant("N", "L", "C", 1.0, 1.0, t, null));
        assertThrows(RestaurantsException.class, () -> service.addRestaurant("N", "L", "C", null, 1.0, t, t));
        assertThrows(RestaurantsException.class, () -> service.addRestaurant("N", "L", "C", 1.0, null, t, t));
        assertThrows(RestaurantsException.class, () -> service.addRestaurant("N", "L", "C", 91.0, 1.0, t, t));
        assertThrows(RestaurantsException.class, () -> service.addRestaurant("N", "L", "C", -91.0, 1.0, t, t));
        assertThrows(RestaurantsException.class, () -> service.addRestaurant("N", "L", "C", Double.NaN, 1.0, t, t));
        assertThrows(RestaurantsException.class,
                () -> service.addRestaurant("N", "L", "C", Double.POSITIVE_INFINITY, 1.0, t, t));
        assertThrows(RestaurantsException.class, () -> service.addRestaurant("N", "L", "C", 1.0, 181.0, t, t));
        assertThrows(RestaurantsException.class, () -> service.addRestaurant("N", "L", "C", 1.0, -181.0, t, t));
        assertThrows(RestaurantsException.class, () -> service.addRestaurant("N", "L", "C", 1.0, Double.NaN, t, t));
        assertThrows(RestaurantsException.class,
                () -> service.addRestaurant("N", "L", "C", 1.0, Double.NEGATIVE_INFINITY, t, t));
        verify(repository, never()).add(any());
    }

    @Test
    void updateRestaurantWithoutCoordinatesIsRejected() {
        LocalTime t = LocalTime.NOON;
        assertThrows(RestaurantsException.class, () -> service.updateRestaurant(3, "N", "L", "C", t, t));
    }

    @Test
    void updateRestaurantKeepsStatusAndRecalculatesMode() {
        when(repository.findById(3)).thenReturn(Optional.of(
                restaurant(3, LocalTime.of(8, 0), LocalTime.of(20, 0), "Active", "Closed")));

        service.updateRestaurant(3, "New", "Loc", "City", 31.9, 35.2, ALWAYS_OPEN_FROM, ALWAYS_OPEN_TO);

        ArgumentCaptor<Restaurants> captor = ArgumentCaptor.forClass(Restaurants.class);
        verify(repository).update(captor.capture());
        assertEquals("Active", captor.getValue().getRestaurantStatus());
        assertEquals("New", captor.getValue().getRestaurantsName());
        assertEquals(31.9, captor.getValue().getLatitude());
    }

    @Test
    void updatingInactiveRestaurantKeepsItClosed() {
        when(repository.findById(3)).thenReturn(Optional.of(
                restaurant(3, ALWAYS_OPEN_FROM, ALWAYS_OPEN_TO, "Inactive", "Closed")));

        service.updateRestaurant(3, "New", "Loc", "City", 31.9, 35.2, ALWAYS_OPEN_FROM, ALWAYS_OPEN_TO);

        ArgumentCaptor<Restaurants> captor = ArgumentCaptor.forClass(Restaurants.class);
        verify(repository).update(captor.capture());
        assertEquals("Closed", captor.getValue().getRestaurantMode());
    }

    @Test
    void updateRestaurantRejectsInvalidIdOrUnknownRestaurant() {
        LocalTime t = LocalTime.NOON;
        assertThrows(RestaurantsException.class,
                () -> service.updateRestaurant(0, "N", "L", "C", 1.0, 1.0, t, t));

        when(repository.findById(50)).thenReturn(Optional.empty());
        assertThrows(RestaurantsException.class,
                () -> service.updateRestaurant(50, "N", "L", "C", 1.0, 1.0, t, t));
    }

    @Test
    void deleteAndDeactivateDelegateToRepository() {
        service.deleteRestaurant(1);
        service.deactivateRestaurant(2);

        verify(repository).delete(1);
        verify(repository).deactivate(2);
    }

    @Test
    void operationsRejectNonPositiveIds() {
        assertThrows(RestaurantsException.class, () -> service.deleteRestaurant(0));
        assertThrows(RestaurantsException.class, () -> service.deactivateRestaurant(-1));
        assertThrows(RestaurantsException.class, () -> service.reactivateRestaurant(0));
        assertThrows(RestaurantsException.class, () -> service.setRestaurantMode(0, "Open"));
    }

    @Test
    void reactivateRestaurantSetsActiveWithScheduleMode() {
        when(repository.findById(4)).thenReturn(Optional.of(
                restaurant(4, LocalTime.of(9, 0), LocalTime.of(9, 0), "Inactive", "Closed")));

        service.reactivateRestaurant(4);

        verify(repository).updateStatus(4, "Active", "Closed");
    }

    @Test
    void setRestaurantModeRejectsInvalidModeAndUnknownRestaurant() {
        assertThrows(RestaurantsException.class, () -> service.setRestaurantMode(1, "Busy"));

        when(repository.findById(9)).thenReturn(Optional.empty());
        assertThrows(RestaurantsException.class, () -> service.setRestaurantMode(9, "Open"));
    }

    @Test
    void inactiveRestaurantCannotBeOpenedManually() {
        when(repository.findById(5)).thenReturn(Optional.of(
                restaurant(5, ALWAYS_OPEN_FROM, ALWAYS_OPEN_TO, "Inactive", "Closed")));

        assertThrows(RestaurantsException.class, () -> service.setRestaurantMode(5, "Open"));
        verify(repository, never()).updateMode(anyInt(), anyString());
    }

    @Test
    void closingInactiveRestaurantKeepsItClosed() {
        when(repository.findById(5)).thenReturn(Optional.of(
                restaurant(5, ALWAYS_OPEN_FROM, ALWAYS_OPEN_TO, "Inactive", "Closed")));

        service.setRestaurantMode(5, "closed");

        verify(repository).updateMode(5, "Closed");
    }

    @Test
    void manualOverrideIsRespectedByAutomaticRefresh() {
        // Schedule says always closed (opening == closing), manager opens it manually.
        Restaurants scheduledClosed = restaurant(6, LocalTime.of(10, 0), LocalTime.of(10, 0), "Active", "Closed");
        when(repository.findById(6)).thenReturn(Optional.of(scheduledClosed));

        service.setRestaurantMode(6, "Open");
        verify(repository).updateMode(6, "Open");

        // The repository still reports "Closed" -> refresh must re-apply the manual "Open".
        when(repository.findAll()).thenReturn(Collections.singletonList(scheduledClosed));
        service.refreshAutomaticModes();

        verify(repository, org.mockito.Mockito.times(2)).updateMode(6, "Open");
        verify(repository, never()).updateMode(6, "Closed");
    }

    @Test
    void manualOverrideWithSameModeDoesNotWriteAgain() {
        Restaurants openNow = restaurant(6, LocalTime.of(10, 0), LocalTime.of(10, 0), "Active", "Open");
        when(repository.findById(6)).thenReturn(Optional.of(openNow));
        service.setRestaurantMode(6, "Open");

        when(repository.findAll()).thenReturn(Collections.singletonList(openNow));
        service.refreshAutomaticModes();

        verify(repository).updateMode(6, "Open");
    }

    @Test
    void manualModeWorksForSameDayAndOvernightSchedules() {
        when(repository.findById(11)).thenReturn(Optional.of(
                restaurant(11, LocalTime.of(9, 0), LocalTime.of(17, 0), "Active", "Open")));
        when(repository.findById(12)).thenReturn(Optional.of(
                restaurant(12, LocalTime.of(18, 0), LocalTime.of(3, 0), "Active", "Open")));
        when(repository.findById(13)).thenReturn(Optional.of(
                restaurant(13, LocalTime.of(0, 0, 1), LocalTime.of(0, 0, 2), "Active", "Open")));
        when(repository.findById(14)).thenReturn(Optional.of(
                restaurant(14, LocalTime.of(23, 59, 58), LocalTime.of(23, 59, 59), "Active", "Open")));
        when(repository.findById(15)).thenReturn(Optional.of(
                restaurant(15, LocalTime.of(23, 59, 59), LocalTime.of(0, 0, 1), "Active", "Open")));
        when(repository.findById(16)).thenReturn(Optional.of(
                restaurant(16, LocalTime.of(0, 0, 2), LocalTime.of(0, 0, 1), "Active", "Open")));

        for (int id = 11; id <= 16; id++) {
            service.setRestaurantMode(id, "Closed");
            verify(repository).updateMode(id, "Closed");
        }
    }

    @Test
    void refreshClosesInactiveRestaurantsAndFollowsSchedule() {
        Restaurants inactiveOpen = restaurant(1, ALWAYS_OPEN_FROM, ALWAYS_OPEN_TO, "Inactive", "Open");
        Restaurants inactiveClosed = restaurant(2, ALWAYS_OPEN_FROM, ALWAYS_OPEN_TO, "Inactive", "Closed");
        Restaurants shouldBeClosed = restaurant(3, LocalTime.of(10, 0), LocalTime.of(10, 0), "Active", "Open");
        Restaurants alreadyClosed = restaurant(4, LocalTime.of(10, 0), LocalTime.of(10, 0), "Active", "Closed");
        when(repository.findAll()).thenReturn(Arrays.asList(inactiveOpen, inactiveClosed, shouldBeClosed, alreadyClosed));

        service.refreshAutomaticModes();

        verify(repository).updateMode(1, "Closed");
        verify(repository, never()).updateMode(2, "Closed");
        verify(repository).updateMode(3, "Closed");
        verify(repository, never()).updateMode(4, "Closed");
    }

    @Test
    void getAvailableRestaurantsReturnsOnlyActiveAndOpen() {
        when(repository.findActiveAndOpen()).thenReturn(Collections.singletonList(
                restaurant(1, ALWAYS_OPEN_FROM, ALWAYS_OPEN_TO, "Active", "Open")));

        List<RestaurantsDTO> result = service.getAvailableRestaurants();

        assertEquals(1, result.size());
        assertEquals("Open", result.get(0).getRestaurantMode());
    }

    @Test
    void getAllAndSearchConvertToDtos() {
        Restaurants r = restaurant(1, ALWAYS_OPEN_FROM, ALWAYS_OPEN_TO, "Active", "Open");
        when(repository.findAll()).thenReturn(Collections.singletonList(r));
        when(repository.search(1, "R", "Active")).thenReturn(Collections.singletonList(r));
        when(repository.search(null, null, null)).thenReturn(null);

        assertEquals(1, service.getAllRestaurants().size());
        assertEquals(1, service.searchRestaurants(1, "R", "Active").size());
        assertTrue(service.searchRestaurants(null, null, null).isEmpty());
        assertThrows(RestaurantsException.class, () -> service.searchRestaurants(0, null, null));
    }

    @Test
    void automaticUpdatesRunInBackgroundAndCanBeStopped() {
        when(repository.findAll()).thenReturn(Collections.<Restaurants>emptyList());

        service.startAutomaticModeUpdates();
        service.startAutomaticModeUpdates(); // second call must be ignored

        verify(repository, timeout(2000).atLeastOnce()).findAll();
        service.stopAutomaticModeUpdates();
        service.stopAutomaticModeUpdates(); // stopping twice is safe
    }

    @Test
    void backgroundFailureIsLoggedNotPropagated() {
        when(repository.findAll()).thenThrow(new IllegalStateException("DB down"));

        service.startAutomaticModeUpdates();

        verify(repository, timeout(2000).atLeastOnce()).findAll();
    }
}
