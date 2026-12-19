package com.mycompany.FoodDeliveryDashboard.application.services;

import com.mycompany.FoodDeliveryDashboard.application.dto.CustomerDTO;
import com.mycompany.FoodDeliveryDashboard.domain.entities.Customer;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.CustomerException;
import com.mycompany.FoodDeliveryDashboard.infrastructure.security.PasswordHasher;
import com.mycompany.FoodDeliveryDashboard.domain.interfaces.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link CustomerService}. The repository is mocked with Mockito.
 */
class CustomerServiceTest {

    private CustomerRepository repository;
    private CustomerService service;

    @BeforeEach
    void setUp() {
        repository = mock(CustomerRepository.class);
        service = new CustomerService(repository);
    }

    @Test
    void addCustomerTrimsFieldsHashesPasswordAndStartsActive() {
        when(repository.add(any(Customer.class))).thenReturn(15);

        int id = service.addCustomer(" Ali ", " Saleh ", " ali@mail.com ", " 0599123456 ", "M", "password1");

        assertEquals(15, id);
        ArgumentCaptor<Customer> captor = ArgumentCaptor.forClass(Customer.class);
        verify(repository).add(captor.capture());
        Customer saved = captor.getValue();
        assertEquals("Ali", saved.getFirstName());
        assertEquals("Saleh", saved.getLastName());
        assertEquals("ali@mail.com", saved.getEmail());
        assertEquals("0599123456", saved.getPhone());
        assertEquals("active", saved.getStatus());
        assertTrue(PasswordHasher.verify("password1", saved.getPasswordHash()));
    }

    @Test
    void addCustomerRejectsShortPassword() {
        assertThrows(CustomerException.class,
                () -> service.addCustomer("Ali", "Saleh", "ali@mail.com", "0599", "M", "short"));
        assertThrows(CustomerException.class,
                () -> service.addCustomer("Ali", "Saleh", "ali@mail.com", "0599", "M", null));
        verify(repository, never()).add(any());
    }

    @Test
    void validationRejectsInvalidFirstName() {
        assertInvalid(null, "Saleh", "ali@mail.com", "0599", "M");
        assertInvalid(" ", "Saleh", "ali@mail.com", "0599", "M");
        assertInvalid("A123456789012345", "Saleh", "ali@mail.com", "0599", "M");
    }

    @Test
    void validationRejectsInvalidLastName() {
        assertInvalid("Ali", null, "ali@mail.com", "0599", "M");
        assertInvalid("Ali", "", "ali@mail.com", "0599", "M");
        assertInvalid("Ali", "S123456789012345", "ali@mail.com", "0599", "M");
    }

    @Test
    void validationRejectsInvalidEmail() {
        assertInvalid("Ali", "Saleh", null, "0599", "M");
        assertInvalid("Ali", "Saleh", " ", "0599", "M");
        assertInvalid("Ali", "Saleh", "not-an-email", "0599", "M");
        assertInvalid("Ali", "Saleh", "a12345678901234567890123456789012345678901234567890@mail.com", "0599", "M");
    }

    @Test
    void validationRejectsInvalidPhone() {
        assertInvalid("Ali", "Saleh", "ali@mail.com", null, "M");
        assertInvalid("Ali", "Saleh", "ali@mail.com", "", "M");
        assertInvalid("Ali", "Saleh", "ali@mail.com", "05-99", "M");
        assertInvalid("Ali", "Saleh", "ali@mail.com", "0123456789012345", "M");
    }

    @Test
    void validationRejectsInvalidGender() {
        assertInvalid("Ali", "Saleh", "ali@mail.com", "0599", null);
        assertInvalid("Ali", "Saleh", "ali@mail.com", "0599", "X");
    }

    @Test
    void updateCustomerKeepsStatusAndHashesNewPassword() {
        when(repository.findById(4)).thenReturn(Optional.of(
                new Customer(4, "Old", "Name", "old@mail.com", "0500", "F", "oldHash", "inactive")));

        service.updateCustomer(4, "Sara", "Omar", "sara@mail.com", "0599", "F", "newPassword1");

        ArgumentCaptor<Customer> captor = ArgumentCaptor.forClass(Customer.class);
        verify(repository).update(captor.capture());
        Customer updated = captor.getValue();
        assertEquals(4, updated.getCustomerId());
        assertEquals("Sara", updated.getFirstName());
        assertEquals("inactive", updated.getStatus());
        assertTrue(PasswordHasher.verify("newPassword1", updated.getPasswordHash()));
    }

    @Test
    void updateCustomerWithoutNewPasswordSendsNullHash() {
        when(repository.findById(4)).thenReturn(Optional.of(
                new Customer(4, "Old", "Name", "old@mail.com", "0500", "F", "oldHash", "active")));

        service.updateCustomer(4, "Sara", "Omar", "sara@mail.com", "0599", "F", "");
        service.updateCustomer(4, "Sara", "Omar", "sara@mail.com", "0599", "F", null);

        ArgumentCaptor<Customer> captor = ArgumentCaptor.forClass(Customer.class);
        verify(repository, org.mockito.Mockito.times(2)).update(captor.capture());
        assertNull(captor.getAllValues().get(0).getPasswordHash());
        assertNull(captor.getAllValues().get(1).getPasswordHash());
    }

    @Test
    void updateCustomerRejectsInvalidIdShortPasswordAndUnknownCustomer() {
        assertThrows(CustomerException.class,
                () -> service.updateCustomer(0, "Sara", "Omar", "sara@mail.com", "0599", "F", null));

        when(repository.findById(99)).thenReturn(Optional.empty());
        assertThrows(CustomerException.class,
                () -> service.updateCustomer(99, "Sara", "Omar", "sara@mail.com", "0599", "F", null));

        when(repository.findById(5)).thenReturn(Optional.of(
                new Customer(5, "A", "B", "a@mail.com", "0500", "F", "h", "active")));
        assertThrows(CustomerException.class,
                () -> service.updateCustomer(5, "Sara", "Omar", "sara@mail.com", "0599", "F", "short"));
        verify(repository, never()).update(any());
    }

    @Test
    void deleteDeactivateAndReactivateDelegateToRepository() {
        service.deleteCustomer(1);
        service.deactivateCustomer(2);
        service.reactivateCustomer(3);

        verify(repository).delete(1);
        verify(repository).deactivate(2);
        verify(repository).reactivate(3);
    }

    @Test
    void deleteDeactivateAndReactivateRejectInvalidId() {
        assertThrows(CustomerException.class, () -> service.deleteCustomer(0));
        assertThrows(CustomerException.class, () -> service.deactivateCustomer(-1));
        assertThrows(CustomerException.class, () -> service.reactivateCustomer(0));
    }

    @Test
    void getAllCustomersConvertsEntitiesToDtos() {
        when(repository.findAll()).thenReturn(Arrays.asList(
                new Customer(1, "Ali", "Saleh", "ali@mail.com", "0599", "M", "h", "active"),
                new Customer(2, "Sara", "Omar", "sara@mail.com", "0598", "F", "h", "inactive")));

        List<CustomerDTO> result = service.getAllCustomers();

        assertEquals(2, result.size());
        CustomerDTO first = result.get(0);
        assertEquals(1, first.getCustomerId());
        assertEquals("Ali", first.getFirstName());
        assertEquals("Saleh", first.getLastName());
        assertEquals("ali@mail.com", first.getEmail());
        assertEquals("0599", first.getPhone());
        assertEquals("M", first.getGender());
        assertEquals("active", first.getStatus());
        assertEquals("inactive", result.get(1).getStatus());
    }

    @Test
    void searchCustomersPassesFiltersToRepository() {
        when(repository.search(1, "Ali", null, null, "active")).thenReturn(Collections.singletonList(
                new Customer(1, "Ali", "Saleh", "ali@mail.com", "0599", "M", "h", "active")));

        List<CustomerDTO> result = service.searchCustomers(1, "Ali", null, null, "active");

        assertEquals(1, result.size());
        verify(repository).search(1, "Ali", null, null, "active");
    }

    private void assertInvalid(String first, String last, String email, String phone, String gender) {
        assertThrows(CustomerException.class,
                () -> service.addCustomer(first, last, email, phone, gender, "password1"));
    }
}
