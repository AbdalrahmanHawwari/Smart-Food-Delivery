package com.mycompany.FoodDeliveryDashboard.persistence.repositories;

import com.mycompany.FoodDeliveryDashboard.domain.entities.Employee;
import com.mycompany.FoodDeliveryDashboard.persistence.database.DataBase;
import com.mycompany.FoodDeliveryDashboard.domain.interfaces.EmployeeRepository;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcEmployeeRepository implements EmployeeRepository {

    // ADD EMPLOYEE

    @Override
    public int add(Employee employee) {

        String sql =
                "INSERT INTO public.employee1 "
                + "(first_name, last_name, gender, job, email, password, "
                + "phone_num, salary, hire_date, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'active') "
                + "RETURNING employee_id";

        try (Connection con = DataBase.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, employee.getFirstName());
            ps.setString(2, employee.getLastName());
            ps.setString(3, employee.getGender());
            ps.setString(4, employee.getJob());
            ps.setString(5, employee.getEmail());
            ps.setString(6, employee.getPasswordHash());
            ps.setString(7, employee.getPhone());
            ps.setDouble(8, employee.getSalary());
            ps.setDate(9, Date.valueOf(employee.getHireDate()));

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("employee_id");
                }
            }

            throw new SQLException("Employee ID was not generated.");

        } catch (SQLException ex) {

            throw new RuntimeException(
                    "Could not add employee: " + ex.getMessage(),
                    ex
            );
        }
    }

    // UPDATE EMPLOYEE

    @Override
    public void update(Employee employee) {

        String sql;

        if (employee.getPasswordHash() == null) {

            sql =
                    "UPDATE public.employee1 SET "
                    + "first_name=?, "
                    + "last_name=?, "
                    + "email=?, "
                    + "job=?, "
                    + "phone_num=?, "
                    + "hire_date=?, "
                    + "salary=? "
                    + "WHERE employee_id=?";

        } else {

            sql =
                    "UPDATE public.employee1 SET "
                    + "first_name=?, "
                    + "last_name=?, "
                    + "email=?, "
                    + "job=?, "
                    + "phone_num=?, "
                    + "hire_date=?, "
                    + "salary=?, "
                    + "password=? "
                    + "WHERE employee_id=?";
        }

        try (Connection con = DataBase.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, employee.getFirstName());
            ps.setString(2, employee.getLastName());
            ps.setString(3, employee.getEmail());
            ps.setString(4, employee.getJob());
            ps.setString(5, employee.getPhone());
            ps.setDate(6, Date.valueOf(employee.getHireDate()));
            ps.setDouble(7, employee.getSalary());

            if (employee.getPasswordHash() == null) {

                ps.setInt(8, employee.getEmployeeId());

            } else {

                ps.setString(8, employee.getPasswordHash());
                ps.setInt(9, employee.getEmployeeId());
            }

            if (ps.executeUpdate() == 0) {
                throw new SQLException("Employee not found.");
            }

        } catch (SQLException ex) {

            throw new RuntimeException(
                    "Could not update employee: " + ex.getMessage(),
                    ex
            );
        }
    }

    // DELETE EMPLOYEE

    @Override
    public void delete(int employeeId) {

        String deleteSql =
                "DELETE FROM public.employee1 WHERE employee_id=?";

        try (Connection con = DataBase.getConnection()) {

            con.setAutoCommit(false);

            try {

                if (!employeeExists(con, employeeId)) {

                    throw new SQLException("Employee not found.");
                }

                // Any linked order prevents permanent deletion.
                if (hasOrders(con, employeeId)) {

                    throw new SQLException(
                            "Cannot delete this employee because "
                            + "one or more orders are linked to them."
                    );
                }

                try (PreparedStatement ps =
                        con.prepareStatement(deleteSql)) {

                    ps.setInt(1, employeeId);

                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("Employee not found.");
                    }
                }

                con.commit();

            } catch (SQLException ex) {

                con.rollback();
                throw ex;
            }

        } catch (SQLException ex) {

            throw new RuntimeException(
                    ex.getMessage(),
                    ex
            );
        }
    }

    // DEACTIVATE EMPLOYEE

    @Override
    public void deactivate(int employeeId) {

        try (Connection con = DataBase.getConnection()) {

            con.setAutoCommit(false);

            try {

                String jobSql =
                        "SELECT job FROM public.employee1 "
                        + "WHERE employee_id=?";

                String job;

                try (PreparedStatement ps =
                        con.prepareStatement(jobSql)) {

                    ps.setInt(1, employeeId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException("Employee not found.");
                        }

                        job = rs.getString("job");
                    }
                }

                // Only drivers are restricted by Active orders.
                if ("driver".equalsIgnoreCase(job)
                        && hasActiveOrders(con, employeeId)) {

                    throw new SQLException(
                            "Cannot deactivate this driver because "
                            + "they have Active orders."
                    );
                }

                String updateSql =
                        "UPDATE public.employee1 "
                        + "SET status='inactive' "
                        + "WHERE employee_id=?";

                try (PreparedStatement ps =
                        con.prepareStatement(updateSql)) {

                    ps.setInt(1, employeeId);

                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("Employee not found.");
                    }
                }

                con.commit();

            } catch (SQLException ex) {

                con.rollback();
                throw ex;
            }

        } catch (SQLException ex) {

            throw new RuntimeException(
                    "Could not deactivate employee: "
                    + ex.getMessage(),
                    ex
            );
        }
    }

    // REACTIVATE EMPLOYEE

    @Override
    public void reactivate(int employeeId) {

        String sql =
                "UPDATE public.employee1 "
                + "SET status='active' "
                + "WHERE employee_id=?";

        try (Connection con = DataBase.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, employeeId);

            if (ps.executeUpdate() == 0) {
                throw new SQLException("Employee not found.");
            }

        } catch (SQLException ex) {

            throw new RuntimeException(
                    "Could not reactivate employee: " + ex.getMessage(),
                    ex
            );
        }
    }

    // FIND ALL EMPLOYEES

    @Override
    public List<Employee> findAll() {

        return search(
                null,
                null,
                null,
                null,
                null,
                null
        );
    }

    // SEARCH EMPLOYEES

    @Override
    public List<Employee> search(
            Integer employeeId,
            String firstName,
            String lastName,
            String email,
            String job,
            String status) {

        List<Employee> employees = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
                "SELECT employee_id, first_name, last_name, "
                + "email, phone_num, job, hire_date, salary, "
                + "gender, status "
                + "FROM public.employee1 WHERE 1=1"
        );

        List<Object> parameters = new ArrayList<>();

        if (employeeId != null) {

            sql.append(" AND employee_id=?");
            parameters.add(employeeId);
        }

        if (hasText(firstName)) {

            sql.append(" AND first_name ILIKE ?");
            parameters.add("%" + firstName.trim() + "%");
        }

        if (hasText(lastName)) {

            sql.append(" AND last_name ILIKE ?");
            parameters.add("%" + lastName.trim() + "%");
        }

        if (hasText(email)) {

            sql.append(" AND email ILIKE ?");
            parameters.add("%" + email.trim() + "%");
        }

        if (hasText(job)) {

            sql.append(" AND job ILIKE ?");
            parameters.add("%" + job.trim() + "%");
        }

        // Employee status is independent of order status.
        if (hasText(status)
                && !"All".equalsIgnoreCase(status.trim())) {

            sql.append(" AND LOWER(status)=LOWER(?)");
            parameters.add(status.trim());
        }

        sql.append(" ORDER BY employee_id");

        try (Connection con = DataBase.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(sql.toString())) {

            for (int i = 0; i < parameters.size(); i++) {
                ps.setObject(i + 1, parameters.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    // Search results never retrieve the password hash.
                    employees.add(mapEmployee(rs, null));
                }
            }

            return employees;

        } catch (SQLException ex) {

            throw new RuntimeException(
                    "Could not search employees: " + ex.getMessage(),
                    ex
            );
        }
    }

    // FIND EMPLOYEE BY ID

    @Override
    public Optional<Employee> findById(int employeeId) {

        String sql =
                "SELECT employee_id, first_name, last_name, "
                + "email, phone_num, gender, job, hire_date, "
                + "salary, password, status "
                + "FROM public.employee1 WHERE employee_id=?";

        try (Connection con = DataBase.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, employeeId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return Optional.of(
                            mapEmployee(
                                    rs,
                                    rs.getString("password")
                            )
                    );
                }
            }

            return Optional.empty();

        } catch (SQLException ex) {

            throw new RuntimeException(
                    "Could not find employee: " + ex.getMessage(),
                    ex
            );
        }
    }

    // MAP RESULT SET TO EMPLOYEE

    private Employee mapEmployee(
            ResultSet rs,
            String passwordHash) throws SQLException {

        Date hireDate = rs.getDate("hire_date");

        return new Employee(
                rs.getInt("employee_id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("email"),
                rs.getString("phone_num"),
                rs.getString("gender"),
                rs.getString("job"),
                hireDate == null ? null : hireDate.toLocalDate(),
                rs.getDouble("salary"),
                passwordHash,
                rs.getString("status")
        );
    }

    // HELPER METHODS

    private boolean hasText(String value) {

        return value != null && !value.trim().isEmpty();
    }

    private boolean employeeExists(
            Connection con,
            int employeeId) throws SQLException {

        String sql =
                "SELECT 1 FROM public.employee1 WHERE employee_id=?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, employeeId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private boolean hasOrders(
            Connection con,
            int employeeId) throws SQLException {

        String sql =
                "SELECT EXISTS ("
                + "SELECT 1 FROM public.orders1 "
                + "WHERE employee_id=?"
                + ")";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, employeeId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getBoolean(1);
            }
        }
    }

    private boolean hasActiveOrders(
            Connection con,
            int employeeId) throws SQLException {

        String sql =
                "SELECT EXISTS ("
                + "SELECT 1 FROM public.orders1 "
                + "WHERE employee_id=? "
                + "AND LOWER(COALESCE(order_status,''))='active'"
                + ")";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, employeeId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getBoolean(1);
            }
        }
    }
}