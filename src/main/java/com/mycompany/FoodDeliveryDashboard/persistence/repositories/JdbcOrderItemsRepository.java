package com.mycompany.FoodDeliveryDashboard.persistence.repositories;

import com.mycompany.FoodDeliveryDashboard.domain.entities.OrderItem;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.OrderException;
import com.mycompany.FoodDeliveryDashboard.domain.interfaces.OrderItemsRepository;
import com.mycompany.FoodDeliveryDashboard.persistence.database.DataBase;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcOrderItemsRepository implements OrderItemsRepository {
    @Override
    public List<OrderItem> findByOrderId(int orderId) {
        String sql = "SELECT order_item_id, order_id, meals_id, meals_name, "
                + "quantity, unit_price, total_price FROM public.order_items "
                + "WHERE order_id = ? ORDER BY order_item_id";
        List<OrderItem> items = new ArrayList<OrderItem>();
        try (Connection connection = DataBase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    items.add(new OrderItem(
                            rs.getInt("order_item_id"), rs.getInt("order_id"),
                            rs.getInt("meals_id"), rs.getString("meals_name"),
                            rs.getInt("quantity"), rs.getBigDecimal("unit_price"),
                            rs.getBigDecimal("total_price")));
                }
            }
            return items;
        } catch (SQLException ex) {
            throw new OrderException("Could not load order items: " + ex.getMessage(), ex);
        }
    }
}
