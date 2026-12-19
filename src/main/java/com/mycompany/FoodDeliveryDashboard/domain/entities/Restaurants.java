package com.mycompany.FoodDeliveryDashboard.domain.entities;

import java.time.LocalTime;

public class Restaurants {

    private final int restaurantsId;
    private final String restaurantsName;
    private final String location;
    private final String city;
    private final Double latitude;
    private final Double longitude;
    private final LocalTime openingTime;
    private final LocalTime closingTime;
    private final String restaurantStatus;
    private final String restaurantMode;

    /** Legacy constructor retained for old records; precise coordinates may be null. */
    public Restaurants(String name, String location, String city,
            LocalTime openingTime, LocalTime closingTime) {
        this(0, name, location, city, null, null, openingTime, closingTime,
                "Active", calculateMode(openingTime, closingTime, LocalTime.now()));
    }

    /** Legacy constructor retained for compatibility with older callers. */
    public Restaurants(int id, String name, String location, String city,
            LocalTime openingTime, LocalTime closingTime,
            String status, String mode) {
        this(id, name, location, city, null, null, openingTime, closingTime, status, mode);
    }

    public Restaurants(int id, String name, String location, String city,
            Double latitude, Double longitude,
            LocalTime openingTime, LocalTime closingTime,
            String status, String mode) {
        this.restaurantsId = id;
        this.restaurantsName = requireText(name, "Restaurant name");
        this.location = requireText(location, "Location");
        this.city = requireText(city, "City");
        validateCoordinatePair(latitude, longitude);
        this.latitude = latitude;
        this.longitude = longitude;
        if (openingTime == null || closingTime == null) {
            throw new IllegalArgumentException("Opening and closing times are required.");
        }
        this.openingTime = openingTime;
        this.closingTime = closingTime;
        this.restaurantStatus = normalizeStatus(status);
        this.restaurantMode = normalizeMode(mode);
    }

    private static void validateCoordinatePair(Double latitude, Double longitude) {
        if ((latitude == null) != (longitude == null)) {
            throw new IllegalArgumentException("Latitude and longitude must both be provided.");
        }
        if (latitude != null) {
            if (latitude.isNaN() || latitude.isInfinite() || latitude < -90.0 || latitude > 90.0) {
                throw new IllegalArgumentException("Latitude must be between -90 and 90.");
            }
            if (longitude.isNaN() || longitude.isInfinite() || longitude < -180.0 || longitude > 180.0) {
                throw new IllegalArgumentException("Longitude must be between -180 and 180.");
            }
        }
    }

    private static String requireText(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " is required.");
        }
        return value.trim();
    }

    public static String normalizeStatus(String status) {
        if (status != null && "active".equalsIgnoreCase(status.trim())) return "Active";
        if (status != null && "inactive".equalsIgnoreCase(status.trim())) return "Inactive";
        throw new IllegalArgumentException("Restaurant status must be Active or Inactive.");
    }

    public static String normalizeMode(String mode) {
        if (mode != null && "open".equalsIgnoreCase(mode.trim())) return "Open";
        if (mode != null && "closed".equalsIgnoreCase(mode.trim())) return "Closed";
        throw new IllegalArgumentException("Restaurant mode must be Open or Closed.");
    }

    public static String calculateMode(LocalTime openingTime, LocalTime closingTime, LocalTime currentTime) {
        if (openingTime == null || closingTime == null || currentTime == null) {
            throw new IllegalArgumentException("Times cannot be null.");
        }
        if (openingTime.equals(closingTime)) return "Closed";
        boolean isOpen;
        if (openingTime.isBefore(closingTime)) {
            isOpen = !currentTime.isBefore(openingTime) && currentTime.isBefore(closingTime);
        } else {
            isOpen = !currentTime.isBefore(openingTime) || currentTime.isBefore(closingTime);
        }
        return isOpen ? "Open" : "Closed";
    }

    public int getRestaurantsId() { return restaurantsId; }
    public String getRestaurantsName() { return restaurantsName; }
    public String getLocation() { return location; }
    public String getCity() { return city; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
    public LocalTime getOpeningTime() { return openingTime; }
    public LocalTime getClosingTime() { return closingTime; }
    public String getRestaurantStatus() { return restaurantStatus; }
    public String getRestaurantMode() { return restaurantMode; }
}
