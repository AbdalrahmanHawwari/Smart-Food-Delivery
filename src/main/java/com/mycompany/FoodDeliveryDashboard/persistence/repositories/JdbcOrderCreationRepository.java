package com.mycompany.FoodDeliveryDashboard.persistence.repositories;

import com.mycompany.FoodDeliveryDashboard.domain.entities.OrderItemSelection;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.OrderException;
import com.mycompany.FoodDeliveryDashboard.domain.interfaces.OrderCreationRepository;
import com.mycompany.FoodDeliveryDashboard.persistence.database.DataBase;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Persists the order header and all order_items atomically. Prices come from public.meals. */
public class JdbcOrderCreationRepository implements OrderCreationRepository {

    @Override
    public OrderCreationResult createPendingOrder(
            int customerId, int restaurantId, String deliveryAddress,
            BigDecimal deliveryFee, List<OrderItemSelection> items) {

        if (items == null || items.isEmpty()) {
            throw new OrderException("Select at least one meal before placing the order.");
        }
        if (deliveryFee == null || deliveryFee.compareTo(new BigDecimal("10.00")) < 0) {
            throw new OrderException("Delivery fee must be at least 10.00 ILS.");
        }
        if (customerId <= 0 || restaurantId <= 0) {
            throw new OrderException("Customer and restaurant IDs must be valid.");
        }

        String restaurantSql = "SELECT restaurant_status, restaurant_mode "
                + "FROM public.restaurants WHERE restaurants_id = ? FOR SHARE";
        String customerSql = "SELECT status FROM public.customer WHERE customer_id = ? FOR SHARE";
        String insertOrderSql = "INSERT INTO public.\"orders\" "
                + "(order_status, location, order_date, employee_id, customer_id, delivery_fee, restaurants_id) "
                + "VALUES ('Pending', ?, CURRENT_TIMESTAMP, NULL, ?, ?, ?) RETURNING order_id";
        String mealSql = "SELECT meals_name, price, restaurants_id FROM public.meals "
                + "WHERE meals_id = ? FOR SHARE";
        String insertItemSql = "INSERT INTO public.order_items "
                + "(order_id, meals_id, meals_name, quantity, unit_price, total_price) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DataBase.getConnection()) {
            boolean oldAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement statement = connection.prepareStatement(restaurantSql)) {
                    statement.setInt(1, restaurantId);
                    try (ResultSet rs = statement.executeQuery()) {
                        if (!rs.next()) throw new OrderException("The selected restaurant does not exist.");
                        if (!"active".equalsIgnoreCase(rs.getString("restaurant_status"))) {
                            throw new OrderException("The selected restaurant is inactive.");
                        }
                        if (!"open".equalsIgnoreCase(rs.getString("restaurant_mode"))) {
                            throw new OrderException("The selected restaurant is closed.");
                        }
                    }
                }

                try (PreparedStatement statement = connection.prepareStatement(customerSql)) {
                    statement.setInt(1, customerId);
                    try (ResultSet rs = statement.executeQuery()) {
                        if (!rs.next() || !"active".equalsIgnoreCase(rs.getString("status"))) {
                            throw new OrderException("Your customer account is inactive or does not exist.");
                        }
                    }
                }

                int orderId;
                try (PreparedStatement statement = connection.prepareStatement(insertOrderSql)) {
                    statement.setString(1, deliveryAddress);
                    statement.setInt(2, customerId);
                    statement.setBigDecimal(3, deliveryFee);
                    statement.setInt(4, restaurantId);
                    try (ResultSet rs = statement.executeQuery()) {
                        if (!rs.next()) throw new OrderException("The order record could not be created.");
                        orderId = rs.getInt("order_id");
                    }
                }

                BigDecimal mealsTotal = BigDecimal.ZERO;
                Set<Integer> seenMealIds = new HashSet<Integer>();
                try (PreparedStatement mealStatement = connection.prepareStatement(mealSql);
                     PreparedStatement itemStatement = connection.prepareStatement(insertItemSql)) {
                    for (OrderItemSelection item : items) {
                        if (item == null || item.getMealsId() <= 0 || item.getQuantity() <= 0) {
                            throw new OrderException("The order contains an invalid meal or quantity.");
                        }
                        if (!seenMealIds.add(Integer.valueOf(item.getMealsId()))) {
                            throw new OrderException("A meal appears more than once in the cart. Refresh the cart and try again.");
                        }

                        String mealsName;
                        BigDecimal unitPrice;
                        int mealRestaurantId;
                        mealStatement.setInt(1, item.getMealsId());
                        try (ResultSet mealRs = mealStatement.executeQuery()) {
                            if (!mealRs.next()) throw new OrderException("Meal ID " + item.getMealsId() + " no longer exists.");
                            mealsName = mealRs.getString("meals_name");
                            unitPrice = mealRs.getBigDecimal("price");
                            mealRestaurantId = mealRs.getInt("restaurants_id");
                        }

                        if (mealRestaurantId != restaurantId) {
                            throw new OrderException("Meal '" + mealsName + "' does not belong to the selected restaurant.");
                        }
                        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
                            throw new OrderException("Meal '" + mealsName + "' has an invalid price.");
                        }

                        BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(item.getQuantity()))
                                .setScale(2, RoundingMode.HALF_UP);
                        mealsTotal = mealsTotal.add(lineTotal);

                        itemStatement.setInt(1, orderId);
                        itemStatement.setInt(2, item.getMealsId());
                        itemStatement.setString(3, mealsName);
                        itemStatement.setInt(4, item.getQuantity());
                        itemStatement.setBigDecimal(5, unitPrice);
                        itemStatement.setBigDecimal(6, lineTotal);
                        itemStatement.addBatch();
                    }
                    itemStatement.executeBatch();
                }

                mealsTotal = mealsTotal.setScale(2, RoundingMode.HALF_UP);
                BigDecimal finalTotal = mealsTotal.add(deliveryFee).setScale(2, RoundingMode.HALF_UP);
                connection.commit();
                return new OrderCreationResult(orderId, mealsTotal, deliveryFee, finalTotal);
            } catch (Exception ex) {
                try { connection.rollback(); } catch (SQLException rollbackEx) { ex.addSuppressed(rollbackEx); }
                if (ex instanceof OrderException) throw (OrderException) ex;
                if (ex instanceof SQLException) {
                    throw new OrderException("Could not save order and order items: " + ex.getMessage(), ex);
                }
                throw new OrderException("Could not create order: " + ex.getMessage(), ex);
            } finally {
                try { connection.setAutoCommit(oldAutoCommit); } catch (SQLException ignored) { }
            }
        } catch (SQLException ex) {
            throw new OrderException("Could not connect to the database: " + ex.getMessage(), ex);
        }
    }
}
