package com.mycompany.FoodDeliveryDashboard.infrastructure.maps;

import com.mycompany.FoodDeliveryDashboard.application.dto.RestaurantsDTO;
import com.mycompany.FoodDeliveryDashboard.domain.entities.Restaurants;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.OrderException;
import com.mycompany.FoodDeliveryDashboard.infrastructure.maps.NominatimGeocodingService.GeocodedPoint;
import com.mycompany.FoodDeliveryDashboard.testsupport.FakeHttp;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link SerpApiDistanceService}: delivery cost based on driving distance
 * (US4.2) and delivery-zone policy (US2.3 - delivery point must be in the restaurant's city).
 * The geocoder is mocked with Mockito and the SerpApi web service is replaced by {@link FakeHttp}.
 */
class SerpApiDistanceServiceTest {

    private NominatimGeocodingService geocoder;
    private SerpApiDistanceService service;

    @BeforeEach
    void setUp() {
        geocoder = mock(NominatimGeocodingService.class);
        service = new SerpApiDistanceService("test-key", geocoder);
    }

    private static RestaurantsDTO restaurant(String status, String mode, Double lat, Double lng, String city) {
        return new RestaurantsDTO(new Restaurants(3, "Pizza", "Rafidia", city, lat, lng,
                LocalTime.MIDNIGHT, LocalTime.of(23, 59), status, mode));
    }

    private static RestaurantsDTO openRestaurant(String city) {
        return restaurant("Active", "Open", 32.22, 35.25, city);
    }

    private void givenDestination(String city) {
        GeocodedPoint point = mock(GeocodedPoint.class);
        when(point.getCity()).thenReturn(city);
        when(point.getLatitude()).thenReturn(32.23);
        when(point.getLongitude()).thenReturn(35.27);
        when(point.getDisplayName()).thenReturn(city + " street");
        when(geocoder.resolve("Customer street")).thenReturn(point);
    }

    private static String route(long meters) {
        return "{\"search_metadata\":{\"status\":\"Success\"},\"directions\":["
                + "\"skip\",{\"travel_mode\":\"Walking\",\"distance\":100},"
                + "{\"travel_mode\":\"Driving\",\"distance\":null},"
                + "{\"travel_mode\":\"Driving\",\"distance\":" + meters + "}]}";
    }

    @Test
    void feeIsTwoShekelsPerKilometre() {
        givenDestination("Nablus");
        FakeHttp.respond(url -> FakeHttp.ok(route(7400)));

        DeliveryQuote quote = service.calculateQuote(openRestaurant("Nablus"), " Customer street ");

        assertEquals(new BigDecimal("14.80"), quote.getDeliveryFee());
        assertEquals(7400, quote.getDistanceMeters());
        assertEquals(7.4, quote.getDistanceKm());
        assertEquals(3, quote.getRestaurantId());
        assertEquals("Customer street", quote.getDeliveryAddress());
        assertEquals("Nablus", quote.getRestaurantCity());
        assertEquals("Nablus", quote.getCustomerCity());
        assertTrue(FakeHttp.requests().get(0).contains("api_key=test-key"));
    }

    @Test
    void feeBelowMinimumIsRejected() {
        givenDestination("Nablus");
        FakeHttp.respond(url -> FakeHttp.ok(route(3000)));

        OrderException ex = assertThrows(OrderException.class,
                () -> service.calculateQuote(openRestaurant("Nablus"), "Customer street"));
        assertTrue(ex.getMessage().contains("below the minimum"));
    }

    @Test
    void addressOutsideRestaurantCityIsRejected() {
        givenDestination("Jenin");

        OrderException ex = assertThrows(OrderException.class,
                () -> service.calculateQuote(openRestaurant("Nablus"), "Customer street"));
        assertTrue(ex.getMessage().contains("Jenin"));
    }

    @Test
    void arabicAndEnglishCityNamesMatch() {
        String[][] pairs = {
            {"نابلس", "Nablus"}, {"Jenin", "جنين"}, {"Ramallah", "رام الله"}, {"Tulkarm", "طولكرم"},
            {"Qalqilya", "قلقيلية"}, {"Bethlehem", "بيت لحم"}, {"Hebron", "الخليل"}, {"Jericho", "أريحا"},
            {"Jerusalem", "القدس"}, {"Gaza", "غزة"}, {"Nablus City", "Nablus, Palestine"}, {"Salfit", "Salfit"}
        };
        FakeHttp.respond(url -> FakeHttp.ok(route(8000)));
        for (String[] pair : pairs) {
            givenDestination(pair[1]);
            assertEquals(new BigDecimal("16.00"),
                    service.calculateQuote(openRestaurant(pair[0]), "Customer street").getDeliveryFee(), pair[0]);
        }
    }

    @Test
    void restaurantMustBeValidActiveAndOpen() {
        assertThrows(OrderException.class, () -> service.calculateQuote(null, "Customer street"));
        assertThrows(OrderException.class, () -> service.calculateQuote(
                restaurant("Inactive", "Closed", 32.0, 35.0, "Nablus"), "Customer street"));
        assertThrows(OrderException.class, () -> service.calculateQuote(
                restaurant("Active", "Closed", 32.0, 35.0, "Nablus"), "Customer street"));
        assertThrows(OrderException.class, () -> service.calculateQuote(
                restaurant("Active", "Open", null, null, "Nablus"), "Customer street"));
        RestaurantsDTO noId = new RestaurantsDTO(new Restaurants(0, "P", "L", "Nablus", 32.0, 35.0,
                LocalTime.MIDNIGHT, LocalTime.NOON, "Active", "Open"));
        assertThrows(OrderException.class, () -> service.calculateQuote(noId, "Customer street"));
    }

    @Test
    void addressAndApiKeyAreRequired() {
        assertThrows(OrderException.class, () -> service.calculateQuote(openRestaurant("Nablus"), null));
        assertThrows(OrderException.class, () -> service.calculateQuote(openRestaurant("Nablus"), "ab"));

        SerpApiDistanceService noKey = new SerpApiDistanceService(null, geocoder);
        OrderException ex = assertThrows(OrderException.class,
                () -> noKey.calculateQuote(openRestaurant("Nablus"), "Customer street"));
        assertTrue(ex.getMessage().contains("SERPAPI_API_KEY"));
        assertThrows(IllegalArgumentException.class, () -> new SerpApiDistanceService("k", null));
    }

    @Test
    void defaultConstructorReadsKeyFromSystemProperty() {
        System.setProperty("SERPAPI_API_KEY", "from-property");
        try {
            SerpApiDistanceService fromProperty = new SerpApiDistanceService();
            assertThrows(OrderException.class, () -> fromProperty.calculateQuote(null, "x"));
        } finally {
            System.clearProperty("SERPAPI_API_KEY");
        }
        new SerpApiDistanceService();
    }

    @Test
    void serpApiErrorsAreReported() {
        givenDestination("Nablus");
        RestaurantsDTO r = openRestaurant("Nablus");

        FakeHttp.respond(url -> FakeHttp.status(401, "{\"error\":\"Invalid API key\"}"));
        assertTrue(message(r).contains("Invalid API key"));

        FakeHttp.respond(url -> FakeHttp.status(500, "{\"search_metadata\":{\"status\":\"Error\"}}"));
        assertTrue(message(r).contains("Search status: Error"));

        FakeHttp.respond(url -> FakeHttp.status(500, "{}"));
        assertTrue(message(r).contains("Check the API key"));

        FakeHttp.respond(url -> FakeHttp.status(500, null));
        assertTrue(message(r).contains("without a response body"));

        FakeHttp.respond(url -> FakeHttp.ok("{\"search_metadata\":{\"status\":\"Processing\"}}"));
        assertTrue(message(r).contains("could not calculate"));

        FakeHttp.respond(url -> FakeHttp.ok("{\"error\":\"No route\"}"));
        assertTrue(message(r).contains("No route"));

        FakeHttp.respond(url -> FakeHttp.ok("{\"directions\":[]}"));
        assertTrue(message(r).contains("did not return a driving route"));

        FakeHttp.respond(url -> FakeHttp.ok("{\"directions\":[{\"travel_mode\":\"Walking\",\"distance\":5}]}"));
        assertTrue(message(r).contains("no driving distance"));

        FakeHttp.respond(url -> FakeHttp.ok("[1,2]"));
        assertTrue(message(r).contains("invalid JSON"));

        FakeHttp.respond(url -> FakeHttp.ok("not json {"));
        assertTrue(message(r).contains("request failed"));
    }

    private String message(RestaurantsDTO restaurant) {
        return assertThrows(OrderException.class,
                () -> service.calculateQuote(restaurant, "Customer street")).getMessage();
    }
}
