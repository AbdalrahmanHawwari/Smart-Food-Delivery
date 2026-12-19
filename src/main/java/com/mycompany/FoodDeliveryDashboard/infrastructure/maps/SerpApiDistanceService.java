package com.mycompany.FoodDeliveryDashboard.infrastructure.maps;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mycompany.FoodDeliveryDashboard.application.dto.RestaurantsDTO;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.OrderException;
import com.mycompany.FoodDeliveryDashboard.infrastructure.maps.NominatimGeocodingService.GeocodedPoint;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.Locale;

/**
 * Calculates real driving distance through SerpApi's Google Maps Directions engine.
 * Address/city lookup is handled separately by OpenStreetMap Nominatim.
 */
public final class SerpApiDistanceService {
    private static final String SERPAPI_DIRECTIONS_URL = "https://serpapi.com/search.json";
    private static final BigDecimal RATE_PER_KM = new BigDecimal("2.00");
    private static final BigDecimal MINIMUM_DELIVERY_FEE = new BigDecimal("10.00");

    private final String apiKey;
    private final NominatimGeocodingService geocoder;

    public SerpApiDistanceService() {
        this(readApiKey(), new NominatimGeocodingService());
    }

    private static String readApiKey() {
        String key = System.getProperty("SERPAPI_API_KEY");
        if (key == null || key.trim().isEmpty()) key = System.getenv("SERPAPI_API_KEY");
        return key;
    }

    public SerpApiDistanceService(String apiKey, NominatimGeocodingService geocoder) {
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        if (geocoder == null) throw new IllegalArgumentException("Geocoding service cannot be null.");
        this.geocoder = geocoder;
    }

    public DeliveryQuote calculateQuote(RestaurantsDTO restaurant, String customerAddress) {
        validateRestaurant(restaurant);
        if (customerAddress == null || customerAddress.trim().length() < 3) {
            throw new OrderException("Enter a complete delivery address or paste Google Maps coordinates.");
        }
        requireApiKey();

        if (restaurant.getLatitude() == null || restaurant.getLongitude() == null) {
            throw new OrderException("This restaurant has no precise map location saved. Ask the administrator to update its latitude and longitude first.");
        }
        // The restaurant already has administrator-verified coordinates and a
        // city stored in the database. Reverse-geocoding that point again can
        // incorrectly label a city neighbourhood as a separate settlement.
        // Resolve only the customer's point to its containing city.
        GeocodedPoint destination = geocoder.resolve(customerAddress.trim());

        if (!sameCity(restaurant.getCity(), destination.getCity())) {
            throw new OrderException("This delivery point was identified as '" + destination.getCity()
                    + "', while the selected restaurant belongs to '" + restaurant.getCity() + "'. "
                    + "Map address: " + destination.getDisplayName()
                    + ". Select a delivery point inside the restaurant's city.");
        }

        long distanceMeters = calculateDrivingDistanceMeters(
                restaurant.getLatitude(), restaurant.getLongitude(), destination);
        if (distanceMeters <= 0L) {
            throw new OrderException("SerpApi returned an invalid driving distance.");
        }

        BigDecimal fee = BigDecimal.valueOf(distanceMeters)
                .multiply(RATE_PER_KM)
                .divide(BigDecimal.valueOf(1000L), 8, RoundingMode.HALF_UP)
                .setScale(2, RoundingMode.HALF_UP);
        if (fee.compareTo(MINIMUM_DELIVERY_FEE) < 0) {
            throw new OrderException("Delivery fee is " + fee.toPlainString()
                    + " ILS, which is below the minimum 10.00 ILS. "
                    + "At 2 ILS per kilometre, the driving route must be about 5 km or more.");
        }

        return new DeliveryQuote(restaurant.getRestaurantsId(), customerAddress.trim(),
                restaurant.getCity(), destination.getCity(), distanceMeters, fee);
    }

    private void validateRestaurant(RestaurantsDTO restaurant) {
        if (restaurant == null) throw new OrderException("Restaurant was not found.");
        if (restaurant.getRestaurantsId() <= 0) throw new OrderException("Invalid restaurant ID.");
        if (!"active".equalsIgnoreCase(safe(restaurant.getRestaurantStatus()))) {
            throw new OrderException("This restaurant is currently inactive.");
        }
        if (!"open".equalsIgnoreCase(safe(restaurant.getRestaurantMode()))) {
            throw new OrderException("This restaurant is currently closed and cannot receive orders.");
        }
        if (safe(restaurant.getLocation()).isEmpty() || safe(restaurant.getCity()).isEmpty()) {
            throw new OrderException("The restaurant must have a valid address and city in the database.");
        }
        if (restaurant.getLatitude() == null || restaurant.getLongitude() == null) {
            throw new OrderException("The restaurant's exact map coordinates are missing. Update the restaurant first.");
        }
    }

    private long calculateDrivingDistanceMeters(
            double originLatitude, double originLongitude, GeocodedPoint destination) {
        HttpURLConnection connection = null;
        try {
            StringBuilder request = new StringBuilder(SERPAPI_DIRECTIONS_URL)
                    .append("?engine=google_maps_directions")
                    .append("&start_coords=").append(encode(String.format(Locale.US, "%.7f,%.7f",
                            originLatitude, originLongitude)))
                    .append("&end_coords=").append(encode(destination.getLatitude() + "," + destination.getLongitude()))
                    .append("&travel_mode=0")
                    .append("&distance_unit=0")
                    .append("&hl=en&gl=ps")
                    .append("&api_key=").append(encode(apiKey));

            connection = (HttpURLConnection) new URL(request.toString()).openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(25000);
            connection.setRequestProperty("Accept", "application/json");

            int statusCode = connection.getResponseCode();
            JsonObject response = readJson(connection, statusCode);
            if (statusCode < 200 || statusCode >= 300) {
                throw new OrderException("SerpApi returned HTTP " + statusCode + ": "
                        + errorMessage(response));
            }

            JsonObject metadata = response.has("search_metadata")
                    && response.get("search_metadata").isJsonObject()
                    ? response.getAsJsonObject("search_metadata") : null;
            String status = stringValue(metadata, "status");
            if (!status.isEmpty() && !"Success".equalsIgnoreCase(status)) {
                throw new OrderException("SerpApi could not calculate this route: " + errorMessage(response));
            }
            if (response.has("error") && !response.get("error").isJsonNull()) {
                throw new OrderException("SerpApi error: " + stringValue(response, "error"));
            }

            JsonArray directions = response.getAsJsonArray("directions");
            if (directions == null || directions.size() == 0) {
                throw new OrderException("Google Maps did not return a driving route between these locations.");
            }

            for (JsonElement element : directions) {
                if (!element.isJsonObject()) continue;
                JsonObject direction = element.getAsJsonObject();
                if (!"Driving".equalsIgnoreCase(stringValue(direction, "travel_mode"))) continue;
                JsonElement distance = direction.get("distance");
                if (distance == null || distance.isJsonNull()) continue;
                long meters = distance.getAsLong();
                if (meters > 0L) return meters;
            }
            throw new OrderException("SerpApi returned directions, but no driving distance was available.");
        } catch (OrderException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new OrderException("SerpApi driving-route request failed: " + ex.getMessage(), ex);
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private JsonObject readJson(HttpURLConnection connection, int statusCode) throws Exception {
        InputStream stream = statusCode >= 200 && statusCode < 300
                ? connection.getInputStream() : connection.getErrorStream();
        if (stream == null) throw new OrderException("SerpApi returned HTTP " + statusCode + " without a response body.");
        StringBuilder body = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) body.append(line);
        }
        JsonElement parsed = JsonParser.parseString(body.toString());
        if (!parsed.isJsonObject()) throw new OrderException("SerpApi returned an invalid JSON response.");
        return parsed.getAsJsonObject();
    }

    private String errorMessage(JsonObject response) {
        String error = stringValue(response, "error");
        if (!error.isEmpty()) return error;
        JsonObject metadata = response != null && response.has("search_metadata")
                && response.get("search_metadata").isJsonObject()
                ? response.getAsJsonObject("search_metadata") : null;
        String status = stringValue(metadata, "status");
        return status.isEmpty() ? "Check the API key, account quota and route inputs." : "Search status: " + status;
    }

    private boolean sameCity(String expected, String actual) {
        String left = canonicalCity(expected);
        String right = canonicalCity(actual);
        return !left.isEmpty() && left.equals(right);
    }

    /** Normalizes common Arabic/English variants of Palestinian city names. */
    private String canonicalCity(String value) {
        String city = normalize(value);
        city = city.replace("palestine", "").replace("فلسطين", "");
        city = city.replace("westbank", "");

        // City-name aliases commonly returned by Arabic/English map records.
        if (city.equals("نابلس") || city.equals("مدينتنابلس")
                || city.equals("بلديتنابلس") || city.equals("nablus")
                || city.equals("nabluscity") || city.equals("cityofnablus")
                || city.equals("nablusmunicipality")) {
            return "nablus";
        }
        if (city.equals("جنين") || city.equals("jenin") || city.equals("jencity")) return "jenin";
        if (city.equals("رامالله") || city.equals("ramallah") || city.equals("ramallahcity")) return "ramallah";
        if (city.equals("طولكرم") || city.equals("tulkarm")) return "tulkarm";
        if (city.equals("قلقيلية") || city.equals("qalqilya") || city.equals("qalqilyah")) return "qalqilya";
        if (city.equals("بيت لحم") || city.equals("بيتلحم") || city.equals("bethlehem")) return "bethlehem";
        if (city.equals("الخليل") || city.equals("hebron")) return "hebron";
        if (city.equals("اريحا") || city.equals("أريحا") || city.equals("jericho")) return "jericho";
        if (city.equals("القدس") || city.equals("jerusalem")) return "jerusalem";
        if (city.equals("غزة") || city.equals("gaza")) return "gaza";
        return city;
    }

    private String normalize(String value) {
        String text = Normalizer.normalize(safe(value), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
        return text.replaceAll("[^\\p{L}\\p{N}]", "");
    }

    private void requireApiKey() {
        if (apiKey.isEmpty()) {
            throw new OrderException("SerpApi key is missing. Set SERPAPI_API_KEY in Windows environment variables, "
                    + "then close and reopen NetBeans.");
        }
    }

    private String encode(String value) throws Exception {
        return URLEncoder.encode(value, "UTF-8");
    }

    private String stringValue(JsonObject object, String key) {
        if (object == null) return "";
        JsonElement element = object.get(key);
        return element == null || element.isJsonNull() ? "" : element.getAsString();
    }

    private String safe(String value) { return value == null ? "" : value.trim(); }
}
