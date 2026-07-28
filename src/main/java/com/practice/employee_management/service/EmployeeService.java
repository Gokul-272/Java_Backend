package com.practice.employee_management.service;

import com.practice.employee_management.dto.EmployeeRequest;
import com.practice.employee_management.dto.EmployeeResponse;
import com.practice.employee_management.exception.DuplicateEmployeeException;
import com.practice.employee_management.exception.EmployeeNotFoundException;
import com.practice.employee_management.model.Employee;
import com.practice.employee_management.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmployeeService {

    private final EmployeeRepository repository;

    public EmployeeService(EmployeeRepository repository) {
        this.repository = repository;
    }

    // Get all employees
    public List<EmployeeResponse> getAllEmployees() {

        return repository.findAll()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Get employee by ID
    public EmployeeResponse getEmployeeById(Long id) {

        Employee employee = repository.findById(id)
                .orElseThrow(() ->
                        new EmployeeNotFoundException("Employee with ID " + id + " not found"));

        return convertToResponse(employee);
    }

    // Create employee
    public EmployeeResponse createEmployee(EmployeeRequest request) {

        if (repository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmployeeException(
                    "Employee with email " + request.getEmail() + " already exists");
        }

        Employee employee = new Employee();

        employee.setName(request.getName());
        employee.setEmail(request.getEmail());
        employee.setDepartment(request.getDepartment());
        employee.setSalary(request.getSalary());

        Employee savedEmployee = repository.save(employee);

        return convertToResponse(savedEmployee);
    }

    // Update employee
    public EmployeeResponse updateEmployee(Long id, EmployeeRequest request) {

        Employee employee = repository.findById(id)
                .orElseThrow(() ->
                        new EmployeeNotFoundException("Employee with ID " + id + " not found"));

        repository.findByEmail(request.getEmail())
                .ifPresent(existing -> {
                    if (!existing.getId().equals(id)) {
                        throw new DuplicateEmployeeException(
                                "Employee with email " + request.getEmail() + " already exists");
                    }
                });

        employee.setName(request.getName());
        employee.setEmail(request.getEmail());
        employee.setDepartment(request.getDepartment());
        employee.setSalary(request.getSalary());

        Employee updatedEmployee = repository.save(employee);

        return convertToResponse(updatedEmployee);
    }

    // Delete employee
    public void deleteEmployee(Long id) {

        Employee employee = repository.findById(id)
                .orElseThrow(() ->
                        new EmployeeNotFoundException("Employee with ID " + id + " not found"));

        repository.delete(employee.getId());
    }

    // Search by name
    public List<EmployeeResponse> searchByName(String name) {

        return repository.searchByName(name)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Search by department
    public List<EmployeeResponse> searchByDepartment(String department) {

        return repository.searchByDepartment(department)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Search by salary
    public List<EmployeeResponse> searchBySalary(double salary) {

        return repository.searchBySalary(salary)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Convert Entity -> DTO
    private EmployeeResponse convertToResponse(Employee employee) {

        return new EmployeeResponse(
                employee.getId(),
                employee.getName(),
                employee.getEmail(),
                employee.getDepartment(),
                employee.getSalary()
        );
    }
}