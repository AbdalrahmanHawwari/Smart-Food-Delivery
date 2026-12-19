package com.mycompany.FoodDeliveryDashboard.persistence.repositories;

import com.mycompany.FoodDeliveryDashboard.domain.entities.Meal;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.MealException;
import com.mycompany.FoodDeliveryDashboard.domain.interfaces.MealRepository;
import com.mycompany.FoodDeliveryDashboard.persistence.database.DataBase;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcMealRepository implements MealRepository {

    private static final String SELECT_COLUMNS =
            "meals_id, meals_name, price, \"type\", restaurants_id";

    @Override
    public int add(Meal meal) {
        String sql = "INSERT INTO public.meals "
                + "(meals_name, price, \"type\", restaurants_id) "
                + "VALUES (?, ?, ?, ?) RETURNING meals_id";

        try (Connection connection = DataBase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, meal.getMealsName());
            statement.setBigDecimal(2, meal.getPrice());
            statement.setString(3, meal.getType());
            statement.setInt(4, meal.getRestaurantsId());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("meals_id");
                }
                throw new MealException("The meal was not added.");
            }
        } catch (SQLException ex) {
            throw new MealException("Could not add meal. " + ex.getMessage(), ex);
        }
    }

    @Override
    public void update(Meal meal) {
        String sql = "UPDATE public.meals SET meals_name = ?, price = ?, "
                + "\"type\" = ?, restaurants_id = ? WHERE meals_id = ?";

        try (Connection connection = DataBase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, meal.getMealsName());
            statement.setBigDecimal(2, meal.getPrice());
            statement.setString(3, meal.getType());
            statement.setInt(4, meal.getRestaurantsId());
            statement.setInt(5, meal.getMealsId());

            if (statement.executeUpdate() == 0) {
                throw new MealException("Meal not found.");
            }
        } catch (SQLException ex) {
            throw new MealException("Could not update meal. " + ex.getMessage(), ex);
        }
    }

    @Override
    public void delete(int mealsId) {
        String sql = "DELETE FROM public.meals WHERE meals_id = ?";

        try (Connection connection = DataBase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, mealsId);
            if (statement.executeUpdate() == 0) {
                throw new MealException("Meal not found.");
            }
        } catch (SQLException ex) {
            throw new MealException("Could not delete meal. " + ex.getMessage(), ex);
        }
    }

    @Override
    public Optional<Meal> findById(int mealsId) {
        String sql = "SELECT " + SELECT_COLUMNS
                + " FROM public.meals WHERE meals_id = ?";

        try (Connection connection = DataBase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, mealsId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapMeal(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException ex) {
            throw new MealException("Could not find meal. " + ex.getMessage(), ex);
        }
    }

    @Override
    public List<Meal> findAll() {
        String sql = "SELECT " + SELECT_COLUMNS
                + " FROM public.meals ORDER BY meals_id";
        return executeListQuery(sql, null);
    }

    @Override
    public List<Meal> findByRestaurantId(int restaurantsId) {
        String sql = "SELECT " + SELECT_COLUMNS
                + " FROM public.meals WHERE restaurants_id = ? ORDER BY meals_id";
        return executeListQuery(sql, restaurantsId);
    }

    @Override
    public List<Meal> search(Integer mealsId, String name, String type, Integer restaurantsId) {
        StringBuilder sql = new StringBuilder("SELECT " + SELECT_COLUMNS
                + " FROM public.meals WHERE 1 = 1");
        List<Object> parameters = new ArrayList<Object>();

        if (mealsId != null) {
            sql.append(" AND meals_id = ?");
            parameters.add(mealsId);
        }
        if (name != null && !name.trim().isEmpty()) {
            sql.append(" AND meals_name ILIKE ?");
            parameters.add("%" + name.trim() + "%");
        }
        if (type != null && !type.trim().isEmpty()) {
            sql.append(" AND \"type\" ILIKE ?");
            parameters.add("%" + type.trim() + "%");
        }
        if (restaurantsId != null) {
            sql.append(" AND restaurants_id = ?");
            parameters.add(restaurantsId);
        }
        sql.append(" ORDER BY meals_id");

        List<Meal> meals = new ArrayList<Meal>();
        try (Connection connection = DataBase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < parameters.size(); i++) {
                statement.setObject(i + 1, parameters.get(i));
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    meals.add(mapMeal(resultSet));
                }
            }
            return meals;
        } catch (SQLException ex) {
            throw new MealException("Could not search meals. " + ex.getMessage(), ex);
        }
    }

    private List<Meal> executeListQuery(String sql, Integer restaurantsId) {
        List<Meal> meals = new ArrayList<Meal>();

        try (Connection connection = DataBase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            if (restaurantsId != null) {
                statement.setInt(1, restaurantsId);
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    meals.add(mapMeal(resultSet));
                }
            }
            return meals;
        } catch (SQLException ex) {
            throw new MealException("Could not load meals. " + ex.getMessage(), ex);
        }
    }

    private Meal mapMeal(ResultSet resultSet) throws SQLException {
        return new Meal(
                resultSet.getInt("meals_id"),
                resultSet.getString("meals_name"),
                resultSet.getBigDecimal("price"),
                resultSet.getString("type"),
                resultSet.getInt("restaurants_id")
        );
    }
}
