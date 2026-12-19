package com.mycompany.FoodDeliveryDashboard.application.services;

import com.mycompany.FoodDeliveryDashboard.application.dto.OrderDTO;
import com.mycompany.FoodDeliveryDashboard.domain.entities.AuthenticatedUser;
import com.mycompany.FoodDeliveryDashboard.domain.entities.Order;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.OrderException;
import com.mycompany.FoodDeliveryDashboard.domain.interfaces.OrderRepository;
import com.mycompany.FoodDeliveryDashboard.infrastructure.notifications.OrderEmailNotifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Application rules for order permissions, status transitions and driver assignment. */
public class OrderService {
    private static final Logger LOGGER = Logger.getLogger(OrderService.class.getName());

    public static final String PENDING = "Pending";
    public static final String APPROVED = "Approved";
    public static final String OUT_FOR_DELIVERY = "Out For Delivery";
    public static final String COMPLETED = "Completed";
    public static final String CANCELLED = "Cancelled";

    private final OrderRepository repository;
    private final OrderEmailNotifier emailNotifier;

    public OrderService(OrderRepository repository, OrderEmailNotifier emailNotifier) {
        if (repository == null) throw new IllegalArgumentException("OrderRepository cannot be null.");
        this.repository = repository;
        this.emailNotifier = emailNotifier;
    }

    /** Convenience constructor when email notifications are intentionally disabled. */
    public OrderService(OrderRepository repository) {
        this(repository, null);
    }

    public List<OrderDTO> searchOrders(String status, AuthenticatedUser user,
                                       Integer orderId, Integer customerFilter) {
        validateUser(user);
        String requestedStatus = normalizeStatus(status);
        validateOptionalId(orderId, "Order ID");
        validateOptionalId(customerFilter, "Customer ID");

        if (customerFilter != null && !canManage(user)) {
            throw new OrderException("You are not allowed to search orders by another customer.");
        }

        AccessScope scope = accessScope(user);
        List<Order> orders = repository.search(requestedStatus, orderId, customerFilter,
                scope.customerId, scope.employeeId);
        List<OrderDTO> result = new ArrayList<OrderDTO>();
        for (Order order : orders) result.add(toDTO(order));
        return result;
    }

    public OrderDTO getOrder(int orderId, AuthenticatedUser user) {
        validateUser(user);
        validatePositiveId(orderId, "Order ID");
        Optional<Order> optional = repository.findById(orderId);
        if (!optional.isPresent()) throw new OrderException("Order was not found.");
        Order order = optional.get();
        ensureCanView(order, user);
        return toDTO(order);
    }

    /**
     * Changes a status only from the expected status shown by the active screen.
     * The repository performs the update with a status condition to prevent stale updates.
     * Approving/re-activating a cancelled order also reserves a free driver atomically.
     * A notification failure never rolls back a status that has already been committed.
     *
     * @return a user-facing result describing the status update and email outcome.
     */
    public String changeStatus(int orderId, String expectedStatus,
                               String newStatus, AuthenticatedUser user) {
        validateUser(user);
        validatePositiveId(orderId, "Order ID");
        String expected = normalizeStatus(expectedStatus);
        String next = normalizeStatus(newStatus);

        Order currentOrder = repository.findById(orderId)
                .orElseThrow(() -> new OrderException("Order was not found."));
        ensureCanView(currentOrder, user);

        String actual = normalizeStatus(currentOrder.getOrderStatus());
        if (!actual.equalsIgnoreCase(expected)) {
            throw new OrderException("This order has already changed. Refresh the list and try again.");
        }

        AccessScope scope = accessScope(user);
        validateTransitionPermission(actual, next, currentOrder, user);

        boolean updated;
        if ((PENDING.equalsIgnoreCase(actual) && APPROVED.equalsIgnoreCase(next))
                || (CANCELLED.equalsIgnoreCase(actual) && APPROVED.equalsIgnoreCase(next))) {
            // Driver allocation and status transition are a single database transaction.
            updated = repository.assignAvailableDriverAndUpdateStatus(orderId, actual, next);
        } else {
            updated = repository.updateStatus(orderId, actual, next,
                    scope.customerId, scope.employeeId);
        }

        if (!updated) {
            throw new OrderException(
                    "The order was not updated. It may have been changed by another user. Refresh and try again.");
        }

        return notifyCustomer(currentOrder, actual, next, user);
    }

    public void deleteOrder(int orderId, AuthenticatedUser user) {
        validateUser(user);
        validatePositiveId(orderId, "Order ID");
        if (!canManage(user)) {
            throw new OrderException("Only administrators or authorized order managers can delete orders.");
        }

        Order order = repository.findById(orderId)
                .orElseThrow(() -> new OrderException("Order was not found."));
        String status = normalizeStatus(order.getOrderStatus());
        if (!COMPLETED.equalsIgnoreCase(status) && !CANCELLED.equalsIgnoreCase(status)) {
            throw new OrderException("Only Completed or Cancelled orders can be deleted.");
        }
        if (!repository.delete(orderId)) throw new OrderException("The order could not be deleted.");
    }

    public boolean canManageOrders(AuthenticatedUser user) { return canManage(user); }
    public boolean isCustomer(AuthenticatedUser user) {
        return user != null && (user.isCustomer()
                || "CUSTOMER".equalsIgnoreCase(safe(user.getAccountType()))
                || "CUSTOMER".equalsIgnoreCase(safe(user.getRole())));
    }
    public boolean isDriverUser(AuthenticatedUser user) { return user != null && isDriver(user); }

    private void validateTransitionPermission(String current, String next,
                                              Order order, AuthenticatedUser user) {
        if (isCustomer(user)) {
            if (!CANCELLED.equalsIgnoreCase(next)
                    || !(PENDING.equalsIgnoreCase(current) || APPROVED.equalsIgnoreCase(current))) {
                throw new OrderException(
                        "You can cancel your order only while it is Pending or Approved. "
                        + "Once it is Out For Delivery, cancellation is no longer available.");
            }
            if (order.getCustomerId() == null
                    || order.getCustomerId().intValue() != user.getUserId()) {
                throw new OrderException("You can cancel only your own orders.");
            }
            return;
        }

        if (isDriver(user)) {
            if (!(OUT_FOR_DELIVERY.equalsIgnoreCase(current)
                    && COMPLETED.equalsIgnoreCase(next))) {
                throw new OrderException("Drivers can only complete their assigned Out For Delivery orders.");
            }
            if (order.getEmployeeId() == null
                    || order.getEmployeeId().intValue() != user.getUserId()) {
                throw new OrderException("This order is not assigned to your employee account.");
            }
            return;
        }

        if (!canManage(user)) {
            throw new OrderException("Your account is not authorized to change order statuses.");
        }

        boolean allowed =
                (PENDING.equalsIgnoreCase(current)
                        && (APPROVED.equalsIgnoreCase(next) || CANCELLED.equalsIgnoreCase(next)))
                || (APPROVED.equalsIgnoreCase(current)
                        && (OUT_FOR_DELIVERY.equalsIgnoreCase(next) || CANCELLED.equalsIgnoreCase(next)))
                || (OUT_FOR_DELIVERY.equalsIgnoreCase(current)
                        && (COMPLETED.equalsIgnoreCase(next) || CANCELLED.equalsIgnoreCase(next)))
                || (CANCELLED.equalsIgnoreCase(current) && APPROVED.equalsIgnoreCase(next));

        if (!allowed) throw new OrderException("This order status transition is not allowed.");
    }

    private void ensureCanView(Order order, AuthenticatedUser user) {
        if (isCustomer(user)) {
            if (order.getCustomerId() == null
                    || order.getCustomerId().intValue() != user.getUserId()) {
                throw new OrderException("You are not allowed to view this order.");
            }
            return;
        }
        if (isDriver(user)) {
            if (order.getEmployeeId() == null
                    || order.getEmployeeId().intValue() != user.getUserId()) {
                throw new OrderException("This order is not assigned to your employee account.");
            }
            return;
        }
        if (!canManage(user)) throw new OrderException("Your account is not authorized to view orders.");
    }

    private AccessScope accessScope(AuthenticatedUser user) {
        if (isCustomer(user)) return new AccessScope(Integer.valueOf(user.getUserId()), null);
        if (isDriver(user)) return new AccessScope(null, Integer.valueOf(user.getUserId()));
        if (canManage(user)) return new AccessScope(null, null);
        throw new OrderException("Your account is not authorized to access orders.");
    }

    private boolean canManage(AuthenticatedUser user) {
        if (user == null) return false;
        String role = safe(user.getRole());
        return user.isAdmin()
                || "ORDER OFFICER".equalsIgnoreCase(role)
                || "ORDER_OFFICER".equalsIgnoreCase(role)
                || "MANAGER".equalsIgnoreCase(role);
    }

    private boolean isDriver(AuthenticatedUser user) {
        if (user == null) return false;
        String role = safe(user.getRole());
        return user.isDriver()
                || "DRIVER".equalsIgnoreCase(role)
                || "DELIVERY DRIVER".equalsIgnoreCase(role);
    }

    private String notifyCustomer(Order order, String oldStatus,
                                  String newStatus, AuthenticatedUser actor) {
        if (emailNotifier == null) {
            LOGGER.warning("Order status changed but email notifications are disabled: no notifier configured.");
            return "Order status updated, but email notifications are not configured.";
        }
        try {
            String email = repository.findCustomerEmail(order.getOrderId());
            if (email == null || email.trim().isEmpty()) {
                return "Order status updated, but the customer has no email address in the database.";
            }
            emailNotifier.sendStatusChangedEmail(email, order.getOrderId(),
                    oldStatus, newStatus, order.getLocation(),
                    customerMessage(oldStatus, newStatus, actor));
            return "Order status updated and an email notification was sent to the customer.";
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Order status changed but customer email notification failed.", ex);
            return "Order status updated, but the email could not be sent: " + ex.getMessage();
        }
    }

    private String customerMessage(String oldStatus, String newStatus, AuthenticatedUser actor) {
        if (PENDING.equalsIgnoreCase(oldStatus) && APPROVED.equalsIgnoreCase(newStatus)) {
            return "تم قبول طلبك، وتم تعيين سائق له.";
        }
        if (PENDING.equalsIgnoreCase(oldStatus) && CANCELLED.equalsIgnoreCase(newStatus)) {
            return isCustomer(actor) ? "تم إلغاء طلبك بناءً على طلبك." : "نعتذر، تم رفض طلبك.";
        }
        if (APPROVED.equalsIgnoreCase(oldStatus) && OUT_FOR_DELIVERY.equalsIgnoreCase(newStatus)) {
            return "طلبك خرج الآن للتوصيل.";
        }
        if (OUT_FOR_DELIVERY.equalsIgnoreCase(oldStatus) && COMPLETED.equalsIgnoreCase(newStatus)) {
            return "تم تأكيد توصيل طلبك بنجاح.";
        }
        if (CANCELLED.equalsIgnoreCase(newStatus)) {
            return isCustomer(actor) ? "تم إلغاء طلبك بناءً على طلبك." : "تم إلغاء طلبك من قبل الإدارة.";
        }
        if (CANCELLED.equalsIgnoreCase(oldStatus) && APPROVED.equalsIgnoreCase(newStatus)) {
            return "تمت إعادة تفعيل طلبك وتعيين سائق له.";
        }
        return "تم تحديث حالة طلبك إلى: " + newStatus + ".";
    }

    private String normalizeStatus(String status) {
        if (status == null) throw new OrderException("Order status is required.");
        String value = status.trim();
        if (PENDING.equalsIgnoreCase(value)) return PENDING;
        if (APPROVED.equalsIgnoreCase(value)) return APPROVED;
        if (OUT_FOR_DELIVERY.equalsIgnoreCase(value)) return OUT_FOR_DELIVERY;
        if (COMPLETED.equalsIgnoreCase(value)) return COMPLETED;
        if (CANCELLED.equalsIgnoreCase(value)) return CANCELLED;
        throw new OrderException("Unsupported order status: " + status);
    }

    private void validateOptionalId(Integer value, String name) {
        if (value != null) validatePositiveId(value.intValue(), name);
    }

    private void validatePositiveId(int value, String name) {
        if (value <= 0) throw new OrderException(name + " must be greater than zero.");
    }

    private void validateUser(AuthenticatedUser user) {
        if (user == null) throw new OrderException("Authenticated user is required.");
    }

    private String safe(String value) { return value == null ? "" : value.trim(); }

    private OrderDTO toDTO(Order order) {
        return new OrderDTO(order.getOrderId(), order.getOrderStatus(), order.getLocation(),
                order.getOrderDate(), order.getEmployeeId(), order.getCustomerId(),
                order.getDeliveryFee(), order.getRestaurantsId());
    }

    private static class AccessScope {
        private final Integer customerId;
        private final Integer employeeId;
        private AccessScope(Integer customerId, Integer employeeId) {
            this.customerId = customerId;
            this.employeeId = employeeId;
        }
    }
}
