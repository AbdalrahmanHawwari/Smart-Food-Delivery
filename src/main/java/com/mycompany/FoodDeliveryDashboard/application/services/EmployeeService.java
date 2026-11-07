package com.mycompany.FoodDeliveryDashboard.application.services;

import com.mycompany.FoodDeliveryDashboard.application.dto.EmployeeDTO;
import com.mycompany.FoodDeliveryDashboard.domain.entities.Employee;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.EmployeeException;
import com.mycompany.FoodDeliveryDashboard.infrastructure.security.PasswordHasher;
import com.mycompany.FoodDeliveryDashboard.persistence.repositories.EmployeeRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class EmployeeService {

    private final EmployeeRepository repository;

    public EmployeeService(EmployeeRepository repository) {

        if (repository == null) {
            throw new IllegalArgumentException(
                    "EmployeeRepository cannot be null."
            );
        }

        this.repository = repository;
    }

    // ADD EMPLOYEE

    public int addEmployee(
            String firstName,
            String lastName,
            String email,
            String phone,
            String gender,
            String job,
            LocalDate hireDate,
            double salary,
            String password) {

        validateEmployee(
                firstName,
                lastName,
                email,
                phone,
                gender,
                job,
                hireDate,
                salary
        );

        validatePassword(password);

        String passwordHash = PasswordHasher.hash(password);

        Employee employee = new Employee(
                0,
                firstName.trim(),
                lastName.trim(),
                email.trim(),
                phone.trim(),
                gender,
                normalizeJob(job),
                hireDate,
                salary,
                passwordHash,
                "active"
        );

        return repository.add(employee);
    }

    // UPDATE EMPLOYEE

    public void updateEmployee(
            int employeeId,
            String firstName,
            String lastName,
            String email,
            String phone,
            String job,
            LocalDate hireDate,
            double salary,
            String newPassword) {

        validateId(employeeId);

        validateEmployee(
                firstName,
                lastName,
                email,
                phone,
                null,
                job,
                hireDate,
                salary,
                false
        );

        Employee oldEmployee = repository.findById(employeeId)
                .orElseThrow(() ->
                        new EmployeeException("Employee not found.")
                );

        String passwordHash = null;

        // Empty password means keep the old password hash.
        if (newPassword != null && !newPassword.isEmpty()) {

            validatePassword(newPassword);

            passwordHash = PasswordHasher.hash(newPassword);
        }

        Employee updated = new Employee(
                employeeId,
                firstName.trim(),
                lastName.trim(),
                email.trim(),
                phone.trim(),
                oldEmployee.getGender(),
                normalizeJob(job),
                hireDate,
                salary,
                passwordHash,
                oldEmployee.getStatus()
        );

        repository.update(updated);
    }

    // DELETE EMPLOYEE

    public void deleteEmployee(int employeeId) {

        validateId(employeeId);

        repository.delete(employeeId);
    }

    // DEACTIVATE EMPLOYEE

    public void deactivateEmployee(int employeeId) {

        validateId(employeeId);

        repository.deactivate(employeeId);
    }

    // REACTIVATE EMPLOYEE

    public void reactivateEmployee(int employeeId) {

        validateId(employeeId);

        repository.reactivate(employeeId);
    }

    // GET ALL EMPLOYEES

    public List<EmployeeDTO> getAllEmployees() {

        return convert(repository.findAll());
    }

    // SEARCH EMPLOYEES

    public List<EmployeeDTO> searchEmployees(
            Integer id,
            String firstName,
            String lastName,
            String email,
            String job,
            String status) {

        if (id != null && id <= 0) {

            throw new EmployeeException(
                    "Employee ID must be greater than zero."
            );
        }

        return convert(
                repository.search(
                        id,
                        firstName,
                        lastName,
                        email,
                        job,
                        status
                )
        );
    }

    // CONVERT ENTITY TO DTO

    private List<EmployeeDTO> convert(List<Employee> employees) {

        List<EmployeeDTO> result = new ArrayList<>();

        for (Employee employee : employees) {

            result.add(new EmployeeDTO(
                    employee.getEmployeeId(),
                    employee.getFirstName(),
                    employee.getLastName(),
                    employee.getEmail(),
                    employee.getPhone(),
                    employee.getJob(),
                    employee.getHireDate(),
                    employee.getSalary(),
                    employee.getGender(),
                    employee.getStatus()
            ));
        }

        return result;
    }

    // VALIDATION

    private void validateId(int employeeId) {

        if (employeeId <= 0) {
            throw new EmployeeException("Invalid employee ID.");
        }
    }

    private void validatePassword(String password) {

        if (password == null || password.length() < 8) {

            throw new EmployeeException(
                    "Password must contain at least 8 characters."
            );
        }
    }

    private void validateEmployee(
            String firstName,
            String lastName,
            String email,
            String phone,
            String gender,
            String job,
            LocalDate hireDate,
            double salary) {

        validateEmployee(
                firstName,
                lastName,
                email,
                phone,
                gender,
                job,
                hireDate,
                salary,
                true
        );
    }

    private void validateEmployee(
            String firstName,
            String lastName,
            String email,
            String phone,
            String gender,
            String job,
            LocalDate hireDate,
            double salary,
            boolean validateGender) {

        if (firstName == null
                || firstName.trim().isEmpty()
                || firstName.trim().length() > 15) {

            throw new EmployeeException(
                    "First name is required and must not exceed 15 characters."
            );
        }

        if (lastName == null
                || lastName.trim().isEmpty()
                || lastName.trim().length() > 15) {

            throw new EmployeeException(
                    "Last name is required and must not exceed 15 characters."
            );
        }

        if (email == null
                || email.trim().isEmpty()
                || email.trim().length() > 50
                || !email.trim().matches(
                        "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
                )) {

            throw new EmployeeException(
                    "Please enter a valid email."
            );
        }

        if (phone == null
                || phone.trim().isEmpty()
                || phone.trim().length() > 15
                || !phone.trim().matches("[0-9]+")) {

            throw new EmployeeException(
                    "Phone must contain digits only and not exceed 15 digits."
            );
        }

        if (validateGender
                && !"M".equals(gender)
                && !"F".equals(gender)) {

            throw new EmployeeException(
                    "Please select a gender."
            );
        }

        if (job == null
                || !("driver".equalsIgnoreCase(job.trim())
                || "admin".equalsIgnoreCase(job.trim()))) {

            throw new EmployeeException(
                    "Job must be Admin or Driver."
            );
        }

        if (hireDate == null
                || hireDate.isBefore(LocalDate.of(1900, 1, 1))
                || hireDate.isAfter(LocalDate.now())) {

            throw new EmployeeException(
                    "Hire date must be between 01-01-1900 and today."
            );
        }

        if (!Double.isFinite(salary) || salary < 0) {

            throw new EmployeeException(
                    "Salary must be a valid non-negative number."
            );
        }
    }

    // NORMALIZE JOB

    private String normalizeJob(String job) {

        return job.trim().toLowerCase(Locale.ROOT);
    }
}