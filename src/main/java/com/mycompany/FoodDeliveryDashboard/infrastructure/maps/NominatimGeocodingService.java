package com.mycompany.FoodDeliveryDashboard.infrastructure.maps;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.OrderException;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Forward/reverse geocoding for delivery city validation.
 * Uses public OpenStreetMap Nominatim. It first tries the Palestinian country
 * filter, then retries without that hard filter because some OSM records in
 * the region may not be assigned the expected country boundary code. The
 * restaurant-city comparison in SerpApiDistanceService remains mandatory.
 *
 * Requests are cached and throttled to at most one per second per JVM.
 */
public final class NominatimGeocodingService {
    private static final String SEARCH_URL = "https://nominatim.openstreetmap.org/search";
    private static final String REVERSE_URL = "https://nominatim.openstreetmap.org/reverse";
    private static final String USER_AGENT =
            "FoodDeliveryDashboard/1.1 (Java Swing food-delivery course project)";
    private static final long MIN_REQUEST_INTERVAL_MS = 1100L;
    private static final Object REQUEST_LOCK = new Object();
    private static long lastRequestAt;

    private static final Pattern COORDINATE_PAIR = Pattern.compile(
            "(-?\\d{1,3}(?:\\.\\d+)?)\\s*[,;]\\s*(-?\\d{1,3}(?:\\.\\d+)?)");
    private static final Pattern GOOGLE_MAPS_AT = Pattern.compile(
            "@(-?\\d{1,3}(?:\\.\\d+)?),\\s*(-?\\d{1,3}(?:\\.\\d+)?)");
    private static final Pattern GOOGLE_MAPS_BANG = Pattern.compile(
            "!3d(-?\\d{1,3}(?:\\.\\d+)?)!4d(-?\\d{1,3}(?:\\.\\d+)?)");
    private static final Pattern GOOGLE_MAPS_QUERY = Pattern.compile(
            "(?i)[?&](?:q|query|ll|center|destination)=([^&]+)");

    private static final Map<String, GeocodedPoint> CACHE =
            new ConcurrentHashMap<String, GeocodedPoint>();

    public GeocodedPoint resolve(String input) {
        if (input == null || input.trim().length() < 3) {
            throw new OrderException(
                    "Enter a full delivery address, Google Maps link, or latitude,longitude coordinates.");
        }

        String value = input.trim();
        String cacheKey = normalize(value);
        GeocodedPoint cached = CACHE.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        CoordinatePair coordinates = extractCoordinates(value);
        GeocodedPoint resolved;
        if (coordinates != null) {
            double latitude = parseCoordinate(coordinates.latitude, -90.0, 90.0, "latitude");
            double longitude = parseCoordinate(coordinates.longitude, -180.0, 180.0, "longitude");
            resolved = reverse(latitude, longitude);
        } else {
            String searchText = extractSearchText(value);
            resolved = search(searchText);
        }

        CACHE.put(cacheKey, resolved);
        return resolved;
    }

    /**
     * Handles plain coordinates and common Google Maps URL forms:
     * @lat,lon, !3dlat!4dlon, and ?q=lat,lon / ?query=lat,lon.
     */
    private CoordinatePair extractCoordinates(String input) {
        String decoded = decodeLeniently(input);

        Matcher matcher = GOOGLE_MAPS_AT.matcher(decoded);
        if (matcher.find()) {
            return new CoordinatePair(matcher.group(1), matcher.group(2));
        }

        matcher = GOOGLE_MAPS_BANG.matcher(decoded);
        if (matcher.find()) {
            return new CoordinatePair(matcher.group(1), matcher.group(2));
        }

        matcher = GOOGLE_MAPS_QUERY.matcher(decoded);
        if (matcher.find()) {
            Matcher pair = COORDINATE_PAIR.matcher(matcher.group(1));
            if (pair.find()) {
                return new CoordinatePair(pair.group(1), pair.group(2));
            }
        }

        String trimmed = decoded.trim();
        matcher = COORDINATE_PAIR.matcher(trimmed);
        if (matcher.matches()) {
            return new CoordinatePair(matcher.group(1), matcher.group(2));
        }
        return null;
    }

    /** Extracts a readable query when the user pastes a Google Maps search URL. */
    private String extractSearchText(String input) {
        String decoded = decodeLeniently(input).trim();
        if (!decoded.contains("google.") && !decoded.contains("maps.app.goo.gl")) {
            return input.trim();
        }

        Matcher matcher = GOOGLE_MAPS_QUERY.matcher(decoded);
        if (matcher.find()) {
            String query = matcher.group(1).replace('+', ' ').trim();
            if (!query.isEmpty()) {
                return query;
            }
        }

        // Google Maps /place/<name>/ URLs can be used as search text.
        int placeIndex = decoded.toLowerCase(Locale.ROOT).indexOf("/place/");
        if (placeIndex >= 0) {
            String remainder = decoded.substring(placeIndex + 7);
            int slash = remainder.indexOf('/');
            if (slash >= 0) remainder = remainder.substring(0, slash);
            remainder = remainder.replace('+', ' ').replace("%20", " " ).trim();
            if (!remainder.isEmpty()) return remainder;
        }

        throw new OrderException(
                "The Google Maps link does not contain readable coordinates or a place name. "
                + "Open the pin in Google Maps and copy its latitude,longitude coordinates or full address.");
    }

    private GeocodedPoint search(String address) {
        try {
            String palestineQuery = appendPalestineWhenMissing(address);
            List<String> urls = new ArrayList<String>();

            // First try the strict Palestinian country filter.
            urls.add(buildSearchUrl(palestineQuery, true));
            if (!normalize(address).equals(normalize(palestineQuery))) {
                urls.add(buildSearchUrl(address, true));
            }

            // Fallback: no country filter. The selected result must still
            // match the restaurant's stored city later in SerpApiDistanceService.
            urls.add(buildSearchUrl(palestineQuery, false));
            if (!normalize(address).equals(normalize(palestineQuery))) {
                urls.add(buildSearchUrl(address, false));
            }

            String lastResponse = "";
            for (String requestUrl : urls) {
                JsonElement root = requestJson(requestUrl);
                if (!root.isJsonArray()) {
                    lastResponse = "OpenStreetMap returned an unexpected address-search response.";
                    continue;
                }

                JsonArray results = root.getAsJsonArray();
                GeocodedPoint best = chooseBestResult(results);
                if (best != null) {
                    return best;
                }
                lastResponse = results.size() == 0
                        ? "No matching place was returned for this search variation."
                        : "A place was found, but its city was missing from the returned address.";
            }

            throw new OrderException(
                    "The address could not be matched by the map data service. "
                    + "Enter the neighborhood and city (for example: Rafidia, Nablus), "
                    + "or paste the exact latitude,longitude coordinates from Google Maps. "
                    + lastResponse);
        } catch (OrderException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new OrderException("Address lookup failed: " + ex.getMessage(), ex);
        }
    }

    private String buildSearchUrl(String query, boolean restrictToPalestine) throws Exception {
        StringBuilder url = new StringBuilder(SEARCH_URL)
                .append("?format=jsonv2&addressdetails=1&limit=5&accept-language=en&q=")
                .append(encode(query));
        if (restrictToPalestine) {
            url.append("&countrycodes=ps");
        }
        return url.toString();
    }

    private GeocodedPoint chooseBestResult(JsonArray results) {
        GeocodedPoint best = null;
        int bestScore = Integer.MIN_VALUE;

        for (JsonElement element : results) {
            if (element == null || !element.isJsonObject()) continue;
            JsonObject result = element.getAsJsonObject();
            JsonObject address = result.has("address") && result.get("address").isJsonObject()
                    ? result.getAsJsonObject("address") : null;
            String city = extractCity(address);
            if (city.isEmpty() || !result.has("lat") || !result.has("lon")) continue;

            int score = 10;
            String countryCode = stringValue(address, "country_code");
            String country = stringValue(address, "country");
            String displayName = stringValue(result, "display_name");
            if ("ps".equalsIgnoreCase(countryCode)) score += 100;
            if (containsPalestine(country) || containsPalestine(displayName)) score += 80;

            if (score > bestScore) {
                bestScore = score;
                try {
                    best = new GeocodedPoint(
                            result.get("lat").getAsDouble(),
                            result.get("lon").getAsDouble(),
                            city,
                            displayName);
                } catch (RuntimeException ignored) {
                    best = null;
                }
            }
        }
        return best;
    }

    private boolean containsPalestine(String value) {
        String normalized = normalize(value);
        return normalized.contains("palestine")
                || normalized.contains("palestinianterritory")
                || normalized.contains("stateofpalestine")
                || normalized.contains("فلسطين");
    }

    private GeocodedPoint reverse(double latitude, double longitude) {
        try {
            // Ask Nominatim for city-level information. At zoom=18 it can
            // return a neighbourhood/suburb (for example Rafidia) instead of
            // the containing city (Nablus), which caused false rejections.
            String geocodeJsonUrl = REVERSE_URL
                    + "?format=geocodejson&addressdetails=1&zoom=10&accept-language=en"
                    + "&lat=" + latitude + "&lon=" + longitude;

            JsonElement root = requestJson(geocodeJsonUrl);
            GeocodedPoint point = parseGeocodeJsonPoint(root, latitude, longitude);
            if (point != null && !point.getCity().isEmpty()) {
                return point;
            }

            // Compatibility fallback for incomplete GeocodeJSON records.
            String jsonV2Url = REVERSE_URL
                    + "?format=jsonv2&addressdetails=1&zoom=10&accept-language=en"
                    + "&lat=" + latitude + "&lon=" + longitude;
            JsonElement fallbackRoot = requestJson(jsonV2Url);
            if (!fallbackRoot.isJsonObject()) {
                throw new OrderException("OpenStreetMap returned an unexpected reverse-geocoding response.");
            }

            JsonObject result = fallbackRoot.getAsJsonObject();
            if (result.has("error")) {
                throw new OrderException("Could not identify an address at these coordinates: "
                        + stringValue(result, "error"));
            }
            JsonObject address = result.has("address") && result.get("address").isJsonObject()
                    ? result.getAsJsonObject("address") : null;
            String city = extractCity(address);
            if (city.isEmpty()) {
                throw new OrderException(
                        "The coordinates were found, but the city could not be identified. "
                        + "Try selecting a point closer to a named street or landmark.");
            }
            return new GeocodedPoint(latitude, longitude, city,
                    stringValue(result, "display_name"));
        } catch (OrderException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new OrderException("Reverse address lookup failed: " + ex.getMessage(), ex);
        }
    }

    /** Reads the stable address levels provided by Nominatim's GeocodeJSON format. */
    private GeocodedPoint parseGeocodeJsonPoint(
            JsonElement root, double latitude, double longitude) {
        if (root == null || !root.isJsonObject()) return null;
        JsonObject collection = root.getAsJsonObject();
        if (!collection.has("features") || collection.get("features").isJsonNull()) return null;

        // Nominatim's reverse GeocodeJSON example uses a single Feature object,
        // while some GeoJSON-compatible responses expose a Feature array.
        JsonElement featuresElement = collection.get("features");
        JsonObject feature;
        if (featuresElement.isJsonObject()) {
            feature = featuresElement.getAsJsonObject();
        } else if (featuresElement.isJsonArray()) {
            JsonArray features = featuresElement.getAsJsonArray();
            if (features.size() == 0 || !features.get(0).isJsonObject()) return null;
            feature = features.get(0).getAsJsonObject();
        } else {
            return null;
        }
        if (!feature.has("properties") || !feature.get("properties").isJsonObject()) return null;
        JsonObject properties = feature.getAsJsonObject("properties");
        if (!properties.has("geocoding") || !properties.get("geocoding").isJsonObject()) return null;

        JsonObject geocoding = properties.getAsJsonObject("geocoding");
        String city = firstNonEmpty(geocoding,
                "city", "locality", "district", "county");
        if (city.isEmpty() && "city".equalsIgnoreCase(stringValue(geocoding, "type"))) {
            city = stringValue(geocoding, "name");
        }
        if (city.isEmpty()) return null;

        String label = stringValue(geocoding, "label");
        return new GeocodedPoint(latitude, longitude, city, label);
    }

    private String firstNonEmpty(JsonObject object, String... keys) {
        for (String key : keys) {
            String value = stringValue(object, key);
            if (!value.isEmpty()) return value;
        }
        return "";
    }

    private JsonElement requestJson(String requestUrl) throws Exception {
        throttle();
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(requestUrl).openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(20000);
            connection.setRequestProperty("User-Agent", USER_AGENT);
            connection.setRequestProperty("Accept-Language", "en");

            int code = connection.getResponseCode();
            InputStream stream = code >= 200 && code < 300
                    ? connection.getInputStream() : connection.getErrorStream();
            String body = readAll(stream);
            if (code < 200 || code >= 300) {
                throw new OrderException("Address lookup service returned HTTP " + code + ". " + body);
            }
            return JsonParser.parseString(body);
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static void throttle() throws InterruptedException {
        synchronized (REQUEST_LOCK) {
            long now = System.currentTimeMillis();
            long wait = MIN_REQUEST_INTERVAL_MS - (now - lastRequestAt);
            if (wait > 0L) Thread.sleep(wait);
            lastRequestAt = System.currentTimeMillis();
        }
    }

    private String extractCity(JsonObject address) {
        if (address == null) return "";
        // City-level/admin fields first. Suburb and neighbourhood fields are
        // deliberately last because they are not necessarily separate cities.
        String[] keys = {
            "city", "town", "municipality", "city_district",
            "county", "state_district", "district",
            "village", "suburb", "locality", "neighbourhood"
        };
        for (String key : keys) {
            String value = stringValue(address, key);
            if (!value.isEmpty()) return value;
        }
        return "";
    }

    private double parseCoordinate(String text, double min, double max, String name) {
        double value;
        try {
            value = Double.parseDouble(text);
        } catch (NumberFormatException ex) {
            throw new OrderException("Invalid " + name + " coordinate.");
        }
        if (Double.isNaN(value) || Double.isInfinite(value) || value < min || value > max) {
            throw new OrderException("The " + name + " coordinate is outside its valid range.");
        }
        return value;
    }

    private String appendPalestineWhenMissing(String address) {
        String normalized = normalize(address);
        if (normalized.contains("palestine") || normalized.contains("فلسطين")
                || normalized.contains("westbank") || normalized.contains("غزة")) {
            return address;
        }
        return address + ", Palestine";
    }

    private String decodeLeniently(String value) {
        try {
            return URLDecoder.decode(value, "UTF-8");
        } catch (Exception ex) {
            return value;
        }
    }

    private String encode(String value) throws Exception {
        return URLEncoder.encode(value, "UTF-8");
    }

    private String readAll(InputStream stream) throws Exception {
        if (stream == null) return "";
        StringBuilder result = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) result.append(line);
        }
        return result.toString();
    }

    private String stringValue(JsonObject object, String key) {
        if (object == null) return "";
        JsonElement element = object.get(key);
        return element == null || element.isJsonNull() ? "" : element.getAsString();
    }

    private String normalize(String value) {
        String text = Normalizer.normalize(value == null ? "" : value,
                Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
        return text.replaceAll("[^\\p{L}\\p{N}]", "");
    }

    private static final class CoordinatePair {
        private final String latitude;
        private final String longitude;
        private CoordinatePair(String latitude, String longitude) {
            this.latitude = latitude;
            this.longitude = longitude;
        }
    }

    public static final class GeocodedPoint {
        private final double latitude;
        private final double longitude;
        private final String city;
        private final String displayName;

        private GeocodedPoint(double latitude, double longitude, String city, String displayName) {
            this.latitude = latitude;
            this.longitude = longitude;
            this.city = city;
            this.displayName = displayName;
        }

        public double getLatitude() { return latitude; }
        public double getLongitude() { return longitude; }
        public String getCity() { return city; }
        public String getDisplayName() { return displayName; }
    }
}
