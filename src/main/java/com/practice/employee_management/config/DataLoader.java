package com.practice.employee_management.config;

import com.practice.employee_management.model.Employee;
import com.practice.employee_management.repository.EmployeeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner loadData(EmployeeRepository repository) {

        return args -> {

            repository.save(new Employee(
                    null,
                    "Gokul",
                    "gokul@gmail.com",
                    "IT",
                    50000
            ));

            repository.save(new Employee(
                    null,
                    "magesh",
                    "magesh@gmail.com",
                    "HR",
                    45000
            ));

            repository.save(new Employee(
                    null,
                    "monish",
                    "monish@gmail.com",
                    "Finance",
                    60000
            ));

        };
    }
}