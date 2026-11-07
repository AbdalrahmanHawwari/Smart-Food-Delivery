package com.mycompany.FoodDeliveryDashboard.application.dto;

import java.time.LocalDate;

public class EmployeeDTO {

    private final int employeeId;
    private final String firstName;
    private final String lastName;
    private final String email;
    private final String phone;
    private final String job;
    private final LocalDate hireDate;
    private final double salary;
    private final String gender;
    private final String status;

    public EmployeeDTO(
            int employeeId,
            String firstName,
            String lastName,
            String email,
            String phone,
            String job,
            LocalDate hireDate,
            double salary,
            String gender,
            String status) {

        this.employeeId = employeeId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.job = job;
        this.hireDate = hireDate;
        this.salary = salary;
        this.gender = gender;
        this.status = status;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getJob() {
        return job;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public double getSalary() {
        return salary;
    }

    public String getGender() {
        return gender;
    }

    public String getStatus() {
        return status;
    }
}