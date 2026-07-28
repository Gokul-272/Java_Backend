package com.practice.employee_management.controller;

import com.practice.employee_management.dto.ApiResponse;
import com.practice.employee_management.dto.EmployeeRequest;
import com.practice.employee_management.dto.EmployeeResponse;
import com.practice.employee_management.service.EmployeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EmployeeControllerTest {

    @Mock
    private EmployeeService service;

    @InjectMocks
    private EmployeeController controller;

    private EmployeeRequest request;
    private EmployeeResponse response;

    @BeforeEach
    void setUp() {
        request = new EmployeeRequest("John Doe", "john.doe@example.com", "IT", 50000.0);
        response = new EmployeeResponse(1L, "John Doe", "john.doe@example.com", "IT", 50000.0);
    }

    @Test
    void getAllEmployees_Success() {
        when(service.getAllEmployees()).thenReturn(List.of(response));

        ResponseEntity<ApiResponse<List<EmployeeResponse>>> result = controller.getAllEmployees();

        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertTrue(result.getBody().isSuccess());
        assertEquals(1, result.getBody().getData().size());
        assertEquals("John Doe", result.getBody().getData().get(0).getName());
    }

    @Test
    void createEmployee_Success() {
        when(service.createEmployee(any(EmployeeRequest.class))).thenReturn(response);

        ResponseEntity<ApiResponse<EmployeeResponse>> result = controller.createEmployee(request);

        assertNotNull(result);
        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertTrue(result.getBody().isSuccess());
        assertEquals(1L, result.getBody().getData().getId());
    }
}
