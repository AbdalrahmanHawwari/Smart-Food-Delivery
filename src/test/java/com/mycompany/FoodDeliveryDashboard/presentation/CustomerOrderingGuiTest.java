package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.dto.RestaurantsDTO;
import com.mycompany.FoodDeliveryDashboard.application.services.MealService;
import com.mycompany.FoodDeliveryDashboard.application.services.RestaurantsService;
import com.mycompany.FoodDeliveryDashboard.domain.entities.AuthenticatedUser;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.OrderException;
import com.mycompany.FoodDeliveryDashboard.persistence.repositories.JdbcMealRepository;
import com.mycompany.FoodDeliveryDashboard.persistence.repositories.JdbcRestaurantsRepository;
import com.mycompany.FoodDeliveryDashboard.testsupport.FakeHttp;
import com.mycompany.FoodDeliveryDashboard.testsupport.Gui;
import com.mycompany.FoodDeliveryDashboard.testsupport.TestDatabase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.AbstractButton;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * GUI tests for the customer side: browsing restaurants and menus, filling the cart and
 * placing an order (US1.2, US1.3, US2.1, US4.2). The map web services are replaced by
 * {@link FakeHttp} and the data comes from the PostgreSQL test database.
 */
class CustomerOrderingGuiTest {

    private final AuthenticatedUser customer =
            new AuthenticatedUser(TestDatabase.CUSTOMER_ID, "CUSTOMER", "CUSTOMER");
    private final AuthenticatedUser admin = new AuthenticatedUser(TestDatabase.ADMIN_ID, "ADMIN", "EMPLOYEE");
    private RestaurantsService restaurantsService;
    private MealService mealService;
    private JFrame home;

    @BeforeEach
    void setUp() {
        Gui.assumeDisplay();
        TestDatabase.resetAndSeed();
        Gui.clearMessages();
        restaurantsService = new RestaurantsService(new JdbcRestaurantsRepository());
        mealService = new MealService(new JdbcMealRepository());
        home = Gui.visible(Gui.create(() -> new JFrame("home")));
        System.setProperty("SERPAPI_API_KEY", "test-key");
        FakeHttp.respond(url -> url.contains("nominatim")
                ? FakeHttp.ok("{\"features\":[{\"properties\":{\"geocoding\":{\"city\":\"Nablus\","
                        + "\"label\":\"Nablus\"}}}]}")
                : FakeHttp.ok("{\"directions\":[{\"travel_mode\":\"Driving\",\"distance\":7000}]}"));
    }

    @AfterEach
    void tearDown() {
        System.clearProperty("SERPAPI_API_KEY");
        Gui.disposeAll();
    }

    private CustomerPortal portal(AuthenticatedUser user) {
        return Gui.visible(Gui.create(() -> new CustomerPortal(home, user, restaurantsService, mealService)));
    }

    private static void clickText(java.awt.Container root, String text) {
        Gui.click(Gui.button(root, text));
    }

    private static RestaurantsDTO pizzaHub(RestaurantsService service) {
        return service.getAllRestaurants().get(0);
    }

    @Test
    void portalRequiresServices() {
        assertThrows(IllegalArgumentException.class, () -> new CustomerPortal(null, customer, null, mealService));
        assertThrows(IllegalArgumentException.class,
                () -> new CustomerPortal(null, customer, restaurantsService, null));
    }

    @Test
    void restaurantsPageShowsOnlyActiveRestaurantsAndFilters() {
        CustomerPortal portal = portal(customer);
        String cards = Gui.labelsText(portal.getContentPane());

        assertTrue(cards.contains("Pizza Hub"));
        assertTrue(cards.contains("Night Grill"));
        assertFalse(cards.contains("Old Cafe"), "inactive restaurants are hidden");

        JTextField search = Gui.find(portal.getContentPane(), JTextField.class);
        Gui.onEdt(() -> search.setText("zzz"));
        Gui.onEdt(search::postActionEvent);
        Gui.onEdt(() -> search.setText("pizza"));
        Gui.onEdt(search::postActionEvent);
    }

    @Test
    void customerBuildsCartAndPlacesOrder() {
        CustomerPortal portal = portal(customer);
        java.util.List<AbstractButton> brands = new java.util.ArrayList<AbstractButton>();
        for (AbstractButton b : Gui.findAll(portal.getContentPane(), AbstractButton.class)) {
            if ("View branches".equals(b.getText())) {
                brands.add(b);
            }
        }
        Gui.click(brands.get(1)); // brands are sorted by name: Night Grill, Pizza Hub
        clickText(portal.getContentPane(), "View menu");

        java.util.List<AbstractButton> plus = new java.util.ArrayList<AbstractButton>();
        for (AbstractButton b : Gui.findAll(portal.getContentPane(), AbstractButton.class)) {
            if ("+".equals(b.getText())) {
                plus.add(b);
            }
        }
        assertEquals(3, plus.size(), "one + button per meal of Pizza Hub");
        Gui.click(plus.get(0));
        Gui.click(plus.get(0));
        Gui.click(plus.get(1));
        Gui.click(Gui.button(portal.getContentPane(), "\u2212"));
        assertTrue(Gui.labelsText(portal.getContentPane()).contains("35.50 ILS"),
                "1 x Burger (25.00) + 1 x Fries (10.50)");

        clickText(portal.getContentPane(), "Place Order");
        OrderCheckoutFrame checkout = (OrderCheckoutFrame) Gui.openWindows("OrderCheckoutFrame").get(0);
        JTextField address = Gui.field(checkout, "deliveryAddressField");

        clickText(checkout.getContentPane(), "Check City & Calculate Delivery Fee");
        assertTrue(Gui.shown("Enter your delivery address first."));
        Gui.onEdt(() -> address.setText("32.2300, 35.2700"));
        clickText(checkout.getContentPane(), "Check City & Calculate Delivery Fee");
        assertTrue(((JLabel) Gui.field(checkout, "quoteLabel")).getText().contains("14.00 ILS"));

        clickText(checkout.getContentPane(), "Continue to Menu");
        assertTrue(((JLabel) Gui.field(checkout, "finalTotalLabel")).getText().contains("49.50"));
        clickText(checkout.getContentPane(), "Place Order");

        assertTrue(Gui.shown("Your order was created successfully."), Gui.messages().toString());
        assertEquals(6L, ((Number) TestDatabase.queryValue("SELECT COUNT(*) FROM public.orders1")).longValue());
        assertEquals("Pending", TestDatabase.queryValue("SELECT order_status FROM public.orders1 WHERE order_id=6"));
    }

    @Test
    void checkoutEditsQuantitiesAndValidates() {
        RestaurantsDTO restaurant = pizzaHub(restaurantsService);
        Map<Integer, Integer> cart = new LinkedHashMap<Integer, Integer>();
        OrderCheckoutFrame checkout = Gui.visible(Gui.create(() ->
                new OrderCheckoutFrame(home, customer, restaurant, mealService, cart)));
        JTextField address = Gui.field(checkout, "deliveryAddressField");

        Gui.call(checkout, "showMenuPage");
        Gui.call(checkout, "placeOrder");
        assertTrue(Gui.shown("Delivery fee is not verified"));

        FakeHttp.respond(url -> FakeHttp.ok("{\"features\":[{\"properties\":{\"geocoding\":{\"city\":\"Jenin\"}}}]}"));
        Gui.onEdt(() -> address.setText("32.4600, 35.3000"));
        clickText(checkout.getContentPane(), "Check City & Calculate Delivery Fee");
        assertTrue(Gui.shown("Jenin"));

        FakeHttp.respond(url -> url.contains("nominatim")
                ? FakeHttp.ok("{\"features\":[{\"properties\":{\"geocoding\":{\"city\":\"Nablus\"}}}]}")
                : FakeHttp.ok("{\"directions\":[{\"travel_mode\":\"Driving\",\"distance\":9000}]}"));
        Gui.onEdt(() -> address.setText("32.2400, 35.2800"));
        clickText(checkout.getContentPane(), "Check City & Calculate Delivery Fee");
        clickText(checkout.getContentPane(), "Continue to Menu");

        clickText(checkout.getContentPane(), "Place Order");
        assertTrue(Gui.shown("Choose at least one meal"));

        JTable menu = Gui.field(checkout, "menuTable");
        DefaultTableModel model = (DefaultTableModel) menu.getModel();
        Gui.onEdt(() -> model.setValueAt("abc", 0, 4));
        assertTrue(Gui.shown("Quantity must be a whole number between 0 and 99."));
        Gui.onEdt(() -> model.setValueAt(150, 1, 4));
        Gui.onEdt(() -> model.setValueAt(3, 2, 4));
        assertTrue(((JLabel) Gui.field(checkout, "mealsTotalLabel")).getText().contains("24.00"));

        Gui.answerYes(false);
        clickText(checkout.getContentPane(), "Place Order");
        clickText(checkout.getContentPane(), "Back to Delivery Location");
        Gui.onEdt(() -> address.setText("changed"));
        assertFalse(((JButton) Gui.field(checkout, "continueButton")).isEnabled());
        Gui.call(checkout, "showMenuPage");
        Gui.explore(checkout.getContentPane(), "");
    }

    @Test
    void placingOrderFailureIsShown() {
        TestDatabase.execute("UPDATE public.customer1 SET status='inactive' WHERE customer_id=1");
        RestaurantsDTO restaurant = pizzaHub(restaurantsService);
        Map<Integer, Integer> cart = new LinkedHashMap<Integer, Integer>();
        cart.put(TestDatabase.BURGER_MEAL_ID, 1);
        OrderCheckoutFrame checkout = Gui.visible(Gui.create(() ->
                new OrderCheckoutFrame(home, customer, restaurant, mealService, cart)));
        Gui.onEdt(() -> ((JTextField) Gui.field(checkout, "deliveryAddressField")).setText("32.2500, 35.2900"));
        clickText(checkout.getContentPane(), "Check City & Calculate Delivery Fee");
        clickText(checkout.getContentPane(), "Continue to Menu");
        clickText(checkout.getContentPane(), "Place Order");

        assertTrue(Gui.shown("Could not place order."), Gui.messages().toString());
    }

    @Test
    void checkoutRejectsWrongUsersAndEmptyMenus() {
        RestaurantsDTO restaurant = pizzaHub(restaurantsService);

        assertThrows(IllegalArgumentException.class,
                () -> new OrderCheckoutFrame(null, customer, restaurant, mealService));
        assertThrows(IllegalArgumentException.class,
                () -> new OrderCheckoutFrame(home, null, restaurant, mealService));
        assertThrows(OrderException.class, () -> new OrderCheckoutFrame(home, admin, restaurant, mealService));

        MealService empty = mock(MealService.class);
        when(empty.getMealsByRestaurant(restaurant.getRestaurantsId())).thenReturn(java.util.Collections.emptyList());
        OrderCheckoutFrame checkout = Gui.visible(Gui.create(() ->
                new OrderCheckoutFrame(home, customer, restaurant, empty)));
        Gui.onEdt(() -> ((JTextField) Gui.field(checkout, "deliveryAddressField")).setText("32.2600, 35.3000"));
        clickText(checkout.getContentPane(), "Check City & Calculate Delivery Fee");
        clickText(checkout.getContentPane(), "Continue to Menu");
        assertTrue(Gui.shown("no meals available"));

        when(empty.getMealsByRestaurant(restaurant.getRestaurantsId())).thenThrow(new IllegalStateException("down"));
        clickText(checkout.getContentPane(), "Continue to Menu");
        assertTrue(Gui.shown("Could not load restaurant menu."));
        Gui.onEdt(checkout::dispose);
        assertTrue(home.isVisible());
    }

    @Test
    void menuStepsCitiesBrandsBranches() {
        CustomerPortal portal = portal(customer);
        clickText(portal.getContentPane(), "Menu");
        clickText(portal.getContentPane(), "Order in Nablus");
        clickText(portal.getContentPane(), "Choose branch");
        clickText(portal.getContentPane(), "Open menu");
        clickText(portal.getContentPane(), "Clear cart");
        clickText(portal.getContentPane(), "Cities");
        clickText(portal.getContentPane(), "Order in Nablus");
        Gui.explore(portal.getContentPane(), "");
        assertTrue(Gui.labelsText(portal.getContentPane()).length() > 0);
    }

    @Test
    void closedBranchAndPreviewModeCannotOrder() {
        CustomerPortal customerPortal = portal(customer);
        RestaurantsDTO nightGrill = restaurantsService.getAllRestaurants().get(1);
        Gui.onEdt(() -> customerPortal.openMenuForBranch(nightGrill));
        clickText(customerPortal.getContentPane(), "+");
        clickText(customerPortal.getContentPane(), "Place Order");
        assertTrue(Gui.shown("not currently accepting orders"));

        CustomerPortal preview = portal(admin);
        assertTrue(Gui.labelsText(preview.getContentPane()).contains("Customer preview"));
        Gui.onEdt(() -> preview.openMenuForBranch(pizzaHub(restaurantsService)));
        clickText(preview.getContentPane(), "+");
        clickText(preview.getContentPane(), "Place Order");
        assertTrue(Gui.shown("customer preview"));

        clickText(preview.getContentPane(), "Back");
        assertTrue(home.isVisible());
    }

    @Test
    void loadingErrorsAreShown() {
        RestaurantsService failingRestaurants = mock(RestaurantsService.class);
        when(failingRestaurants.getAllRestaurants()).thenThrow(new IllegalStateException("db down"));
        MealService failingMeals = mock(MealService.class);
        when(failingMeals.getMealsByRestaurant(org.mockito.ArgumentMatchers.anyInt()))
                .thenThrow(new IllegalStateException("menu down"));

        CustomerPortal portal = Gui.visible(Gui.create(() ->
                new CustomerPortal(null, customer, failingRestaurants, failingMeals)));
        Gui.onEdt(() -> portal.openMenuForBranch(pizzaHub(restaurantsService)));

        assertTrue(Gui.shown("Could not load restaurants."));
        assertTrue(Gui.shown("Could not load the menu."));
        Gui.onEdt(portal::dispose);
    }
}
