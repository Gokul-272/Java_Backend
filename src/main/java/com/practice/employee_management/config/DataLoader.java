package com.practice.employee_management.config;

import com.practice.employee_management.dto.EmployeeRequest;
import com.practice.employee_management.service.EmployeeService;
import com.practice.employee_management.service.UserAccountService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner loadData(EmployeeService service, UserAccountService userAccountService) {

        return args -> {

            // Only load seed data if database is currently empty
            if (service.getAllEmployees().isEmpty()) {
                service.createEmployee(new EmployeeRequest(
                        "Gokul",
                        "gokul@gmail.com",
                        "IT",
                        50000.0
                ));

                service.createEmployee(new EmployeeRequest(
                        "magesh",
                        "magesh@gmail.com",
                        "HR",
                        45000.0
                ));

                service.createEmployee(new EmployeeRequest(
                        "monish",
                        "monish@gmail.com",
                        "Finance",
                        60000.0
                ));
            }

            if (userAccountService.countUsers() == 0) {
                userAccountService.createUser("admin", "admin123", "ADMIN");
                userAccountService.createUser("employee", "employee123", "USER");
            }
        };
    }
}