package com.mycompany.FoodDeliveryDashboard.infrastructure.maps;

import java.math.BigDecimal;

/** Result of city geocoding and Google Maps driving-route calculation through SerpApi. */
public final class DeliveryQuote {
    private final int restaurantId;
    private final String deliveryAddress;
    private final String restaurantCity;
    private final String customerCity;
    private final long distanceMeters;
    private final BigDecimal deliveryFee;

    public DeliveryQuote(int restaurantId, String deliveryAddress,
                         String restaurantCity, String customerCity,
                         long distanceMeters, BigDecimal deliveryFee) {
        this.restaurantId = restaurantId;
        this.deliveryAddress = deliveryAddress;
        this.restaurantCity = restaurantCity;
        this.customerCity = customerCity;
        this.distanceMeters = distanceMeters;
        this.deliveryFee = deliveryFee;
    }

    public int getRestaurantId() { return restaurantId; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public String getRestaurantCity() { return restaurantCity; }
    public String getCustomerCity() { return customerCity; }
    public long getDistanceMeters() { return distanceMeters; }
    public double getDistanceKm() { return distanceMeters / 1000.0; }
    public BigDecimal getDeliveryFee() { return deliveryFee; }
}
