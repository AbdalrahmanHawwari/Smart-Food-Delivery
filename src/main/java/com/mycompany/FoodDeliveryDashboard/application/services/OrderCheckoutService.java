package com.mycompany.FoodDeliveryDashboard.application.services;

import com.mycompany.FoodDeliveryDashboard.application.dto.RestaurantsDTO;
import com.mycompany.FoodDeliveryDashboard.domain.entities.AuthenticatedUser;
import com.mycompany.FoodDeliveryDashboard.domain.entities.OrderItemSelection;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.OrderException;
import com.mycompany.FoodDeliveryDashboard.domain.interfaces.OrderCreationRepository;
import com.mycompany.FoodDeliveryDashboard.infrastructure.maps.DeliveryQuote;
import com.mycompany.FoodDeliveryDashboard.infrastructure.maps.SerpApiDistanceService;
import java.util.List;

/** Application workflow for validating delivery distance and placing a food order. */
public final class OrderCheckoutService {
    private final OrderCreationRepository repository;
    private final SerpApiDistanceService mapsService;

    public OrderCheckoutService(OrderCreationRepository repository,
                                SerpApiDistanceService mapsService) {
        if (repository == null || mapsService == null) {
            throw new IllegalArgumentException("Checkout dependencies cannot be null.");
        }
        this.repository = repository;
        this.mapsService = mapsService;
    }

    public DeliveryQuote calculateDeliveryQuote(RestaurantsDTO restaurant, String deliveryAddress) {
        return mapsService.calculateQuote(restaurant, deliveryAddress);
    }

    public OrderCreationRepository.OrderCreationResult placeOrder(
            AuthenticatedUser user, RestaurantsDTO restaurant,
            String deliveryAddress, DeliveryQuote quote,
            List<OrderItemSelection> items) {
        if (user == null || !(user.isCustomer()
                || "CUSTOMER".equalsIgnoreCase(safe(user.getAccountType()))
                || "CUSTOMER".equalsIgnoreCase(safe(user.getRole())))) {
            throw new OrderException("Only a logged-in customer can place a food order.");
        }
        if (restaurant == null || quote == null) throw new OrderException("Calculate the delivery fee first.");
        if (quote.getRestaurantId() != restaurant.getRestaurantsId()) {
            throw new OrderException("The delivery quote belongs to a different restaurant.");
        }
        if (!quote.getDeliveryAddress().equals(deliveryAddress == null ? "" : deliveryAddress.trim())) {
            throw new OrderException("The delivery address changed. Recalculate the delivery fee.");
        }
        if (quote.getDeliveryFee().compareTo(new java.math.BigDecimal("10.00")) < 0) {
            throw new OrderException("Delivery fee must be at least 10.00 ILS.");
        }
        return repository.createPendingOrder(
                user.getUserId(), restaurant.getRestaurantsId(),
                quote.getDeliveryAddress(), quote.getDeliveryFee(), items);
    }

    private String safe(String value) { return value == null ? "" : value.trim(); }
}
