package com.mycompany.FoodDeliveryDashboard.domain.entities;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for {@link Meal}, {@link Order}, {@link OrderItem}, {@link OrderItemSelection}
 * and {@link Employee}.
 */
class OrderAndMealEntitiesTest {

    @Test
    void mealTrimsValuesAndKeepsPrice() {
        Meal meal = new Meal(4, " Burger ", new BigDecimal("25.00"), " Main ", 2);

        assertEquals(4, meal.getMealsId());
        assertEquals("Burger", meal.getMealsName());
        assertEquals(new BigDecimal("25.00"), meal.getPrice());
        assertEquals("Main", meal.getType());
        assertEquals(2, meal.getRestaurantsId());
        assertEquals(0, new Meal("Fries", BigDecimal.TEN, "Side", 1).getMealsId());
    }

    @Test
    void mealRejectsInvalidValues() {
        BigDecimal price = BigDecimal.ONE;
        assertThrows(IllegalArgumentException.class, () -> new Meal(-1, "A", price, "T", 1));
        assertThrows(IllegalArgumentException.class, () -> new Meal(1, null, price, "T", 1));
        assertThrows(IllegalArgumentException.class, () -> new Meal(1, " ", price, "T", 1));
        assertThrows(IllegalArgumentException.class, () -> new Meal(1, "A", null, "T", 1));
        assertThrows(IllegalArgumentException.class, () -> new Meal(1, "A", BigDecimal.ZERO, "T", 1));
        assertThrows(IllegalArgumentException.class, () -> new Meal(1, "A", new BigDecimal("-2"), "T", 1));
        assertThrows(IllegalArgumentException.class, () -> new Meal(1, "A", price, null, 1));
        assertThrows(IllegalArgumentException.class, () -> new Meal(1, "A", price, "", 1));
        assertThrows(IllegalArgumentException.class, () -> new Meal(1, "A", price, "T", 0));
    }

    @Test
    void orderItemSelectionRequiresPositiveValues() {
        OrderItemSelection selection = new OrderItemSelection(3, 2);

        assertEquals(3, selection.getMealsId());
        assertEquals(2, selection.getQuantity());
        assertThrows(IllegalArgumentException.class, () -> new OrderItemSelection(0, 1));
        assertThrows(IllegalArgumentException.class, () -> new OrderItemSelection(1, 0));
    }

    @Test
    void orderStoresAllFields() {
        LocalDateTime date = LocalDateTime.of(2026, 12, 1, 12, 0);
        Order order = new Order(1, "Pending", "Nablus", date, 5, 7, new BigDecimal("12.00"), 3);

        assertEquals(1, order.getOrderId());
        assertEquals("Pending", order.getOrderStatus());
        assertEquals("Nablus", order.getLocation());
        assertEquals(date, order.getOrderDate());
        assertEquals(5, order.getEmployeeId());
        assertEquals(7, order.getCustomerId());
        assertEquals(new BigDecimal("12.00"), order.getDeliveryFee());
        assertEquals(3, order.getRestaurantsId());
        assertNull(new Order(2, "Pending", null, null, null, null, null, null).getEmployeeId());
    }

    @Test
    void orderItemStoresAllFields() {
        OrderItem item = new OrderItem(1, 2, 3, "Burger", 2, new BigDecimal("25"), new BigDecimal("50"));

        assertEquals(1, item.getOrderItemId());
        assertEquals(2, item.getOrderId());
        assertEquals(3, item.getMealsId());
        assertEquals("Burger", item.getMealsName());
        assertEquals(2, item.getQuantity());
        assertEquals(new BigDecimal("25"), item.getUnitPrice());
        assertEquals(new BigDecimal("50"), item.getTotalPrice());
    }

    @Test
    void employeeStoresFieldsAndSettersWork() {
        LocalDate hired = LocalDate.of(2024, 1, 1);
        Employee e = new Employee(1, "Sara", "Ali", "s@a.com", "0599", "F", "admin", hired, 2500, "h", "active");

        assertEquals(1, e.getEmployeeId());
        assertEquals("Sara", e.getFirstName());
        assertEquals("Ali", e.getLastName());
        assertEquals("s@a.com", e.getEmail());
        assertEquals("0599", e.getPhone());
        assertEquals("F", e.getGender());
        assertEquals("admin", e.getJob());
        assertEquals(hired, e.getHireDate());
        assertEquals(2500, e.getSalary());
        assertEquals("h", e.getPasswordHash());
        assertEquals("active", e.getStatus());

        e.setEmployeeId(9);
        e.setPasswordHash("h2");
        e.setStatus("inactive");
        assertEquals(9, e.getEmployeeId());
        assertEquals("h2", e.getPasswordHash());
        assertEquals("inactive", e.getStatus());
    }
}
