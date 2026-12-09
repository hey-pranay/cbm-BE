package com.cbm.classic_business_model_BE.employee.dto;

//Provides existing employees in the reporting manager dropdown.

public record ManagerOptionDto(
        Integer employeeNumber,
        String fullName
) {
}