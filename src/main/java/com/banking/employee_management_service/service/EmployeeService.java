package com.banking.employee_management_service.service;

import com.banking.employee_management_service.dto.request.EmployeeRequest;
import com.banking.employee_management_service.dto.response.EmployeeResponse;
import com.banking.employee_management_service.dto.response.PageResponse;

import java.util.List;

public interface EmployeeService {

    EmployeeResponse createEmployee(EmployeeRequest request);

    EmployeeResponse getEmployee(long id);

    EmployeeResponse updateEmployee(long id, EmployeeRequest request);

    PageResponse<EmployeeResponse> getEmployees(int page, int size);

    List<EmployeeResponse> getAllEmployees();
}
