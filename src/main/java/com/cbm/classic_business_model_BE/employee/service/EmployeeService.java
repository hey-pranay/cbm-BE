package com.cbm.classic_business_model_BE.employee.service;


import com.cbm.classic_business_model_BE.employee.dto.EmployeeDto;
import com.cbm.classic_business_model_BE.employee.dto.EmployeePageDto;
import com.cbm.classic_business_model_BE.employee.entity.Employee;
import com.cbm.classic_business_model_BE.employee.repository.EmployeeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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

    public EmployeePageDto getEmployees(
            int page,
            int size,
            String keyword) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(
                        "firstName",
                        "lastName",
                        "employeeNumber"
                ).ascending()
        );

        Page<Employee> employeePage;

        if (keyword == null || keyword.isBlank()) {

            employeePage =
                    employeeRepository.findAll(pageable);

        } else {

            keyword = keyword.trim();

            employeePage = employeeRepository
                    .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrJobTitleContainingIgnoreCaseOrOffice_CityContainingIgnoreCaseOrOffice_CountryContainingIgnoreCaseOrManager_FirstNameContainingIgnoreCaseOrManager_LastNameContainingIgnoreCase(
                            keyword,
                            keyword,
                            keyword,
                            keyword,
                            keyword,
                            keyword,
                            keyword,
                            keyword,
                            pageable
                    );
        }

        Page<EmployeeDto> dtoPage =
                employeePage.map(this::convertToDto);

        return new EmployeePageDto(
                dtoPage.getContent(),
                dtoPage.getNumber(),
                dtoPage.getSize(),
                dtoPage.getTotalElements(),
                dtoPage.getTotalPages(),
                dtoPage.isFirst(),
                dtoPage.isLast()
        );
    }
}