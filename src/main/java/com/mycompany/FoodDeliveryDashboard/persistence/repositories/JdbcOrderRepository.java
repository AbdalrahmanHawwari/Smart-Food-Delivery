package com.mycompany.FoodDeliveryDashboard.persistence.repositories;

import com.mycompany.FoodDeliveryDashboard.domain.entities.Order;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.OrderException;
import com.mycompany.FoodDeliveryDashboard.domain.interfaces.OrderRepository;
import com.mycompany.FoodDeliveryDashboard.persistence.database.DataBase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** JDBC repository for the exact seven-column public.orders table. */
public class JdbcOrderRepository implements OrderRepository {

    private static final String ORDER_COLUMNS =
            "order_id, order_status, location, order_date, "
            + "employee_id, customer_id, delivery_fee";

    @Override
    public List<Order> search(String status, Integer orderId, Integer customerFilter,
                              Integer customerScope, Integer employeeScope) {
        StringBuilder sql = new StringBuilder(
                "SELECT " + ORDER_COLUMNS + " FROM public.\"orders\" "
                + "WHERE LOWER(order_status) = LOWER(?) "
        );
        if (customerScope != null) sql.append("AND customer_id = ? ");
        if (employeeScope != null) sql.append("AND employee_id = ? ");
        if (orderId != null) sql.append("AND order_id = ? ");
        if (customerFilter != null) sql.append("AND customer_id = ? ");
        sql.append("ORDER BY order_date DESC NULLS LAST, order_id DESC");

        List<Order> result = new ArrayList<Order>();
        try (Connection connection = DataBase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            int index = 1;
            statement.setString(index++, status);
            if (customerScope != null) statement.setInt(index++, customerScope);
            if (employeeScope != null) statement.setInt(index++, employeeScope);
            if (orderId != null) statement.setInt(index++, orderId);
            if (customerFilter != null) statement.setInt(index++, customerFilter);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) result.add(map(rs));
            }
            return result;
        } catch (SQLException ex) {
            throw new OrderException("Could not load orders: " + ex.getMessage(), ex);
        }
    }

    @Override
    public Optional<Order> findById(int orderId) {
        String sql = "SELECT " + ORDER_COLUMNS
                + " FROM public.\"orders\" WHERE order_id = ?";
        try (Connection connection = DataBase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.<Order>empty();
            }
        } catch (SQLException ex) {
            throw new OrderException("Could not find order: " + ex.getMessage(), ex);
        }
    }

    /**
     * Locks the requested order and active driver rows, picks a driver with no
     * non-terminal order, and changes employee_id + order_status in one transaction.
     * An order is not approved unless a driver is successfully reserved.
     */
    @Override
    public boolean assignAvailableDriverAndUpdateStatus(
            int orderId, String expectedStatus, String newStatus) {

        String lockOrderSql = "SELECT order_id FROM public.\"orders\" "
                + "WHERE order_id = ? AND LOWER(order_status) = LOWER(?) FOR UPDATE";
        String activeDriversSql = "SELECT employee_id FROM public.employee "
                + "WHERE LOWER(TRIM(job)) = 'driver' "
                + "AND LOWER(TRIM(status)) = 'active' "
                + "ORDER BY employee_id FOR UPDATE";
        String hasCurrentOrderSql = "SELECT 1 FROM public.\"orders\" "
                + "WHERE employee_id = ? "
                + "AND LOWER(TRIM(order_status)) NOT IN ('cancelled', 'completed') "
                + "LIMIT 1";
        String updateSql = "UPDATE public.\"orders\" "
                + "SET employee_id = ?, order_status = ? "
                + "WHERE order_id = ? AND LOWER(order_status) = LOWER(?)";

        try (Connection connection = DataBase.getConnection()) {
            boolean oldAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                // Prevent two managers from approving the same pending order.
                try (PreparedStatement lockOrder = connection.prepareStatement(lockOrderSql)) {
                    lockOrder.setInt(1, orderId);
                    lockOrder.setString(2, expectedStatus);
                    try (ResultSet orderRow = lockOrder.executeQuery()) {
                        if (!orderRow.next()) {
                            connection.rollback();
                            return false;
                        }
                    }
                }

                Integer availableDriverId = null;
                List<Integer> activeDriverIds = new ArrayList<Integer>();

                // Serialize driver allocation. Close the result set before issuing
                // the per-driver availability queries; row locks remain until commit.
                try (PreparedStatement lockDrivers = connection.prepareStatement(activeDriversSql);
                     ResultSet drivers = lockDrivers.executeQuery()) {
                    while (drivers.next()) {
                        activeDriverIds.add(Integer.valueOf(drivers.getInt("employee_id")));
                    }
                }

                for (Integer candidate : activeDriverIds) {
                    boolean hasBusyOrder;
                    try (PreparedStatement checkOrders = connection.prepareStatement(hasCurrentOrderSql)) {
                        checkOrders.setInt(1, candidate.intValue());
                        try (ResultSet currentOrder = checkOrders.executeQuery()) {
                            hasBusyOrder = currentOrder.next();
                        }
                    }
                    if (!hasBusyOrder) {
                        availableDriverId = candidate;
                        break;
                    }
                }

                if (availableDriverId == null) {
                    throw new OrderException(
                            "Cannot approve this order because no active available driver exists. "
                            + "A driver must have job='driver', status='active', and no orders "
                            + "whose status is different from Cancelled or Completed."
                    );
                }

                try (PreparedStatement update = connection.prepareStatement(updateSql)) {
                    update.setInt(1, availableDriverId.intValue());
                    update.setString(2, newStatus);
                    update.setInt(3, orderId);
                    update.setString(4, expectedStatus);
                    if (update.executeUpdate() != 1) {
                        throw new OrderException("The order changed before it could be approved. Refresh and try again.");
                    }
                }

                connection.commit();
                return true;
            } catch (Exception ex) {
                try { connection.rollback(); } catch (SQLException rollbackError) { ex.addSuppressed(rollbackError); }
                if (ex instanceof OrderException) throw (OrderException) ex;
                if (ex instanceof SQLException) {
                    throw new OrderException("Could not assign a driver and update the order: " + ex.getMessage(), ex);
                }
                throw new OrderException("Could not approve the order: " + ex.getMessage(), ex);
            } finally {
                try { connection.setAutoCommit(oldAutoCommit); } catch (SQLException ignored) { }
            }
        } catch (SQLException ex) {
            throw new OrderException("Could not connect while assigning a driver: " + ex.getMessage(), ex);
        }
    }

    @Override
    public boolean updateStatus(int orderId, String expectedStatus, String newStatus,
                                Integer customerScope, Integer employeeScope) {
        StringBuilder sql = new StringBuilder(
                "UPDATE public.\"orders\" SET order_status = ? "
                + "WHERE order_id = ? AND LOWER(order_status) = LOWER(?) "
        );
        if (customerScope != null) sql.append("AND customer_id = ? ");
        if (employeeScope != null) sql.append("AND employee_id = ? ");

        try (Connection connection = DataBase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            int index = 1;
            statement.setString(index++, newStatus);
            statement.setInt(index++, orderId);
            statement.setString(index++, expectedStatus);
            if (customerScope != null) statement.setInt(index++, customerScope);
            if (employeeScope != null) statement.setInt(index++, employeeScope);
            return statement.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new OrderException("Could not update order status: " + ex.getMessage(), ex);
        }
    }

    /** Assumes the customer table is public.customer and its email column is email. */
    @Override
    public String findCustomerEmail(int orderId) {
        String sql = "SELECT c.email FROM public.customer c "
                + "INNER JOIN public.\"orders\" o ON o.customer_id = c.customer_id "
                + "WHERE o.order_id = ?";
        try (Connection connection = DataBase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? rs.getString("email") : null;
            }
        } catch (SQLException ex) {
            throw new OrderException(
                    "The order status was updated, but the customer's email could not be read. "
                    + "Check public.customer.email and its permissions: " + ex.getMessage(), ex);
        }
    }

    @Override
    public boolean delete(int orderId) {
        String sql = "DELETE FROM public.\"orders\" WHERE order_id = ?";
        try (Connection connection = DataBase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderId);
            return statement.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new OrderException(
                    "Could not delete this order. It may be referenced by another table: " + ex.getMessage(), ex);
        }
    }

    private Order map(ResultSet rs) throws SQLException {
        Timestamp timestamp = rs.getTimestamp("order_date");
        Object employeeValue = rs.getObject("employee_id");
        Object customerValue = rs.getObject("customer_id");
        return new Order(
                rs.getInt("order_id"),
                rs.getString("order_status"),
                rs.getString("location"),
                timestamp == null ? null : timestamp.toLocalDateTime(),
                employeeValue == null ? null : Integer.valueOf(((Number) employeeValue).intValue()),
                customerValue == null ? null : Integer.valueOf(((Number) customerValue).intValue()),
                rs.getBigDecimal("delivery_fee")
        );
    }
}
