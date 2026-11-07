package com.mycompany.FoodDeliveryDashboard.application.dto;

import com.mycompany.FoodDeliveryDashboard.domain.entities.Restaurants;
import java.time.LocalTime;

/**
 * Data Transfer Object (DTO) for Restaurants in the Food Delivery Dashboard application.
 * Encapsulates restaurant information to safely transfer data between the domain/application layers
 * and the presentation (UI) layer without exposing domain entities directly.
 * 
 * @author Abdalrahman Hawwari
 */
public final class RestaurantsDTO {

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
     * Constructs a new RestaurantsDTO from an existing Restaurants domain entity.
     * Validates that the source restaurant entity is not null.
     *
     * @param restaurant The Restaurants domain entity.
     * @throws IllegalArgumentException if restaurant is null.
     */
    public RestaurantsDTO(Restaurants restaurant) {
        if (restaurant == null) throw new IllegalArgumentException("Restaurant cannot be null.");
        this.restaurantsId = restaurant.getRestaurantsId();
        this.restaurantsName = restaurant.getRestaurantsName();
        this.location = restaurant.getLocation();
        this.city = restaurant.getCity();
        this.openingTime = restaurant.getOpeningTime();
        this.closingTime = restaurant.getClosingTime();
        this.restaurantStatus = restaurant.getRestaurantStatus();
        this.restaurantMode = restaurant.getRestaurantMode();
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