package com.mycompany.FoodDeliveryDashboard.infrastructure.maps;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.OrderException;
import com.mycompany.FoodDeliveryDashboard.application.dto.RestaurantsDTO;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Uses Google Geocoding API to resolve locations/cities and Routes API to compute
 * real driving distance. API key is read from GOOGLE_MAPS_API_KEY or JVM property.
 */
public final class GoogleMapsDistanceService {
    private static final String GEOCODING_URL =
            "https://maps.googleapis.com/maps/api/geocode/json";
    private static final String ROUTES_URL =
            "https://routes.googleapis.com/directions/v2:computeRoutes";
    private static final BigDecimal RATE_PER_FIVE_KM = new BigDecimal("2.00");
    private static final BigDecimal MINIMUM_DELIVERY_FEE = new BigDecimal("10.00");
    private static final Pattern COORDINATE_PATTERN = Pattern.compile(
            "(-?\\d{1,2}(?:\\.\\d+)?)\\s*,\\s*(-?\\d{1,3}(?:\\.\\d+)?)");

    private final String apiKey;
    private final Map<String, GeocodedLocation> geocodeCache =
            new ConcurrentHashMap<String, GeocodedLocation>();

    public GoogleMapsDistanceService() {
        String value = System.getProperty("GOOGLE_MAPS_API_KEY");
        if (value == null || value.trim().isEmpty()) {
            value = System.getenv("GOOGLE_MAPS_API_KEY");
        }
        this.apiKey = value == null ? "" : value.trim();
    }

    public DeliveryQuote calculateQuote(RestaurantsDTO restaurant, String customerAddress) {
        if (restaurant == null) throw new OrderException("Restaurant was not found.");
        if (restaurant.getRestaurantsId() <= 0) throw new OrderException("Invalid restaurant ID.");
        if (!"active".equalsIgnoreCase(safe(restaurant.getRestaurantStatus()))) {
            throw new OrderException("This restaurant is currently inactive.");
        }
        if (!"open".equalsIgnoreCase(safe(restaurant.getRestaurantMode()))) {
            throw new OrderException("This restaurant is currently closed and cannot receive orders.");
        }
        if (customerAddress == null || customerAddress.trim().length() < 5) {
            throw new OrderException("Enter a complete delivery address or paste Google Maps coordinates.");
        }
        requireApiKey();

        String restaurantAddress = safe(restaurant.getLocation()) + ", "
                + safe(restaurant.getCity());
        GeocodedLocation origin = geocode(restaurantAddress);
        GeocodedLocation destination = geocode(customerAddress.trim());

        if (!sameCity(restaurant.getCity(), origin.city)) {
            throw new OrderException("Google Maps resolved the restaurant location to '"
                    + origin.city + "', which does not match the restaurant city '"
                    + restaurant.getCity() + "'. Update the restaurant location/city first.");
        }
        if (!sameCity(restaurant.getCity(), destination.city)) {
            throw new OrderException("This order is outside the restaurant's city. "
                    + "Restaurant city: " + restaurant.getCity()
                    + "; delivery city detected by Google Maps: " + destination.city + ".");
        }

        long distanceMeters = computeDrivingDistanceMeters(origin, destination);
        if (distanceMeters <= 0L) throw new OrderException("Google Maps returned an invalid route distance.");

        // 2 ILS per 5 km, calculated proportionally. Test the minimum BEFORE rounding.
        BigDecimal unroundedFee = BigDecimal.valueOf(distanceMeters)
                .multiply(RATE_PER_FIVE_KM)
                .divide(BigDecimal.valueOf(5000L), 6, RoundingMode.HALF_UP);
        if (unroundedFee.compareTo(MINIMUM_DELIVERY_FEE) < 0) {
            BigDecimal shownFee = unroundedFee.setScale(2, RoundingMode.HALF_UP);
            throw new OrderException("Delivery fee is " + shownFee.toPlainString()
                    + " ILS, which is below the minimum 10.00 ILS. "
                    + "At 2 ILS per 5 km, the route must be at least 25 km.");
        }

        BigDecimal fee = unroundedFee.setScale(2, RoundingMode.HALF_UP);
        return new DeliveryQuote(
                restaurant.getRestaurantsId(), customerAddress.trim(),
                origin.city, destination.city, distanceMeters, fee);
    }

    private GeocodedLocation geocode(String address) {
        String cacheKey = address.trim().toLowerCase(Locale.ROOT);
        GeocodedLocation cached = geocodeCache.get(cacheKey);
        if (cached != null) return cached;

        Matcher coordinateMatcher = COORDINATE_PATTERN.matcher(address);
        if (coordinateMatcher.find()) {
            double lat = Double.parseDouble(coordinateMatcher.group(1));
            double lng = Double.parseDouble(coordinateMatcher.group(2));
            if (lat >= -90 && lat <= 90 && lng >= -180 && lng <= 180) {
                GeocodedLocation result = reverseGeocode(lat, lng);
                geocodeCache.put(cacheKey, result);
                return result;
            }
        }

        try {
            String query = GEOCODING_URL + "?address="
                    + URLEncoder.encode(address + ", Palestine", "UTF-8")
                    + "&region=ps&language=en&key="
                    + URLEncoder.encode(apiKey, "UTF-8");
            JsonObject response = getJson(query);
            String status = stringValue(response, "status");
            if (!"OK".equalsIgnoreCase(status)) {
                throw new OrderException("Google Maps could not find this location. "
                        + googleError(response, status));
            }
            JsonArray results = response.getAsJsonArray("results");
            if (results == null || results.size() == 0) {
                throw new OrderException("Google Maps returned no result for: " + address);
            }
            JsonObject first = results.get(0).getAsJsonObject();
            JsonObject location = first.getAsJsonObject("geometry").getAsJsonObject("location");
            double lat = location.get("lat").getAsDouble();
            double lng = location.get("lng").getAsDouble();
            String city = extractCity(first.getAsJsonArray("address_components"));
            if (city.isEmpty()) {
                throw new OrderException("Google Maps could not identify the city for: " + address
                        + ". Include the city in the address.");
            }
            GeocodedLocation result = new GeocodedLocation(lat, lng, city);
            geocodeCache.put(cacheKey, result);
            return result;
        } catch (OrderException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new OrderException("Google Maps geocoding failed: " + ex.getMessage(), ex);
        }
    }

    private GeocodedLocation reverseGeocode(double lat, double lng) {
        try {
            String query = GEOCODING_URL + "?latlng=" + lat + "," + lng
                    + "&language=en&key=" + URLEncoder.encode(apiKey, "UTF-8");
            JsonObject response = getJson(query);
            String status = stringValue(response, "status");
            if (!"OK".equalsIgnoreCase(status)) {
                throw new OrderException("Google Maps could not resolve the selected coordinates. "
                        + googleError(response, status));
            }
            JsonArray results = response.getAsJsonArray("results");
            if (results == null || results.size() == 0) {
                throw new OrderException("Google Maps returned no address for these coordinates.");
            }
            String city = extractCity(results.get(0).getAsJsonObject()
                    .getAsJsonArray("address_components"));
            if (city.isEmpty()) throw new OrderException("Google Maps could not identify the city at these coordinates.");
            return new GeocodedLocation(lat, lng, city);
        } catch (OrderException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new OrderException("Google Maps reverse geocoding failed: " + ex.getMessage(), ex);
        }
    }

    private long computeDrivingDistanceMeters(GeocodedLocation origin,
                                              GeocodedLocation destination) {
        HttpURLConnection connection = null;
        try {
            URL url = new URL(ROUTES_URL);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(20000);
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            connection.setRequestProperty("X-Goog-Api-Key", apiKey);
            connection.setRequestProperty("X-Goog-FieldMask", "routes.distanceMeters,routes.duration");

            JsonObject body = new JsonObject();
            body.add("origin", latLngWaypoint(origin));
            body.add("destination", latLngWaypoint(destination));
            body.addProperty("travelMode", "DRIVE");
            body.addProperty("routingPreference", "TRAFFIC_UNAWARE");
            body.addProperty("units", "METRIC");

            byte[] bytes = body.toString().getBytes(StandardCharsets.UTF_8);
            try (OutputStream output = connection.getOutputStream()) {
                output.write(bytes);
            }
            int responseCode = connection.getResponseCode();
            JsonObject response = readConnectionJson(connection, responseCode);
            if (responseCode < 200 || responseCode >= 300) {
                throw new OrderException("Google Routes API rejected the request: "
                        + response.toString());
            }
            JsonArray routes = response.getAsJsonArray("routes");
            if (routes == null || routes.size() == 0) {
                throw new OrderException("Google Maps could not find a driving route between the two locations.");
            }
            JsonElement distance = routes.get(0).getAsJsonObject().get("distanceMeters");
            if (distance == null || distance.isJsonNull()) {
                throw new OrderException("Google Maps did not return the route distance.");
            }
            return distance.getAsLong();
        } catch (OrderException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new OrderException("Google Routes API failed: " + ex.getMessage(), ex);
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private JsonObject latLngWaypoint(GeocodedLocation location) {
        JsonObject latLng = new JsonObject();
        latLng.addProperty("latitude", location.latitude);
        latLng.addProperty("longitude", location.longitude);
        JsonObject locationObject = new JsonObject();
        locationObject.add("latLng", latLng);
        JsonObject waypoint = new JsonObject();
        waypoint.add("location", locationObject);
        return waypoint;
    }

    private JsonObject getJson(String address) throws Exception {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(address).openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(12000);
            connection.setReadTimeout(15000);
            return readConnectionJson(connection, connection.getResponseCode());
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private JsonObject readConnectionJson(HttpURLConnection connection, int responseCode) throws Exception {
        InputStream input = responseCode >= 200 && responseCode < 300
                ? connection.getInputStream() : connection.getErrorStream();
        if (input == null) throw new OrderException("Google Maps returned HTTP " + responseCode + ".");
        StringBuilder text = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) text.append(line);
        }
        JsonElement parsed = JsonParser.parseString(text.toString());
        if (!parsed.isJsonObject()) throw new OrderException("Google Maps returned an invalid response.");
        return parsed.getAsJsonObject();
    }

    private String extractCity(JsonArray components) {
        if (components == null) return "";
        String[] preferredTypes = {
            "locality", "postal_town", "administrative_area_level_2",
            "administrative_area_level_3", "sublocality_level_1"
        };
        for (String preferred : preferredTypes) {
            for (JsonElement componentElement : components) {
                JsonObject component = componentElement.getAsJsonObject();
                JsonArray types = component.getAsJsonArray("types");
                if (types == null) continue;
                for (JsonElement type : types) {
                    if (preferred.equals(type.getAsString())) {
                        return stringValue(component, "long_name");
                    }
                }
            }
        }
        return "";
    }

    private boolean sameCity(String expected, String actual) {
        String left = normalize(expected);
        String right = normalize(actual);
        return !left.isEmpty() && !right.isEmpty()
                && (left.equals(right) || left.contains(right) || right.contains(left));
    }

    private String normalize(String value) {
        String text = Normalizer.normalize(safe(value), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
        return text.replaceAll("[^\\p{L}\\p{N}]", "");
    }

    private void requireApiKey() {
        if (apiKey.isEmpty()) {
            throw new OrderException("Google Maps API key is missing. Set GOOGLE_MAPS_API_KEY "
                    + "as a Windows environment variable or JVM system property.");
        }
    }

    private String googleError(JsonObject response, String status) {
        String message = stringValue(response, "error_message");
        return message.isEmpty() ? "Status: " + status : message;
    }

    private String stringValue(JsonObject object, String key) {
        JsonElement element = object == null ? null : object.get(key);
        return element == null || element.isJsonNull() ? "" : element.getAsString();
    }

    private String safe(String value) { return value == null ? "" : value.trim(); }

    private static final class GeocodedLocation {
        private final double latitude;
        private final double longitude;
        private final String city;
        private GeocodedLocation(double latitude, double longitude, String city) {
            this.latitude = latitude;
            this.longitude = longitude;
            this.city = city;
        }
    }
}
