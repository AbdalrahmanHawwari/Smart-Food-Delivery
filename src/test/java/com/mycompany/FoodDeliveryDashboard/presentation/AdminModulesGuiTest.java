package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.services.CustomerService;
import com.mycompany.FoodDeliveryDashboard.application.services.EmployeeService;
import com.mycompany.FoodDeliveryDashboard.application.services.MealService;
import com.mycompany.FoodDeliveryDashboard.application.services.RestaurantsService;
import com.mycompany.FoodDeliveryDashboard.domain.entities.AuthenticatedUser;
import com.mycompany.FoodDeliveryDashboard.persistence.repositories.JdbcCustomerRepository;
import com.mycompany.FoodDeliveryDashboard.persistence.repositories.JdbcEmployeeRepository;
import com.mycompany.FoodDeliveryDashboard.persistence.repositories.JdbcMealRepository;
import com.mycompany.FoodDeliveryDashboard.persistence.repositories.JdbcRestaurantsRepository;
import com.mycompany.FoodDeliveryDashboard.testsupport.Gui;
import com.mycompany.FoodDeliveryDashboard.testsupport.TestDatabase;
import com.toedter.calendar.JDateChooser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JTable;
import java.sql.Date;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * GUI tests for the administrator screens: customers, employees, restaurants and meals.
 * They run against the PostgreSQL test database, so they check the whole path
 * screen -> service -> repository -> database.
 */
class AdminModulesGuiTest {

    private final AuthenticatedUser admin = new AuthenticatedUser(TestDatabase.ADMIN_ID, "ADMIN", "EMPLOYEE");
    private CustomerService customerService;
    private EmployeeService employeeService;
    private RestaurantsService restaurantsService;
    private MealService mealService;

    @BeforeEach
    void setUp() {
        Gui.assumeDisplay();
        TestDatabase.resetAndSeed();
        Gui.clearMessages();
        customerService = new CustomerService(new JdbcCustomerRepository());
        employeeService = new EmployeeService(new JdbcEmployeeRepository());
        restaurantsService = new RestaurantsService(new JdbcRestaurantsRepository());
        mealService = new MealService(new JdbcMealRepository());
    }

    @AfterEach
    void tearDown() {
        Gui.disposeAll();
    }

    private static long count(String table) {
        return ((Number) TestDatabase.queryValue("SELECT COUNT(*) FROM public." + table)).longValue();
    }

    // ----------------------------------------------------------------- customers

    @Test
    void customerScreensRequireService() {
        assertThrows(IllegalArgumentException.class, () -> new Customer_Add(null));
        assertThrows(IllegalArgumentException.class, () -> new Customer_Update(null));
        assertThrows(IllegalArgumentException.class, () -> new Customer_Search(null));
        assertThrows(IllegalArgumentException.class, () -> new Customer_Display(null));
        assertThrows(IllegalArgumentException.class, () -> new Customers(null, null, true));
    }

    @Test
    void addCustomerFromForm() {
        Customer_Add form = Gui.create(() -> new Customer_Add(customerService));
        Gui.show(form);

        Gui.click(form, "jButton5");
        assertTrue(Gui.shown("Please fill all required fields!"));

        Gui.type(form, "jTextField7", "Maya");
        Gui.type(form, "jTextField10", "Odeh");
        Gui.type(form, "jTextField5", "maya@mail.com");
        Gui.type(form, "jTextField4", "0599777888");
        Gui.type(form, "jTextField6", "Password1");
        Gui.select(form, "jComboBox1", "female");
        Gui.click(form, "jButton5");

        assertTrue(Gui.shown("Customer added successfully!"));
        assertEquals("F", TestDatabase.queryValue("SELECT gender FROM public.customer1 WHERE email='maya@mail.com'"));

        Gui.type(form, "jTextField7", "Maya");
        Gui.type(form, "jTextField10", "Odeh");
        Gui.type(form, "jTextField5", "not-an-email");
        Gui.type(form, "jTextField4", "0599");
        Gui.type(form, "jTextField6", "Password1");
        Gui.click(form, "jButton5");
        assertTrue(Gui.shown("Please enter a valid email."));
        Gui.click(form, "jButton6");
    }

    @Test
    void updateCustomerFromForm() {
        Customer_Update form = Gui.create(() -> new Customer_Update(customerService));
        Gui.show(form);

        Gui.click(form, "jButton7");
        assertTrue(Gui.shown("Please enter a Customer ID first."));
        Gui.type(form, "jTextField4", "999");
        Gui.click(form, "jButton7");
        assertTrue(Gui.shown("Customer ID not found."));

        Gui.type(form, "jTextField4", String.valueOf(TestDatabase.CUSTOMER_ID));
        Gui.click(form, "jButton7");
        Gui.type(form, "jTextField9", "Khalil");
        Gui.click(form, "jButton5");

        assertTrue(Gui.shown("Customer updated successfully!"));
        assertEquals("Khalil", TestDatabase.queryValue("SELECT last_name FROM public.customer1 WHERE customer_id=1"));

        Gui.type(form, "jTextField5", "bad");
        Gui.click(form, "jButton5");
        assertTrue(Gui.shown("Error updating Customer"));
        Gui.click(form, "jButton6");
        Gui.click(form, "jButton5");
        assertTrue(Gui.shown("All fields except Password must be filled!"));
    }

    @Test
    void searchAndManageCustomers() {
        Customer_Search search = Gui.create(() -> new Customer_Search(customerService));
        Gui.show(search);
        JTable table = Gui.field(search, "jTable1");

        Gui.click(search, "jButton9");
        assertTrue(Gui.shown("Please select at least Active or Inactive"));

        Gui.click((JCheckBox) Gui.field(search, "jCheckBox1"));
        Gui.click(search, "jButton9");
        assertEquals(2, table.getRowCount());

        Gui.click((JCheckBox) Gui.field(search, "jCheckBox2"));
        Gui.type(search, "jTextField27", "Rami");
        Gui.click(search, "jButton9");
        assertEquals(1, table.getRowCount());

        Gui.click(search, "jButton2");
        Gui.selectRow(search, "jTable1", 0);
        Gui.click(search, "jButton2");
        assertEquals("inactive", TestDatabase.queryValue("SELECT status FROM public.customer1 WHERE customer_id=3"));
        Gui.selectRow(search, "jTable1", 0);
        Gui.click(search, "jButton3");
        assertEquals("active", TestDatabase.queryValue("SELECT status FROM public.customer1 WHERE customer_id=3"));
        Gui.selectRow(search, "jTable1", 0);
        Gui.click(search, "jButton1");
        assertEquals(2L, count("customer1"));

        Gui.type(search, "jTextField27", "Lina");
        Gui.click(search, "jButton9");
        Gui.selectRow(search, "jTable1", 0);
        Gui.click(search, "jButton1");
        assertTrue(Gui.shown("orders exist"));
        Gui.answerYes(false);
        Gui.selectRow(search, "jTable1", 0);
        Gui.click(search, "jButton2");
        Gui.click(search, "jButton3");
    }

    @Test
    void customersFrameNavigationAndSmokeTest() {
        JFrame parent = Gui.visible(Gui.create(() -> new JFrame("parent")));
        Customers frame = Gui.visible(Gui.create(() -> new Customers(parent, customerService, true)));

        Gui.explore(frame.getContentPane(), "", "abc", "1");

        assertFalse(frame.isDisplayable(), "Back closes the screen");
        assertTrue(parent.isVisible());

        Customers readOnly = Gui.visible(Gui.create(() -> new Customers(null, customerService, false)));
        Gui.explore(readOnly.getContentPane(), "2");
    }

    // ----------------------------------------------------------------- employees

    @Test
    void employeeScreensRequireService() {
        assertThrows(IllegalArgumentException.class, () -> new Employee_Add(null));
        assertThrows(IllegalArgumentException.class, () -> new Employee_Update(null));
        assertThrows(IllegalArgumentException.class, () -> new Employee_Search(null));
        assertThrows(IllegalArgumentException.class, () -> new Employee_Display(null));
        assertThrows(IllegalArgumentException.class, () -> new Employees(null, null, true));
    }

    @Test
    void addEmployeeFromForm() {
        Employee_Add form = Gui.create(() -> new Employee_Add(employeeService));
        Gui.show(form);

        Gui.click(form, "jButton5");
        Gui.type(form, "jTextField13", "Fadi");
        Gui.type(form, "jTextField11", "Jaber");
        Gui.type(form, "jTextField5", "fadi@food.com");
        Gui.type(form, "jTextField10", "0599123123");
        Gui.type(form, "jTextField9", "2500");
        Gui.select(form, "jComboBox1", "Driver");
        Gui.select(form, "jComboBox2", "female");
        Gui.type(form, "jTextField6", "Password1");
        JDateChooser date = Gui.field(form, "jDateChooser1");
        Gui.onEdt(() -> date.setDate(Date.valueOf(LocalDate.of(2025, 5, 1))));
        Gui.click(form, "jButton5");

        assertEquals("driver", TestDatabase.queryValue("SELECT job FROM public.employee1 WHERE email='fadi@food.com'"));

        Gui.type(form, "jTextField13", "Fadi");
        Gui.type(form, "jTextField11", "Jaber");
        Gui.type(form, "jTextField5", "fadi2@food.com");
        Gui.type(form, "jTextField10", "0599");
        Gui.type(form, "jTextField9", "abc");
        Gui.type(form, "jTextField6", "Password1");
        Gui.onEdt(() -> date.setDate(Date.valueOf(LocalDate.of(2025, 5, 1))));
        Gui.click(form, "jButton5");
        Gui.type(form, "jTextField9", "100");
        Gui.onEdt(() -> date.setDate(null));
        Gui.click(form, "jButton5");
        Gui.onEdt(() -> date.setDate(Date.valueOf(LocalDate.now().plusYears(1))));
        Gui.click(form, "jButton5");
        Gui.click(form, "jButton6");
        assertTrue(Gui.messages().size() >= 4);
    }

    @Test
    void updateEmployeeFromForm() {
        Employee_Update form = Gui.create(() -> new Employee_Update(employeeService));
        Gui.show(form);

        Gui.type(form, "jTextField4", String.valueOf(TestDatabase.FREE_DRIVER_ID));
        Gui.click(form, "jButton7");
        Gui.type(form, "jTextField9", "Updated");
        Gui.click(form, "jButton5");

        assertEquals("Updated", TestDatabase.queryValue("SELECT last_name FROM public.employee1 WHERE employee_id=3"));

        Gui.type(form, "jTextField11", "-5");
        Gui.click(form, "jButton5");
        Gui.type(form, "jTextField11", "x");
        Gui.click(form, "jButton5");
        Gui.type(form, "jTextField4", "999");
        Gui.click(form, "jButton7");
        Gui.type(form, "jTextField4", "");
        Gui.click(form, "jButton7");
        Gui.click(form, "jButton6");
        Gui.click(form, "jButton5");
        assertTrue(Gui.messages().size() >= 4);
    }

    @Test
    void searchAndManageEmployees() {
        Employee_Search search = Gui.create(() -> new Employee_Search(employeeService));
        Gui.show(search);
        JTable table = Gui.field(search, "jTable1");

        Gui.click(search, "jButton9");
        assertTrue(Gui.shown("Please fill at least one field"));

        Gui.type(search, "jTextField25", String.valueOf(TestDatabase.FREE_DRIVER_ID));
        Gui.click(search, "jButton9");
        assertEquals(1, table.getRowCount());
        Gui.selectRow(search, "jTable1", 0);
        Gui.click(search, "jButton2");
        assertEquals("inactive", TestDatabase.queryValue("SELECT status FROM public.employee1 WHERE employee_id=3"));
        Gui.selectRow(search, "jTable1", 0);
        Gui.click(search, "jButton3");
        assertEquals("active", TestDatabase.queryValue("SELECT status FROM public.employee1 WHERE employee_id=3"));
        Gui.selectRow(search, "jTable1", 0);
        Gui.click(search, "jButton1");
        assertEquals(3L, count("employee1"));

        Gui.type(search, "jTextField25", "abc");
        Gui.click(search, "jButton9");
        Gui.explore(search, "", "2");
    }

    @Test
    void employeesFrameSmokeTest() {
        JFrame parent = Gui.visible(Gui.create(() -> new JFrame("parent")));
        Employees frame = Gui.visible(Gui.create(() -> new Employees(parent, employeeService, true)));
        Gui.explore(frame.getContentPane(), "", "abc", "1");
        assertTrue(parent.isVisible());

        Employees readOnly = Gui.visible(Gui.create(() -> new Employees(null, employeeService, false)));
        Gui.explore(readOnly.getContentPane(), "1");
    }

    // ----------------------------------------------------------------- restaurants

    @Test
    void addAndUpdateRestaurantFromForms() {
        Restaurants_Add add = Gui.create(() -> new Restaurants_Add(restaurantsService));
        Gui.show(add);
        Gui.click(add, "jButton7");
        assertTrue(Gui.shown("Please fill all fields"));

        Gui.type(add, "jTextField10", "Kunafa House");
        Gui.type(add, "jTextField12", "Nablus");
        Gui.type(add, "jTextField13", "32.2190, 35.2620");
        Gui.type(add, "jTextField16", "Old City");
        Gui.type(add, "jTextField14", "09:00");
        Gui.type(add, "jTextField17", "23:00");
        Gui.click(add, "jButton7");
        assertTrue(Gui.shown("Restaurant added successfully"));
        assertEquals(4L, count("restaurants"));

        for (String[] bad : new String[][]{{"abc", "09:00"}, {"32.2, 35.2", "9am"}, {"95, 35.2", "09:00"}}) {
            Gui.type(add, "jTextField10", "X");
            Gui.type(add, "jTextField12", "Nablus");
            Gui.type(add, "jTextField13", bad[0]);
            Gui.type(add, "jTextField16", "Street");
            Gui.type(add, "jTextField14", bad[1]);
            Gui.type(add, "jTextField17", "23:00");
            Gui.click(add, "jButton7");
        }
        Gui.click(add, "jButton6");

        Restaurants_Update update = Gui.create(() -> new Restaurants_Update(restaurantsService));
        Gui.show(update);
        Gui.click(update, "jButton8");
        Gui.type(update, "jTextField2", "4");
        Gui.click(update, "jButton8");
        Gui.type(update, "jTextField10", "Kunafa Palace");
        Gui.click(update, "jButton7");
        assertEquals("Kunafa Palace",
                TestDatabase.queryValue("SELECT restaurants_name FROM public.restaurants WHERE restaurants_id=4"));
        Gui.type(update, "jTextField2", "999");
        Gui.click(update, "jButton8");
        Gui.click(update, "jButton7");
        Gui.type(update, "jTextField2", "x");
        Gui.click(update, "jButton8");
        Gui.explore(update, "", "4");
    }

    @Test
    void restaurantSearchAndStatusChanges() {
        Restaurants_Search search = Gui.create(() -> new Restaurants_Search(restaurantsService));
        Gui.show(search);

        Gui.explore(search, "", "abc", "3");
        Gui.type(search, "jTextField25", "");
        Gui.type(search, "jTextField30", "Pizza");
        Gui.explore(search, "Pizza");
        assertTrue(Gui.messages().size() > 0);
    }

    @Test
    void restaurantsFrameForAdminAndCustomer() {
        JFrame parent = Gui.visible(Gui.create(() -> new JFrame("parent")));
        Restaurants frame = Gui.visible(Gui.create(() -> new Restaurants(parent, restaurantsService, admin)));
        Restaurants_Display display = Gui.field(frame, "FD");

        Gui.selectRow(display, "jTable1", 0);
        Gui.explore(display, "");
        assertFalse(Gui.openWindows("Meals").isEmpty(), "opening a restaurant shows its meals");

        Gui.explore(frame.getContentPane(), "", "1");
        assertTrue(parent.isVisible());

        AuthenticatedUser customer = new AuthenticatedUser(TestDatabase.CUSTOMER_ID, "CUSTOMER", "CUSTOMER");
        Restaurants customerFrame = Gui.visible(Gui.create(() ->
                new Restaurants(null, restaurantsService, customer)));
        Gui.explore(customerFrame.getContentPane(), "");
        Restaurants legacy = Gui.visible(Gui.create(() -> new Restaurants(null, restaurantsService, false)));
        Gui.explore(legacy.getContentPane(), "");
        assertThrows(IllegalArgumentException.class, () -> new Restaurants(null, null, true));
    }

    // ----------------------------------------------------------------- meals

    @Test
    void addMealFromForm() {
        Meals_Add add = Gui.create(() -> new Meals_Add(mealService, null));
        Gui.show(add);

        Gui.type(add, "nameField", "Shawarma");
        Gui.type(add, "priceField", "18.5");
        Gui.type(add, "typeField", "Main");
        Gui.type(add, "restaurantIdField", "1");
        Gui.explore(add, "");
        Gui.type(add, "nameField", "Shawarma");
        Gui.type(add, "priceField", "18.5");
        Gui.type(add, "typeField", "Main");
        Gui.type(add, "restaurantIdField", "1");
        Gui.click(Gui.button(add, "Add"));

        assertEquals(1L, ((Number) TestDatabase.queryValue(
                "SELECT COUNT(*) FROM public.meals WHERE meals_name='Shawarma'")).longValue());
        Gui.explore(add, "abc", "-1");

        Meals_Add fixed = Gui.create(() -> new Meals_Add(mealService, 1));
        Gui.show(fixed);
        Gui.explore(fixed, "", "12");
    }

    @Test
    void updateMealFromForm() {
        Meals_Update update = Gui.create(() -> new Meals_Update(mealService, null));
        Gui.show(update);

        Gui.click(Gui.button(update, "Update"));
        assertTrue(Gui.shown("Load a meal before updating it."));
        Gui.click(Gui.button(update, "Load"));
        assertTrue(Gui.shown("Enter the Meals ID first."));
        Gui.type(update, "idField", "x");
        Gui.click(Gui.button(update, "Load"));
        Gui.type(update, "idField", "999");
        Gui.click(Gui.button(update, "Load"));
        assertTrue(Gui.shown("Meal ID was not found."));
        Gui.type(update, "idField", "0");
        Gui.click(Gui.button(update, "Load"));

        Gui.type(update, "idField", String.valueOf(TestDatabase.FRIES_MEAL_ID));
        Gui.click(Gui.button(update, "Load"));
        Gui.type(update, "priceField", "abc");
        Gui.click(Gui.button(update, "Update"));
        assertTrue(Gui.shown("must be valid numbers"));
        Gui.type(update, "priceField", "-1");
        Gui.click(Gui.button(update, "Update"));
        assertTrue(Gui.shown("Could not update meal."));
        Gui.type(update, "priceField", "12.00");
        Gui.click(Gui.button(update, "Update"));
        assertTrue(Gui.shown("Meal updated successfully."));
        assertEquals(0, new java.math.BigDecimal("12.00").compareTo((java.math.BigDecimal)
                TestDatabase.queryValue("SELECT price FROM public.meals WHERE meals_id=2")));
        Gui.click(Gui.button(update, "Clear"));

        Meals_Update fixed = Gui.create(() -> new Meals_Update(mealService, 2));
        Gui.show(fixed);
        Gui.type(fixed, "idField", String.valueOf(TestDatabase.BURGER_MEAL_ID));
        Gui.click(Gui.button(fixed, "Load"));
        assertTrue(Gui.shown("does not belong to the selected restaurant"));
        Gui.type(fixed, "idField", String.valueOf(TestDatabase.OTHER_RESTAURANT_MEAL_ID));
        Gui.click(Gui.button(fixed, "Load"));
        Gui.click(Gui.button(fixed, "Update"));
    }

    @Test
    void searchAndDeleteMeals() {
        Meals_Search search = Gui.create(() -> new Meals_Search(mealService, null));
        Gui.show(search);
        JTable table = Gui.field(search, "table");

        Gui.click(Gui.button(search, "Search"));
        Gui.type(search, "nameField", "fries");
        Gui.click(Gui.button(search, "Search"));
        assertEquals(1, table.getRowCount());
        Gui.answerYes(false);
        Gui.selectRow(search, "table", 0);
        Gui.click(Gui.button(search, "Delete"));
        Gui.answerYes(true);
        Gui.selectRow(search, "table", 0);
        Gui.click(Gui.button(search, "Delete"));
        assertEquals(3L, count("meals"));

        Gui.type(search, "nameField", "");
        Gui.type(search, "idField", "abc");
        Gui.click(Gui.button(search, "Search"));
        Gui.type(search, "idField", "-3");
        Gui.click(Gui.button(search, "Search"));
        Gui.click(Gui.button(search, "Clear"));
        Gui.click(Gui.button(search, "Delete"));

        Meals_Display display = Gui.create(() -> new Meals_Display(mealService, 1, true));
        Gui.show(display);
        Gui.answerYes(false);
        Gui.selectRow(display, "table", 0);
        Gui.click(Gui.button(display, "Delete"));
        Gui.answerYes(true);
        Gui.selectRow(display, "table", 0);
        Gui.click(Gui.button(display, "Delete"));
        Gui.click(Gui.button(display, "Refresh"));
        Gui.click(Gui.button(display, "Delete"));
        assertTrue(Gui.messages().size() >= 5);
    }

    @Test
    void mealsFrameForManagersAndCustomers() {
        Meals manage = Gui.visible(Gui.create(() ->
                new Meals(null, mealService, null, true, admin, restaurantsService)));
        Gui.explore(manage.getContentPane(), "", "abc", "1");

        Meals forRestaurant = Gui.visible(Gui.create(() -> new Meals(null, mealService, 1, true)));
        Gui.explore(forRestaurant.getContentPane(), "2");

        AuthenticatedUser customer = new AuthenticatedUser(TestDatabase.CUSTOMER_ID, "CUSTOMER", "CUSTOMER");
        Meals customerView = Gui.visible(Gui.create(() ->
                new Meals(null, mealService, 1, false, customer, restaurantsService)));
        Gui.explore(customerView.getContentPane(), "");

        Meals readOnly = Gui.visible(Gui.create(() -> new Meals(null, mealService, 2, false)));
        Gui.explore(readOnly.getContentPane(), "");

        assertThrows(IllegalArgumentException.class, () -> new Meals(null, null, 1, true));
        assertThrows(IllegalArgumentException.class, () -> new Meals(null, mealService, null, false));
    }
}
