package com.mycompany.FoodDeliveryDashboard.domain.entities;

import java.math.BigDecimal;

/** Domain entity representing one meal offered by a restaurant. */
public final class Meal {

    private final int mealsId;
    private final String mealsName;
    private final BigDecimal price;
    private final String type;
    private final int restaurantsId;

    /** Constructor for a new meal whose database ID will be generated. */
    public Meal(String mealsName, BigDecimal price, String type, int restaurantsId) {
        this(0, mealsName, price, type, restaurantsId);
    }

    /** Constructor for a meal already stored in the database. */
    public Meal(int mealsId, String mealsName, BigDecimal price,
                String type, int restaurantsId) {
        if (mealsId < 0) {
            throw new IllegalArgumentException("Meal ID cannot be negative.");
        }
        if (mealsName == null || mealsName.trim().isEmpty()) {
            throw new IllegalArgumentException("Meal name is required.");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Meal price must be greater than zero.");
        }
        if (type == null || type.trim().isEmpty()) {
            throw new IllegalArgumentException("Meal type is required.");
        }
        if (restaurantsId <= 0) {
            throw new IllegalArgumentException("Restaurant ID must be greater than zero.");
        }

        this.mealsId = mealsId;
        this.mealsName = mealsName.trim();
        this.price = price;
        this.type = type.trim();
        this.restaurantsId = restaurantsId;
    }

    public int getMealsId() { return mealsId; }
    public String getMealsName() { return mealsName; }
    public BigDecimal getPrice() { return price; }
    public String getType() { return type; }
    public int getRestaurantsId() { return restaurantsId; }
}
