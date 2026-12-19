package com.mycompany.FoodDeliveryDashboard.persistence.repositories;

import com.mycompany.FoodDeliveryDashboard.domain.entities.Customer;
import com.mycompany.FoodDeliveryDashboard.domain.entities.Employee;
import com.mycompany.FoodDeliveryDashboard.testsupport.TestDatabase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static com.mycompany.FoodDeliveryDashboard.testsupport.TestDatabase.ADMIN_ID;
import static com.mycompany.FoodDeliveryDashboard.testsupport.TestDatabase.BUSY_DRIVER_ID;
import static com.mycompany.FoodDeliveryDashboard.testsupport.TestDatabase.CUSTOMER_ID;
import static com.mycompany.FoodDeliveryDashboard.testsupport.TestDatabase.CUSTOMER_WITHOUT_ORDERS_ID;
import static com.mycompany.FoodDeliveryDashboard.testsupport.TestDatabase.FREE_DRIVER_ID;
import static com.mycompany.FoodDeliveryDashboard.testsupport.TestDatabase.INACTIVE_CUSTOMER_ID;
import static com.mycompany.FoodDeliveryDashboard.testsupport.TestDatabase.INACTIVE_DRIVER_ID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Integration tests for {@link JdbcCustomerRepository} and {@link JdbcEmployeeRepository}
 * against a real PostgreSQL test database (see {@link TestDatabase}).
 */
class JdbcCustomerAndEmployeeRepositoryTest {

    private final JdbcCustomerRepository customers = new JdbcCustomerRepository();
    private final JdbcEmployeeRepository employees = new JdbcEmployeeRepository();

    @BeforeEach
    void setUp() {
        TestDatabase.resetAndSeed();
    }

    @Test
    void customerCrud() {
        int id = customers.add(new Customer(0, "Nour", "Haddad", "nour@mail.com", "0599", "F", "hash", "active"));

        Customer saved = customers.findById(id).orElseThrow(AssertionError::new);
        assertEquals("Nour", saved.getFirstName());
        assertEquals("active", saved.getStatus());

        customers.update(new Customer(id, "Nour", "Khalil", "nour@mail.com", "0598", "F", null, "active"));
        assertEquals("Khalil", customers.findById(id).get().getLastName());
        assertEquals("hash", customers.findById(id).get().getPasswordHash());

        customers.update(new Customer(id, "Nour", "Khalil", "nour@mail.com", "0598", "F", "hash2", "active"));
        assertEquals("hash2", customers.findById(id).get().getPasswordHash());

        customers.delete(id);
        assertFalse(customers.findById(id).isPresent());
    }

    @Test
    void customerSearchAndList() {
        assertEquals(3, customers.findAll().size());
        assertEquals(1, customers.search(null, "lin", null, null, null).size());
        assertEquals(1, customers.search(null, null, "sal", "customer@", "ACTIVE").size());
        assertEquals(1, customers.search(INACTIVE_CUSTOMER_ID, null, null, null, "inactive").size());
        assertTrue(customers.search(null, "nobody", null, null, null).isEmpty());
    }

    @Test
    void customerWithOrdersCannotBeDeletedOrDeactivated() {
        assertThrows(RuntimeException.class, () -> customers.delete(CUSTOMER_ID));
        assertThrows(RuntimeException.class, () -> customers.deactivate(CUSTOMER_ID));
        assertTrue(customers.findById(CUSTOMER_ID).isPresent());
    }

    @Test
    void customerStatusChanges() {
        customers.deactivate(CUSTOMER_WITHOUT_ORDERS_ID);
        assertEquals("inactive", customers.findById(CUSTOMER_WITHOUT_ORDERS_ID).get().getStatus());
        customers.reactivate(CUSTOMER_WITHOUT_ORDERS_ID);
        assertEquals("active", customers.findById(CUSTOMER_WITHOUT_ORDERS_ID).get().getStatus());
    }

    @Test
    void missingCustomerIsReported() {
        Customer ghost = new Customer(999, "A", "B", "ghost@mail.com", "1", "M", null, "active");
        assertThrows(RuntimeException.class, () -> customers.update(ghost));
        assertThrows(RuntimeException.class, () -> customers.delete(999));
        assertThrows(RuntimeException.class, () -> customers.deactivate(999));
        assertThrows(RuntimeException.class, () -> customers.reactivate(999));
        assertFalse(customers.findById(999).isPresent());
    }

    @Test
    void duplicateCustomerEmailFails() {
        Customer duplicate = new Customer(0, "A", "B", TestDatabase.CUSTOMER_EMAIL, "1", "M", "h", "active");
        assertThrows(RuntimeException.class, () -> customers.add(duplicate));
    }

    @Test
    void employeeCrud() {
        LocalDate hired = LocalDate.of(2025, 2, 2);
        int id = employees.add(new Employee(0, "Yara", "Aziz", "yara@food.com", "0599", "F", "admin", hired, 2100,
                "hash", "active"));

        Employee saved = employees.findById(id).orElseThrow(AssertionError::new);
        assertEquals("Yara", saved.getFirstName());
        assertEquals(hired, saved.getHireDate());
        assertEquals(2100, saved.getSalary());

        employees.update(new Employee(id, "Yara", "Aziz", "yara@food.com", "0599", "F", "driver", hired, 2200,
                null, "active"));
        assertEquals("driver", employees.findById(id).get().getJob());
        assertEquals("hash", employees.findById(id).get().getPasswordHash());

        employees.update(new Employee(id, "Yara", "Aziz", "yara@food.com", "0599", "F", "driver", hired, 2200,
                "hash2", "active"));
        assertEquals("hash2", employees.findById(id).get().getPasswordHash());

        employees.delete(id);
        assertFalse(employees.findById(id).isPresent());
    }

    @Test
    void employeeSearchAndList() {
        assertEquals(4, employees.findAll().size());
        List<Employee> drivers = employees.search(null, null, null, null, "driver", null);
        assertEquals(3, drivers.size());
        assertEquals(1, employees.search(ADMIN_ID, "sa", "ad", "admin@", "admin", "active").size());
    }

    @Test
    void employeeRules() {
        assertThrows(RuntimeException.class, () -> employees.delete(BUSY_DRIVER_ID));
        employees.deactivate(FREE_DRIVER_ID);
        assertEquals("inactive", employees.findById(FREE_DRIVER_ID).get().getStatus());
        employees.reactivate(INACTIVE_DRIVER_ID);
        assertEquals("active", employees.findById(INACTIVE_DRIVER_ID).get().getStatus());
        employees.deactivate(ADMIN_ID);
        employees.delete(INACTIVE_DRIVER_ID);
    }

    @Test
    void driverWithActiveOrdersCannotBeDeactivated() {
        TestDatabase.execute("UPDATE public.orders SET order_status = 'Active' WHERE order_id = 2");

        assertThrows(RuntimeException.class, () -> employees.deactivate(BUSY_DRIVER_ID));
    }

    @Test
    void missingEmployeeIsReported() {
        Employee ghost = new Employee(999, "A", "B", "g@food.com", "1", "M", "admin", LocalDate.now(), 1, null, "x");
        assertThrows(RuntimeException.class, () -> employees.update(ghost));
        assertThrows(RuntimeException.class, () -> employees.delete(999));
        assertThrows(RuntimeException.class, () -> employees.deactivate(999));
        assertThrows(RuntimeException.class, () -> employees.reactivate(999));
        assertFalse(employees.findById(999).isPresent());
    }

    @Test
    void nullHireDateIsReadAsNull() {
        TestDatabase.execute("UPDATE public.employee1 SET hire_date = NULL WHERE employee_id = 1");

        assertNull(employees.findById(ADMIN_ID).get().getHireDate());
        assertNull(employees.findAll().get(0).getHireDate());
    }

    @Test
    void databaseErrorsAreWrapped() {
        TestDatabase.execute("DROP VIEW public.orders1; DROP VIEW public.customer; DROP VIEW public.employee; "
                + "ALTER TABLE public.customer1 RENAME TO customer_off; "
                + "ALTER TABLE public.employee1 RENAME TO employee_off");
        Customer c = new Customer(1, "A", "B", "a@b.com", "1", "M", "h", "active");
        Employee e = new Employee(1, "A", "B", "a@b.com", "1", "M", "admin", LocalDate.now(), 1, "h", "active");

        assertThrows(RuntimeException.class, () -> customers.add(c));
        assertThrows(RuntimeException.class, () -> customers.update(c));
        assertThrows(RuntimeException.class, () -> customers.delete(1));
        assertThrows(RuntimeException.class, () -> customers.deactivate(1));
        assertThrows(RuntimeException.class, () -> customers.reactivate(1));
        assertThrows(RuntimeException.class, customers::findAll);
        assertThrows(RuntimeException.class, () -> customers.search(1, "a", "b", "c", "d"));
        assertThrows(RuntimeException.class, () -> customers.findById(1));
        assertThrows(RuntimeException.class, () -> employees.add(e));
        assertThrows(RuntimeException.class, () -> employees.update(e));
        assertThrows(RuntimeException.class, () -> employees.delete(1));
        assertThrows(RuntimeException.class, () -> employees.deactivate(1));
        assertThrows(RuntimeException.class, () -> employees.reactivate(1));
        assertThrows(RuntimeException.class, employees::findAll);
        assertThrows(RuntimeException.class, () -> employees.search(1, "a", "b", "c", "d", "e"));
        assertThrows(RuntimeException.class, () -> employees.findById(1));
    }
}
