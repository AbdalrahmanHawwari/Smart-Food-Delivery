package com.mycompany.FoodDeliveryDashboard.application.services;

import com.mycompany.FoodDeliveryDashboard.application.dto.EmployeeDTO;
import com.mycompany.FoodDeliveryDashboard.domain.entities.Employee;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.EmployeeException;
import com.mycompany.FoodDeliveryDashboard.domain.interfaces.EmployeeRepository;
import com.mycompany.FoodDeliveryDashboard.infrastructure.security.PasswordHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDate;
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
 * Unit tests for {@link EmployeeService} (admins and drivers). The repository is mocked.
 */
class EmployeeServiceTest {

    private static final LocalDate HIRED = LocalDate.of(2024, 3, 1);

    private EmployeeRepository repository;
    private EmployeeService service;

    @BeforeEach
    void setUp() {
        repository = mock(EmployeeRepository.class);
        service = new EmployeeService(repository);
    }

    @Test
    void constructorRejectsNullRepository() {
        assertThrows(IllegalArgumentException.class, () -> new EmployeeService(null));
    }

    @Test
    void addEmployeeNormalizesJobHashesPasswordAndStartsActive() {
        when(repository.add(any(Employee.class))).thenReturn(5);

        int id = service.addEmployee(" Omar ", " Ali ", " omar@food.com ", " 0599123 ", "M", " Driver ",
                HIRED, 1800, "password1");

        assertEquals(5, id);
        ArgumentCaptor<Employee> captor = ArgumentCaptor.forClass(Employee.class);
        verify(repository).add(captor.capture());
        Employee saved = captor.getValue();
        assertEquals("Omar", saved.getFirstName());
        assertEquals("Ali", saved.getLastName());
        assertEquals("omar@food.com", saved.getEmail());
        assertEquals("0599123", saved.getPhone());
        assertEquals("driver", saved.getJob());
        assertEquals("active", saved.getStatus());
        assertTrue(PasswordHasher.verify("password1", saved.getPasswordHash()));
    }

    @Test
    void addEmployeeRejectsShortPassword() {
        assertThrows(EmployeeException.class,
                () -> service.addEmployee("A", "B", "a@b.com", "0599", "M", "admin", HIRED, 1, "short"));
        assertThrows(EmployeeException.class,
                () -> service.addEmployee("A", "B", "a@b.com", "0599", "M", "admin", HIRED, 1, null));
        verify(repository, never()).add(any());
    }

    @Test
    void validationRejectsEachInvalidField() {
        assertInvalid(null, "B", "a@b.com", "0599", "M", "admin", HIRED, 1);
        assertInvalid(" ", "B", "a@b.com", "0599", "M", "admin", HIRED, 1);
        assertInvalid("A1234567890123456", "B", "a@b.com", "0599", "M", "admin", HIRED, 1);
        assertInvalid("A", null, "a@b.com", "0599", "M", "admin", HIRED, 1);
        assertInvalid("A", "", "a@b.com", "0599", "M", "admin", HIRED, 1);
        assertInvalid("A", "B1234567890123456", "a@b.com", "0599", "M", "admin", HIRED, 1);
        assertInvalid("A", "B", null, "0599", "M", "admin", HIRED, 1);
        assertInvalid("A", "B", " ", "0599", "M", "admin", HIRED, 1);
        assertInvalid("A", "B", "wrong", "0599", "M", "admin", HIRED, 1);
        assertInvalid("A", "B", "a12345678901234567890123456789012345678901234567890@b.com", "0599", "M",
                "admin", HIRED, 1);
        assertInvalid("A", "B", "a@b.com", null, "M", "admin", HIRED, 1);
        assertInvalid("A", "B", "a@b.com", "", "M", "admin", HIRED, 1);
        assertInvalid("A", "B", "a@b.com", "05x9", "M", "admin", HIRED, 1);
        assertInvalid("A", "B", "a@b.com", "0123456789012345", "M", "admin", HIRED, 1);
        assertInvalid("A", "B", "a@b.com", "0599", "X", "admin", HIRED, 1);
        assertInvalid("A", "B", "a@b.com", "0599", "M", null, HIRED, 1);
        assertInvalid("A", "B", "a@b.com", "0599", "M", "chef", HIRED, 1);
        assertInvalid("A", "B", "a@b.com", "0599", "M", "admin", null, 1);
        assertInvalid("A", "B", "a@b.com", "0599", "M", "admin", LocalDate.of(1899, 12, 31), 1);
        assertInvalid("A", "B", "a@b.com", "0599", "M", "admin", LocalDate.now().plusDays(1), 1);
        assertInvalid("A", "B", "a@b.com", "0599", "M", "admin", HIRED, -1);
        assertInvalid("A", "B", "a@b.com", "0599", "M", "admin", HIRED, Double.NaN);
        assertInvalid("A", "B", "a@b.com", "0599", "M", "admin", HIRED, Double.POSITIVE_INFINITY);
    }

    @Test
    void updateEmployeeKeepsGenderAndStatusAndHashesNewPassword() {
        when(repository.findById(3)).thenReturn(Optional.of(new Employee(3, "Old", "Name", "o@b.com", "0500",
                "F", "admin", HIRED, 1000, "oldHash", "inactive")));

        service.updateEmployee(3, "Huda", "Omar", "huda@food.com", "0599", "DRIVER", HIRED, 2000, "newPassword1");

        ArgumentCaptor<Employee> captor = ArgumentCaptor.forClass(Employee.class);
        verify(repository).update(captor.capture());
        Employee updated = captor.getValue();
        assertEquals(3, updated.getEmployeeId());
        assertEquals("F", updated.getGender());
        assertEquals("inactive", updated.getStatus());
        assertEquals("driver", updated.getJob());
        assertEquals(2000, updated.getSalary());
        assertTrue(PasswordHasher.verify("newPassword1", updated.getPasswordHash()));
    }

    @Test
    void updateEmployeeWithoutPasswordKeepsHashNull() {
        when(repository.findById(3)).thenReturn(Optional.of(new Employee(3, "Old", "Name", "o@b.com", "0500",
                "F", "admin", HIRED, 1000, "oldHash", "active")));

        service.updateEmployee(3, "Huda", "Omar", "huda@food.com", "0599", "admin", HIRED, 2000, "");

        ArgumentCaptor<Employee> captor = ArgumentCaptor.forClass(Employee.class);
        verify(repository).update(captor.capture());
        assertNull(captor.getValue().getPasswordHash());
    }

    @Test
    void updateEmployeeRejectsInvalidCases() {
        assertThrows(EmployeeException.class,
                () -> service.updateEmployee(0, "A", "B", "a@b.com", "0599", "admin", HIRED, 1, null));

        when(repository.findById(8)).thenReturn(Optional.empty());
        assertThrows(EmployeeException.class,
                () -> service.updateEmployee(8, "A", "B", "a@b.com", "0599", "admin", HIRED, 1, null));

        when(repository.findById(9)).thenReturn(Optional.of(new Employee(9, "A", "B", "a@b.com", "0599", "M",
                "admin", HIRED, 1, "h", "active")));
        assertThrows(EmployeeException.class,
                () -> service.updateEmployee(9, "A", "B", "a@b.com", "0599", "admin", HIRED, 1, "short"));
        verify(repository, never()).update(any());
    }

    @Test
    void deleteDeactivateReactivateDelegateAndValidateId() {
        service.deleteEmployee(1);
        service.deactivateEmployee(2);
        service.reactivateEmployee(3);

        verify(repository).delete(1);
        verify(repository).deactivate(2);
        verify(repository).reactivate(3);
        assertThrows(EmployeeException.class, () -> service.deleteEmployee(0));
        assertThrows(EmployeeException.class, () -> service.deactivateEmployee(0));
        assertThrows(EmployeeException.class, () -> service.reactivateEmployee(-5));
    }

    @Test
    void getAllAndSearchConvertToDtos() {
        Employee e = new Employee(1, "Sara", "Ali", "s@a.com", "0599", "F", "admin", HIRED, 2500, "h", "active");
        when(repository.findAll()).thenReturn(Collections.singletonList(e));
        when(repository.search(1, "Sara", null, null, "admin", "active")).thenReturn(Collections.singletonList(e));

        List<EmployeeDTO> all = service.getAllEmployees();
        assertEquals(1, all.size());
        EmployeeDTO dto = all.get(0);
        assertEquals("Sara", dto.getFirstName());
        assertEquals("admin", dto.getJob());
        assertEquals(HIRED, dto.getHireDate());
        assertEquals(2500, dto.getSalary());
        assertEquals("F", dto.getGender());
        assertEquals(1, service.searchEmployees(1, "Sara", null, null, "admin", "active").size());
        assertThrows(EmployeeException.class, () -> service.searchEmployees(0, null, null, null, null, null));
    }

    private void assertInvalid(String first, String last, String email, String phone, String gender, String job,
                               LocalDate hired, double salary) {
        assertThrows(EmployeeException.class,
                () -> service.addEmployee(first, last, email, phone, gender, job, hired, salary, "password1"));
    }
}
