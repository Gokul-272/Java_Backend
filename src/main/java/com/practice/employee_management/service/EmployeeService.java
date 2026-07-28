package com.practice.employee_management.service;

import com.practice.employee_management.dto.EmployeeRequest;
import com.practice.employee_management.dto.EmployeeResponse;
import com.practice.employee_management.entity.Department;
import com.practice.employee_management.entity.Employee;
import com.practice.employee_management.exception.DuplicateEmployeeException;
import com.practice.employee_management.exception.EmployeeNotFoundException;
import com.practice.employee_management.repository.DepartmentRepository;
import com.practice.employee_management.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmployeeService {

    private static final Logger log = LoggerFactory.getLogger(EmployeeService.class);

    private final EmployeeRepository repository;
    private final DepartmentRepository departmentRepository;

    public EmployeeService(EmployeeRepository repository, DepartmentRepository departmentRepository) {
        this.repository = repository;
        this.departmentRepository = departmentRepository;
    }

    // Get all employees
    @Transactional(readOnly = true)
    public List<EmployeeResponse> getAllEmployees() {
        log.info("Fetching all employees");
        return repository.findAll()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Get employee by ID
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeById(Long id) {
        log.info("Fetching employee with ID: {}", id);
        Employee employee = repository.findById(id)
                .orElseThrow(() -> {
                    log.error("Employee not found with ID: {}", id);
                    return new EmployeeNotFoundException("Employee with ID " + id + " not found");
                });

        return convertToResponse(employee);
    }

    // Create employee
    @Transactional
    public EmployeeResponse createEmployee(EmployeeRequest request) {
        log.info("Creating employee with email: {}", request.getEmail());
        if (repository.existsByEmail(request.getEmail())) {
            log.warn("Duplicate email check failed for email: {}", request.getEmail());
            throw new DuplicateEmployeeException(
                    "Employee with email " + request.getEmail() + " already exists");
        }

        Employee employee = new Employee();
        employee.setName(request.getName());
        employee.setEmail(request.getEmail());
        
        Department department = getOrCreateDepartment(request.getDepartment());
        employee.setDepartment(department);
        employee.setSalary(request.getSalary());

        Employee savedEmployee = repository.save(employee);
        log.info("Employee created with ID: {}", savedEmployee.getId());

        return convertToResponse(savedEmployee);
    }

    // Update employee
    @Transactional
    public EmployeeResponse updateEmployee(Long id, EmployeeRequest request) {
        log.info("Updating employee with ID: {}", id);
        Employee employee = repository.findById(id)
                .orElseThrow(() -> {
                    log.error("Employee not found with ID: {}", id);
                    return new EmployeeNotFoundException("Employee with ID " + id + " not found");
                });

        repository.findByEmail(request.getEmail())
                .ifPresent(existing -> {
                    if (!existing.getId().equals(id)) {
                        log.warn("Attempted to update employee ID: {} with duplicate email: {}", id, request.getEmail());
                        throw new DuplicateEmployeeException(
                                "Employee with email " + request.getEmail() + " already exists");
                    }
                });

        employee.setName(request.getName());
        employee.setEmail(request.getEmail());
        
        Department department = getOrCreateDepartment(request.getDepartment());
        employee.setDepartment(department);
        employee.setSalary(request.getSalary());

        Employee updatedEmployee = repository.save(employee);
        log.info("Employee updated successfully with ID: {}", updatedEmployee.getId());

        return convertToResponse(updatedEmployee);
    }

    // Delete employee
    @Transactional
    public void deleteEmployee(Long id) {
        log.info("Deleting employee with ID: {}", id);
        Employee employee = repository.findById(id)
                .orElseThrow(() -> {
                    log.error("Employee not found with ID: {}", id);
                    return new EmployeeNotFoundException("Employee with ID " + id + " not found");
                });

        repository.delete(employee);
        log.info("Employee with ID: {} deleted successfully", id);
    }

    // Search by name
    @Transactional(readOnly = true)
    public List<EmployeeResponse> searchByName(String name) {
        log.info("Searching employees with name containing: {}", name);
        return repository.findByNameContainingIgnoreCase(name)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Search by department
    @Transactional(readOnly = true)
    public List<EmployeeResponse> searchByDepartment(String department) {
        log.info("Searching employees in department: {}", department);
        return repository.findByDepartmentNameIgnoreCase(department)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Search by salary
    @Transactional(readOnly = true)
    public List<EmployeeResponse> searchBySalary(double salary) {
        log.info("Searching employees with salary: {}", salary);
        return repository.findBySalary(salary)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Helper to resolve department by name (creates if not existing)
    private Department getOrCreateDepartment(String name) {
        return departmentRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> {
                    log.debug("Department '{}' not found, creating a new one", name);
                    return departmentRepository.save(new Department(name));
                });
    }

    // Convert Entity -> DTO
    private EmployeeResponse convertToResponse(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getName(),
                employee.getEmail(),
                employee.getDepartment() != null ? employee.getDepartment().getName() : null,
                employee.getSalary()
        );
    }
}