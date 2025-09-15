package com.testing.unit;


import com.testing.unit.model.Employee;
import com.testing.unit.repository.EmployeeRepository;
import com.testing.unit.service.impl.EmployeeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Employee employee;

    @BeforeEach
    void setUp() {
        employee = new Employee(1L, "Sidharth Chaudhary", "IT", 50000);
    }

    @Test
    void createEmployee_validInput_success() {
        when(employeeRepository.save(employee)).thenReturn(employee);

        Employee result = employeeService.createEmployee(employee);

        assertEquals(employee, result);
        verify(employeeRepository, times(1)).save(employee);
    }

    @Test
    void createEmployee_nullName_throwsException() {
        employee.setName(null);

        assertThrows(IllegalArgumentException.class, () -> employeeService.createEmployee(employee));
        verify(employeeRepository, never()).save(any());
    }

    @Test
    void createEmployee_invalidSalary_throwsException() {
        employee.setSalary(0);

        assertThrows(IllegalArgumentException.class, () -> employeeService.createEmployee(employee));
        verify(employeeRepository, never()).save(any());
    }

    @Test
    void getEmployeeById_invalidId_throwsException() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> employeeService.getEmployeeById(1L));
        verify(employeeRepository, times(1)).findById(1L);
    }

    @Test
    void updateEmployee_validId_success() {
        Employee updated = new Employee("Sidharth Chaudhary", "Software", 60000);

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Employee result = employeeService.updateEmployee(1L, updated);

        assertEquals("Sidharth Chaudhary", result.getName());
        assertEquals("Software", result.getDepartment());
        assertEquals(60000, result.getSalary());

        verify(employeeRepository, times(1)).findById(1L);
        verify(employeeRepository, times(1)).save(employee);
    }

    @Test
    void updateEmployee_invalidId_throwsException() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () ->
                employeeService.updateEmployee(1L, employee));
    }

    @Test
    void deleteEmployee_validId_success() {
        when(employeeRepository.existsById(1L)).thenReturn(true);
        doNothing().when(employeeRepository).deleteById(1L);

        employeeService.deleteEmployee(1L);

        verify(employeeRepository, times(1)).existsById(1L);
        verify(employeeRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteEmployee_invalidId_throwsException() {
        when(employeeRepository.existsById(1L)).thenReturn(false);

        assertThrows(NoSuchElementException.class, () -> employeeService.deleteEmployee(1L));
        verify(employeeRepository, times(1)).existsById(1L);
        verify(employeeRepository, never()).deleteById(any());
    }

    @Test
    void getAllEmployees_returnsList() {
        List<Employee> employees = Arrays.asList(
                new Employee(1L, "Sidharth", "IT", 40000),
                new Employee(2L, "Arjun", "HR", 45000)
        );

        when(employeeRepository.findAll()).thenReturn(employees);

        List<Employee> result = employeeService.getAllEmployees();

        assertEquals(2, result.size());
        assertEquals("Sidharth", result.get(0).getName());
        verify(employeeRepository, times(1)).findAll();
    }
}
