package com.cbm.classic_business_model_BE.employee.dto;

public record EmployeeRequestDto(
        Integer employeeNumber,
        String firstName,
        String lastName,
        String email,
        String extension,
        String jobTitle,
        String officeCode,
        Integer reportsTo
) {
}