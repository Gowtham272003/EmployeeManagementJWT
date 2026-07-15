package com.employee.management.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.employee.management.entity.Employee;
import com.employee.management.exception.ResourceNotFoundException;
import com.employee.management.repository.EmployeeRepository;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeService employeeService;

    private Employee employee;

    @BeforeEach
    void setUp() {

        employee = new Employee();

        employee.setId(1L);
        employee.setName("Rahul Kumar");
        employee.setEmail("rahul.kumar@example.com");
        employee.setDepartment("Engineering");
        employee.setPosition("Software Engineer");
        employee.setSalary(new BigDecimal("65000.00"));
        employee.setDateOfJoining(LocalDate.of(2025, 6, 10));
    }

    @Test
    void shouldCreateEmployeeSuccessfully() {

        when(employeeRepository.existsByEmail(employee.getEmail()))
                .thenReturn(false);

        when(employeeRepository.save(any(Employee.class)))
                .thenReturn(employee);

        Employee savedEmployee =
                employeeService.createEmployee(employee);

        assertEquals(1L, savedEmployee.getId());
        assertEquals("Rahul Kumar", savedEmployee.getName());
        assertEquals(
                "rahul.kumar@example.com",
                savedEmployee.getEmail());

        verify(employeeRepository)
                .existsByEmail(employee.getEmail());

        verify(employeeRepository)
                .save(employee);
    }

    @Test
    void shouldThrowExceptionWhenEmployeeEmailAlreadyExists() {

        when(employeeRepository.existsByEmail(employee.getEmail()))
                .thenReturn(true);

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> employeeService.createEmployee(employee));

        assertEquals(
                "Employee email already exists",
                exception.getMessage());

        verify(employeeRepository, never())
                .save(any(Employee.class));
    }

    @Test
    void shouldGetEmployeeByIdSuccessfully() {

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        Employee foundEmployee =
                employeeService.getEmployeeById(1L);

        assertEquals(1L, foundEmployee.getId());
        assertEquals("Rahul Kumar", foundEmployee.getName());

        verify(employeeRepository).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenEmployeeNotFound() {

        when(employeeRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception =
                assertThrows(
                        ResourceNotFoundException.class,
                        () -> employeeService.getEmployeeById(999L));

        assertEquals(
                "Employee not found with id: 999",
                exception.getMessage());
    }

    @Test
    void shouldUpdateEmployeeSuccessfully() {

        Employee updatedEmployee = new Employee();

        updatedEmployee.setName("Rahul Kumar");
        updatedEmployee.setEmail("rahul.kumar@example.com");
        updatedEmployee.setDepartment("Engineering");
        updatedEmployee.setPosition("Senior Software Engineer");
        updatedEmployee.setSalary(new BigDecimal("90000.00"));
        updatedEmployee.setDateOfJoining(
                LocalDate.of(2025, 6, 10));

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(employeeRepository.save(any(Employee.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Employee result =
                employeeService.updateEmployee(1L, updatedEmployee);

        assertEquals(
                "Senior Software Engineer",
                result.getPosition());

        assertEquals(
                new BigDecimal("90000.00"),
                result.getSalary());

        verify(employeeRepository).save(employee);
    }

    @Test
    void shouldDeleteEmployeeSuccessfully() {

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        employeeService.deleteEmployee(1L);

        verify(employeeRepository).findById(1L);
        verify(employeeRepository).delete(employee);
    }
}