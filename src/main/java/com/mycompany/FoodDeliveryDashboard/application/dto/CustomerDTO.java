package com.mycompany.FoodDeliveryDashboard.application.dto;

public class CustomerDTO {

    private final int customerId;
    private final String firstName;
    private final String lastName;
    private final String email;
    private final String phone;
    private final String gender;
    private final String status;

    public CustomerDTO(int customerId, String firstName, String lastName,
                       String email, String phone,
                       String gender, String status) {

        this.customerId = customerId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.gender = gender;
        this.status = status;
    }

    public int getCustomerId() {
        return customerId;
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

    public String getStatus() {
        return status;
    }
}