package com.cbm.classic_business_model_BE.employee.controller;

import com.cbm.classic_business_model_BE.employee.dto.EmployeePageDto;
import com.cbm.classic_business_model_BE.employee.service.EmployeeService;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(
            EmployeeService employeeService) {

        this.employeeService = employeeService;
    }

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
}