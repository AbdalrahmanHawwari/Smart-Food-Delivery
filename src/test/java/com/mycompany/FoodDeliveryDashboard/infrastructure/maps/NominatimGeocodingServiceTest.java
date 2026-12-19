package com.mycompany.FoodDeliveryDashboard.infrastructure.maps;

import com.mycompany.FoodDeliveryDashboard.domain.exceptions.OrderException;
import com.mycompany.FoodDeliveryDashboard.infrastructure.maps.NominatimGeocodingService.GeocodedPoint;
import com.mycompany.FoodDeliveryDashboard.testsupport.FakeHttp;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link NominatimGeocodingService} (address / coordinates to city).
 * The OpenStreetMap web service is replaced by {@link FakeHttp}, so no internet is needed.
 * Each test uses a different address because the service caches results.
 */
class NominatimGeocodingServiceTest {

    private final NominatimGeocodingService service = new NominatimGeocodingService();

    private static final String SEARCH_RESULT = "[{\"lat\":\"32.22\",\"lon\":\"35.25\","
            + "\"display_name\":\"Rafidia, Nablus, Palestinian Territory\","
            + "\"address\":{\"city\":\"Nablus\",\"country_code\":\"ps\",\"country\":\"Palestine\"}}]";

    private static final String GEOCODE_JSON = "{\"features\":[{\"properties\":{\"geocoding\":"
            + "{\"city\":\"Nablus\",\"label\":\"Nablus, Palestine\"}}}]}";

    @Test
    void rejectsTooShortInput() {
        assertThrows(OrderException.class, () -> service.resolve(null));
        assertThrows(OrderException.class, () -> service.resolve("ab"));
    }

    @Test
    void searchesAddressAndPrefersPalestinianResult() {
        FakeHttp.respond(url -> FakeHttp.ok("[{\"lat\":\"1\",\"lon\":\"2\",\"display_name\":\"Elsewhere\","
                + "\"address\":{\"town\":\"Other\",\"country_code\":\"jo\"}},"
                + SEARCH_RESULT.substring(1)));

        GeocodedPoint point = service.resolve("Rafidia street one");

        assertEquals("Nablus", point.getCity());
        assertEquals(32.22, point.getLatitude());
        assertEquals(35.25, point.getLongitude());
        assertTrue(point.getDisplayName().contains("Rafidia"));
        assertTrue(FakeHttp.requests().get(0).contains("countrycodes=ps"));
        assertSame(point, service.resolve("Rafidia street one"), "second call must come from the cache");
    }

    @Test
    void triesOtherSearchVariationsAndFailsWithHelpfulMessage() {
        FakeHttp.respond(url -> url.contains("countrycodes") ? FakeHttp.ok("[]")
                : FakeHttp.ok("[{\"lat\":\"1\",\"lon\":\"2\",\"address\":{}}]"));

        OrderException ex = assertThrows(OrderException.class, () -> service.resolve("Unknown place xyz"));

        assertTrue(ex.getMessage().contains("could not be matched"));
        assertEquals(4, FakeHttp.requests().size());
    }

    @Test
    void addressAlreadyMentioningPalestineIsSearchedOnce() {
        FakeHttp.respond(url -> FakeHttp.ok("{\"not\":\"array\"}"));

        assertThrows(OrderException.class, () -> service.resolve("Jenin, Palestine"));
        assertEquals(2, FakeHttp.requests().size());
    }

    @Test
    void httpErrorIsWrapped() {
        FakeHttp.respond(url -> FakeHttp.status(503, "busy"));

        OrderException ex = assertThrows(OrderException.class, () -> service.resolve("Tulkarm centre"));
        assertTrue(ex.getMessage().contains("503"));
    }

    @Test
    void plainCoordinatesUseReverseGeocoding() {
        FakeHttp.respond(url -> FakeHttp.ok(GEOCODE_JSON));

        GeocodedPoint point = service.resolve("32.2211, 35.2544");

        assertEquals("Nablus", point.getCity());
        assertEquals(32.2211, point.getLatitude());
        assertTrue(FakeHttp.requests().get(0).contains("/reverse"));
    }

    @Test
    void googleMapsLinksAreUnderstood() {
        FakeHttp.respond(url -> FakeHttp.ok("{\"features\":{\"properties\":{\"geocoding\":"
                + "{\"type\":\"city\",\"name\":\"Jenin\"}}}}"));

        assertEquals("Jenin", service.resolve("https://www.google.com/maps/@32.4611,35.2961,15z").getCity());
        assertEquals("Jenin", service.resolve("https://www.google.com/maps/place/x/data=!3d32.4612!4d35.2962").getCity());
        assertEquals("Jenin", service.resolve("https://maps.google.com/?q=32.4613,35.2963").getCity());
    }

    @Test
    void googleMapsSearchLinksBecomeTextSearches() {
        FakeHttp.respond(url -> FakeHttp.ok(SEARCH_RESULT));

        assertEquals("Nablus", service.resolve("https://maps.google.com/?q=Rafidia+Hospital").getCity());
        assertEquals("Nablus", service.resolve("https://www.google.com/maps/place/An+Najah+University/").getCity());
        assertThrows(OrderException.class, () -> service.resolve("https://www.google.com/maps/dir/abc"));
    }

    @Test
    void reverseFallsBackToJsonV2Format() {
        FakeHttp.respond(url -> url.contains("geocodejson") ? FakeHttp.ok("{\"features\":[]}")
                : FakeHttp.ok("{\"display_name\":\"Hebron\",\"address\":{\"town\":\"Hebron\"}}"));

        assertEquals("Hebron", service.resolve("31.5326,35.0998").getCity());
    }

    @Test
    void reverseReportsErrorsAndMissingCity() {
        FakeHttp.respond(url -> url.contains("geocodejson") ? FakeHttp.ok("[]")
                : FakeHttp.ok("{\"error\":\"Unable to geocode\"}"));
        assertThrows(OrderException.class, () -> service.resolve("10.1, 10.1"));

        FakeHttp.respond(url -> url.contains("geocodejson") ? FakeHttp.ok("{\"features\":{\"properties\":{}}}")
                : FakeHttp.ok("{\"address\":{}}"));
        assertThrows(OrderException.class, () -> service.resolve("10.2, 10.2"));

        FakeHttp.respond(url -> url.contains("geocodejson") ? FakeHttp.ok("{\"features\":5}")
                : FakeHttp.ok("[1]"));
        assertThrows(OrderException.class, () -> service.resolve("10.3, 10.3"));

        FakeHttp.respond(url -> FakeHttp.status(500, null));
        assertThrows(OrderException.class, () -> service.resolve("10.4, 10.4"));
    }

    @Test
    void outOfRangeCoordinatesAreRejected() {
        assertThrows(OrderException.class, () -> service.resolve("95.0, 35.0"));
        assertThrows(OrderException.class, () -> service.resolve("32.0, 190.0"));
    }
}
