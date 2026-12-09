package com.cbm.classic_business_model_BE.employee.service;

import com.cbm.classic_business_model_BE.employee.dto.EmployeeDetailsDto;
import com.cbm.classic_business_model_BE.employee.dto.EmployeeDto;
import com.cbm.classic_business_model_BE.employee.dto.EmployeePageDto;
import com.cbm.classic_business_model_BE.employee.dto.EmployeeRequestDto;
import com.cbm.classic_business_model_BE.employee.dto.ManagerOptionDto;
import com.cbm.classic_business_model_BE.employee.dto.OfficeOptionDto;
import com.cbm.classic_business_model_BE.employee.entity.Employee;
import com.cbm.classic_business_model_BE.employee.repository.EmployeeRepository;
import com.cbm.classic_business_model_BE.office.entity.Office;
import com.cbm.classic_business_model_BE.office.repository.OfficeRepository;

import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final OfficeRepository officeRepository;
    private final EntityManager entityManager;

    public EmployeeService(
            EmployeeRepository employeeRepository,
            OfficeRepository officeRepository,
            EntityManager entityManager
    ) {
        this.employeeRepository = employeeRepository;
        this.officeRepository = officeRepository;
        this.entityManager = entityManager;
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
            employeePage = employeeRepository.findAll(pageable);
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

        Page<EmployeeDto> dtoPage = employeePage.map(this::convertToDto);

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

    // 6.3 View Employee — GET API
    public EmployeeDetailsDto getEmployeeDetails(Integer employeeNumber) {
        Employee employee = findEmployee(employeeNumber);
        return convertToDetailsDto(employee);
    }

    // 6.4 Add Employee — POST API
    @Transactional
    public EmployeeDetailsDto addEmployee(
            EmployeeRequestDto request
    ) {
        validateEmployee(request);

        // Lock a common database row before generating ID
        officeRepository.findFirstByOrderByOfficeCodeAsc()
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "No offices available"
                        )
                );

        // Check duplicate email
        if (employeeRepository.existsByEmailIgnoreCase(
                request.email().trim())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already exists"
            );
        }

        // Create employee
        Employee employee = new Employee();

        // Automatically generate primary key
        employee.setEmployeeNumber(
                generateEmployeeNumber()
        );

        // Extension is not required from frontend
        employee.setExtension("");

        // Set remaining employee information
        setEmployeeData(employee, request);

        // Insert new employee into database
        entityManager.persist(employee);
        entityManager.flush();

        return convertToDetailsDto(employee);
    }

    // 6.5 Edit Employee — PUT API
    @Transactional
    public EmployeeDetailsDto updateEmployee(
            Integer employeeNumber,
            EmployeeRequestDto request
    ) {
        validateEmployee(request);

        Employee employee = findEmployee(employeeNumber);

        if (request.employeeNumber() != null
                && !employeeNumber.equals(request.employeeNumber())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Employee number cannot be changed"
            );
        }

        if (employeeRepository.existsByEmailIgnoreCaseAndEmployeeNumberNot(
                request.email().trim(),
                employeeNumber
        )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already exists"
            );
        }

        setEmployeeData(employee, request);
        Employee updatedEmployee = employeeRepository.save(employee);

        return convertToDetailsDto(updatedEmployee);
    }

    // 6.6 Office Dropdown — GET API
    public List<OfficeOptionDto> getOffices() {
        return officeRepository
                .findAll(Sort.by("city"))
                .stream()
                .map(office -> new OfficeOptionDto(
                        office.getOfficeCode(),
                        office.getCity(),
                        office.getCountry()
                ))
                .toList();
    }

    // 6.7 Manager Dropdown — GET API
    public List<ManagerOptionDto> getManagers() {
        return employeeRepository
                .findAll(Sort.by("firstName", "lastName"))
                .stream()
                .map(employee -> new ManagerOptionDto(
                        employee.getEmployeeNumber(),
                        employee.getFullName()
                ))
                .toList();
    }

    // 7.1 Find employee
    private Employee findEmployee(Integer employeeNumber) {
        return employeeRepository
                .findById(employeeNumber)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Employee not found"
                        )
                );
    }

    // 7.2 Set employee information
    private void setEmployeeData(
            Employee employee,
            EmployeeRequestDto request
    ) {
        Office office = officeRepository
                .findById(request.officeCode().trim())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.BAD_REQUEST,
                                "Invalid office code"
                        )
                );

        Employee manager = null;

        if (request.reportsTo() != null) {

            manager = employeeRepository
                    .findById(request.reportsTo())
                    .orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.BAD_REQUEST,
                                    "Invalid reporting manager"
                            )
                    );

            validateManager(employee, manager);
        }

        employee.setFirstName(request.firstName().trim());

        employee.setLastName(request.lastName().trim());

        employee.setEmail(request.email().trim());

        employee.setJobTitle(request.jobTitle().trim());

        employee.setOffice(office);

        employee.setManager(manager);
    }

    // 7.3 Validate reporting manager
    private void validateManager(
            Employee employee,
            Employee manager
    ) {
        Set<Integer> visited = new HashSet<>();
        Employee current = manager;

        while (current != null) {
            Integer managerId = current.getEmployeeNumber();

            if (employee.getEmployeeNumber().equals(managerId)
                    || !visited.add(managerId)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid reporting hierarchy"
                );
            }

            current = current.getManager();
        }
    }

    // 7.4 Validate employee data
    private void validateEmployee(EmployeeRequestDto request) {

        if (request == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Employee details are required"
            );
        }

        validateField(request.firstName(), "First name", 50);

        validateField(request.lastName(), "Last name", 50);

        validateField(request.email(), "Email", 100);

        validateField(request.jobTitle(), "Job title", 50);

        validateField(request.officeCode(), "Office code", 10);

        if (!request.email().trim()
                .matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid email address"
            );
        }
    }

    private void validateField(
            String value,
            String fieldName,
            int maxLength
    ) {
        if (value == null
                || value.isBlank()
                || value.trim().length() > maxLength) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " is invalid"
            );
        }
    }

    // 7.5 Convert Entity to EmployeeDetailsDto
    private EmployeeDetailsDto convertToDetailsDto(
            Employee employee
    ) {
        Employee manager = employee.getManager();
        Office office = employee.getOffice();

        return new EmployeeDetailsDto(

                employee.getEmployeeNumber(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail(),
                employee.getExtension(),
                employee.getJobTitle(),

                office.getOfficeCode(),
                office.getCity(),
                office.getCountry(),

                manager != null
                        ? manager.getEmployeeNumber()
                        : null,

                manager != null
                        ? manager.getFullName()
                        : null,

                // Additional office details
                office.getPhone(),
                office.getAddressLine1(),
                office.getAddressLine2(),
                office.getState(),
                office.getPostalCode(),
                office.getTerritory()
        );
    }
    private Integer generateEmployeeNumber() {

        return employeeRepository
                .findFirstByOrderByEmployeeNumberDesc()
                .map(employee -> employee.getEmployeeNumber() + 1)
                .orElse(1001);
    }
}