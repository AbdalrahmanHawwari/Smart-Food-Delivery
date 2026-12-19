package com.mycompany.FoodDeliveryDashboard.domain.entities;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link Restaurants}: validation, normalization and open/closed calculation
 * (US1.2 - open restaurants displayed, closed restaurants hidden).
 */
class RestaurantsTest {

    private static final LocalTime NINE = LocalTime.of(9, 0);
    private static final LocalTime TWENTY_TWO = LocalTime.of(22, 0);

    @Test
    void fullConstructorTrimsAndNormalizesValues() {
        Restaurants r = new Restaurants(3, " Pizza Hub ", " Main St ", " Nablus ",
                NINE, TWENTY_TWO, "active", "OPEN");

        assertEquals(3, r.getRestaurantsId());
        assertEquals("Pizza Hub", r.getRestaurantsName());
        assertEquals("Main St", r.getLocation());
        assertEquals("Nablus", r.getCity());
        assertEquals(NINE, r.getOpeningTime());
        assertEquals(TWENTY_TWO, r.getClosingTime());
        assertEquals("Active", r.getRestaurantStatus());
        assertEquals("Open", r.getRestaurantMode());
    }

    @Test
    void creationConstructorDefaultsToActiveWithCalculatedMode() {
        Restaurants r = new Restaurants("Burger", "Street", "Jenin", NINE, TWENTY_TWO);

        assertEquals(0, r.getRestaurantsId());
        assertEquals("Active", r.getRestaurantStatus());
        assertTrue("Open".equals(r.getRestaurantMode()) || "Closed".equals(r.getRestaurantMode()));
    }

    @Test
    void rejectsMissingTextFields() {
        assertThrows(IllegalArgumentException.class, () -> new Restaurants(1, null, "L", "C",
                NINE, TWENTY_TWO, "Active", "Open"));
        assertThrows(IllegalArgumentException.class, () -> new Restaurants(1, "N", " ", "C",
                NINE, TWENTY_TWO, "Active", "Open"));
        assertThrows(IllegalArgumentException.class, () -> new Restaurants(1, "N", "L", "",
                NINE, TWENTY_TWO, "Active", "Open"));
    }

    @Test
    void rejectsMissingTimes() {
        assertThrows(IllegalArgumentException.class, () -> new Restaurants(1, "N", "L", "C",
                null, TWENTY_TWO, "Active", "Open"));
        assertThrows(IllegalArgumentException.class, () -> new Restaurants(1, "N", "L", "C",
                NINE, null, "Active", "Open"));
    }

    @Test
    void normalizeStatusAcceptsOnlyActiveOrInactive() {
        assertEquals("Active", Restaurants.normalizeStatus(" ACTIVE "));
        assertEquals("Inactive", Restaurants.normalizeStatus("inactive"));
        assertThrows(IllegalArgumentException.class, () -> Restaurants.normalizeStatus("deleted"));
        assertThrows(IllegalArgumentException.class, () -> Restaurants.normalizeStatus(null));
    }

    @Test
    void normalizeModeAcceptsOnlyOpenOrClosed() {
        assertEquals("Open", Restaurants.normalizeMode("open"));
        assertEquals("Closed", Restaurants.normalizeMode(" Closed "));
        assertThrows(IllegalArgumentException.class, () -> Restaurants.normalizeMode("busy"));
        assertThrows(IllegalArgumentException.class, () -> Restaurants.normalizeMode(null));
    }

    @Test
    void sameDayScheduleIsOpenOnlyBetweenOpeningAndClosing() {
        assertEquals("Closed", Restaurants.calculateMode(NINE, TWENTY_TWO, LocalTime.of(8, 59)));
        assertEquals("Open", Restaurants.calculateMode(NINE, TWENTY_TWO, NINE));
        assertEquals("Open", Restaurants.calculateMode(NINE, TWENTY_TWO, LocalTime.of(15, 0)));
        assertEquals("Closed", Restaurants.calculateMode(NINE, TWENTY_TWO, TWENTY_TWO));
    }

    @Test
    void overnightScheduleIsOpenAcrossMidnight() {
        LocalTime open = LocalTime.of(17, 0);
        LocalTime close = LocalTime.of(2, 0);

        assertEquals("Open", Restaurants.calculateMode(open, close, LocalTime.of(23, 0)));
        assertEquals("Open", Restaurants.calculateMode(open, close, LocalTime.of(1, 0)));
        assertEquals("Closed", Restaurants.calculateMode(open, close, LocalTime.of(10, 0)));
    }

    @Test
    void equalOpeningAndClosingMeansClosed() {
        assertEquals("Closed", Restaurants.calculateMode(NINE, NINE, NINE));
    }

    @Test
    void calculateModeRejectsNullTimes() {
        LocalTime now = LocalTime.NOON;
        assertThrows(IllegalArgumentException.class, () -> Restaurants.calculateMode(null, NINE, now));
        assertThrows(IllegalArgumentException.class, () -> Restaurants.calculateMode(NINE, null, now));
        assertThrows(IllegalArgumentException.class, () -> Restaurants.calculateMode(NINE, NINE, null));
    }

    @Test
    void coordinatesAreStoredWhenBothAreValid() {
        Restaurants r = new Restaurants(1, "N", "L", "C", 32.2, 35.2, NINE, TWENTY_TWO, "Active", "Open");

        assertEquals(32.2, r.getLatitude());
        assertEquals(35.2, r.getLongitude());
        assertEquals(null, new Restaurants(1, "N", "L", "C", NINE, TWENTY_TWO, "Active", "Open").getLatitude());
    }

    @Test
    void coordinatesMustBeProvidedTogetherAndInRange() {
        assertThrows(IllegalArgumentException.class, () -> coords(32.0, null));
        assertThrows(IllegalArgumentException.class, () -> coords(null, 35.0));
        assertThrows(IllegalArgumentException.class, () -> coords(90.5, 35.0));
        assertThrows(IllegalArgumentException.class, () -> coords(-90.5, 35.0));
        assertThrows(IllegalArgumentException.class, () -> coords(Double.NaN, 35.0));
        assertThrows(IllegalArgumentException.class, () -> coords(Double.POSITIVE_INFINITY, 35.0));
        assertThrows(IllegalArgumentException.class, () -> coords(32.0, 180.5));
        assertThrows(IllegalArgumentException.class, () -> coords(32.0, -180.5));
        assertThrows(IllegalArgumentException.class, () -> coords(32.0, Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> coords(32.0, Double.NEGATIVE_INFINITY));
    }

    private static Restaurants coords(Double lat, Double lng) {
        return new Restaurants(1, "N", "L", "C", lat, lng, NINE, TWENTY_TWO, "Active", "Open");
    }
}
