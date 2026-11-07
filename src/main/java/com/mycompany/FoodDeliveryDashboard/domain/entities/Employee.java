package com.mycompany.FoodDeliveryDashboard.domain.entities;

import java.time.LocalDate;

public class Employee {

    private int employeeId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String gender;
    private String job;
    private LocalDate hireDate;
    private double salary;
    private String passwordHash;
    private String status;

    public Employee(
            int employeeId,
            String firstName,
            String lastName,
            String email,
            String phone,
            String gender,
            String job,
            LocalDate hireDate,
            double salary,
            String passwordHash,
            String status) {

        this.employeeId = employeeId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.gender = gender;
        this.job = job;
        this.hireDate = hireDate;
        this.salary = salary;
        this.passwordHash = passwordHash;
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

    public String getGender() {
        return gender;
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

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getStatus() {
        return status;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}