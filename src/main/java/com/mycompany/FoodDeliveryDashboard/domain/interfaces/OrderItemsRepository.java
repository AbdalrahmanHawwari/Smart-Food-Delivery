package com.mycompany.FoodDeliveryDashboard.domain.interfaces;

import com.mycompany.FoodDeliveryDashboard.domain.entities.OrderItem;
import java.util.List;

public interface OrderItemsRepository {
    List<OrderItem> findByOrderId(int orderId);
}
