package com.practice.employee_management.controller;

import com.practice.employee_management.dto.ApiResponse;
import com.practice.employee_management.dto.EmployeeRequest;
import com.practice.employee_management.dto.EmployeeResponse;
import com.practice.employee_management.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService service;

    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    // GET /employees
    @GetMapping
    public ResponseEntity<ApiResponse<List<EmployeeResponse>>> getAllEmployees() {

        List<EmployeeResponse> employees = service.getAllEmployees();

        ApiResponse<List<EmployeeResponse>> response =
                new ApiResponse<>(true, "Employees fetched successfully", employees);

        return ResponseEntity.ok(response);
    }

    // GET /employees/{id}
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponse>> getEmployeeById(
            @PathVariable Long id) {

        EmployeeResponse employee = service.getEmployeeById(id);

        ApiResponse<EmployeeResponse> response =
                new ApiResponse<>(true, "Employee fetched successfully", employee);

        return ResponseEntity.ok(response);
    }

    // POST /employees
    @PostMapping
    public ResponseEntity<ApiResponse<EmployeeResponse>> createEmployee(
            @Valid @RequestBody EmployeeRequest request) {

        EmployeeResponse employee = service.createEmployee(request);

        ApiResponse<EmployeeResponse> response =
                new ApiResponse<>(true, "Employee created successfully", employee);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // PUT /employees/{id}
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeResponse>> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeRequest request) {

        EmployeeResponse employee = service.updateEmployee(id, request);

        ApiResponse<EmployeeResponse> response =
                new ApiResponse<>(true, "Employee updated successfully", employee);

        return ResponseEntity.ok(response);
    }

    // DELETE /employees/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Object>> deleteEmployee(
            @PathVariable Long id) {

        service.deleteEmployee(id);

        ApiResponse<Object> response =
                new ApiResponse<>(true, "Employee deleted successfully", null);

        return ResponseEntity.ok(response);
    }

    // GET /employees/search?name=John
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<EmployeeResponse>>> searchEmployees(

            @RequestParam(required = false) String name,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) Double salary) {

        List<EmployeeResponse> result;

        if (name != null) {
            result = service.searchByName(name);
        } else if (department != null) {
            result = service.searchByDepartment(department);
        } else if (salary != null) {
            result = service.searchBySalary(salary);
        } else {
            result = service.getAllEmployees();
        }

        ApiResponse<List<EmployeeResponse>> response =
                new ApiResponse<>(true, "Search completed successfully", result);

        return ResponseEntity.ok(response);
    }

}