package com.mycompany.FoodDeliveryDashboard.domain.entities;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Order header. restaurantId is nullable only for legacy orders created before its migration. */
public final class Order {
    private final int orderId;
    private final String orderStatus;
    private final String location;
    private final LocalDateTime orderDate;
    private final Integer employeeId;
    private final Integer customerId;
    private final BigDecimal deliveryFee;
    private final Integer restaurantsId;

    public Order(int orderId, String orderStatus, String location,
                 LocalDateTime orderDate, Integer employeeId,
                 Integer customerId, BigDecimal deliveryFee, Integer restaurantsId) {
        this.orderId = orderId;
        this.orderStatus = orderStatus;
        this.location = location;
        this.orderDate = orderDate;
        this.employeeId = employeeId;
        this.customerId = customerId;
        this.deliveryFee = deliveryFee;
        this.restaurantsId = restaurantsId;
    }

    public int getOrderId() { return orderId; }
    public String getOrderStatus() { return orderStatus; }
    public String getLocation() { return location; }
    public LocalDateTime getOrderDate() { return orderDate; }
    public Integer getEmployeeId() { return employeeId; }
    public Integer getCustomerId() { return customerId; }
    public BigDecimal getDeliveryFee() { return deliveryFee; }
    public Integer getRestaurantsId() { return restaurantsId; }
}
