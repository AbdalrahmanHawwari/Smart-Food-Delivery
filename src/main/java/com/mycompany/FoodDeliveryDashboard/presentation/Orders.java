package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.services.OrderService;
import com.mycompany.FoodDeliveryDashboard.domain.entities.AuthenticatedUser;
import com.mycompany.FoodDeliveryDashboard.infrastructure.notifications.SmtpOrderEmailNotifier;
import com.mycompany.FoodDeliveryDashboard.persistence.repositories.JdbcOrderRepository;
import javax.swing.JFrame;

/**
 * Orders window with one page per order status: Pending, Approved, Active
 * (out for delivery), Completed and Cancelled.
 */
public class Orders extends ModuleFrame {

    public Orders(JFrame parent, AuthenticatedUser user) {

        super(parent, "Orders", "/orders_side.jpg", "/orders_bg.png", 22);

        if (user == null) {
            throw new IllegalArgumentException("AuthenticatedUser cannot be null.");
        }

        OrderService service = new OrderService(
                new JdbcOrderRepository(), new SmtpOrderEmailNotifier());

        addPage("Pending", OrderService.PENDING,
                new Orders_Pending_Requests(service, user));
        addPage("Approved", OrderService.APPROVED,
                new Orders_Approved_Requests(service, user));
        addPage("Active", OrderService.OUT_FOR_DELIVERY,
                new Orders_Active(service, user));
        addPage("Completed", OrderService.COMPLETED,
                new Orders_Completed_Requests(service, user));
        addPage("Cancelled", OrderService.CANCELLED,
                new Orders_Cancelled_Requests(service, user));

        finishLayout();
        showPage(OrderService.PENDING);
    }

    public Orders(JFrame parent, int userId, String role) {
        this(parent, new AuthenticatedUser(userId, role,
                "CUSTOMER".equalsIgnoreCase(role) ? "CUSTOMER" : "EMPLOYEE"));
    }
}
