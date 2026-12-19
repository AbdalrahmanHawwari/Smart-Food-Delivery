package com.mycompany.FoodDeliveryDashboard.infrastructure.maps;

import com.mycompany.FoodDeliveryDashboard.application.dto.RestaurantsDTO;
import com.mycompany.FoodDeliveryDashboard.domain.entities.Restaurants;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.OrderException;
import com.mycompany.FoodDeliveryDashboard.testsupport.FakeHttp;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link GoogleMapsDistanceService} (alternative delivery-cost calculator).
 * Google's web services are replaced by {@link FakeHttp}.
 */
class GoogleMapsDistanceServiceTest {

    private GoogleMapsDistanceService service;

    @BeforeEach
    void setUp() {
        System.setProperty("GOOGLE_MAPS_API_KEY", "test-key");
        service = new GoogleMapsDistanceService();
    }

    @AfterEach
    void tearDown() {
        System.clearProperty("GOOGLE_MAPS_API_KEY");
    }

    private static RestaurantsDTO restaurant(String status, String mode, int id) {
        return new RestaurantsDTO(new Restaurants(id, "Pizza", "Rafidia", "Nablus",
                LocalTime.MIDNIGHT, LocalTime.of(23, 59), status, mode));
    }

    private static String geocode(String city) {
        return "{\"status\":\"OK\",\"results\":[{\"geometry\":{\"location\":{\"lat\":32.2,\"lng\":35.2}},"
                + "\"address_components\":[{\"long_name\":\"Street\",\"types\":[\"route\"]},"
                + "{\"long_name\":\"" + city + "\",\"types\":[\"locality\",\"political\"]}]}]}";
    }

    private static FakeHttp.Response answer(String url, String city, String routes) {
        return url.contains("routes.googleapis") ? FakeHttp.ok(routes) : FakeHttp.ok(geocode(city));
    }

    @Test
    void feeIsTwoShekelsPerFiveKilometres() {
        FakeHttp.respond(url -> answer(url, "Nablus", "{\"routes\":[{\"distanceMeters\":30000}]}"));

        DeliveryQuote quote = service.calculateQuote(restaurant("Active", "Open", 1), "Rafidia hospital");

        assertEquals(new BigDecimal("12.00"), quote.getDeliveryFee());
        assertEquals("Nablus", quote.getCustomerCity());
    }

    @Test
    void shortRouteIsBelowMinimumFee() {
        FakeHttp.respond(url -> answer(url, "Nablus", "{\"routes\":[{\"distanceMeters\":5000}]}"));

        assertTrue(message(restaurant("Active", "Open", 1), "Old city centre").contains("below the minimum"));
    }

    @Test
    void coordinatesUseReverseGeocoding() {
        FakeHttp.respond(url -> answer(url, "Nablus", "{\"routes\":[{\"distanceMeters\":40000}]}"));

        DeliveryQuote quote = service.calculateQuote(restaurant("Active", "Open", 1), "32.2211, 35.2544");

        assertEquals(new BigDecimal("16.00"), quote.getDeliveryFee());
        assertTrue(FakeHttp.requests().stream().anyMatch(u -> u.contains("latlng=")));
    }

    @Test
    void deliveryOutsideRestaurantCityIsRejected() {
        FakeHttp.respond(url -> url.contains("Rafidia") || url.contains("Nablus")
                ? FakeHttp.ok(geocode("Nablus")) : FakeHttp.ok(geocode("Jenin")));

        assertTrue(message(restaurant("Active", "Open", 1), "Jenin camp area").contains("outside"));
    }

    @Test
    void restaurantResolvedToWrongCityIsRejected() {
        FakeHttp.respond(url -> FakeHttp.ok(geocode("Hebron")));

        assertTrue(message(restaurant("Active", "Open", 1), "Somewhere else").contains("does not match"));
    }

    @Test
    void restaurantAndInputValidation() {
        assertThrows(OrderException.class, () -> service.calculateQuote(null, "Some address"));
        assertTrue(message(restaurant("Active", "Open", 0), "Some address").contains("Invalid"));
        assertTrue(message(restaurant("Inactive", "Closed", 1), "Some address").contains("inactive"));
        assertTrue(message(restaurant("Active", "Closed", 1), "Some address").contains("closed"));
        assertTrue(message(restaurant("Active", "Open", 1), "abc").contains("complete delivery address"));
        assertTrue(message(restaurant("Active", "Open", 1), null).contains("complete delivery address"));

        System.clearProperty("GOOGLE_MAPS_API_KEY");
        GoogleMapsDistanceService noKey = new GoogleMapsDistanceService();
        assertThrows(OrderException.class, () -> noKey.calculateQuote(restaurant("Active", "Open", 1), "Address 1"));
    }

    @Test
    void googleErrorsAreReported() {
        RestaurantsDTO r = restaurant("Active", "Open", 1);

        FakeHttp.respond(url -> FakeHttp.ok("{\"status\":\"REQUEST_DENIED\",\"error_message\":\"Bad key\"}"));
        assertTrue(message(r, "Error address one").contains("Bad key"));

        FakeHttp.respond(url -> FakeHttp.ok("{\"status\":\"ZERO_RESULTS\"}"));
        assertTrue(message(r, "Error address two").contains("Status: ZERO_RESULTS"));

        FakeHttp.respond(url -> FakeHttp.ok("{\"status\":\"OK\",\"results\":[]}"));
        assertTrue(message(r, "Error address three").contains("no result"));

        FakeHttp.respond(url -> FakeHttp.ok("{\"status\":\"OK\",\"results\":[{\"geometry\":{\"location\":"
                + "{\"lat\":1,\"lng\":2}},\"address_components\":[{\"long_name\":\"x\"}]}]}"));
        assertTrue(message(r, "Error address four").contains("could not identify the city"));

        FakeHttp.respond(url -> FakeHttp.ok("{\"a\":"));
        assertTrue(message(r, "Error address five").contains("geocoding failed"));

        FakeHttp.respond(url -> FakeHttp.status(500, null));
        assertTrue(message(r, "Error address six").contains("HTTP 500"));

        FakeHttp.respond(url -> FakeHttp.ok("[]"));
        assertTrue(message(r, "Error address seven").contains("invalid response"));
    }

    @Test
    void reverseGeocodingErrorsAreReported() {
        RestaurantsDTO r = restaurant("Active", "Open", 1);

        FakeHttp.respond(url -> url.contains("latlng") ? FakeHttp.ok("{\"status\":\"INVALID\"}")
                : FakeHttp.ok(geocode("Nablus")));
        assertTrue(message(r, "31.1, 35.1").contains("could not resolve"));

        FakeHttp.respond(url -> url.contains("latlng") ? FakeHttp.ok("{\"status\":\"OK\",\"results\":[]}")
                : FakeHttp.ok(geocode("Nablus")));
        assertTrue(message(r, "31.2, 35.2").contains("no address"));

        FakeHttp.respond(url -> url.contains("latlng")
                ? FakeHttp.ok("{\"status\":\"OK\",\"results\":[{\"address_components\":[]}]}")
                : FakeHttp.ok(geocode("Nablus")));
        assertTrue(message(r, "31.3, 35.3").contains("could not identify the city"));

        FakeHttp.respond(url -> url.contains("latlng") ? FakeHttp.ok("{") : FakeHttp.ok(geocode("Nablus")));
        assertTrue(message(r, "31.4, 35.4").contains("reverse geocoding failed"));
    }

    @Test
    void routeErrorsAreReported() {
        RestaurantsDTO r = restaurant("Active", "Open", 1);

        FakeHttp.respond(url -> url.contains("routes.googleapis") ? FakeHttp.status(403, "{\"error\":1}")
                : FakeHttp.ok(geocode("Nablus")));
        assertTrue(message(r, "Route address one").contains("rejected"));

        FakeHttp.respond(url -> answer(url, "Nablus", "{\"routes\":[]}"));
        assertTrue(message(r, "Route address two").contains("could not find a driving route"));

        FakeHttp.respond(url -> answer(url, "Nablus", "{\"routes\":[{}]}"));
        assertTrue(message(r, "Route address three").contains("did not return the route distance"));

        FakeHttp.respond(url -> answer(url, "Nablus", "{\"routes\":[{\"distanceMeters\":0}]}"));
        assertTrue(message(r, "Route address four").contains("invalid route distance"));

        FakeHttp.respond(url -> answer(url, "Nablus", "{\"routes\":[{\"distanceMeters\":\"x\"}]}"));
        assertTrue(message(r, "Route address five").contains("Routes API failed"));
    }

    private String message(RestaurantsDTO restaurant, String address) {
        return assertThrows(OrderException.class, () -> service.calculateQuote(restaurant, address)).getMessage();
    }
}
