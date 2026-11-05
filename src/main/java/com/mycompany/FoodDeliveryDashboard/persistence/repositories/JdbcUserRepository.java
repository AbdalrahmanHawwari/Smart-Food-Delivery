
package com.mycompany.FoodDeliveryDashboard.persistence.repositories;

import com.mycompany.FoodDeliveryDashboard.domain.entities.AuthenticatedUser;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.AccountInactiveException;
import com.mycompany.FoodDeliveryDashboard.domain.interfaces.UserRepository;
import com.mycompany.FoodDeliveryDashboard.infrastructure.security.PasswordHasher;
import com.mycompany.FoodDeliveryDashboard.persistence.database.DataBase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.Locale;

public class JdbcUserRepository implements UserRepository {

    @Override
    public Optional<AuthenticatedUser> authenticate(
            String email,
            String password) {

        String employeeSql =
                "SELECT employee_id, job, status, password "
                + "FROM public.employee1 "
                + "WHERE LOWER(email) = LOWER(?)";

        String customerSql =
                "SELECT customer_id, status, password "
                + "FROM public.customer1 "
                + "WHERE LOWER(email) = LOWER(?)";

        try (Connection connection = DataBase.getConnection()) {

            // First: Check employee account.
            Optional<AuthenticatedUser> employee =
                    authenticateEmployee(
                            connection,
                            employeeSql,
                            email,
                            password
                    );

            if (employee.isPresent()) {
                return employee;
            }

            // Second: Check customer account.
            return authenticateCustomer(
                    connection,
                    customerSql,
                    email,
                    password
            );

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Unable to access the authentication database.",
                    e
            );
        }
    }

    private Optional<AuthenticatedUser> authenticateEmployee(
            Connection connection,
            String sql,
            String email,
            String password) throws SQLException {

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet result = statement.executeQuery()) {

                if (!result.next()) {
                    return Optional.empty();
                }

                String storedHash = result.getString("password");

                if (!PasswordHasher.verify(password, storedHash)) {
                    return Optional.empty();
                }

                String status = result.getString("status");

                if (!"active".equalsIgnoreCase(status)) {

                    throw new AccountInactiveException(
                            "Your employee account is inactive."
                    );
                }

                String job = result.getString("job");

                if (job == null) {
                    throw new IllegalStateException(
                            "Employee role is missing."
                    );
                }

                String normalizedJob =
                        job.trim().toUpperCase(Locale.ROOT);

                if (!"ADMIN".equals(normalizedJob)
                        && !"DRIVER".equals(normalizedJob)) {

                    throw new IllegalStateException(
                            "Unsupported employee role: " + job
                    );
                }

                return Optional.of(
                        new AuthenticatedUser(
                                result.getInt("employee_id"),
                                normalizedJob,
                                "EMPLOYEE"
                        )
                );
            }
        }
    }

    private Optional<AuthenticatedUser> authenticateCustomer(
            Connection connection,
            String sql,
            String email,
            String password) throws SQLException {

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet result = statement.executeQuery()) {

                if (!result.next()) {
                    return Optional.empty();
                }

                String storedHash = result.getString("password");

                if (!PasswordHasher.verify(password, storedHash)) {
                    return Optional.empty();
                }

                String status = result.getString("status");

                if (!"active".equalsIgnoreCase(status)) {

                    throw new AccountInactiveException(
                            "Your customer account is inactive."
                    );
                }

                return Optional.of(
                        new AuthenticatedUser(
                                result.getInt("customer_id"),
                                "CUSTOMER",
                                "CUSTOMER"
                        )
                );
            }
        }
    }
}
