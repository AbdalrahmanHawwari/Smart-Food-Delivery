package com.mycompany.FoodDeliveryDashboard.application.dto;

import com.mycompany.FoodDeliveryDashboard.domain.entities.Restaurants;
import java.time.LocalTime;

public final class RestaurantsDTO {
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

    public RestaurantsDTO(Restaurants restaurant) {
        if (restaurant == null) throw new IllegalArgumentException("Restaurant cannot be null.");
        this.restaurantsId = restaurant.getRestaurantsId();
        this.restaurantsName = restaurant.getRestaurantsName();
        this.location = restaurant.getLocation();
        this.city = restaurant.getCity();
        this.latitude = restaurant.getLatitude();
        this.longitude = restaurant.getLongitude();
        this.openingTime = restaurant.getOpeningTime();
        this.closingTime = restaurant.getClosingTime();
        this.restaurantStatus = restaurant.getRestaurantStatus();
        this.restaurantMode = restaurant.getRestaurantMode();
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
