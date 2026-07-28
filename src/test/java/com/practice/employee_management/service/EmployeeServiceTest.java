package com.practice.employee_management.service;

import com.practice.employee_management.dto.EmployeeRequest;
import com.practice.employee_management.dto.EmployeeResponse;
import com.practice.employee_management.entity.Department;
import com.practice.employee_management.entity.Employee;
import com.practice.employee_management.exception.DuplicateEmployeeException;
import com.practice.employee_management.exception.EmployeeNotFoundException;
import com.practice.employee_management.repository.DepartmentRepository;
import com.practice.employee_management.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EmployeeServiceTest {

    @Mock
    private EmployeeRepository repository;

    @Mock
    private DepartmentRepository departmentRepository;

    @InjectMocks
    private EmployeeService service;

    private EmployeeRequest request;
    private Employee employee;
    private Department department;

    @BeforeEach
    void setUp() {
        request = new EmployeeRequest("John Doe", "john.doe@example.com", "IT", 50000.0);
        department = new Department("IT");
        department.setId(1L);
        employee = new Employee(1L, "John Doe", "john.doe@example.com", department, 50000.0);
    }

    @Test
    void createEmployee_Success() {
        when(repository.existsByEmail(request.getEmail())).thenReturn(false);
        when(departmentRepository.findByNameIgnoreCase("IT")).thenReturn(Optional.of(department));
        when(repository.save(any(Employee.class))).thenReturn(employee);

        EmployeeResponse response = service.createEmployee(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("John Doe", response.getName());
        assertEquals("john.doe@example.com", response.getEmail());
        assertEquals("IT", response.getDepartment());
        assertEquals(50000.0, response.getSalary());

        verify(repository).save(any(Employee.class));
    }

    @Test
    void createEmployee_DuplicateEmail_ThrowsException() {
        when(repository.existsByEmail(request.getEmail())).thenReturn(true);

        assertThrows(DuplicateEmployeeException.class, () -> service.createEmployee(request));

        verify(repository, never()).save(any(Employee.class));
    }

    @Test
    void updateEmployee_Success() {
        EmployeeRequest updateRequest = new EmployeeRequest("John Smith", "john.doe@example.com", "IT", 60000.0);
        Employee updatedEmployee = new Employee(1L, "John Smith", "john.doe@example.com", department, 60000.0);

        when(repository.findById(1L)).thenReturn(Optional.of(employee));
        when(repository.findByEmail("john.doe@example.com")).thenReturn(Optional.of(employee));
        when(departmentRepository.findByNameIgnoreCase("IT")).thenReturn(Optional.of(department));
        when(repository.save(any(Employee.class))).thenReturn(updatedEmployee);

        EmployeeResponse response = service.updateEmployee(1L, updateRequest);

        assertNotNull(response);
        assertEquals("John Smith", response.getName());
        assertEquals(60000.0, response.getSalary());
    }

    @Test
    void updateEmployee_NotFound_ThrowsException() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class, () -> service.updateEmployee(1L, request));
    }

    @Test
    void deleteEmployee_Success() {
        when(repository.findById(1L)).thenReturn(Optional.of(employee));
        doNothing().when(repository).delete(employee);

        assertDoesNotThrow(() -> service.deleteEmployee(1L));

        verify(repository).delete(employee);
    }

    @Test
    void deleteEmployee_NotFound_ThrowsException() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class, () -> service.deleteEmployee(1L));
    }
}
