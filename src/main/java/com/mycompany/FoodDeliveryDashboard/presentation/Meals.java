package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.dto.RestaurantsDTO;
import com.mycompany.FoodDeliveryDashboard.application.services.MealService;
import com.mycompany.FoodDeliveryDashboard.application.services.RestaurantsService;
import com.mycompany.FoodDeliveryDashboard.domain.entities.AuthenticatedUser;
import com.mycompany.FoodDeliveryDashboard.persistence.repositories.JdbcRestaurantsRepository;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

/**
 * Meals (menu) window. Managers get Display, Search, Update and Add pages;
 * customers only see the menu and can start an order from it.
 */
public class Meals extends ModuleFrame {

    private final MealService mealService;
    private final Integer restaurantId;
    private final boolean canManageMeals;
    private final AuthenticatedUser authenticatedUser;
    private final RestaurantsService restaurantsService;

    private Meals_Display displayPage;

    public Meals(JFrame parent, MealService mealService,
                 Integer restaurantId, boolean canManageMeals) {
        this(parent, mealService, restaurantId, canManageMeals, null, null);
    }

    public Meals(JFrame parent, MealService mealService,
                 Integer restaurantId, boolean canManageMeals,
                 AuthenticatedUser authenticatedUser,
                 RestaurantsService restaurantsService) {

        super(parent, "Meals", "/meals_side.jpg", "/meals_bg.png", 24);

        if (mealService == null) {
            throw new IllegalArgumentException("MealService cannot be null.");
        }

        if (!canManageMeals && (restaurantId == null || restaurantId <= 0)) {
            throw new IllegalArgumentException(
                    "A restaurant ID is required when displaying meals to a customer.");
        }

        this.mealService = mealService;
        this.restaurantId = restaurantId;
        this.canManageMeals = canManageMeals;
        this.authenticatedUser = authenticatedUser;
        this.restaurantsService = restaurantsService;

        initializePages();
        finishLayout();
        showPage("display");
    }

    private void initializePages() {

        displayPage = new Meals_Display(mealService, restaurantId, canManageMeals);
        addPage("Display", "display", displayPage);

        if (canManageMeals) {
            addPage("Search", "search", new Meals_Search(mealService, restaurantId));
            addPage("Update", "update", new Meals_Update(mealService, restaurantId));
            addPage("Add", "add", new Meals_Add(mealService, restaurantId));
            addAction("Customer View", this::openCustomerView);

        } else if (isCustomer() && restaurantId != null && restaurantsService != null) {
            addAction("Place Order", this::openOrderCheckout);
        }
    }

    @Override
    protected void onPageShown(String pageKey) {
        if ("display".equals(pageKey) && displayPage != null) {
            displayPage.refreshMealData();
        }
    }

    /** Lets an administrator preview the customer restaurants and menu pages. */
    private void openCustomerView() {
        try {
            RestaurantsService service = restaurantsService != null
                    ? restaurantsService
                    : new RestaurantsService(new JdbcRestaurantsRepository());

            CustomerPortal portal = new CustomerPortal(this, authenticatedUser, service, mealService);
            setVisible(false);
            portal.setVisible(true);

        } catch (RuntimeException ex) {
            setVisible(true);
            JOptionPane.showMessageDialog(this,
                    "Could not open the customer view:\n" + ex.getMessage(),
                    "Customer View", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean isCustomer() {
        return authenticatedUser != null && (authenticatedUser.isCustomer()
                || "CUSTOMER".equalsIgnoreCase(authenticatedUser.getAccountType())
                || "CUSTOMER".equalsIgnoreCase(authenticatedUser.getRole()));
    }

    private void openOrderCheckout() {
        if (!isCustomer() || restaurantId == null || restaurantsService == null) {
            JOptionPane.showMessageDialog(this,
                    "Only customers can place an order from a selected restaurant.",
                    "Access denied", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            RestaurantsDTO selected = null;
            for (RestaurantsDTO candidate : restaurantsService.getAllRestaurants()) {
                if (candidate.getRestaurantsId() == restaurantId.intValue()) {
                    selected = candidate;
                    break;
                }
            }
            if (selected == null) throw new IllegalStateException("Selected restaurant was not found.");
            if (!"active".equalsIgnoreCase(selected.getRestaurantStatus())
                    || !"open".equalsIgnoreCase(selected.getRestaurantMode())) {
                throw new IllegalStateException("This restaurant is not currently accepting orders.");
            }
            OrderCheckoutFrame checkout = new OrderCheckoutFrame(
                    this, authenticatedUser, selected, mealService);
            setVisible(false);
            checkout.setVisible(true);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not start checkout:\n" + ex.getMessage(),
                    "Order Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
