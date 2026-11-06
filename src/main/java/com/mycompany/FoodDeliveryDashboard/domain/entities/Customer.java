package com.mycompany.FoodDeliveryDashboard.domain.entities;

/**
 * Represents a customer domain entity within the food delivery system.
 * Encapsulates core customer attributes including identification, personal details, contact information, authentication credentials, and account status.
 */
public class Customer {

    private int customerId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String gender;
    private String passwordHash;
    private String status;

    /**
     * Constructs a new Customer domain entity with all specified attributes.
     * 
     * @param customerId the unique identifier of the customer
     * @param firstName the customer's first name
     * @param lastName the customer's last name
     * @param email the customer's email address
     * @param phone the customer's phone number
     * @param gender the customer's gender
     * @param passwordHash the secure cryptographic hash of the customer's password
     * @param status the customer's account status (e.g., active, inactive)
     */
    public Customer(int customerId, String firstName, String lastName,
                    String email, String phone, String gender,
                    String passwordHash, String status) {

        this.customerId = customerId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.gender = gender;
        this.passwordHash = passwordHash;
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
     * Returns the secure password hash of the customer.
     * 
     * @return the password hash string
     */
    public String getPasswordHash() {
        return passwordHash;
    }

    /**
     * Returns the account status of the customer.
     * 
     * @return the status string (e.g., active, inactive)
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets or updates the unique identifier of the customer.
     * 
     * @param customerId the new customer ID integer
     */
    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    /**
     * Sets or updates the secure password hash of the customer.
     * 
     * @param passwordHash the new password hash string
     */
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /**
     * Sets or updates the account status of the customer.
     * 
     * @param status the new account status string
     */
    public void setStatus(String status) {
        this.status = status;
    }
}