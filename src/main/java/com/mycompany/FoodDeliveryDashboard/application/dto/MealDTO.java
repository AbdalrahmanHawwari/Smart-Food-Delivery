package com.mycompany.FoodDeliveryDashboard.application.dto;

import java.math.BigDecimal;

public final class MealDTO {

    private final int mealsId;
    private final String mealsName;
    private final BigDecimal price;
    private final String type;
    private final int restaurantsId;

    public MealDTO(int mealsId, String mealsName, BigDecimal price,
                   String type, int restaurantsId) {
        this.mealsId = mealsId;
        this.mealsName = mealsName;
        this.price = price;
        this.type = type;
        this.restaurantsId = restaurantsId;
    }

    public int getMealsId() { return mealsId; }
    public String getMealsName() { return mealsName; }
    public BigDecimal getPrice() { return price; }
    public String getType() { return type; }
    public int getRestaurantsId() { return restaurantsId; }
}
