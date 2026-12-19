package com.mycompany.FoodDeliveryDashboard.application.dto;

import java.math.BigDecimal;

public final class OrderItemDTO {
    private final int orderItemId;
    private final int orderId;
    private final int mealsId;
    private final String mealsName;
    private final int quantity;
    private final BigDecimal unitPrice;
    private final BigDecimal totalPrice;

    public OrderItemDTO(int orderItemId, int orderId, int mealsId, String mealsName,
                        int quantity, BigDecimal unitPrice, BigDecimal totalPrice) {
        this.orderItemId = orderItemId;
        this.orderId = orderId;
        this.mealsId = mealsId;
        this.mealsName = mealsName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalPrice = totalPrice;
    }

    public int getOrderItemId() { return orderItemId; }
    public int getOrderId() { return orderId; }
    public int getMealsId() { return mealsId; }
    public String getMealsName() { return mealsName; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public BigDecimal getTotalPrice() { return totalPrice; }
}
