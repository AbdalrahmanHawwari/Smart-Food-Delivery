package com.mycompany.FoodDeliveryDashboard.persistence.repositories;

import com.mycompany.FoodDeliveryDashboard.domain.entities.Employee;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository {

    int add(Employee employee);

    void update(Employee employee);

    void delete(int employeeId);

    void deactivate(int employeeId);

    void reactivate(int employeeId);

    List<Employee> findAll();

    List<Employee> search(
            Integer employeeId,
            String firstName,
            String lastName,
            String email,
            String job,
            String status
    );

    Optional<Employee> findById(int employeeId);
}