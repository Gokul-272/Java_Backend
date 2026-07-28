package com.practice.employee_management.repository;

import com.practice.employee_management.model.Employee;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class EmployeeRepository {

    private final Map<Long, Employee> employeeMap = new HashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public List<Employee> findAll() {
        return new ArrayList<>(employeeMap.values());
    }

    public Optional<Employee> findById(Long id) {
        return Optional.ofNullable(employeeMap.get(id));
    }

    public Employee save(Employee employee) {

        if (employee.getId() == null) {
            employee.setId(idGenerator.getAndIncrement());
        }

        employeeMap.put(employee.getId(), employee);
        return employee;
    }

    public void delete(Long id) {
        employeeMap.remove(id);
    }

    public boolean existsByEmail(String email) {

        return employeeMap.values().stream()
                .anyMatch(emp -> emp.getEmail().equalsIgnoreCase(email));
    }

    public Optional<Employee> findByEmail(String email) {

        return employeeMap.values().stream()
                .filter(emp -> emp.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }

    public List<Employee> searchByName(String name) {

        return employeeMap.values().stream()
                .filter(emp -> emp.getName().toLowerCase()
                        .contains(name.toLowerCase()))
                .toList();
    }

    public List<Employee> searchByDepartment(String department) {

        return employeeMap.values().stream()
                .filter(emp -> emp.getDepartment().equalsIgnoreCase(department))
                .toList();
    }

    public List<Employee> searchBySalary(double salary) {

        return employeeMap.values().stream()
                .filter(emp -> emp.getSalary() == salary)
                .toList();
    }
}