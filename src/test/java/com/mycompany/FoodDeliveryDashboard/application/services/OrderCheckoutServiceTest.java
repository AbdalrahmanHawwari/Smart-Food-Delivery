package com.mycompany.FoodDeliveryDashboard.application.services;

import com.mycompany.FoodDeliveryDashboard.application.dto.RestaurantsDTO;
import com.mycompany.FoodDeliveryDashboard.domain.entities.AuthenticatedUser;
import com.mycompany.FoodDeliveryDashboard.domain.entities.OrderItemSelection;
import com.mycompany.FoodDeliveryDashboard.domain.entities.Restaurants;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.OrderException;
import com.mycompany.FoodDeliveryDashboard.domain.interfaces.OrderCreationRepository;
import com.mycompany.FoodDeliveryDashboard.domain.interfaces.OrderCreationRepository.OrderCreationResult;
import com.mycompany.FoodDeliveryDashboard.infrastructure.maps.DeliveryQuote;
import com.mycompany.FoodDeliveryDashboard.infrastructure.maps.SerpApiDistanceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link OrderCheckoutService} (US2.1 place an order, US4.2 delivery cost,
 * US2.3 delivery policies). The repository and the maps/distance service are mocked.
 */
class OrderCheckoutServiceTest {

    private static final String ADDRESS = "Rafidia, Nablus";

    private OrderCreationRepository repository;
    private SerpApiDistanceService maps;
    private OrderCheckoutService service;
    private RestaurantsDTO restaurant;
    private final AuthenticatedUser customer = new AuthenticatedUser(7, "CUSTOMER", "CUSTOMER");
    private final List<OrderItemSelection> items = Collections.singletonList(new OrderItemSelection(1, 2));

    @BeforeEach
    void setUp() {
        repository = mock(OrderCreationRepository.class);
        maps = mock(SerpApiDistanceService.class);
        service = new OrderCheckoutService(repository, maps);
        restaurant = new RestaurantsDTO(new Restaurants(3, "Pizza", "Street", "Nablus", 32.2, 35.2,
                LocalTime.MIDNIGHT, LocalTime.of(23, 59), "Active", "Open"));
    }

    private DeliveryQuote quote(int restaurantId, String address, String fee) {
        return new DeliveryQuote(restaurantId, address, "Nablus", "Nablus", 6000, new BigDecimal(fee));
    }

    @Test
    void constructorRequiresDependencies() {
        assertThrows(IllegalArgumentException.class, () -> new OrderCheckoutService(null, maps));
        assertThrows(IllegalArgumentException.class, () -> new OrderCheckoutService(repository, null));
    }

    @Test
    void deliveryQuoteComesFromMapsService() {
        DeliveryQuote expected = quote(3, ADDRESS, "12.00");
        when(maps.calculateQuote(restaurant, ADDRESS)).thenReturn(expected);

        assertSame(expected, service.calculateDeliveryQuote(restaurant, ADDRESS));
    }

    @Test
    void customerPlacesOrderWithDeliveryFeeIncluded() {
        OrderCreationResult result = new OrderCreationResult(15, new BigDecimal("50.00"),
                new BigDecimal("12.00"), new BigDecimal("62.00"));
        when(repository.createPendingOrder(7, 3, ADDRESS, new BigDecimal("12.00"), items)).thenReturn(result);

        OrderCreationResult placed = service.placeOrder(customer, restaurant, " " + ADDRESS + " ",
                quote(3, ADDRESS, "12.00"), items);

        assertEquals(15, placed.getOrderId());
        assertEquals(new BigDecimal("50.00"), placed.getMealsTotal());
        assertEquals(new BigDecimal("12.00"), placed.getDeliveryFee());
        assertEquals(new BigDecimal("62.00"), placed.getFinalTotal());
    }

    @Test
    void onlyCustomersCanOrder() {
        AuthenticatedUser admin = new AuthenticatedUser(1, "ADMIN", "EMPLOYEE");
        DeliveryQuote q = quote(3, ADDRESS, "12.00");

        assertThrows(OrderException.class, () -> service.placeOrder(null, restaurant, ADDRESS, q, items));
        assertThrows(OrderException.class, () -> service.placeOrder(admin, restaurant, ADDRESS, q, items));
        verify(repository, never()).createPendingOrder(anyInt(), anyInt(), any(), any(), any());
    }

    @Test
    void customerRecognizedByRoleOrAccountTypeText() {
        AuthenticatedUser byRole = mock(AuthenticatedUser.class);
        when(byRole.getRole()).thenReturn("customer");
        when(byRole.getAccountType()).thenReturn(null);
        AuthenticatedUser byType = mock(AuthenticatedUser.class);
        when(byType.getRole()).thenReturn(null);
        when(byType.getAccountType()).thenReturn(" Customer ");
        DeliveryQuote q = quote(3, ADDRESS, "12.00");

        service.placeOrder(byRole, restaurant, ADDRESS, q, items);
        service.placeOrder(byType, restaurant, ADDRESS, q, items);

        verify(repository, org.mockito.Mockito.times(2)).createPendingOrder(anyInt(), anyInt(), any(), any(), any());
    }

    @Test
    void quoteMustMatchRestaurantAddressAndMinimumFee() {
        assertThrows(OrderException.class, () -> service.placeOrder(customer, null, ADDRESS,
                quote(3, ADDRESS, "12.00"), items));
        assertThrows(OrderException.class, () -> service.placeOrder(customer, restaurant, ADDRESS, null, items));
        assertThrows(OrderException.class, () -> service.placeOrder(customer, restaurant, ADDRESS,
                quote(4, ADDRESS, "12.00"), items));
        assertThrows(OrderException.class, () -> service.placeOrder(customer, restaurant, "Other street",
                quote(3, ADDRESS, "12.00"), items));
        assertThrows(OrderException.class, () -> service.placeOrder(customer, restaurant, null,
                quote(3, ADDRESS, "12.00"), items));
        assertThrows(OrderException.class, () -> service.placeOrder(customer, restaurant, ADDRESS,
                quote(3, ADDRESS, "9.99"), items));
        verify(repository, never()).createPendingOrder(anyInt(), anyInt(), any(), any(), any());
    }
}
