package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.services.OrderService;
import com.mycompany.FoodDeliveryDashboard.domain.entities.AuthenticatedUser;

/** Active means Out For Delivery. No timer changes this status automatically. */
public class Orders_Active extends OrderStatusPanel {
    public Orders_Active(OrderService service, AuthenticatedUser user) {
        super(service, user, OrderService.OUT_FOR_DELIVERY);
    }
}
