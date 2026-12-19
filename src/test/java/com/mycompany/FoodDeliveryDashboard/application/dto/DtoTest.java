package com.mycompany.FoodDeliveryDashboard.application.dto;

import com.mycompany.FoodDeliveryDashboard.domain.entities.Restaurants;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for all data transfer objects (DTOs).
 */
class DtoTest {

    @Test
    void restaurantsDtoCopiesEntity() {
        LocalTime open = LocalTime.of(9, 0);
        LocalTime close = LocalTime.of(21, 0);
        Restaurants entity = new Restaurants(8, "Shawarma", "Center", "Ramallah", 31.9, 35.2,
                open, close, "Active", "Open");

        RestaurantsDTO dto = new RestaurantsDTO(entity);

        assertEquals(8, dto.getRestaurantsId());
        assertEquals("Shawarma", dto.getRestaurantsName());
        assertEquals("Center", dto.getLocation());
        assertEquals("Ramallah", dto.getCity());
        assertEquals(31.9, dto.getLatitude());
        assertEquals(35.2, dto.getLongitude());
        assertEquals(open, dto.getOpeningTime());
        assertEquals(close, dto.getClosingTime());
        assertEquals("Active", dto.getRestaurantStatus());
        assertEquals("Open", dto.getRestaurantMode());
        assertThrows(IllegalArgumentException.class, () -> new RestaurantsDTO(null));
    }

    @Test
    void customerDtoKeepsValues() {
        CustomerDTO dto = new CustomerDTO(1, "Ali", "Saleh", "a@b.com", "0599", "M", "active");

        assertEquals(1, dto.getCustomerId());
        assertEquals("Ali", dto.getFirstName());
        assertEquals("Saleh", dto.getLastName());
        assertEquals("a@b.com", dto.getEmail());
        assertEquals("0599", dto.getPhone());
        assertEquals("M", dto.getGender());
        assertEquals("active", dto.getStatus());
    }

    @Test
    void employeeDtoKeepsValues() {
        LocalDate hired = LocalDate.of(2023, 5, 1);
        EmployeeDTO dto = new EmployeeDTO(2, "Sara", "Ali", "s@a.com", "0599", "driver", hired, 1500, "F", "active");

        assertEquals(2, dto.getEmployeeId());
        assertEquals("Sara", dto.getFirstName());
        assertEquals("Ali", dto.getLastName());
        assertEquals("s@a.com", dto.getEmail());
        assertEquals("0599", dto.getPhone());
        assertEquals("driver", dto.getJob());
        assertEquals(hired, dto.getHireDate());
        assertEquals(1500, dto.getSalary());
        assertEquals("F", dto.getGender());
        assertEquals("active", dto.getStatus());
    }

    @Test
    void mealDtoKeepsValues() {
        MealDTO dto = new MealDTO(3, "Burger", new BigDecimal("25"), "Main", 1);

        assertEquals(3, dto.getMealsId());
        assertEquals("Burger", dto.getMealsName());
        assertEquals(new BigDecimal("25"), dto.getPrice());
        assertEquals("Main", dto.getType());
        assertEquals(1, dto.getRestaurantsId());
    }

    @Test
    void orderDtoKeepsValues() {
        LocalDateTime date = LocalDateTime.of(2026, 1, 1, 10, 0);
        OrderDTO dto = new OrderDTO(4, "Pending", "Nablus", date, 2, 3, new BigDecimal("12"), 1);

        assertEquals(4, dto.getOrderId());
        assertEquals("Pending", dto.getOrderStatus());
        assertEquals("Nablus", dto.getLocation());
        assertEquals(date, dto.getOrderDate());
        assertEquals(2, dto.getEmployeeId());
        assertEquals(3, dto.getCustomerId());
        assertEquals(new BigDecimal("12"), dto.getDeliveryFee());
        assertEquals(1, dto.getRestaurantsId());
    }

    @Test
    void orderItemDtoKeepsValues() {
        OrderItemDTO dto = new OrderItemDTO(1, 4, 3, "Burger", 2, new BigDecimal("25"), new BigDecimal("50"));

        assertEquals(1, dto.getOrderItemId());
        assertEquals(4, dto.getOrderId());
        assertEquals(3, dto.getMealsId());
        assertEquals("Burger", dto.getMealsName());
        assertEquals(2, dto.getQuantity());
        assertEquals(new BigDecimal("25"), dto.getUnitPrice());
        assertEquals(new BigDecimal("50"), dto.getTotalPrice());
    }
}
