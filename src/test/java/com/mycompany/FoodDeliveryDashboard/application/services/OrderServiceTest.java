package com.mycompany.FoodDeliveryDashboard.application.services;

import com.mycompany.FoodDeliveryDashboard.application.dto.OrderDTO;
import com.mycompany.FoodDeliveryDashboard.domain.entities.AuthenticatedUser;
import com.mycompany.FoodDeliveryDashboard.domain.entities.Order;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.OrderException;
import com.mycompany.FoodDeliveryDashboard.domain.interfaces.OrderRepository;
import com.mycompany.FoodDeliveryDashboard.infrastructure.notifications.OrderEmailNotifier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link OrderService}: order status life cycle (valid and invalid transitions),
 * who may change/cancel/complete an order, and customer notifications.
 * The repository and the e-mail notification service are mocked with Mockito.
 */
class OrderServiceTest {

    private static final int CUSTOMER_ID = 10;
    private static final int OTHER_CUSTOMER_ID = 11;
    private static final int DRIVER_ID = 20;
    private static final int OTHER_DRIVER_ID = 21;

    private final AuthenticatedUser admin = new AuthenticatedUser(1, "ADMIN", "EMPLOYEE");
    private final AuthenticatedUser driver = new AuthenticatedUser(DRIVER_ID, "DRIVER", "EMPLOYEE");
    private final AuthenticatedUser customer = new AuthenticatedUser(CUSTOMER_ID, "CUSTOMER", "CUSTOMER");

    private OrderRepository repository;
    private OrderEmailNotifier notifier;
    private OrderService service;

    @BeforeEach
    void setUp() {
        repository = mock(OrderRepository.class);
        notifier = mock(OrderEmailNotifier.class);
        service = new OrderService(repository, notifier);
        when(repository.findCustomerEmail(anyInt())).thenReturn("customer@mail.com");
    }

    private static Order order(int id, String status, Integer driverId, Integer customerId) {
        return new Order(id, status, "Rafidia, Nablus", LocalDateTime.of(2026, 12, 1, 12, 0),
                driverId, customerId, new BigDecimal("12.00"), 1);
    }

    private void givenOrder(int id, String status, Integer driverId, Integer customerId) {
        when(repository.findById(id)).thenReturn(Optional.of(order(id, status, driverId, customerId)));
        when(repository.updateStatus(eq(id), anyString(), anyString(), any(), any())).thenReturn(true);
        when(repository.assignAvailableDriverAndUpdateStatus(eq(id), anyString(), anyString())).thenReturn(true);
    }

    private static <T> T any() {
        return org.mockito.ArgumentMatchers.any();
    }

    /** Builds a user with a role that the real AuthenticatedUser class would not allow. */
    private static AuthenticatedUser userWithRole(String role, String accountType) {
        AuthenticatedUser user = mock(AuthenticatedUser.class);
        when(user.getUserId()).thenReturn(99);
        when(user.getRole()).thenReturn(role);
        when(user.getAccountType()).thenReturn(accountType);
        return user;
    }

    @Test
    void constructorRequiresRepository() {
        assertThrows(IllegalArgumentException.class, () -> new OrderService(null));
        assertThrows(IllegalArgumentException.class, () -> new OrderService(null, notifier));
    }

    @Nested
    class AdminTransitions {

        @Test
        void pendingToApprovedAssignsDriverInOneStep() throws Exception {
            givenOrder(1, "Pending", null, CUSTOMER_ID);

            String message = service.changeStatus(1, "pending", "Approved", admin);

            verify(repository).assignAvailableDriverAndUpdateStatus(1, "Pending", "Approved");
            verify(repository, never()).updateStatus(anyInt(), anyString(), anyString(), any(), any());
            verify(notifier).sendStatusChangedEmail(eq("customer@mail.com"), eq(1), eq("Pending"),
                    eq("Approved"), eq("Rafidia, Nablus"), eq("تم قبول طلبك، وتم تعيين سائق له."));
            assertTrue(message.contains("email notification was sent"));
        }

        @Test
        void cancelledToApprovedReactivatesWithDriver() throws Exception {
            givenOrder(5, "Cancelled", null, CUSTOMER_ID);

            service.changeStatus(5, "Cancelled", "Approved", admin);

            verify(repository).assignAvailableDriverAndUpdateStatus(5, "Cancelled", "Approved");
            verify(notifier).sendStatusChangedEmail(anyString(), eq(5), anyString(), anyString(), anyString(),
                    eq("تمت إعادة تفعيل طلبك وتعيين سائق له."));
        }

        @Test
        void pendingToCancelledMeansRejected() throws Exception {
            givenOrder(1, "Pending", null, CUSTOMER_ID);

            service.changeStatus(1, "Pending", "Cancelled", admin);

            verify(repository).updateStatus(1, "Pending", "Cancelled", null, null);
            verify(notifier).sendStatusChangedEmail(anyString(), eq(1), anyString(), anyString(), anyString(),
                    eq("نعتذر، تم رفض طلبك."));
        }

        @Test
        void approvedToOutForDelivery() throws Exception {
            givenOrder(2, "Approved", DRIVER_ID, CUSTOMER_ID);

            service.changeStatus(2, "Approved", "Out For Delivery", admin);

            verify(repository).updateStatus(2, "Approved", "Out For Delivery", null, null);
            verify(notifier).sendStatusChangedEmail(anyString(), eq(2), anyString(), anyString(), anyString(),
                    eq("طلبك خرج الآن للتوصيل."));
        }

        @Test
        void approvedToCancelledByAdministration() throws Exception {
            givenOrder(2, "Approved", DRIVER_ID, CUSTOMER_ID);

            service.changeStatus(2, "Approved", "Cancelled", admin);

            verify(notifier).sendStatusChangedEmail(anyString(), eq(2), anyString(), anyString(), anyString(),
                    eq("تم إلغاء طلبك من قبل الإدارة."));
        }

        @Test
        void outForDeliveryToCompletedAndToCancelled() throws Exception {
            givenOrder(3, "Out For Delivery", DRIVER_ID, CUSTOMER_ID);

            service.changeStatus(3, "Out For Delivery", "Completed", admin);
            service.changeStatus(3, "Out For Delivery", "Cancelled", admin);

            verify(repository).updateStatus(3, "Out For Delivery", "Completed", null, null);
            verify(repository).updateStatus(3, "Out For Delivery", "Cancelled", null, null);
            verify(notifier).sendStatusChangedEmail(anyString(), eq(3), anyString(), eq("Completed"), anyString(),
                    eq("تم تأكيد توصيل طلبك بنجاح."));
        }

        @Test
        void invalidTransitionsAreRejected() {
            givenOrder(1, "Pending", null, CUSTOMER_ID);
            givenOrder(4, "Completed", DRIVER_ID, CUSTOMER_ID);
            givenOrder(2, "Approved", DRIVER_ID, CUSTOMER_ID);

            assertThrows(OrderException.class, () -> service.changeStatus(1, "Pending", "Completed", admin));
            assertThrows(OrderException.class, () -> service.changeStatus(1, "Pending", "Out For Delivery", admin));
            assertThrows(OrderException.class, () -> service.changeStatus(2, "Approved", "Pending", admin));
            assertThrows(OrderException.class, () -> service.changeStatus(1, "Pending", "Pending", admin));
        }

        @Test
        void deliveredOrdersCannotBeModified() {
            givenOrder(4, "Completed", DRIVER_ID, CUSTOMER_ID);

            for (String next : new String[]{"Pending", "Approved", "Out For Delivery", "Cancelled"}) {
                assertThrows(OrderException.class, () -> service.changeStatus(4, "Completed", next, admin));
            }
            verify(repository, never()).updateStatus(anyInt(), anyString(), anyString(), any(), any());
        }

        @Test
        void staleExpectedStatusIsRejected() {
            givenOrder(1, "Approved", DRIVER_ID, CUSTOMER_ID);

            OrderException ex = assertThrows(OrderException.class,
                    () -> service.changeStatus(1, "Pending", "Approved", admin));
            assertTrue(ex.getMessage().contains("already changed"));
        }

        @Test
        void failedUpdateIsReported() {
            when(repository.findById(1)).thenReturn(Optional.of(order(1, "Approved", DRIVER_ID, CUSTOMER_ID)));
            when(repository.updateStatus(anyInt(), anyString(), anyString(), any(), any())).thenReturn(false);

            assertThrows(OrderException.class, () -> service.changeStatus(1, "Approved", "Out For Delivery", admin));
        }

        @Test
        void managerRoleCanManageOrders() {
            AuthenticatedUser manager = userWithRole("MANAGER", "EMPLOYEE");
            givenOrder(1, "Pending", null, CUSTOMER_ID);

            service.changeStatus(1, "Pending", "Cancelled", manager);

            assertTrue(service.canManageOrders(manager));
            assertTrue(service.canManageOrders(userWithRole("Order Officer", "EMPLOYEE")));
            assertTrue(service.canManageOrders(userWithRole("order_officer", "EMPLOYEE")));
        }
    }

    @Nested
    class CustomerRules {

        @Test
        void customerCanCancelOwnPendingOrApprovedOrder() throws Exception {
            givenOrder(1, "Pending", null, CUSTOMER_ID);
            givenOrder(2, "Approved", DRIVER_ID, CUSTOMER_ID);

            service.changeStatus(1, "Pending", "Cancelled", customer);
            service.changeStatus(2, "Approved", "Cancelled", customer);

            verify(repository).updateStatus(1, "Pending", "Cancelled", CUSTOMER_ID, null);
            verify(repository).updateStatus(2, "Approved", "Cancelled", CUSTOMER_ID, null);
            verify(notifier).sendStatusChangedEmail(anyString(), eq(1), anyString(), anyString(), anyString(),
                    eq("تم إلغاء طلبك بناءً على طلبك."));
            verify(notifier).sendStatusChangedEmail(anyString(), eq(2), anyString(), anyString(), anyString(),
                    eq("تم إلغاء طلبك بناءً على طلبك."));
        }

        @Test
        void customerCannotCancelAfterPreparationStarted() {
            givenOrder(3, "Out For Delivery", DRIVER_ID, CUSTOMER_ID);

            OrderException ex = assertThrows(OrderException.class,
                    () -> service.changeStatus(3, "Out For Delivery", "Cancelled", customer));
            assertTrue(ex.getMessage().contains("Out For Delivery"));
        }

        @Test
        void customerCannotApproveOrTouchOthersOrders() {
            givenOrder(1, "Pending", null, CUSTOMER_ID);
            givenOrder(6, "Pending", null, OTHER_CUSTOMER_ID);
            givenOrder(7, "Pending", null, null);

            assertThrows(OrderException.class, () -> service.changeStatus(1, "Pending", "Approved", customer));
            assertThrows(OrderException.class, () -> service.changeStatus(6, "Pending", "Cancelled", customer));
            assertThrows(OrderException.class, () -> service.changeStatus(7, "Pending", "Cancelled", customer));
        }
    }

    @Nested
    class DriverRules {

        @Test
        void driverCompletesOwnOutForDeliveryOrder() {
            givenOrder(3, "Out For Delivery", DRIVER_ID, CUSTOMER_ID);

            service.changeStatus(3, "Out For Delivery", "Completed", driver);

            verify(repository).updateStatus(3, "Out For Delivery", "Completed", null, DRIVER_ID);
        }

        @Test
        void driverCannotDoOtherTransitionsOrOtherDriversOrders() {
            givenOrder(2, "Approved", DRIVER_ID, CUSTOMER_ID);
            givenOrder(8, "Out For Delivery", OTHER_DRIVER_ID, CUSTOMER_ID);
            givenOrder(9, "Out For Delivery", null, CUSTOMER_ID);

            assertThrows(OrderException.class, () -> service.changeStatus(2, "Approved", "Out For Delivery", driver));
            assertThrows(OrderException.class, () -> service.changeStatus(8, "Out For Delivery", "Completed", driver));
            assertThrows(OrderException.class, () -> service.changeStatus(9, "Out For Delivery", "Completed", driver));
        }

        @Test
        void deliveryDriverRoleNameIsRecognized() {
            AuthenticatedUser deliveryDriver = userWithRole("Delivery Driver", "EMPLOYEE");
            when(deliveryDriver.getUserId()).thenReturn(DRIVER_ID);
            givenOrder(3, "Out For Delivery", DRIVER_ID, CUSTOMER_ID);

            assertTrue(service.isDriverUser(deliveryDriver));
            service.changeStatus(3, "Out For Delivery", "Completed", deliveryDriver);
        }
    }

    @Nested
    class Notifications {

        @Test
        void withoutNotifierStatusStillChanges() {
            OrderService silent = new OrderService(repository);
            givenOrder(1, "Pending", null, CUSTOMER_ID);

            String message = silent.changeStatus(1, "Pending", "Cancelled", admin);

            assertTrue(message.contains("not configured"));
        }

        @Test
        void missingCustomerEmailIsReported() {
            givenOrder(1, "Pending", null, CUSTOMER_ID);
            when(repository.findCustomerEmail(1)).thenReturn(" ");

            assertTrue(service.changeStatus(1, "Pending", "Cancelled", admin).contains("no email address"));
            when(repository.findCustomerEmail(1)).thenReturn(null);
            givenOrder(1, "Pending", null, CUSTOMER_ID);
            assertTrue(service.changeStatus(1, "Pending", "Cancelled", admin).contains("no email address"));
            verifyNoInteractions(notifier);
        }

        @Test
        void notifierFailureDoesNotUndoStatusChange() throws Exception {
            givenOrder(1, "Pending", null, CUSTOMER_ID);
            doThrow(new IllegalStateException("SMTP down")).when(notifier)
                    .sendStatusChangedEmail(anyString(), anyInt(), anyString(), anyString(), anyString(), anyString());

            String message = service.changeStatus(1, "Pending", "Cancelled", admin);

            assertTrue(message.contains("SMTP down"));
            verify(repository).updateStatus(1, "Pending", "Cancelled", null, null);
        }
    }

    @Nested
    class SearchAndView {

        @Test
        void adminSearchesAllOrders() {
            when(repository.search("Pending", 5, 10, null, null))
                    .thenReturn(Collections.singletonList(order(5, "Pending", null, 10)));

            List<OrderDTO> result = service.searchOrders(" pending ", admin, 5, 10);

            assertEquals(1, result.size());
            OrderDTO dto = result.get(0);
            assertEquals(5, dto.getOrderId());
            assertEquals("Pending", dto.getOrderStatus());
            assertEquals(new BigDecimal("12.00"), dto.getDeliveryFee());
        }

        @Test
        void customerAndDriverOnlySeeTheirOwnOrders() {
            service.searchOrders("Approved", customer, null, null);
            service.searchOrders("Approved", driver, null, null);

            verify(repository).search("Approved", null, null, CUSTOMER_ID, null);
            verify(repository).search("Approved", null, null, null, DRIVER_ID);
        }

        @Test
        void searchValidatesInput() {
            assertThrows(OrderException.class, () -> service.searchOrders("Pending", null, null, null));
            assertThrows(OrderException.class, () -> service.searchOrders(null, admin, null, null));
            assertThrows(OrderException.class, () -> service.searchOrders("Unknown", admin, null, null));
            assertThrows(OrderException.class, () -> service.searchOrders("Pending", admin, 0, null));
            assertThrows(OrderException.class, () -> service.searchOrders("Pending", admin, null, -1));
            assertThrows(OrderException.class, () -> service.searchOrders("Pending", customer, null, 3));
            assertThrows(OrderException.class,
                    () -> service.searchOrders("Pending", userWithRole("CHEF", "EMPLOYEE"), null, null));
        }

        @Test
        void allStatusesAreAccepted() {
            for (String status : new String[]{"Pending", "APPROVED", "out for delivery", "Completed", "cancelled"}) {
                service.searchOrders(status, admin, null, null);
            }
            verify(repository).search("Out For Delivery", null, null, null, null);
        }

        @Test
        void getOrderChecksOwnership() {
            when(repository.findById(1)).thenReturn(Optional.of(order(1, "Pending", DRIVER_ID, CUSTOMER_ID)));
            when(repository.findById(2)).thenReturn(Optional.of(order(2, "Pending", OTHER_DRIVER_ID, OTHER_CUSTOMER_ID)));
            when(repository.findById(3)).thenReturn(Optional.empty());

            assertEquals(1, service.getOrder(1, admin).getOrderId());
            assertEquals(1, service.getOrder(1, customer).getOrderId());
            assertEquals(1, service.getOrder(1, driver).getOrderId());
            assertThrows(OrderException.class, () -> service.getOrder(2, customer));
            assertThrows(OrderException.class, () -> service.getOrder(2, driver));
            assertThrows(OrderException.class, () -> service.getOrder(3, admin));
            assertThrows(OrderException.class, () -> service.getOrder(0, admin));
            assertThrows(OrderException.class, () -> service.getOrder(1, userWithRole("CHEF", "EMPLOYEE")));
            assertThrows(OrderException.class, () -> service.getOrder(1, null));
        }

        @Test
        void unauthorizedEmployeeCannotChangeStatus() {
            givenOrder(1, "Pending", null, CUSTOMER_ID);
            AuthenticatedUser chef = userWithRole("CHEF", "EMPLOYEE");
            when(repository.findById(1)).thenReturn(Optional.of(order(1, "Pending", null, CUSTOMER_ID)));

            assertThrows(OrderException.class, () -> service.changeStatus(1, "Pending", "Cancelled", chef));
        }

        @Test
        void roleHelpers() {
            assertTrue(service.isCustomer(customer));
            assertTrue(service.isCustomer(userWithRole("customer", "EMPLOYEE")));
            assertTrue(service.isCustomer(userWithRole("x", "customer")));
            assertFalse(service.isCustomer(null));
            assertFalse(service.isCustomer(admin));
            assertTrue(service.isDriverUser(driver));
            assertFalse(service.isDriverUser(null));
            assertFalse(service.isDriverUser(userWithRole(null, "EMPLOYEE")));
            assertFalse(service.canManageOrders(null));
            assertFalse(service.canManageOrders(userWithRole(null, "EMPLOYEE")));
        }

        @Test
        void changeStatusOfMissingOrderFails() {
            when(repository.findById(42)).thenReturn(Optional.empty());

            assertThrows(OrderException.class, () -> service.changeStatus(42, "Pending", "Approved", admin));
        }
    }

    @Nested
    class Delete {

        @Test
        void completedAndCancelledOrdersCanBeDeleted() {
            when(repository.findById(4)).thenReturn(Optional.of(order(4, "Completed", DRIVER_ID, CUSTOMER_ID)));
            when(repository.findById(5)).thenReturn(Optional.of(order(5, "Cancelled", null, CUSTOMER_ID)));
            when(repository.delete(anyInt())).thenReturn(true);

            service.deleteOrder(4, admin);
            service.deleteOrder(5, admin);

            verify(repository).delete(4);
            verify(repository).delete(5);
        }

        @Test
        void activeOrdersCannotBeDeleted() {
            when(repository.findById(1)).thenReturn(Optional.of(order(1, "Pending", null, CUSTOMER_ID)));

            assertThrows(OrderException.class, () -> service.deleteOrder(1, admin));
            verify(repository, never()).delete(anyInt());
        }

        @Test
        void onlyManagersCanDeleteAndFailuresAreReported() {
            when(repository.findById(4)).thenReturn(Optional.of(order(4, "Completed", DRIVER_ID, CUSTOMER_ID)));
            when(repository.findById(6)).thenReturn(Optional.empty());
            when(repository.delete(4)).thenReturn(false);

            assertThrows(OrderException.class, () -> service.deleteOrder(4, customer));
            assertThrows(OrderException.class, () -> service.deleteOrder(4, driver));
            assertThrows(OrderException.class, () -> service.deleteOrder(4, admin));
            assertThrows(OrderException.class, () -> service.deleteOrder(6, admin));
            assertThrows(OrderException.class, () -> service.deleteOrder(0, admin));
            verify(repository, never()).delete(6);
            verify(repository, never()).updateStatus(anyInt(), anyString(), anyString(), isNull(), isNull());
        }
    }
}
