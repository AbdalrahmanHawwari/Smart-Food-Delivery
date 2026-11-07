package com.mycompany.FoodDeliveryDashboard.persistence.repositories;

import com.mycompany.FoodDeliveryDashboard.domain.entities.Restaurants;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.RestaurantsException;
import com.mycompany.FoodDeliveryDashboard.domain.interfaces.RestaurantsRepository;
import com.mycompany.FoodDeliveryDashboard.persistence.database.DataBase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of the RestaurantsRepository interface.
 * Manages database persistence operations for restaurants using PostgreSQL,
 * including CRUD operations, search filters, status/mode updates, and result mapping.
 * 
 * @author Abdalrahman Hawwari
 */
public class JdbcRestaurantsRepository implements RestaurantsRepository {

    /** Standard SQL columns selection clause for restaurant queries. */
    private static final String SELECT_COLUMNS =
            "restaurants_id, restaurants_name, location, city, opening_time, closing_time, restaurant_status, restaurant_mode";

    /**
     * Inserts a new restaurant record into the database.
     *
     * @param restaurant The restaurant entity to add.
     * @return The generated restaurant ID.
     * @throws RestaurantsException if the insert fails or generated keys are missing.
     */
    @Override
    public int add(Restaurants restaurant) {
        String sql = "INSERT INTO public.restaurants "
                + "(restaurants_name, location, city, opening_time, closing_time, restaurant_status, restaurant_mode) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DataBase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindFields(statement, restaurant, 1);
            statement.setString(6, restaurant.getRestaurantStatus());
            statement.setString(7, restaurant.getRestaurantMode());
            statement.executeUpdate();
            
            // Retrieve generated primary key ID
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
            throw new RestaurantsException("Restaurant was added, but its generated ID was not returned.");
        } catch (SQLException ex) {
            throw databaseError("Could not add restaurant.", ex);
        }
    }

    /**
     * Updates an existing restaurant record in the database.
     *
     * @param restaurant The restaurant entity with updated values.
     * @throws RestaurantsException if the update fails or the restaurant ID is not found.
     */
    @Override
    public void update(Restaurants restaurant) {
        String sql = "UPDATE public.restaurants SET restaurants_name=?, location=?, city=?, opening_time=?, closing_time=?, restaurant_status=?, restaurant_mode=? WHERE restaurants_id=?";
        try (Connection connection = DataBase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindFields(statement, restaurant, 1);
            statement.setString(6, restaurant.getRestaurantStatus());
            statement.setString(7, restaurant.getRestaurantMode());
            statement.setInt(8, restaurant.getRestaurantsId());
            ensureUpdated(statement.executeUpdate(), restaurant.getRestaurantsId());
        } catch (SQLException ex) {
            throw databaseError("Could not update restaurant.", ex);
        }
    }

    /**
     * Binds common restaurant fields (name, location, city, opening time, closing time) to a PreparedStatement.
     *
     * @param statement  The PreparedStatement object.
     * @param restaurant The restaurant entity.
     * @param start      The starting parameter index.
     * @throws SQLException if a database access error occurs.
     */
    private void bindFields(PreparedStatement statement, Restaurants restaurant, int start) throws SQLException {
        statement.setString(start, restaurant.getRestaurantsName());
        statement.setString(start + 1, restaurant.getLocation());
        statement.setString(start + 2, restaurant.getCity());
        statement.setTime(start + 3, Time.valueOf(restaurant.getOpeningTime()));
        statement.setTime(start + 4, Time.valueOf(restaurant.getClosingTime()));
    }

    /**
     * Deletes a restaurant record by its ID.
     *
     * @param restaurantId The ID of the restaurant to delete.
     * @throws RestaurantsException if the deletion fails or the restaurant is not found.
     */
    @Override
    public void delete(int restaurantId) {
        String sql = "DELETE FROM public.restaurants WHERE restaurants_id=?";
        try (Connection connection = DataBase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, restaurantId);
            ensureUpdated(statement.executeUpdate(), restaurantId);
        } catch (SQLException ex) {
            throw databaseError("Could not delete restaurant.", ex);
        }
    }

    /**
     * Deactivates a restaurant by setting its status to "Inactive" and mode to "Closed".
     *
     * @param restaurantId The ID of the restaurant to deactivate.
     */
    @Override
    public void deactivate(int restaurantId) {
        updateStatus(restaurantId, "Inactive", "Closed");
    }

    /**
     * Updates the operational status and mode for a specific restaurant.
     *
     * @param restaurantId The restaurant ID.
     * @param status       The new status.
     * @param mode         The new mode.
     */
    @Override
    public void updateStatus(int restaurantId, String status, String mode) {
        String sql = "UPDATE public.restaurants SET restaurant_status=?, restaurant_mode=? WHERE restaurants_id=?";
        try (Connection connection = DataBase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, Restaurants.normalizeStatus(status));
            statement.setString(2, Restaurants.normalizeMode(mode));
            statement.setInt(3, restaurantId);
            ensureUpdated(statement.executeUpdate(), restaurantId);
        } catch (SQLException ex) {
            throw databaseError("Could not update restaurant status.", ex);
        }
    }

    /**
     * Updates the operational mode (e.g., Open/Closed) for a specific restaurant.
     *
     * @param restaurantId The restaurant ID.
     * @param mode         The new mode.
     */
    @Override
    public void updateMode(int restaurantId, String mode) {
        String sql = "UPDATE public.restaurants SET restaurant_mode=? WHERE restaurants_id=?";
        try (Connection connection = DataBase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, Restaurants.normalizeMode(mode));
            statement.setInt(2, restaurantId);
            ensureUpdated(statement.executeUpdate(), restaurantId);
        } catch (SQLException ex) {
            throw databaseError("Could not update restaurant mode.", ex);
        }
    }

    /**
     * Finds a restaurant by its unique ID.
     *
     * @param restaurantId The restaurant ID.
     * @return An Optional containing the restaurant entity if found, or empty otherwise.
     */
    @Override
    public Optional<Restaurants> findById(int restaurantId) {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM public.restaurants WHERE restaurants_id=?";
        try (Connection connection = DataBase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, restaurantId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.<Restaurants>empty();
            }
        } catch (SQLException ex) {
            throw databaseError("Could not find restaurant.", ex);
        }
    }

    /**
     * Retrieves all restaurants ordered by ID.
     *
     * @return A list of all restaurant entities.
     */
    @Override
    public List<Restaurants> findAll() {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM public.restaurants ORDER BY restaurants_id";
        try (Connection connection = DataBase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            List<Restaurants> restaurants = new ArrayList<Restaurants>();
            while (result.next()) restaurants.add(map(result));
            return restaurants;
        } catch (SQLException ex) {
            throw databaseError("Could not load restaurants.", ex);
        }
    }

    /**
     * Searches for restaurants based on optional filters (ID, Name matching ILIKE, and Status).
     *
     * @param restaurantId     Optional restaurant ID filter.
     * @param restaurantName   Optional restaurant name filter.
     * @param restaurantStatus Optional status filter.
     * @return A list of matching restaurant entities.
     */
    @Override
    public List<Restaurants> search(Integer restaurantId, String restaurantName, String restaurantStatus) {
        StringBuilder sql = new StringBuilder("SELECT ").append(SELECT_COLUMNS)
                .append(" FROM public.restaurants WHERE 1=1");
        if (restaurantId != null) sql.append(" AND restaurants_id=?");
        if (restaurantName != null && !restaurantName.trim().isEmpty()) sql.append(" AND restaurants_name ILIKE ?");
        if (restaurantStatus != null && !restaurantStatus.trim().isEmpty()) sql.append(" AND LOWER(restaurant_status)=LOWER(?)");
        sql.append(" ORDER BY restaurants_id");

        try (Connection connection = DataBase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            int index = 1;
            if (restaurantId != null) statement.setInt(index++, restaurantId);
            if (restaurantName != null && !restaurantName.trim().isEmpty()) statement.setString(index++, "%" + restaurantName.trim() + "%");
            if (restaurantStatus != null && !restaurantStatus.trim().isEmpty()) statement.setString(index, restaurantStatus.trim());
            try (ResultSet result = statement.executeQuery()) {
                List<Restaurants> restaurants = new ArrayList<Restaurants>();
                while (result.next()) restaurants.add(map(result));
                return restaurants;
            }
        } catch (SQLException ex) {
            throw databaseError("Could not search restaurants.", ex);
        }
    }

    /**
     * Retrieves all active and open restaurants available for customers.
     *
     * @return A list of available restaurant entities.
     */
    @Override
    public List<Restaurants> findActiveAndOpen() {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM public.restaurants "
                + "WHERE LOWER(restaurant_status)='active' AND LOWER(restaurant_mode)='open' ORDER BY restaurants_id";
        try (Connection connection = DataBase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            List<Restaurants> restaurants = new ArrayList<Restaurants>();
            while (result.next()) restaurants.add(map(result));
            return restaurants;
        } catch (SQLException ex) {
            throw databaseError("Could not load available restaurants.", ex);
        }
    }

    /**
     * Maps a database ResultSet row to a Restaurants domain entity.
     *
     * @param result The ResultSet instance.
     * @return The mapped Restaurants object.
     * @throws SQLException if column retrieval fails.
     */
    private Restaurants map(ResultSet result) throws SQLException {
        Time opening = result.getTime("opening_time");
        Time closing = result.getTime("closing_time");
        return new Restaurants(
                result.getInt("restaurants_id"),
                result.getString("restaurants_name"),
                result.getString("location"),
                result.getString("city"),
                opening == null ? null : opening.toLocalTime(),
                closing == null ? null : closing.toLocalTime(),
                result.getString("restaurant_status"),
                result.getString("restaurant_mode")
        );
    }

    /**
     * Ensures that a database modification query affected at least one row.
     *
     * @param count The update count.
     * @param id    The restaurant ID involved.
     * @throws RestaurantsException if count is 0.
     */
    private void ensureUpdated(int count, int id) {
        if (count == 0) throw new RestaurantsException("Restaurant with ID " + id + " was not found.");
    }

    /**
     * Wraps an SQLException into a custom RestaurantsException.
     *
     * @param message Error message description.
     * @param cause   The original SQLException.
     * @return A constructed RestaurantsException.
     */
    private RestaurantsException databaseError(String message, SQLException cause) {
        return new RestaurantsException(message + " " + cause.getMessage(), cause);
    }
}