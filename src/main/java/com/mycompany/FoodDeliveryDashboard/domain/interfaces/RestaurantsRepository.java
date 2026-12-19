package com.mycompany.FoodDeliveryDashboard.domain.interfaces;

import com.mycompany.FoodDeliveryDashboard.domain.entities.Restaurants;
import java.util.List;
import java.util.Optional;

public interface RestaurantsRepository {
    int add(Restaurants restaurant);
    void update(Restaurants restaurant);
    void delete(int restaurantId);
    void deactivate(int restaurantId);
    void updateStatus(int restaurantId, String status, String mode);
    void updateMode(int restaurantId, String mode);
    Optional<Restaurants> findById(int restaurantId);
    List<Restaurants> findAll();
    List<Restaurants> search(Integer restaurantId, String restaurantName, String restaurantStatus);
    List<Restaurants> findActiveAndOpen();
}
