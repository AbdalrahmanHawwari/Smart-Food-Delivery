package com.mycompany.FoodDeliveryDashboard.testsupport;

import com.mycompany.FoodDeliveryDashboard.infrastructure.security.PasswordHasher;
import com.mycompany.FoodDeliveryDashboard.persistence.database.DataBase;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Helper for the integration tests that use a real PostgreSQL database.
 *
 * <p>For safety these tests run ONLY when the environment variable {@code FOOD_DB_URL}
 * points to a database whose name contains "test" (for example
 * {@code jdbc:postgresql://localhost:5432/food_test}). This way they can never
 * delete data from the real project database. On GitHub Actions the workflow
 * starts a PostgreSQL container and sets these variables.</p>
 */
public final class TestDatabase {

    public static final String ADMIN_EMAIL = "admin@food.com";
    public static final String ADMIN_PASSWORD = "Admin#1234";
    public static final String DRIVER_EMAIL = "driver@food.com";
    public static final String DRIVER_PASSWORD = "Driver#1234";
    public static final String CUSTOMER_EMAIL = "customer@food.com";
    public static final String CUSTOMER_PASSWORD = "Customer#1234";
    public static final String INACTIVE_CUSTOMER_EMAIL = "old.customer@food.com";

    /** IDs of the seeded rows (SERIAL columns restart at 1 after every reset). */
    public static final int ADMIN_ID = 1;
    public static final int BUSY_DRIVER_ID = 2;
    public static final int FREE_DRIVER_ID = 3;
    public static final int INACTIVE_DRIVER_ID = 4;
    public static final int CUSTOMER_ID = 1;
    public static final int INACTIVE_CUSTOMER_ID = 2;
    public static final int CUSTOMER_WITHOUT_ORDERS_ID = 3;
    public static final int OPEN_RESTAURANT_ID = 1;
    public static final int CLOSED_RESTAURANT_ID = 2;
    public static final int INACTIVE_RESTAURANT_ID = 3;
    public static final int BURGER_MEAL_ID = 1;
    public static final int FRIES_MEAL_ID = 2;
    public static final int JUICE_MEAL_ID = 3;
    public static final int OTHER_RESTAURANT_MEAL_ID = 4;
    public static final int PENDING_ORDER_ID = 1;
    public static final int APPROVED_ORDER_ID = 2;
    public static final int OUT_FOR_DELIVERY_ORDER_ID = 3;
    public static final int COMPLETED_ORDER_ID = 4;
    public static final int CANCELLED_ORDER_ID = 5;

    private static String adminHash;
    private static String driverHash;
    private static String customerHash;

    private TestDatabase() {
    }

    /** True when a dedicated test database is configured. */
    public static boolean isAvailable() {
        String url = System.getenv("FOOD_DB_URL");
        return url != null && url.toLowerCase().contains("test")
                && System.getenv("FOOD_DB_USER") != null
                && System.getenv("FOOD_DB_PASSWORD") != null;
    }

    /** Skips the calling test when no test database is configured. */
    public static void assumeAvailable() {
        assumeTrue(isAvailable(),
                "Skipped: set FOOD_DB_URL to a *test* PostgreSQL database to run database tests.");
    }

    /** Drops and recreates all tables, then inserts the sample data. */
    public static void resetAndSeed() {
        assumeAvailable();
        try (Connection connection = DataBase.getConnection()) {
            runScript(connection, "/db/schema.sql");
            seed(connection);
        } catch (Exception ex) {
            throw new IllegalStateException("Could not prepare the test database: " + ex.getMessage(), ex);
        }
    }

    /** Runs a single SQL statement (used by tests to prepare special cases). */
    public static void execute(String sql) {
        try (Connection connection = DataBase.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(sql);
        } catch (SQLException ex) {
            throw new IllegalStateException(ex.getMessage(), ex);
        }
    }

    /** Reads one value from the database (used to check what a repository wrote). */
    public static Object queryValue(String sql) {
        try (Connection connection = DataBase.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {
            return rs.next() ? rs.getObject(1) : null;
        } catch (SQLException ex) {
            throw new IllegalStateException(ex.getMessage(), ex);
        }
    }

    private static void runScript(Connection connection, String resource) throws Exception {
        InputStream input = TestDatabase.class.getResourceAsStream(resource);
        if (input == null) {
            throw new IllegalStateException("Missing resource " + resource);
        }
        StringBuilder script = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().startsWith("--")) {
                    script.append(line).append('\n');
                }
            }
        }
        try (Statement statement = connection.createStatement()) {
            for (String sql : script.toString().split(";")) {
                if (!sql.trim().isEmpty()) {
                    statement.execute(sql);
                }
            }
        }
    }

    private static void seed(Connection c) throws SQLException {
        if (adminHash == null) {
            adminHash = PasswordHasher.hash(ADMIN_PASSWORD);
            driverHash = PasswordHasher.hash(DRIVER_PASSWORD);
            customerHash = PasswordHasher.hash(CUSTOMER_PASSWORD);
        }
        String employeeSql = "INSERT INTO public.employee1 (first_name, last_name, gender, job, email, password, "
                + "phone_num, salary, hire_date, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, DATE '2024-01-15', ?)";
        try (PreparedStatement ps = c.prepareStatement(employeeSql)) {
            addEmployee(ps, "Sara", "Admin", "F", "admin", ADMIN_EMAIL, adminHash, 3000, "active");
            addEmployee(ps, "Omar", "Busy", "M", "driver", DRIVER_EMAIL, driverHash, 2000, "active");
            addEmployee(ps, "Ali", "Free", "M", "driver", "free.driver@food.com", driverHash, 2000, "active");
            addEmployee(ps, "Huda", "Old", "F", "driver", "old.driver@food.com", driverHash, 1800, "inactive");
            ps.executeBatch();
        }

        String customerSql = "INSERT INTO public.customer1 (first_name, last_name, gender, email, password, "
                + "phonenum, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(customerSql)) {
            addCustomer(ps, "Lina", "Saleh", "F", CUSTOMER_EMAIL, customerHash, "0599111222", "active");
            addCustomer(ps, "Sami", "Yasin", "M", INACTIVE_CUSTOMER_EMAIL, customerHash, "0599333444", "inactive");
            addCustomer(ps, "Rami", "Nasser", "M", "new.customer@food.com", customerHash, "0599555666", "active");
            ps.executeBatch();
        }

        try (Statement st = c.createStatement()) {
            st.execute("INSERT INTO public.restaurants (restaurants_name, location, city, opening_time, closing_time, "
                    + "restaurant_status, restaurant_mode, latitude, longitude) VALUES "
                    + "('Pizza Hub', 'Rafidia Street', 'Nablus', '00:00', '23:59:59', 'Active', 'Open', 32.2211, 35.2544),"
                    + "('Night Grill', 'Old City', 'Nablus', '10:00', '10:00', 'Active', 'Closed', 32.2200, 35.2600),"
                    + "('Old Cafe', 'Main Street', 'Jenin', '08:00', '20:00', 'Inactive', 'Closed', 32.4600, 35.3000)");
            st.execute("INSERT INTO public.meals (meals_name, price, \"type\", restaurants_id) VALUES "
                    + "('Burger', 25.00, 'Main', 1), ('Fries', 10.50, 'Side', 1), ('Orange Juice', 8.00, 'Drink', 1),"
                    + "('Mixed Grill', 60.00, 'Main', 2)");
            st.execute("INSERT INTO public.orders (order_status, location, order_date, employee_id, customer_id, "
                    + "delivery_fee, restaurants_id) VALUES "
                    + "('Pending', 'Rafidia, Nablus', TIMESTAMP '2026-12-01 12:00', NULL, 1, 12.00, 1),"
                    + "('Approved', 'Rafidia, Nablus', TIMESTAMP '2026-12-02 12:00', 2, 1, 12.00, 1),"
                    + "('Out For Delivery', 'Rafidia, Nablus', TIMESTAMP '2026-12-03 12:00', 2, 1, 14.00, 1),"
                    + "('Completed', 'Rafidia, Nablus', TIMESTAMP '2026-12-04 12:00', 2, 1, 16.00, 1),"
                    + "('Cancelled', 'Rafidia, Nablus', TIMESTAMP '2026-12-05 12:00', NULL, 1, 18.00, 1)");
            st.execute("INSERT INTO public.order_items (order_id, meals_id, meals_name, quantity, unit_price, total_price) "
                    + "VALUES (1, 1, 'Burger', 2, 25.00, 50.00), (1, 2, 'Fries', 1, 10.50, 10.50),"
                    + "(2, 1, 'Burger', 1, 25.00, 25.00), (3, 3, 'Orange Juice', 3, 8.00, 24.00),"
                    + "(4, 1, 'Burger', 1, 25.00, 25.00), (5, 2, 'Fries', 2, 10.50, 21.00)");
        }
    }

    private static void addEmployee(PreparedStatement ps, String first, String last, String gender, String job,
                                    String email, String hash, double salary, String status) throws SQLException {
        ps.setString(1, first);
        ps.setString(2, last);
        ps.setString(3, gender);
        ps.setString(4, job);
        ps.setString(5, email);
        ps.setString(6, hash);
        ps.setString(7, "0599000000");
        ps.setDouble(8, salary);
        ps.setString(9, status);
        ps.addBatch();
    }

    private static void addCustomer(PreparedStatement ps, String first, String last, String gender, String email,
                                    String hash, String phone, String status) throws SQLException {
        ps.setString(1, first);
        ps.setString(2, last);
        ps.setString(3, gender);
        ps.setString(4, email);
        ps.setString(5, hash);
        ps.setString(6, phone);
        ps.setString(7, status);
        ps.addBatch();
    }
}
