package com.mycompany.FoodDeliveryDashboard.domain.interfaces;

import com.mycompany.FoodDeliveryDashboard.domain.entities.Order;
import java.util.List;
import java.util.Optional;

public interface OrderRepository {
    List<Order> search(String status, Integer orderId, Integer customerFilter,
                       Integer customerScope, Integer employeeScope);

    Optional<Order> findById(int orderId);

    /** Atomically reserves a free active driver and updates the order status. */
    boolean assignAvailableDriverAndUpdateStatus(int orderId,
                                                  String expectedStatus,
                                                  String newStatus);

    boolean updateStatus(int orderId, String expectedStatus, String newStatus,
                         Integer customerScope, Integer employeeScope);

    String findCustomerEmail(int orderId);

    boolean delete(int orderId);
}
