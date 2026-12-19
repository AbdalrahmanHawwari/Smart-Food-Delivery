package com.mycompany.FoodDeliveryDashboard.domain.interfaces;

import com.mycompany.FoodDeliveryDashboard.domain.entities.OrderItemSelection;
import java.math.BigDecimal;
import java.util.List;

public interface OrderCreationRepository {
    OrderCreationResult createPendingOrder(
            int customerId,
            int restaurantId,
            String deliveryAddress,
            BigDecimal deliveryFee,
            List<OrderItemSelection> items);

    final class OrderCreationResult {
        private final int orderId;
        private final BigDecimal mealsTotal;
        private final BigDecimal deliveryFee;
        private final BigDecimal finalTotal;

        public OrderCreationResult(int orderId, BigDecimal mealsTotal,
                                   BigDecimal deliveryFee, BigDecimal finalTotal) {
            this.orderId = orderId;
            this.mealsTotal = mealsTotal;
            this.deliveryFee = deliveryFee;
            this.finalTotal = finalTotal;
        }
        public int getOrderId() { return orderId; }
        public BigDecimal getMealsTotal() { return mealsTotal; }
        public BigDecimal getDeliveryFee() { return deliveryFee; }
        public BigDecimal getFinalTotal() { return finalTotal; }
    }
}
