package com.mycompany.FoodDeliveryDashboard.application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class OrderDTO {
    private final int orderId;
    private final String orderStatus;
    private final String location;
    private final LocalDateTime orderDate;
    private final Integer employeeId;
    private final Integer customerId;
    private final BigDecimal deliveryFee;
    private final Integer restaurantsId;

    public OrderDTO(int orderId, String orderStatus, String location,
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
