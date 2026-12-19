package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.dto.OrderDTO;
import com.mycompany.FoodDeliveryDashboard.application.services.OrderService;
import com.mycompany.FoodDeliveryDashboard.domain.entities.AuthenticatedUser;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.OrderException;
import com.mycompany.FoodDeliveryDashboard.infrastructure.notifications.OrderEmailNotifier;
import com.mycompany.FoodDeliveryDashboard.persistence.repositories.JdbcOrderRepository;
import com.mycompany.FoodDeliveryDashboard.testsupport.Gui;
import com.mycompany.FoodDeliveryDashboard.testsupport.TestDatabase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JTable;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * GUI tests for the order screens: admins approve/deliver/cancel/delete orders,
 * customers cancel their own orders and drivers mark orders as delivered.
 * The e-mail service is a Mockito mock, so no e-mails are sent.
 */
class OrdersGuiTest {

    private final AuthenticatedUser admin = new AuthenticatedUser(TestDatabase.ADMIN_ID, "ADMIN", "EMPLOYEE");
    private final AuthenticatedUser customer =
            new AuthenticatedUser(TestDatabase.CUSTOMER_ID, "CUSTOMER", "CUSTOMER");
    private final AuthenticatedUser driver =
            new AuthenticatedUser(TestDatabase.BUSY_DRIVER_ID, "DRIVER", "EMPLOYEE");
    private OrderEmailNotifier notifier;
    private OrderService service;

    @BeforeEach
    void setUp() {
        Gui.assumeDisplay();
        TestDatabase.resetAndSeed();
        Gui.clearMessages();
        notifier = mock(OrderEmailNotifier.class);
        service = new OrderService(new JdbcOrderRepository(), notifier);
    }

    @AfterEach
    void tearDown() {
        Gui.disposeAll();
    }

    private static String status(int orderId) {
        return (String) TestDatabase.queryValue("SELECT order_status FROM public.orders1 WHERE order_id=" + orderId);
    }

    private static JButton button(OrderStatusPanel panel, String name) {
        return Gui.field(panel, name);
    }

    private static <T extends OrderStatusPanel> T showPanel(T panel) {
        Gui.show(panel);
        Gui.selectRow(panel, "table", 0);
        return panel;
    }

    @Test
    void adminApprovesPendingOrderAndCustomerIsNotified() throws Exception {
        Orders_Pending_Requests pending = showPanel(Gui.create(() -> new Orders_Pending_Requests(service, admin)));
        assertEquals("Approve + Assign Driver", button(pending, "primaryButton").getText());
        assertEquals(1, ((JTable) Gui.field(pending, "table")).getRowCount());

        Gui.click(button(pending, "primaryButton"));

        assertEquals("Approved", status(TestDatabase.PENDING_ORDER_ID));
        verify(notifier).sendStatusChangedEmail(eq(TestDatabase.CUSTOMER_EMAIL), eq(1), eq("Pending"),
                eq("Approved"), anyString(), anyString());
        assertTrue(Gui.shown("email notification was sent"));
    }

    @Test
    void adminRejectsPendingOrder() {
        Orders_Pending_Requests pending = showPanel(Gui.create(() -> new Orders_Pending_Requests(service, admin)));

        Gui.click(button(pending, "secondaryButton"));

        assertEquals("Cancelled", status(TestDatabase.PENDING_ORDER_ID));
    }

    @Test
    void answeringNoChangesNothing() {
        Orders_Pending_Requests pending = showPanel(Gui.create(() -> new Orders_Pending_Requests(service, admin)));
        Gui.answerYes(false);

        Gui.click(button(pending, "primaryButton"));

        assertEquals("Pending", status(TestDatabase.PENDING_ORDER_ID));
    }

    @Test
    void approvedOrderStartsDeliveryThenIsDelivered() {
        Orders_Approved_Requests approved = showPanel(Gui.create(() -> new Orders_Approved_Requests(service, admin)));
        Gui.click(button(approved, "primaryButton"));
        assertEquals("Out For Delivery", status(TestDatabase.APPROVED_ORDER_ID));

        Orders_Active active = showPanel(Gui.create(() -> new Orders_Active(service, admin)));
        Gui.click(button(active, "primaryButton"));
        assertEquals("Completed", status(TestDatabase.OUT_FOR_DELIVERY_ORDER_ID));
    }

    @Test
    void adminCancelsApprovedAndActiveOrders() {
        Orders_Approved_Requests approved = showPanel(Gui.create(() -> new Orders_Approved_Requests(service, admin)));
        Gui.click(button(approved, "secondaryButton"));
        assertEquals("Cancelled", status(TestDatabase.APPROVED_ORDER_ID));

        Orders_Active active = showPanel(Gui.create(() -> new Orders_Active(service, admin)));
        Gui.click(button(active, "secondaryButton"));
        assertEquals("Cancelled", status(TestDatabase.OUT_FOR_DELIVERY_ORDER_ID));
    }

    @Test
    void cancelledOrderIsRestoredOrDeleted() {
        Orders_Cancelled_Requests cancelled =
                showPanel(Gui.create(() -> new Orders_Cancelled_Requests(service, admin)));
        Gui.click(button(cancelled, "primaryButton"));
        assertEquals("Approved", status(TestDatabase.CANCELLED_ORDER_ID));

        TestDatabase.execute("UPDATE public.orders1 SET order_status='Cancelled', employee_id=NULL WHERE order_id=5");
        Gui.click(button(cancelled, "searchButton"));
        Gui.selectRow(cancelled, "table", 0);
        Gui.click(button(cancelled, "secondaryButton"));
        assertEquals(null, status(TestDatabase.CANCELLED_ORDER_ID));
    }

    @Test
    void completedOrderCanBeDeleted() {
        Orders_Completed_Requests completed =
                showPanel(Gui.create(() -> new Orders_Completed_Requests(service, admin)));

        Gui.click(button(completed, "primaryButton"));

        assertEquals(null, status(TestDatabase.COMPLETED_ORDER_ID));
        assertTrue(Gui.shown("Order deleted successfully."));
    }

    @Test
    void customerCancelsOwnOrderButNotOutForDelivery() {
        Orders_Pending_Requests pending =
                showPanel(Gui.create(() -> new Orders_Pending_Requests(service, customer)));
        assertFalse(button(pending, "primaryButton").isVisible());
        assertEquals("Cancel My Order", button(pending, "secondaryButton").getText());

        Gui.click(button(pending, "secondaryButton"));
        assertEquals("Cancelled", status(TestDatabase.PENDING_ORDER_ID));

        Orders_Active active = showPanel(Gui.create(() -> new Orders_Active(service, customer)));
        assertFalse(button(active, "secondaryButton").isVisible());
    }

    @Test
    void driverMarksOwnOrderDelivered() {
        Orders_Active active = showPanel(Gui.create(() -> new Orders_Active(service, driver)));
        assertEquals("Mark Delivered", button(active, "primaryButton").getText());

        Gui.click(button(active, "primaryButton"));

        assertEquals("Completed", status(TestDatabase.OUT_FOR_DELIVERY_ORDER_ID));
    }

    @Test
    void searchValidationAndMissingSelection() {
        Orders_Pending_Requests pending = Gui.create(() -> new Orders_Pending_Requests(service, admin));
        Gui.show(pending);

        Gui.click(button(pending, "primaryButton"));
        assertTrue(Gui.shown("Please select an order first."));

        Gui.type(pending, "orderIdField", "abc");
        Gui.click(button(pending, "searchButton"));
        assertTrue(Gui.shown("Order ID must be a positive whole number."));
        Gui.type(pending, "orderIdField", "");
        Gui.type(pending, "customerIdField", "1");
        Gui.click(button(pending, "searchButton"));
        assertEquals(1, ((JTable) Gui.field(pending, "table")).getRowCount());
        pending.refreshOrdersTable();
    }

    @Test
    void orderDetailsDialogShowsItemsAndTotals() {
        Orders_Pending_Requests pending = showPanel(Gui.create(() -> new Orders_Pending_Requests(service, admin)));

        Gui.click(button(pending, "detailsButton"));
        OrderItemsViewDialog dialog = Gui.create(() -> new OrderItemsViewDialog(null, service, admin, 1));

        String text = Gui.labelsText(dialog.getContentPane());
        assertTrue(text.contains("Meals: 60.50"), text);
        assertTrue(text.contains("Delivery: 12.00"), text);
        assertTrue(text.contains("Total: 72.50"), text);
        assertThrows(IllegalArgumentException.class, () -> new OrderItemsViewDialog(null, null, admin, 1));
        assertThrows(OrderException.class, () -> new OrderItemsViewDialog(null, service, customer, 999));
    }

    @Test
    void errorsFromServiceAreShown() {
        OrderService failing = mock(OrderService.class);
        when(failing.canManageOrders(any())).thenReturn(true);
        OrderDTO order = new OrderDTO(7, "Pending", null, null, null, null, null, null);
        when(failing.searchOrders(anyString(), any(), any(), any())).thenReturn(Collections.singletonList(order));
        when(failing.changeStatus(anyInt(), anyString(), anyString(), any()))
                .thenThrow(new OrderException("No free driver"));
        when(failing.getOrder(anyInt(), any())).thenThrow(new OrderException("Hidden order"));
        org.mockito.Mockito.doThrow(new OrderException("Cannot delete"))
                .when(failing).deleteOrder(anyInt(), any());

        Orders_Pending_Requests pending = showPanel(Gui.create(() -> new Orders_Pending_Requests(failing, admin)));
        Gui.click(button(pending, "primaryButton"));
        Gui.click(button(pending, "detailsButton"));
        Orders_Completed_Requests completed =
                showPanel(Gui.create(() -> new Orders_Completed_Requests(failing, admin)));
        Gui.click(button(completed, "primaryButton"));

        when(failing.searchOrders(anyString(), any(), any(), any())).thenThrow(new OrderException("DB down"));
        Gui.click(button(pending, "searchButton"));

        assertTrue(Gui.shown("No free driver"));
        assertTrue(Gui.shown("Hidden order"));
        assertTrue(Gui.shown("Cannot delete"));
        assertTrue(Gui.shown("DB down"));
        assertTrue(Gui.labelsText(pending).contains("Pending Requests"));
    }

    @Test
    void ordersFrameForEveryRole() {
        JFrame parent = Gui.visible(Gui.create(() -> new JFrame("parent")));
        Orders adminOrders = Gui.visible(Gui.create(() -> new Orders(parent, admin)));
        Gui.explore(adminOrders.getContentPane(), "", "1");

        Orders customerOrders = Gui.visible(Gui.create(() -> new Orders(null, TestDatabase.CUSTOMER_ID, "customer")));
        Gui.explore(customerOrders.getContentPane(), "");

        Orders driverOrders = Gui.visible(Gui.create(() -> new Orders(null, TestDatabase.BUSY_DRIVER_ID, "DRIVER")));
        Gui.explore(driverOrders.getContentPane(), "");

        assertThrows(IllegalArgumentException.class, () -> new Orders(null, null));
        assertThrows(IllegalArgumentException.class, () -> new Orders_Pending_Requests(null, admin));
        assertThrows(IllegalArgumentException.class, () -> new Orders_Pending_Requests(service, null));
    }
}
