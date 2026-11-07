
package com.mycompany.FoodDeliveryDashboard.persistence.repositories;

import com.mycompany.FoodDeliveryDashboard.domain.entities.Customer;
import com.mycompany.FoodDeliveryDashboard.persistence.database.DataBase;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcCustomerRepository implements CustomerRepository {

    @Override
    public int add(Customer customer) {

        String sql =
                "INSERT INTO public.customer1 "
                + "(first_name, last_name, gender, email, password, phonenum) "
                + "VALUES (?, ?, ?, ?, ?, ?) "
                + "RETURNING customer_id";

        try (Connection con = DataBase.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, customer.getFirstName());
            ps.setString(2, customer.getLastName());
            ps.setString(3, customer.getGender());
            ps.setString(4, customer.getEmail());
            ps.setString(5, customer.getPasswordHash());
            ps.setString(6, customer.getPhone());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("customer_id");
                }
            }

            throw new SQLException("Customer ID was not generated.");

        } catch (SQLException ex) {
            throw new RuntimeException("Could not add customer.", ex);
        }
    }

    @Override
    public void update(Customer customer) {

        String sql;

        if (customer.getPasswordHash() == null) {
            sql = "UPDATE public.customer1 SET "
                    + "first_name=?, last_name=?, email=?, phonenum=? "
                    + "WHERE customer_id=?";
        } else {
            sql = "UPDATE public.customer1 SET "
                    + "first_name=?, last_name=?, email=?, "
                    + "phonenum=?, password=? "
                    + "WHERE customer_id=?";
        }

        try (Connection con = DataBase.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, customer.getFirstName());
            ps.setString(2, customer.getLastName());
            ps.setString(3, customer.getEmail());
            ps.setString(4, customer.getPhone());

            if (customer.getPasswordHash() == null) {
                ps.setInt(5, customer.getCustomerId());
            } else {
                ps.setString(5, customer.getPasswordHash());
                ps.setInt(6, customer.getCustomerId());
            }

            if (ps.executeUpdate() == 0) {
                throw new SQLException("Customer not found.");
            }

        } catch (SQLException ex) {
            throw new RuntimeException("Could not update customer.", ex);
        }
    }

    @Override
    public void delete(int customerId) {

        String sql = "DELETE FROM public.customer1 WHERE customer_id=?";

        try (Connection con = DataBase.getConnection()) {

            con.setAutoCommit(false);

            try {
                if (hasOrders(con, customerId)) {
                    throw new SQLException(
                            "Cannot delete customer because orders exist."
                    );
                }

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, customerId);

                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("Customer not found.");
                    }
                }

                con.commit();

            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }

        } catch (SQLException ex) {
            throw new RuntimeException(ex.getMessage(), ex);
        }
    }

    @Override

public void deactivate(int customerId) {

    try (Connection con = DataBase.getConnection()) {

        con.setAutoCommit(false);

        try {
            // Check whether the customer has any non-completed
            // and non-canceled orders.
            String checkSql =
                    "SELECT EXISTS ("
                    + "SELECT 1 FROM public.orders1 "
                    + "WHERE customer_id=? "
                    + "AND COALESCE(LOWER(order_status), '') "
                    + "NOT IN ('canceled', 'complete')"
                    + ")";

            try (PreparedStatement ps = con.prepareStatement(checkSql)) {

                ps.setInt(1, customerId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next() && rs.getBoolean(1)) {

                        throw new SQLException(
                                "Cannot deactivate this customer because "
                                + "they have orders that are not Canceled "
                                + "or Complete."
                        );
                    }
                }
            }

            // Deactivate customer only if all orders are
            // Canceled or Complete, or no orders exist.
            String updateSql =
                    "UPDATE public.customer1 "
                    + "SET status='inactive' "
                    + "WHERE customer_id=?";

            try (PreparedStatement ps =
                    con.prepareStatement(updateSql)) {

                ps.setInt(1, customerId);

                if (ps.executeUpdate() == 0) {
                    throw new SQLException("Customer not found.");
                }
            }

            con.commit();

        } catch (SQLException ex) {

            con.rollback();
            throw ex;
        }

    } catch (SQLException ex) {

        throw new RuntimeException(
                "Could not deactivate customer: " + ex.getMessage(),
                ex
        );
    }
}
    @Override
    public void reactivate(int customerId) {

        String sql =
                "UPDATE public.customer1 "
                + "SET status='active' WHERE customer_id=?";

        try (Connection con = DataBase.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, customerId);

            if (ps.executeUpdate() == 0) {
                throw new SQLException("Customer not found.");
            }

        } catch (SQLException ex) {
            throw new RuntimeException("Could not reactivate customer.", ex);
        }
    }

    @Override
    public List<Customer> findAll() {

        return search(null, null, null, null, null);
    }

    @Override
    public List<Customer> search(
            Integer customerId,
            String firstName,
            String lastName,
            String email,
            String status) {

        List<Customer> customers = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
                "SELECT customer_id, first_name, last_name, "
                + "email, phonenum, gender, password, status "
                + "FROM public.customer1 WHERE 1=1"
        );

        List<Object> parameters = new ArrayList<>();

        if (customerId != null) {
            sql.append(" AND customer_id=?");
            parameters.add(customerId);
        }

        if (firstName != null && !firstName.trim().isEmpty()) {
            sql.append(" AND first_name ILIKE ?");
            parameters.add("%" + firstName.trim() + "%");
        }

        if (lastName != null && !lastName.trim().isEmpty()) {
            sql.append(" AND last_name ILIKE ?");
            parameters.add("%" + lastName.trim() + "%");
        }

        if (email != null && !email.trim().isEmpty()) {
            sql.append(" AND email ILIKE ?");
            parameters.add("%" + email.trim() + "%");
        }

        // Customer status is independent of order status.
        if (status != null && !status.trim().isEmpty()
                && !status.equalsIgnoreCase("All")) {
            sql.append(" AND LOWER(status)=LOWER(?)");
            parameters.add(status.trim());
        }

        sql.append(" ORDER BY customer_id");

        try (Connection con = DataBase.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            for (int i = 0; i < parameters.size(); i++) {
                ps.setObject(i + 1, parameters.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    customers.add(mapCustomer(rs));
                }
            }

            return customers;

        } catch (SQLException ex) {
            throw new RuntimeException("Could not search customers.", ex);
        }
    }

    @Override
    public Optional<Customer> findById(int customerId) {

        String sql =
                "SELECT customer_id, first_name, last_name, email, "
                + "phonenum, gender, password, status "
                + "FROM public.customer1 WHERE customer_id=?";

        try (Connection con = DataBase.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, customerId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapCustomer(rs));
                }
            }

            return Optional.empty();

        } catch (SQLException ex) {
            throw new RuntimeException("Could not find customer.", ex);
        }
    }

    private Customer mapCustomer(ResultSet rs) throws SQLException {

        return new Customer(
                rs.getInt("customer_id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("email"),
                rs.getString("phonenum"),
                rs.getString("gender"),
                rs.getString("password"),
                rs.getString("status")
        );
    }

    private boolean hasOrders(Connection con, int customerId)
            throws SQLException {

        String sql =
                "SELECT EXISTS (SELECT 1 FROM public.orders1 "
                + "WHERE customer_id=?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, customerId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getBoolean(1);
            }
        }
    }
}
