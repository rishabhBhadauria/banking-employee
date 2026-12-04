package com.banking.employee_management_service.service.impl;

import com.banking.employee_management_service.dto.request.EmployeeRequest;
import com.banking.employee_management_service.dto.response.EmployeeResponse;
import com.banking.employee_management_service.dto.response.PageResponse;
import com.banking.employee_management_service.entity.Employee;
import com.banking.employee_management_service.event.producer.EmployeeEventPublisher;
import com.banking.employee_management_service.exception.EmployeeNotFoundException;
import com.banking.employee_management_service.repository.EmployeeRepository;
import com.banking.employee_management_service.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmployeeServiceImpl implements EmployeeService {

    private static final Sort BY_ID = Sort.by("id");

    private final EmployeeRepository employeeRepository;
    private final EmployeeEventPublisher eventPublisher;

    @Override
    @Transactional
    public EmployeeResponse createEmployee(EmployeeRequest request) {
        Employee employee = new Employee(request.getName().strip(),
                request.getDepartment().strip(),
                request.getSalary(),
                request.getEmail());

        Employee saved = employeeRepository.save(employee);
        eventPublisher.publishCreated(saved.getId(), saved.getEmail());   // THE LINE THAT PUBLISHES
        return EmployeeResponse.from(saved);
    }

    @Override
    @Cacheable(cacheNames = "employee",key = "#id")
    public EmployeeResponse getEmployee(long id) {
        return EmployeeResponse.from(findEmployee(id));
    }

    @Override
    @Transactional
    @CacheEvict(cacheNames = "employee", key = "#id")
    public EmployeeResponse updateEmployee(long id, EmployeeRequest request) {
        Employee employee = findEmployee(id);
        employee.setName(request.getName().strip());
        employee.setDepartment(request.getDepartment().strip());
        employee.setSalary(request.getSalary());
        return EmployeeResponse.from(employee);
    }

    @Override
    public PageResponse<EmployeeResponse> getEmployees(int page, int size) {
        return PageResponse.from(employeeRepository.findAll(PageRequest.of(page, size, BY_ID))
                .map(EmployeeResponse::from));
    }

    @Override
    public List<EmployeeResponse> getAllEmployees() {
        return employeeRepository.findAll(BY_ID).stream()
                .map(EmployeeResponse::from)
                .toList();
    }

    private Employee findEmployee(long id) {
        log.info("Find employee by ID : {}",id);
        return employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
    }
}
