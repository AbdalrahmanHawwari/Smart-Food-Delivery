package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.services.OrderService;
import com.mycompany.FoodDeliveryDashboard.domain.entities.AuthenticatedUser;

public class Orders_Pending_Requests extends OrderStatusPanel {
    public Orders_Pending_Requests(OrderService service, AuthenticatedUser user) {
        super(service, user, OrderService.PENDING);
    }
}
