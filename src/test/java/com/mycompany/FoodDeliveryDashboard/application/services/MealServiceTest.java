package com.mycompany.FoodDeliveryDashboard.application.services;

import com.mycompany.FoodDeliveryDashboard.application.dto.MealDTO;
import com.mycompany.FoodDeliveryDashboard.domain.entities.Meal;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.MealException;
import com.mycompany.FoodDeliveryDashboard.domain.interfaces.MealRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link MealService} (US1.3 - restaurant menu: available items and prices).
 */
class MealServiceTest {

    private MealRepository repository;
    private MealService service;

    @BeforeEach
    void setUp() {
        repository = mock(MealRepository.class);
        service = new MealService(repository);
    }

    @Test
    void constructorRejectsNullRepository() {
        assertThrows(IllegalArgumentException.class, () -> new MealService(null));
    }

    @Test
    void addMealSavesTrimmedMeal() {
        when(repository.add(any(Meal.class))).thenReturn(11);

        assertEquals(11, service.addMeal(" Burger ", new BigDecimal("25.00"), "Main", 1));

        ArgumentCaptor<Meal> captor = ArgumentCaptor.forClass(Meal.class);
        verify(repository).add(captor.capture());
        assertEquals("Burger", captor.getValue().getMealsName());
        assertEquals(new BigDecimal("25.00"), captor.getValue().getPrice());
    }

    @Test
    void addMealWithInvalidDataThrowsMealException() {
        MealException ex = assertThrows(MealException.class,
                () -> service.addMeal("Burger", BigDecimal.ZERO, "Main", 1));
        assertEquals("Meal price must be greater than zero.", ex.getMessage());
        verify(repository, never()).add(any());
    }

    @Test
    void updateMealValidatesAndDelegates() {
        service.updateMeal(2, "Fries", BigDecimal.TEN, "Side", 1);
        verify(repository).update(any(Meal.class));

        assertThrows(MealException.class, () -> service.updateMeal(0, "Fries", BigDecimal.TEN, "Side", 1));
        assertThrows(MealException.class, () -> service.updateMeal(2, "", BigDecimal.TEN, "Side", 1));
    }

    @Test
    void deleteMealValidatesId() {
        service.deleteMeal(3);
        verify(repository).delete(3);
        assertThrows(MealException.class, () -> service.deleteMeal(0));
    }

    @Test
    void findMealByIdReturnsDtoOrEmpty() {
        when(repository.findById(1)).thenReturn(Optional.of(new Meal(1, "Burger", BigDecimal.TEN, "Main", 2)));
        when(repository.findById(2)).thenReturn(Optional.empty());

        Optional<MealDTO> found = service.findMealById(1);
        assertTrue(found.isPresent());
        assertEquals("Burger", found.get().getMealsName());
        assertEquals(2, found.get().getRestaurantsId());
        assertFalse(service.findMealById(2).isPresent());
        assertThrows(MealException.class, () -> service.findMealById(0));
    }

    @Test
    void listingMethodsConvertMealsAndShowCorrectPrices() {
        List<Meal> meals = Arrays.asList(
                new Meal(1, "Burger", new BigDecimal("25.00"), "Main", 1),
                new Meal(2, "Fries", new BigDecimal("10.50"), "Side", 1));
        when(repository.findAll()).thenReturn(meals);
        when(repository.findByRestaurantId(1)).thenReturn(meals);
        when(repository.search(null, "Bur", null, 1)).thenReturn(Collections.singletonList(meals.get(0)));

        assertEquals(2, service.getAllMeals().size());
        List<MealDTO> menu = service.getMealsByRestaurant(1);
        assertEquals(new BigDecimal("10.50"), menu.get(1).getPrice());
        assertEquals(1, service.searchMeals(null, "Bur", null, 1).size());
    }

    @Test
    void listingMethodsValidateIds() {
        assertThrows(MealException.class, () -> service.getMealsByRestaurant(0));
        assertThrows(MealException.class, () -> service.searchMeals(0, null, null, null));
        assertThrows(MealException.class, () -> service.searchMeals(null, null, null, -1));
    }
}
