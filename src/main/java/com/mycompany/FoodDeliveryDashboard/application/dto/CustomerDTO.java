package com.mycompany.FoodDeliveryDashboard.application.dto;

/**
 * Data Transfer Object (DTO) representing customer details for presentation and service layer communication.
 * Encapsulates read-only customer attributes such as ID, name, email, phone, gender, and account status.
 */
public class CustomerDTO {

    private final int customerId;
    private final String firstName;
    private final String lastName;
    private final String email;
    private final String phone;
    private final String gender;
    private final String status;

    /**
     * Constructs a new CustomerDTO instance with the specified field values.
     * 
     * @param customerId the unique identifier of the customer
     * @param firstName the customer's first name
     * @param lastName the customer's last name
     * @param email the customer's email address
     * @param phone the customer's phone number
     * @param gender the customer's gender
     * @param status the customer's account status (e.g., active, inactive)
     */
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

    /**
     * Returns the unique identifier of the customer.
     * 
     * @return the customer ID integer
     */
    public int getCustomerId() {
        return customerId;
    }

    /**
     * Returns the first name of the customer.
     * 
     * @return the first name string
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Returns the last name of the customer.
     * 
     * @return the last name string
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Returns the email address of the customer.
     * 
     * @return the email string
     */
    public String getEmail() {
        return email;
    }

    /**
     * Returns the phone number of the customer.
     * 
     * @return the phone number string
     */
    public String getPhone() {
        return phone;
    }

    /**
     * Returns the gender of the customer.
     * 
     * @return the gender string
     */
    public String getGender() {
        return gender;
    }

    /**
     * Returns the account status of the customer.
     * 
     * @return the status string (e.g., active, inactive)
     */
    public String getStatus() {
        return status;
    }
}