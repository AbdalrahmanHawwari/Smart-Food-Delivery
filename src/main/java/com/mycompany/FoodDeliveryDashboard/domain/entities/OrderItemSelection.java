package com.mycompany.FoodDeliveryDashboard.domain.entities;

/** The meal ID and quantity selected by the customer. Prices are always re-read from DB. */
public final class OrderItemSelection {
    private final int mealsId;
    private final int quantity;

    public OrderItemSelection(int mealsId, int quantity) {
        if (mealsId <= 0) throw new IllegalArgumentException("Meal ID must be positive.");
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive.");
        this.mealsId = mealsId;
        this.quantity = quantity;
    }

    public int getMealsId() { return mealsId; }
    public int getQuantity() { return quantity; }
}
