package com.mycompany.FoodDeliveryDashboard.persistence.repositories;

import com.mycompany.FoodDeliveryDashboard.domain.entities.Restaurants;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.RestaurantsException;
import com.mycompany.FoodDeliveryDashboard.domain.interfaces.RestaurantsRepository;
import com.mycompany.FoodDeliveryDashboard.persistence.database.DataBase;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcRestaurantsRepository implements RestaurantsRepository {

    private static final String SELECT_COLUMNS =
            "restaurants_id, restaurants_name, location, city, opening_time, closing_time, "
            + "restaurant_status, restaurant_mode, latitude, longitude";

    @Override
    public int add(Restaurants restaurant) {
        String sql = "INSERT INTO public.restaurants "
                + "(restaurants_name, location, city, opening_time, closing_time, "
                + "restaurant_status, restaurant_mode, latitude, longitude) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DataBase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindFields(statement, restaurant, 1);
            statement.setString(6, restaurant.getRestaurantStatus());
            statement.setString(7, restaurant.getRestaurantMode());
            bindCoordinates(statement, restaurant, 8);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
            throw new RestaurantsException("Restaurant was added, but its generated ID was not returned.");
        } catch (SQLException ex) {
            throw databaseError("Could not add restaurant.", ex);
        }
    }

    @Override
    public void update(Restaurants restaurant) {
        String sql = "UPDATE public.restaurants SET restaurants_name=?, location=?, city=?, "
                + "opening_time=?, closing_time=?, restaurant_status=?, restaurant_mode=?, "
                + "latitude=?, longitude=? WHERE restaurants_id=?";
        try (Connection connection = DataBase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindFields(statement, restaurant, 1);
            statement.setString(6, restaurant.getRestaurantStatus());
            statement.setString(7, restaurant.getRestaurantMode());
            bindCoordinates(statement, restaurant, 8);
            statement.setInt(10, restaurant.getRestaurantsId());
            ensureUpdated(statement.executeUpdate(), restaurant.getRestaurantsId());
        } catch (SQLException ex) {
            throw databaseError("Could not update restaurant.", ex);
        }
    }

    private void bindFields(PreparedStatement statement, Restaurants restaurant, int start) throws SQLException {
        statement.setString(start, restaurant.getRestaurantsName());
        statement.setString(start + 1, restaurant.getLocation());
        statement.setString(start + 2, restaurant.getCity());
        statement.setTime(start + 3, Time.valueOf(restaurant.getOpeningTime()));
        statement.setTime(start + 4, Time.valueOf(restaurant.getClosingTime()));
    }

    private void bindCoordinates(PreparedStatement statement, Restaurants restaurant, int start) throws SQLException {
        if (restaurant.getLatitude() == null || restaurant.getLongitude() == null) {
            statement.setNull(start, Types.NUMERIC);
            statement.setNull(start + 1, Types.NUMERIC);
        } else {
            statement.setBigDecimal(start, BigDecimal.valueOf(restaurant.getLatitude()));
            statement.setBigDecimal(start + 1, BigDecimal.valueOf(restaurant.getLongitude()));
        }
    }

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

    @Override
    public void deactivate(int restaurantId) { updateStatus(restaurantId, "Inactive", "Closed"); }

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

    /** restaurantName is a general text filter across name, address, city and exact coordinates. */
    @Override
    public List<Restaurants> search(Integer restaurantId, String restaurantName, String restaurantStatus) {
        StringBuilder sql = new StringBuilder("SELECT ").append(SELECT_COLUMNS)
                .append(" FROM public.restaurants WHERE 1=1");
        if (restaurantId != null) sql.append(" AND restaurants_id=?");
        if (restaurantName != null && !restaurantName.trim().isEmpty()) {
            sql.append(" AND (restaurants_name ILIKE ? OR location ILIKE ? OR city ILIKE ? "
                    + "OR CAST(latitude AS TEXT) ILIKE ? OR CAST(longitude AS TEXT) ILIKE ? "
                    + "OR CONCAT(CAST(latitude AS TEXT), ',', CAST(longitude AS TEXT)) ILIKE ?)");
        }
        if (restaurantStatus != null && !restaurantStatus.trim().isEmpty()) {
            sql.append(" AND LOWER(restaurant_status)=LOWER(?)");
        }
        sql.append(" ORDER BY restaurants_id");

        try (Connection connection = DataBase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            int index = 1;
            if (restaurantId != null) statement.setInt(index++, restaurantId);
            if (restaurantName != null && !restaurantName.trim().isEmpty()) {
                String pattern = "%" + restaurantName.trim() + "%";
                for (int i = 0; i < 6; i++) statement.setString(index++, pattern);
            }
            if (restaurantStatus != null && !restaurantStatus.trim().isEmpty()) {
                statement.setString(index, restaurantStatus.trim());
            }
            try (ResultSet result = statement.executeQuery()) {
                List<Restaurants> restaurants = new ArrayList<Restaurants>();
                while (result.next()) restaurants.add(map(result));
                return restaurants;
            }
        } catch (SQLException ex) {
            throw databaseError("Could not search restaurants.", ex);
        }
    }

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

    private Restaurants map(ResultSet result) throws SQLException {
        Time opening = result.getTime("opening_time");
        Time closing = result.getTime("closing_time");
        BigDecimal latitudeValue = result.getBigDecimal("latitude");
        BigDecimal longitudeValue = result.getBigDecimal("longitude");
        Double latitude = latitudeValue == null ? null : latitudeValue.doubleValue();
        Double longitude = longitudeValue == null ? null : longitudeValue.doubleValue();
        return new Restaurants(
                result.getInt("restaurants_id"),
                result.getString("restaurants_name"),
                result.getString("location"),
                result.getString("city"),
                latitude,
                longitude,
                opening == null ? null : opening.toLocalTime(),
                closing == null ? null : closing.toLocalTime(),
                result.getString("restaurant_status"),
                result.getString("restaurant_mode")
        );
    }

    private void ensureUpdated(int count, int id) {
        if (count == 0) throw new RestaurantsException("Restaurant with ID " + id + " was not found.");
    }

    private RestaurantsException databaseError(String message, SQLException cause) {
        return new RestaurantsException(message + " " + cause.getMessage(), cause);
    }
}
