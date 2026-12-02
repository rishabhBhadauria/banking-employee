package com.banking.employee_management_service.dto.response;

import com.banking.employee_management_service.entity.Employee;

import java.io.Serializable;
import java.math.BigDecimal;

public record EmployeeResponse(Long id, String name, String department, BigDecimal salary, String email) implements Serializable {

    public static EmployeeResponse from(Employee employee) {
        return new EmployeeResponse(employee.getId(),
                employee.getName(),
                employee.getDepartment(),
                employee.getSalary(),
                employee.getEmail());
    }
}
