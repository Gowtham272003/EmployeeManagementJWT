package com.employee.management.repository;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.employee.management.entity.Employee;

@DataJpaTest
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Test
    void shouldSaveAndFindEmployeeById() {

        Employee employee = new Employee();

        employee.setName("Test Employee");
        employee.setEmail("test.employee@example.com");
        employee.setDepartment("Engineering");
        employee.setPosition("Software Engineer");
        employee.setSalary(new BigDecimal("50000.00"));
        employee.setDateOfJoining(LocalDate.of(2025, 1, 10));

        Employee savedEmployee = employeeRepository.save(employee);

        assertNotNull(savedEmployee.getId());

        assertTrue(
            employeeRepository.findById(savedEmployee.getId()).isPresent()
        );
    }

    @Test
    void shouldReturnTrueWhenEmailExists() {

        Employee employee = new Employee();

        employee.setName("Repository Test");
        employee.setEmail("repository.test@example.com");
        employee.setDepartment("QA");
        employee.setPosition("QA Engineer");
        employee.setSalary(new BigDecimal("55000.00"));
        employee.setDateOfJoining(LocalDate.of(2024, 5, 15));

        employeeRepository.save(employee);

        boolean exists = employeeRepository.existsByEmail(
            "repository.test@example.com"
        );

        assertTrue(exists);
    }

    @Test
    void shouldReturnFalseWhenEmailDoesNotExist() {

        boolean exists = employeeRepository.existsByEmail(
            "notfound@example.com"
        );

        assertFalse(exists);
    }
}