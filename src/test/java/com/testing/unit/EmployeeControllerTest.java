package com.testing.unit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.testing.unit.controller.EmployeeController;
import com.testing.unit.model.Employee;
import com.testing.unit.service.impl.EmployeeServiceImpl;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

@WebMvcTest(EmployeeController.class)
public class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeServiceImpl employeeService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getEmployeeById_shouldReturnEmployee() throws Exception {
        Employee employee = new Employee(1L, "Alice", "IT", 50000);
        when(employeeService.getEmployeeById(1L)).thenReturn(employee);

        mockMvc.perform(get("/employees/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Alice"))
                .andExpect(jsonPath("$.department").value("IT"));
    }

    @Test
    void createEmployee_shouldReturnCreatedEmployee() throws Exception {
        Employee employee = new Employee("Bob", "HR", 60000);
        Employee createdEmployee = new Employee(1L, "Bob", "HR", 60000);

        when(employeeService.createEmployee(any(Employee.class))).thenReturn(createdEmployee);

        mockMvc.perform(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(employee)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Bob"))
                .andExpect(jsonPath("$.department").value("HR"));
    }

    @Test
    void getEmployeeByDepartment_shouldReturnEmployeeList() throws Exception {
        List<Employee> employees = Arrays.asList(
                new Employee(1L, "Alice", "IT", 50000),
                new Employee(2L, "Charlie", "IT", 70000)
        );

        when(employeeService.getEmployeeByDepartment("IT")).thenReturn(employees);

        mockMvc.perform(get("/employees/department/IT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Alice"))
                .andExpect(jsonPath("$[1].name").value("Charlie"));
    }
}
