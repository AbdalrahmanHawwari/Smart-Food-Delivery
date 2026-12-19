package com.mycompany.FoodDeliveryDashboard.persistence.repositories;

import com.mycompany.FoodDeliveryDashboard.domain.entities.Order;
import com.mycompany.FoodDeliveryDashboard.domain.entities.OrderItem;
import com.mycompany.FoodDeliveryDashboard.domain.entities.OrderItemSelection;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.OrderException;
import com.mycompany.FoodDeliveryDashboard.domain.interfaces.OrderCreationRepository.OrderCreationResult;
import com.mycompany.FoodDeliveryDashboard.testsupport.TestDatabase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static com.mycompany.FoodDeliveryDashboard.testsupport.TestDatabase.APPROVED_ORDER_ID;
import static com.mycompany.FoodDeliveryDashboard.testsupport.TestDatabase.BURGER_MEAL_ID;
import static com.mycompany.FoodDeliveryDashboard.testsupport.TestDatabase.BUSY_DRIVER_ID;
import static com.mycompany.FoodDeliveryDashboard.testsupport.TestDatabase.CANCELLED_ORDER_ID;
import static com.mycompany.FoodDeliveryDashboard.testsupport.TestDatabase.CLOSED_RESTAURANT_ID;
import static com.mycompany.FoodDeliveryDashboard.testsupport.TestDatabase.COMPLETED_ORDER_ID;
import static com.mycompany.FoodDeliveryDashboard.testsupport.TestDatabase.CUSTOMER_ID;
import static com.mycompany.FoodDeliveryDashboard.testsupport.TestDatabase.FREE_DRIVER_ID;
import static com.mycompany.FoodDeliveryDashboard.testsupport.TestDatabase.FRIES_MEAL_ID;
import static com.mycompany.FoodDeliveryDashboard.testsupport.TestDatabase.INACTIVE_CUSTOMER_ID;
import static com.mycompany.FoodDeliveryDashboard.testsupport.TestDatabase.INACTIVE_RESTAURANT_ID;
import static com.mycompany.FoodDeliveryDashboard.testsupport.TestDatabase.OPEN_RESTAURANT_ID;
import static com.mycompany.FoodDeliveryDashboard.testsupport.TestDatabase.OTHER_RESTAURANT_MEAL_ID;
import static com.mycompany.FoodDeliveryDashboard.testsupport.TestDatabase.OUT_FOR_DELIVERY_ORDER_ID;
import static com.mycompany.FoodDeliveryDashboard.testsupport.TestDatabase.PENDING_ORDER_ID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Integration tests for the order repositories against a real PostgreSQL test database:
 * placing an order (US2.1/US2.2), driver assignment (US3.1), status updates (US4.1) and order items.
 */
class JdbcOrderRepositoriesTest {

    private static final BigDecimal FEE = new BigDecimal("12.00");

    private final JdbcOrderRepository orders = new JdbcOrderRepository();
    private final JdbcOrderCreationRepository creation = new JdbcOrderCreationRepository();
    private final JdbcOrderItemsRepository items = new JdbcOrderItemsRepository();

    @BeforeEach
    void setUp() {
        TestDatabase.resetAndSeed();
    }

    @Test
    void placingAnOrderCreatesPendingRecordWithCorrectTotal() {
        OrderCreationResult result = creation.createPendingOrder(CUSTOMER_ID, OPEN_RESTAURANT_ID, "Rafidia", FEE,
                Arrays.asList(new OrderItemSelection(BURGER_MEAL_ID, 2), new OrderItemSelection(FRIES_MEAL_ID, 1)));

        assertEquals(new BigDecimal("60.50"), result.getMealsTotal());
        assertEquals(FEE, result.getDeliveryFee());
        assertEquals(new BigDecimal("72.50"), result.getFinalTotal());
        Order saved = orders.findById(result.getOrderId()).orElseThrow(AssertionError::new);
        assertEquals("Pending", saved.getOrderStatus());
        assertNull(saved.getEmployeeId());
        assertEquals(2, items.findByOrderId(result.getOrderId()).size());
    }

    @Test
    void invalidOrdersAreRejected() {
        List<OrderItemSelection> one = Collections.singletonList(new OrderItemSelection(BURGER_MEAL_ID, 1));

        assertThrows(OrderException.class, () -> creation.createPendingOrder(CUSTOMER_ID, OPEN_RESTAURANT_ID,
                "A", FEE, Collections.<OrderItemSelection>emptyList()));
        assertThrows(OrderException.class, () -> creation.createPendingOrder(CUSTOMER_ID, OPEN_RESTAURANT_ID,
                "A", FEE, null));
        assertThrows(OrderException.class, () -> creation.createPendingOrder(CUSTOMER_ID, OPEN_RESTAURANT_ID,
                "A", new BigDecimal("5"), one));
        assertThrows(OrderException.class, () -> creation.createPendingOrder(CUSTOMER_ID, OPEN_RESTAURANT_ID,
                "A", null, one));
        assertThrows(OrderException.class, () -> creation.createPendingOrder(0, OPEN_RESTAURANT_ID, "A", FEE, one));
        assertThrows(OrderException.class, () -> creation.createPendingOrder(CUSTOMER_ID, 0, "A", FEE, one));
    }

    @Test
    void restaurantAndCustomerRulesAreChecked() {
        List<OrderItemSelection> one = Collections.singletonList(new OrderItemSelection(BURGER_MEAL_ID, 1));

        assertThrows(OrderException.class, () -> creation.createPendingOrder(CUSTOMER_ID, 99, "A", FEE, one));
        assertThrows(OrderException.class,
                () -> creation.createPendingOrder(CUSTOMER_ID, INACTIVE_RESTAURANT_ID, "A", FEE, one));
        assertThrows(OrderException.class,
                () -> creation.createPendingOrder(CUSTOMER_ID, CLOSED_RESTAURANT_ID, "A", FEE, one));
        assertThrows(OrderException.class,
                () -> creation.createPendingOrder(INACTIVE_CUSTOMER_ID, OPEN_RESTAURANT_ID, "A", FEE, one));
    }

    @Test
    void cartItemRulesAreChecked() {
        assertThrows(OrderException.class, () -> creation.createPendingOrder(CUSTOMER_ID, OPEN_RESTAURANT_ID, "A",
                FEE, Arrays.asList(new OrderItemSelection(BURGER_MEAL_ID, 1), null)));
        assertThrows(OrderException.class, () -> creation.createPendingOrder(CUSTOMER_ID, OPEN_RESTAURANT_ID, "A",
                FEE, Arrays.asList(new OrderItemSelection(BURGER_MEAL_ID, 1), new OrderItemSelection(BURGER_MEAL_ID, 2))));
        assertThrows(OrderException.class, () -> creation.createPendingOrder(CUSTOMER_ID, OPEN_RESTAURANT_ID, "A",
                FEE, Collections.singletonList(new OrderItemSelection(999, 1))));
        assertThrows(OrderException.class, () -> creation.createPendingOrder(CUSTOMER_ID, OPEN_RESTAURANT_ID, "A",
                FEE, Collections.singletonList(new OrderItemSelection(OTHER_RESTAURANT_MEAL_ID, 1))));
        assertEquals(5L, ((Number) TestDatabase.queryValue("SELECT COUNT(*) FROM public.orders")).longValue(),
                "failed orders must be rolled back");
    }

    @Test
    void searchRespectsStatusAndScopes() {
        assertEquals(1, orders.search("pending", null, null, null, null).size());
        assertEquals(1, orders.search("Approved", APPROVED_ORDER_ID, CUSTOMER_ID, CUSTOMER_ID, BUSY_DRIVER_ID).size());
        assertTrue(orders.search("Approved", null, null, null, FREE_DRIVER_ID).isEmpty());
        Order order = orders.search("Out For Delivery", null, null, null, null).get(0);
        assertEquals(BUSY_DRIVER_ID, order.getEmployeeId());
        assertEquals(new BigDecimal("14.00"), order.getDeliveryFee());
        assertEquals(OPEN_RESTAURANT_ID, order.getRestaurantsId());
    }

    @Test
    void approvingAssignsFirstAvailableDriver() {
        assertTrue(orders.assignAvailableDriverAndUpdateStatus(PENDING_ORDER_ID, "Pending", "Approved"));

        Order approved = orders.findById(PENDING_ORDER_ID).get();
        assertEquals("Approved", approved.getOrderStatus());
        assertEquals(FREE_DRIVER_ID, approved.getEmployeeId());
    }

    @Test
    void approvingFailsWhenNoDriverIsFree() {
        TestDatabase.execute("UPDATE public.employee1 SET status = 'inactive' WHERE employee_id = 3");

        assertThrows(OrderException.class,
                () -> orders.assignAvailableDriverAndUpdateStatus(PENDING_ORDER_ID, "Pending", "Approved"));
        assertEquals("Pending", orders.findById(PENDING_ORDER_ID).get().getOrderStatus());
    }

    @Test
    void approvingStaleOrderReturnsFalse() {
        assertFalse(orders.assignAvailableDriverAndUpdateStatus(PENDING_ORDER_ID, "Approved", "Out For Delivery"));
    }

    @Test
    void statusUpdateUsesExpectedStatusAndScope() {
        assertTrue(orders.updateStatus(APPROVED_ORDER_ID, "Approved", "Out For Delivery", null, null));
        assertFalse(orders.updateStatus(APPROVED_ORDER_ID, "Approved", "Cancelled", null, null));
        assertTrue(orders.updateStatus(OUT_FOR_DELIVERY_ORDER_ID, "Out For Delivery", "Completed", CUSTOMER_ID,
                BUSY_DRIVER_ID));
        assertFalse(orders.updateStatus(PENDING_ORDER_ID, "Pending", "Cancelled", 99, null));
    }

    @Test
    void customerEmailAndDelete() {
        assertEquals(TestDatabase.CUSTOMER_EMAIL, orders.findCustomerEmail(PENDING_ORDER_ID));
        assertNull(orders.findCustomerEmail(999));

        assertTrue(orders.delete(COMPLETED_ORDER_ID));
        assertFalse(orders.findById(COMPLETED_ORDER_ID).isPresent());
        assertFalse(orders.delete(999));
    }

    @Test
    void orderItemsAreReadInOrder() {
        List<OrderItem> list = items.findByOrderId(PENDING_ORDER_ID);

        assertEquals(2, list.size());
        assertEquals("Burger", list.get(0).getMealsName());
        assertEquals(new BigDecimal("50.00"), list.get(0).getTotalPrice());
        assertTrue(items.findByOrderId(CANCELLED_ORDER_ID + 100).isEmpty());
    }

    @Test
    void databaseErrorsAreWrapped() {
        TestDatabase.execute("DROP VIEW public.orders1; DROP VIEW public.customer; DROP VIEW public.employee; "
                + "ALTER TABLE public.order_items RENAME TO order_items_off; "
                + "ALTER TABLE public.orders RENAME TO orders_off; ALTER TABLE public.meals RENAME TO meals_off");
        List<OrderItemSelection> one = Collections.singletonList(new OrderItemSelection(BURGER_MEAL_ID, 1));

        assertThrows(OrderException.class, () -> orders.search("Pending", null, null, null, null));
        assertThrows(OrderException.class, () -> orders.findById(1));
        assertThrows(OrderException.class, () -> orders.assignAvailableDriverAndUpdateStatus(1, "Pending", "Approved"));
        assertThrows(OrderException.class, () -> orders.updateStatus(1, "Pending", "Approved", null, null));
        assertThrows(OrderException.class, () -> orders.findCustomerEmail(1));
        assertThrows(OrderException.class, () -> orders.delete(1));
        assertThrows(OrderException.class, () -> items.findByOrderId(1));
        assertThrows(OrderException.class,
                () -> creation.createPendingOrder(CUSTOMER_ID, OPEN_RESTAURANT_ID, "A", FEE, one));
    }
}
