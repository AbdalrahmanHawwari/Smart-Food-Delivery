package com.mycompany.FoodDeliveryDashboard.domain.entities;

import java.time.LocalTime;

/**
 * Represents the Restaurant domain entity in the Food Delivery Dashboard application.
 * Encapsulates restaurant details, operational status, mode validation,
 * and time-based opening/closing calculation logic.
 * 
 * @author Abdalrahman Hawwari
 */
public class Restaurants {

    /** Unique identifier for the restaurant. */
    private final int restaurantsId;
    
    /** Name of the restaurant. */
    private final String restaurantsName;
    
    /** Physical location/address of the restaurant. */
    private final String location;
    
    /** City where the restaurant is located. */
    private final String city;
    
    /** Daily opening time. */
    private final LocalTime openingTime;
    
    /** Daily closing time. */
    private final LocalTime closingTime;
    
    /** Operational status (e.g., Active, Inactive). */
    private final String restaurantStatus;
    
    /** Current operational mode (e.g., Open, Closed). */
    private final String restaurantMode;

    /**
     * Constructs a new Restaurants entity for creation (without ID).
     * Defaults status to "Active" and calculates the initial mode based on current time.
     *
     * @param name        Restaurant name.
     * @param location    Restaurant location.
     * @param city        City name.
     * @param openingTime Opening time.
     * @param closingTime Closing time.
     */
    public Restaurants(
            String name,
            String location,
            String city,
            LocalTime openingTime,
            LocalTime closingTime) {
        this(0, name, location, city, openingTime, closingTime,
                "Active", calculateMode(openingTime, closingTime, LocalTime.now()));
    }

    /**
     * Constructs a fully initialized Restaurants entity.
     * Validates required text fields, normalizes status and mode, and ensures time validity.
     *
     * @param id          Restaurant ID.
     * @param name        Restaurant name.
     * @param location    Restaurant location.
     * @param city        City name.
     * @param openingTime Opening time.
     * @param closingTime Closing time.
     * @param status      Operational status.
     * @param mode        Operational mode.
     */
    public Restaurants(
            int id,
            String name,
            String location,
            String city,
            LocalTime openingTime,
            LocalTime closingTime,
            String status,
            String mode) {
        this.restaurantsId = id;
        this.restaurantsName = requireText(name, "Restaurant name");
        this.location = requireText(location, "Location");
        this.city = requireText(city, "City");
        if (openingTime == null || closingTime == null) {
            throw new IllegalArgumentException("Opening and closing times are required.");
        }
        this.openingTime = openingTime;
        this.closingTime = closingTime;
        this.restaurantStatus = normalizeStatus(status);
        this.restaurantMode = normalizeMode(mode);
    }

    /**
     * Validates that a string value is not null or blank.
     *
     * @param value The string to check.
     * @param field The name of the field for error reporting.
     * @return The trimmed string.
     * @throws IllegalArgumentException if the string is null or empty.
     */
    private static String requireText(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " is required.");
        }
        return value.trim();
    }

    /**
     * Normalizes and validates the restaurant status string.
     *
     * @param status The status string to normalize.
     * @return Standardized status ("Active" or "Inactive").
     * @throws IllegalArgumentException if the status is invalid.
     */
    public static String normalizeStatus(String status) {
        if (status != null && "active".equalsIgnoreCase(status.trim())) return "Active";
        if (status != null && "inactive".equalsIgnoreCase(status.trim())) return "Inactive";
        throw new IllegalArgumentException("Restaurant status must be Active or Inactive.");
    }

    /**
     * Normalizes and validates the restaurant mode string.
     *
     * @param mode The mode string to normalize.
     * @return Standardized mode ("Open" or "Closed").
     * @throws IllegalArgumentException if the mode is invalid.
     */
    public static String normalizeMode(String mode) {
        if (mode != null && "open".equalsIgnoreCase(mode.trim())) return "Open";
        if (mode != null && "closed".equalsIgnoreCase(mode.trim())) return "Closed";
        throw new IllegalArgumentException("Restaurant mode must be Open or Closed.");
    }

    /**
     * Calculates whether a restaurant should be "Open" or "Closed" based on schedule and current time,
     * supporting overnight schedules (e.g., 17:00 to 02:00).
     *
     * @param openingTime Opening time.
     * @param closingTime Closing time.
     * @param currentTime Current time to evaluate.
     * @return "Open" or "Closed".
     */
    public static String calculateMode(
            LocalTime openingTime,
            LocalTime closingTime,
            LocalTime currentTime) {
        if (openingTime == null || closingTime == null || currentTime == null) {
            throw new IllegalArgumentException("Times cannot be null.");
        }
        if (openingTime.equals(closingTime)) return "Closed";

        boolean isOpen;
        if (openingTime.isBefore(closingTime)) {
            isOpen = !currentTime.isBefore(openingTime)
                    && currentTime.isBefore(closingTime);
        } else {
            // Overnight schedule, e.g. 17:00 to 02:00.
            isOpen = !currentTime.isBefore(openingTime)
                    || currentTime.isBefore(closingTime);
        }
        return isOpen ? "Open" : "Closed";
    }

    /** @return Restaurant ID. */
    public int getRestaurantsId() { return restaurantsId; }
    
    /** @return Restaurant name. */
    public String getRestaurantsName() { return restaurantsName; }
    
    /** @return Restaurant location. */
    public String getLocation() { return location; }
    
    /** @return City name. */
    public String getCity() { return city; }
    
    /** @return Opening time. */
    public LocalTime getOpeningTime() { return openingTime; }
    
    /** @return Closing time. */
    public LocalTime getClosingTime() { return closingTime; }
    
    /** @return Restaurant status. */
    public String getRestaurantStatus() { return restaurantStatus; }
    
    /** @return Restaurant operational mode. */
    public String getRestaurantMode() { return restaurantMode; }
}