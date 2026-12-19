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

/** JDBC access to orders. No timed status transitions are implemented here. */
public class JdbcOrderRepository implements OrderRepository {
    private static final String ORDER_COLUMNS =
            "order_id, order_status, location, order_date, employee_id, "
            + "customer_id, delivery_fee, restaurants_id";

    @Override
    public List<Order> search(String status, Integer orderId, Integer customerFilter,
                              Integer customerScope, Integer employeeScope) {
        StringBuilder sql = new StringBuilder("SELECT " + ORDER_COLUMNS
                + " FROM public.\"orders\" WHERE LOWER(order_status) = LOWER(?) ");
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
            if (customerScope != null) statement.setInt(index++, customerScope.intValue());
            if (employeeScope != null) statement.setInt(index++, employeeScope.intValue());
            if (orderId != null) statement.setInt(index++, orderId.intValue());
            if (customerFilter != null) statement.setInt(index++, customerFilter.intValue());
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
        String sql = "SELECT " + ORDER_COLUMNS + " FROM public.\"orders\" WHERE order_id = ?";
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

    /** Reserves one active, idle driver and updates employee_id/status atomically. */
    @Override
    public boolean assignAvailableDriverAndUpdateStatus(int orderId,
                                                         String expectedStatus,
                                                         String newStatus) {
        String lockOrderSql = "SELECT order_id FROM public.\"orders\" "
                + "WHERE order_id = ? AND LOWER(order_status) = LOWER(?) FOR UPDATE";
        String activeDriversSql = "SELECT employee_id FROM public.employee "
                + "WHERE LOWER(TRIM(job)) = 'driver' AND LOWER(TRIM(status)) = 'active' "
                + "ORDER BY employee_id FOR UPDATE";
        String busyOrderSql = "SELECT 1 FROM public.\"orders\" WHERE employee_id = ? "
                + "AND LOWER(TRIM(order_status)) NOT IN ('cancelled', 'completed') LIMIT 1";
        String updateSql = "UPDATE public.\"orders\" SET employee_id = ?, order_status = ? "
                + "WHERE order_id = ? AND LOWER(order_status) = LOWER(?)";

        try (Connection connection = DataBase.getConnection()) {
            boolean oldAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                try (PreparedStatement lockOrder = connection.prepareStatement(lockOrderSql)) {
                    lockOrder.setInt(1, orderId);
                    lockOrder.setString(2, expectedStatus);
                    try (ResultSet row = lockOrder.executeQuery()) {
                        if (!row.next()) {
                            connection.rollback();
                            return false;
                        }
                    }
                }

                Integer availableDriverId = null;
                List<Integer> activeDriverIds = new ArrayList<Integer>();
                try (PreparedStatement lockDrivers = connection.prepareStatement(activeDriversSql);
                     ResultSet drivers = lockDrivers.executeQuery()) {
                    while (drivers.next()) activeDriverIds.add(Integer.valueOf(drivers.getInt("employee_id")));
                }

                for (Integer candidate : activeDriverIds) {
                    boolean busy;
                    try (PreparedStatement check = connection.prepareStatement(busyOrderSql)) {
                        check.setInt(1, candidate.intValue());
                        try (ResultSet current = check.executeQuery()) { busy = current.next(); }
                    }
                    if (!busy) {
                        availableDriverId = candidate;
                        break;
                    }
                }

                if (availableDriverId == null) {
                    throw new OrderException("لا يمكن قبول الطلب: لا يوجد سائق نشط ومتاح حاليًا. "
                            + "يجب أن تكون وظيفة الموظف Driver وحالته Active، وألا يكون لديه طلب "
                            + "حالته غير Cancelled أو Completed.");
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
                try { connection.rollback(); } catch (SQLException rollbackEx) { ex.addSuppressed(rollbackEx); }
                if (ex instanceof OrderException) throw (OrderException) ex;
                if (ex instanceof SQLException) throw new OrderException("Could not assign a driver: " + ex.getMessage(), ex);
                throw new OrderException("Could not approve order: " + ex.getMessage(), ex);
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
        StringBuilder sql = new StringBuilder("UPDATE public.\"orders\" SET order_status = ? "
                + "WHERE order_id = ? AND LOWER(order_status) = LOWER(?) ");
        if (customerScope != null) sql.append("AND customer_id = ? ");
        if (employeeScope != null) sql.append("AND employee_id = ? ");
        try (Connection connection = DataBase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            int index = 1;
            statement.setString(index++, newStatus);
            statement.setInt(index++, orderId);
            statement.setString(index++, expectedStatus);
            if (customerScope != null) statement.setInt(index++, customerScope.intValue());
            if (employeeScope != null) statement.setInt(index++, employeeScope.intValue());
            return statement.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new OrderException("Could not update order status: " + ex.getMessage(), ex);
        }
    }

    @Override
    public String findCustomerEmail(int orderId) {
        String sql = "SELECT c.email FROM public.customer c JOIN public.\"orders\" o "
                + "ON o.customer_id = c.customer_id WHERE o.order_id = ?";
        try (Connection connection = DataBase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderId);
            try (ResultSet rs = statement.executeQuery()) { return rs.next() ? rs.getString("email") : null; }
        } catch (SQLException ex) {
            throw new OrderException("Could not read customer email. Check public.customer.email: " + ex.getMessage(), ex);
        }
    }

    @Override
    public boolean delete(int orderId) {
        String sql = "DELETE FROM public.\"orders\" WHERE order_id = ?";
        try (Connection connection = DataBase.getConnection()) {
            boolean oldAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                // Delete child rows first so this works even without ON DELETE CASCADE.
                try (PreparedStatement items = connection.prepareStatement(
                        "DELETE FROM public.order_items WHERE order_id = ?")) {
                    items.setInt(1, orderId);
                    items.executeUpdate();
                }
                int deleted;
                try (PreparedStatement order = connection.prepareStatement(sql)) {
                    order.setInt(1, orderId);
                    deleted = order.executeUpdate();
                }
                connection.commit();
                return deleted == 1;
            } catch (SQLException ex) {
                try { connection.rollback(); } catch (SQLException rollbackEx) { ex.addSuppressed(rollbackEx); }
                throw new OrderException("Could not delete order: " + ex.getMessage(), ex);
            } finally {
                try { connection.setAutoCommit(oldAutoCommit); } catch (SQLException ignored) { }
            }
        } catch (SQLException ex) {
            throw new OrderException("Could not connect while deleting order: " + ex.getMessage(), ex);
        }
    }

    private Order map(ResultSet rs) throws SQLException {
        Timestamp timestamp = rs.getTimestamp("order_date");
        Object employee = rs.getObject("employee_id");
        Object customer = rs.getObject("customer_id");
        Object restaurant = rs.getObject("restaurants_id");
        return new Order(rs.getInt("order_id"), rs.getString("order_status"),
                rs.getString("location"), timestamp == null ? null : timestamp.toLocalDateTime(),
                employee == null ? null : Integer.valueOf(((Number) employee).intValue()),
                customer == null ? null : Integer.valueOf(((Number) customer).intValue()),
                rs.getBigDecimal("delivery_fee"),
                restaurant == null ? null : Integer.valueOf(((Number) restaurant).intValue()));
    }
}
