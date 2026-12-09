package com.cbm.classic_business_model_BE.employee.controller;

import com.cbm.classic_business_model_BE.employee.dto.EmployeePageDto;
import com.cbm.classic_business_model_BE.employee.dto.EmployeeRequestDto;
import com.cbm.classic_business_model_BE.employee.dto.EmployeeDetailsDto;
import com.cbm.classic_business_model_BE.employee.dto.OfficeOptionDto;
import com.cbm.classic_business_model_BE.employee.dto.ManagerOptionDto;

import com.cbm.classic_business_model_BE.employee.service.EmployeeService;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(
            EmployeeService employeeService
    ) {
        this.employeeService = employeeService;
    }

    // API 1: List, Search and Pagination
    @GetMapping
    public ResponseEntity<EmployeePageDto> listEmployees(

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size,

            @RequestParam(defaultValue = "") String keyword
    ) {

        if (page < 0 || size < 1 || size > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid page number or page size"
            );
        }

        return ResponseEntity.ok(
                employeeService.getEmployees(
                        page, size, keyword
                )
        );
    }

    // API 2: View Employee
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeDetailsDto> viewEmployee(
            @PathVariable Integer id
    ) {
        return ResponseEntity.ok(
                employeeService.getEmployeeDetails(id)
        );
    }

    // API 3: Add Employee
    @PostMapping
    public ResponseEntity<EmployeeDetailsDto> addEmployee(
            @RequestBody EmployeeRequestDto request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        employeeService.addEmployee(request)
                );
    }

    // API 4: Edit Employee
    @PutMapping("/{id}")
    public ResponseEntity<EmployeeDetailsDto> updateEmployee(
            @PathVariable Integer id,
            @RequestBody EmployeeRequestDto request
    ) {
        return ResponseEntity.ok(
                employeeService.updateEmployee(id, request)
        );
    }

    // API 5: Office Dropdown
    @GetMapping("/offices")
    public ResponseEntity<List<OfficeOptionDto>> getOffices() {

        return ResponseEntity.ok(
                employeeService.getOffices()
        );
    }

    // API 6: Manager Dropdown
    @GetMapping("/managers")
    public ResponseEntity<List<ManagerOptionDto>> getManagers() {

        return ResponseEntity.ok(
                employeeService.getManagers()
        );
    }
}