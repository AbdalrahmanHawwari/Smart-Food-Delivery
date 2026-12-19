package com.mycompany.FoodDeliveryDashboard.application.services;

import com.mycompany.FoodDeliveryDashboard.application.dto.MealDTO;
import com.mycompany.FoodDeliveryDashboard.domain.entities.Meal;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.MealException;
import com.mycompany.FoodDeliveryDashboard.domain.interfaces.MealRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MealService {

    private final MealRepository repository;

    public MealService(MealRepository repository) {
        if (repository == null) {
            throw new IllegalArgumentException("MealRepository cannot be null.");
        }
        this.repository = repository;
    }

    public int addMeal(String name, BigDecimal price, String type, int restaurantsId) {
        try {
            return repository.add(new Meal(name, price, type, restaurantsId));
        } catch (IllegalArgumentException ex) {
            throw new MealException(ex.getMessage(), ex);
        }
    }

    public void updateMeal(int mealsId, String name, BigDecimal price,
                           String type, int restaurantsId) {
        if (mealsId <= 0) {
            throw new MealException("Meal ID must be greater than zero.");
        }
        try {
            repository.update(new Meal(mealsId, name, price, type, restaurantsId));
        } catch (IllegalArgumentException ex) {
            throw new MealException(ex.getMessage(), ex);
        }
    }

    public void deleteMeal(int mealsId) {
        if (mealsId <= 0) {
            throw new MealException("Meal ID must be greater than zero.");
        }
        repository.delete(mealsId);
    }

    public Optional<MealDTO> findMealById(int mealsId) {
        if (mealsId <= 0) {
            throw new MealException("Meal ID must be greater than zero.");
        }
        Optional<Meal> meal = repository.findById(mealsId);
        return meal.map(this::toDTO);
    }

    public List<MealDTO> getAllMeals() {
        return toDTOList(repository.findAll());
    }

    public List<MealDTO> getMealsByRestaurant(int restaurantsId) {
        if (restaurantsId <= 0) {
            throw new MealException("Restaurant ID must be greater than zero.");
        }
        return toDTOList(repository.findByRestaurantId(restaurantsId));
    }

    /**
     * Searches meals. Blank text filters and null IDs are ignored.
     */
    public List<MealDTO> searchMeals(Integer mealsId, String name, String type,
                                     Integer restaurantsId) {
        if (mealsId != null && mealsId <= 0) {
            throw new MealException("Meal ID must be greater than zero.");
        }
        if (restaurantsId != null && restaurantsId <= 0) {
            throw new MealException("Restaurant ID must be greater than zero.");
        }
        return toDTOList(repository.search(mealsId, name, type, restaurantsId));
    }

    private List<MealDTO> toDTOList(List<Meal> meals) {
        List<MealDTO> result = new ArrayList<MealDTO>();
        for (Meal meal : meals) {
            result.add(toDTO(meal));
        }
        return result;
    }

    private MealDTO toDTO(Meal meal) {
        return new MealDTO(
                meal.getMealsId(),
                meal.getMealsName(),
                meal.getPrice(),
                meal.getType(),
                meal.getRestaurantsId()
        );
    }
}
