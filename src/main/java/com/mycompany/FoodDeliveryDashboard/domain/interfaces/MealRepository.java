package com.mycompany.FoodDeliveryDashboard.domain.interfaces;

import com.mycompany.FoodDeliveryDashboard.domain.entities.Meal;
import java.util.List;
import java.util.Optional;

public interface MealRepository {

    int add(Meal meal);
    void update(Meal meal);
    void delete(int mealsId);
    Optional<Meal> findById(int mealsId);
    List<Meal> findAll();
    List<Meal> findByRestaurantId(int restaurantsId);
}
