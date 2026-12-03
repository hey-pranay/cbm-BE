package com.cbm.classic_business_model_BE.employee.service;


import com.cbm.classic_business_model_BE.employee.dto.EmployeeDto;
import com.cbm.classic_business_model_BE.employee.entity.Employee;
import com.cbm.classic_business_model_BE.employee.repository.EmployeeRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    // Retrieve all employees
    public List<EmployeeDto> getAllEmployees() {

        return employeeRepository
                .findAll(Sort.by("firstName", "lastName"))
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    // Retrieve a particular employee
    public EmployeeDto getEmployeeById(Integer employeeNumber) {

        Employee employee = employeeRepository
                .findById(employeeNumber)
                .orElseThrow(() ->
                        new IllegalArgumentException("Employee not found"));

        return convertToDto(employee);
    }

    // Count total employees
    public long getTotalEmployees() {
        return employeeRepository.count();
    }

    // Convert Entity to DTO
    private EmployeeDto convertToDto(Employee employee) {

        String managerName = employee.getManager() != null
                ? employee.getManager().getFullName()
                : "No Reporting Manager";

        return new EmployeeDto(
                employee.getEmployeeNumber(),
                employee.getFullName(),
                employee.getEmail(),
                employee.getExtension(),
                employee.getJobTitle(),
                employee.getOffice().getCity(),
                employee.getOffice().getCountry(),
                managerName
        );
    }
}