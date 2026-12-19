package com.mycompany.FoodDeliveryDashboard.persistence.repositories;

import com.mycompany.FoodDeliveryDashboard.domain.entities.Meal;
import com.mycompany.FoodDeliveryDashboard.domain.entities.Restaurants;
import com.mycompany.FoodDeliveryDashboard.domain.entities.UserCredentials;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.MealException;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.RestaurantsException;
import com.mycompany.FoodDeliveryDashboard.testsupport.TestDatabase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

import static com.mycompany.FoodDeliveryDashboard.testsupport.TestDatabase.ADMIN_ID;
import static com.mycompany.FoodDeliveryDashboard.testsupport.TestDatabase.CLOSED_RESTAURANT_ID;
import static com.mycompany.FoodDeliveryDashboard.testsupport.TestDatabase.CUSTOMER_ID;
import static com.mycompany.FoodDeliveryDashboard.testsupport.TestDatabase.OPEN_RESTAURANT_ID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Integration tests for {@link JdbcRestaurantsRepository}, {@link JdbcMealRepository},
 * {@link JdbcUserRepository} and {@link JdbcUserProfileRepository} against a real PostgreSQL
 * test database (see {@link TestDatabase}).
 */
class JdbcRestaurantMealAndUserRepositoryTest {

    private final JdbcRestaurantsRepository restaurants = new JdbcRestaurantsRepository();
    private final JdbcMealRepository meals = new JdbcMealRepository();
    private final JdbcUserRepository users = new JdbcUserRepository();
    private final JdbcUserProfileRepository profiles = new JdbcUserProfileRepository();

    @BeforeEach
    void setUp() {
        TestDatabase.resetAndSeed();
    }

    @Test
    void restaurantCrudWithAndWithoutCoordinates() {
        int id = restaurants.add(new Restaurants(0, "Falafel", "Market", "Nablus", 32.2, 35.26,
                LocalTime.of(8, 0), LocalTime.of(22, 0), "Active", "Open"));

        Restaurants saved = restaurants.findById(id).orElseThrow(AssertionError::new);
        assertEquals("Falafel", saved.getRestaurantsName());
        assertEquals(32.2, saved.getLatitude());
        assertEquals(LocalTime.of(8, 0), saved.getOpeningTime());

        restaurants.update(new Restaurants(id, "Falafel 2", "Market", "Nablus",
                LocalTime.of(9, 0), LocalTime.of(21, 0), "Active", "Closed"));
        Restaurants updated = restaurants.findById(id).get();
        assertEquals("Falafel 2", updated.getRestaurantsName());
        assertNull(updated.getLatitude());

        restaurants.updateMode(id, "Open");
        restaurants.updateStatus(id, "Inactive", "Closed");
        restaurants.deactivate(id);
        assertEquals("Inactive", restaurants.findById(id).get().getRestaurantStatus());

        restaurants.delete(id);
        assertFalse(restaurants.findById(id).isPresent());
    }

    @Test
    void openRestaurantsAreListedAndClosedOnesHidden() {
        List<Restaurants> available = restaurants.findActiveAndOpen();

        assertEquals(1, available.size());
        assertEquals(OPEN_RESTAURANT_ID, available.get(0).getRestaurantsId());
        assertEquals(3, restaurants.findAll().size());
    }

    @Test
    void restaurantSearch() {
        assertEquals(1, restaurants.search(OPEN_RESTAURANT_ID, null, null).size());
        assertEquals(2, restaurants.search(null, "nablus", null).size());
        assertEquals(1, restaurants.search(null, "32.2211", "active").size());
        assertEquals(1, restaurants.search(null, null, "INACTIVE").size());
        assertTrue(restaurants.search(null, "zzz", null).isEmpty());
    }

    @Test
    void missingRestaurantIsReported() {
        Restaurants ghost = new Restaurants(999, "X", "Y", "Z", LocalTime.NOON, LocalTime.MIDNIGHT, "Active", "Open");
        assertThrows(RestaurantsException.class, () -> restaurants.update(ghost));
        assertThrows(RestaurantsException.class, () -> restaurants.delete(999));
        assertThrows(RestaurantsException.class, () -> restaurants.deactivate(999));
        assertThrows(RestaurantsException.class, () -> restaurants.updateMode(999, "Open"));
        assertThrows(RestaurantsException.class, () -> restaurants.updateStatus(999, "Active", "Open"));
        assertFalse(restaurants.findById(999).isPresent());
        assertThrows(RestaurantsException.class, () -> restaurants.delete(OPEN_RESTAURANT_ID),
                "a restaurant with meals cannot be deleted");
    }

    @Test
    void mealCrudAndMenu() {
        int id = meals.add(new Meal("Salad", new BigDecimal("12.50"), "Side", OPEN_RESTAURANT_ID));

        Meal saved = meals.findById(id).orElseThrow(AssertionError::new);
        assertEquals("Salad", saved.getMealsName());
        assertEquals(new BigDecimal("12.50"), saved.getPrice());

        meals.update(new Meal(id, "Big Salad", new BigDecimal("15.00"), "Side", OPEN_RESTAURANT_ID));
        assertEquals("Big Salad", meals.findById(id).get().getMealsName());

        assertEquals(4, meals.findByRestaurantId(OPEN_RESTAURANT_ID).size());
        assertEquals(5, meals.findAll().size());
        assertEquals(1, meals.search(id, "salad", "side", OPEN_RESTAURANT_ID).size());
        assertEquals(1, meals.search(null, null, null, CLOSED_RESTAURANT_ID).size());

        meals.delete(id);
        assertFalse(meals.findById(id).isPresent());
    }

    @Test
    void mealErrors() {
        Meal ghost = new Meal(999, "X", BigDecimal.ONE, "T", OPEN_RESTAURANT_ID);
        assertThrows(MealException.class, () -> meals.update(ghost));
        assertThrows(MealException.class, () -> meals.delete(999));
        assertThrows(MealException.class, () -> meals.add(new Meal("X", BigDecimal.ONE, "T", 999)));
    }

    @Test
    void userCredentialsByEmail() {
        UserCredentials admin = users.findEmployeeByEmail("ADMIN@food.com").orElseThrow(AssertionError::new);
        assertEquals(ADMIN_ID, admin.getUserId());
        assertEquals("admin", admin.getRole());
        assertEquals("EMPLOYEE", admin.getAccountType());

        UserCredentials customer = users.findCustomerByEmail(TestDatabase.CUSTOMER_EMAIL).get();
        assertEquals(CUSTOMER_ID, customer.getUserId());
        assertEquals("CUSTOMER", customer.getAccountType());

        assertFalse(users.findEmployeeByEmail("nobody@food.com").isPresent());
        assertFalse(users.findCustomerByEmail("nobody@food.com").isPresent());
    }

    @Test
    void userProfileNames() {
        assertEquals("Sara Admin", profiles.findById(ADMIN_ID, "employee").get().getFullName());
        assertEquals("Lina Saleh", profiles.findById(CUSTOMER_ID, " CUSTOMER ").get().getFullName());
        assertFalse(profiles.findById(999, "CUSTOMER").isPresent());
        assertThrows(IllegalArgumentException.class, () -> profiles.findById(0, "CUSTOMER"));
        assertThrows(IllegalArgumentException.class, () -> profiles.findById(1, null));
        assertThrows(IllegalArgumentException.class, () -> profiles.findById(1, " "));
        assertThrows(IllegalArgumentException.class, () -> profiles.findById(1, "GUEST"));

        TestDatabase.execute("UPDATE public.customer1 SET first_name = ' ', last_name = ' ' WHERE customer_id = 1");
        assertEquals("User", profiles.findById(CUSTOMER_ID, "CUSTOMER").get().getFullName());
    }

    @Test
    void databaseErrorsAreWrapped() {
        TestDatabase.execute("DROP VIEW public.orders1; DROP VIEW public.customer; DROP VIEW public.employee; "
                + "DROP TABLE public.order_items; DROP TABLE public.orders; DROP TABLE public.meals; "
                + "DROP TABLE public.restaurants; DROP TABLE public.customer1; DROP TABLE public.employee1");
        Restaurants r = new Restaurants(1, "X", "Y", "Z", LocalTime.NOON, LocalTime.MIDNIGHT, "Active", "Open");
        Meal m = new Meal(1, "X", BigDecimal.ONE, "T", 1);

        assertThrows(RestaurantsException.class, () -> restaurants.add(r));
        assertThrows(RestaurantsException.class, () -> restaurants.update(r));
        assertThrows(RestaurantsException.class, () -> restaurants.delete(1));
        assertThrows(RestaurantsException.class, () -> restaurants.deactivate(1));
        assertThrows(RestaurantsException.class, () -> restaurants.updateMode(1, "Open"));
        assertThrows(RestaurantsException.class, () -> restaurants.updateStatus(1, "Active", "Open"));
        assertThrows(RestaurantsException.class, () -> restaurants.findById(1));
        assertThrows(RestaurantsException.class, restaurants::findAll);
        assertThrows(RestaurantsException.class, () -> restaurants.search(1, "a", "b"));
        assertThrows(RestaurantsException.class, restaurants::findActiveAndOpen);
        assertThrows(MealException.class, () -> meals.add(m));
        assertThrows(MealException.class, () -> meals.update(m));
        assertThrows(MealException.class, () -> meals.delete(1));
        assertThrows(MealException.class, () -> meals.findById(1));
        assertThrows(MealException.class, meals::findAll);
        assertThrows(MealException.class, () -> meals.findByRestaurantId(1));
        assertThrows(MealException.class, () -> meals.search(1, "a", "b", 1));
        assertThrows(IllegalStateException.class, () -> users.findEmployeeByEmail("a@b.com"));
        assertThrows(IllegalStateException.class, () -> users.findCustomerByEmail("a@b.com"));
        assertThrows(RuntimeException.class, () -> profiles.findById(1, "CUSTOMER"));
    }
}
