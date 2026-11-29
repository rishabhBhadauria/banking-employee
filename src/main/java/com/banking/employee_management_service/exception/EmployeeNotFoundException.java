package com.banking.employee_management_service.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class EmployeeNotFoundException extends ResponseStatusException {
    public EmployeeNotFoundException(long id) {
        super(HttpStatus.NOT_FOUND, "Employee with id %d not found".formatted(id));
    }
}
