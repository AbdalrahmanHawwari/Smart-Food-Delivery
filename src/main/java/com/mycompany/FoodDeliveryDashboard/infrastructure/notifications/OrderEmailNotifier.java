package com.mycompany.FoodDeliveryDashboard.infrastructure.notifications;

/** Sends a customer notification after a committed order-status transition. */
public interface OrderEmailNotifier {
    void sendStatusChangedEmail(String recipientEmail, int orderId,
                                String oldStatus, String newStatus,
                                String location, String customerMessage) throws Exception;
}
