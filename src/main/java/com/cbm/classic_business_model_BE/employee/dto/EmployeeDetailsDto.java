package com.cbm.classic_business_model_BE.employee.dto;

public record EmployeeDetailsDto(
        Integer employeeNumber,
        String firstName,
        String lastName,
        String email,
        String extension,
        String jobTitle,
        String officeCode,
        String officeCity,
        String officeCountry,
        Integer reportsTo,
        String managerName,

        // Additional office details
        String officePhone,
        String officeAddressLine1,
        String officeAddressLine2,
        String officeState,
        String officePostalCode,
        String officeTerritory
) {
}