package com.mycompany.FoodDeliveryDashboard.infrastructure.utilities;

import com.mycompany.FoodDeliveryDashboard.infrastructure.security.PasswordHasher;
import com.mycompany.FoodDeliveryDashboard.persistence.database.DataBase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CreateAdminEmployee {

    public static void main(String[] args) {

        // بيانات المدير التجريبي
        String firstName = "Emlye";
        String lastName = "Admin";
        String email = "emlye.admin@gmail.com";
        String phone = "0599000000";
        String gender = "M";
        String password = "Admin@12345";
        String job = "Admin";

       
String passwordHash = PasswordHasher.hash(password);
        String sql =
                "INSERT INTO public.employee1 "
                + "(first_name, last_name, email, phone_num, "
                + "gender, password, job, salary, hire_date, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, CURRENT_DATE, ?) "
                + "RETURNING employee_id";

        try (Connection con = DataBase.getConnection()) {

            // منع إدخال نفس البريد الإلكتروني مرتين
            String checkSql =
                    "SELECT EXISTS (SELECT 1 FROM public.employee1 "
                    + "WHERE LOWER(email) = LOWER(?))";

            try (PreparedStatement check = con.prepareStatement(checkSql)) {

                check.setString(1, email);

                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next() && rs.getBoolean(1)) {
                        System.out.println(
                                "An employee with this email already exists."
                        );
                        return;
                    }
                }
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, firstName);
                ps.setString(2, lastName);
                ps.setString(3, email);
                ps.setString(4, phone);
                ps.setString(5, gender);
                ps.setString(6, passwordHash);
                ps.setString(7, job);
                ps.setBigDecimal(8, new java.math.BigDecimal("0.00"));
                ps.setString(9, "active");

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        System.out.println(
                                "Admin employee created successfully!"
                        );

                        System.out.println(
                                "Employee ID: " + rs.getInt("employee_id")
                        );

                        System.out.println("Email: " + email);
                        System.out.println("Job: " + job);
                        System.out.println("Status: active");
                    }
                }
            }

        } catch (SQLException | RuntimeException ex) {

            System.err.println(
                    "Could not create admin employee: " + ex.getMessage()
            );

            ex.printStackTrace();
        }
    }
}