package com.cbm.classic_business_model_BE.employee.dto;

public record EmployeeDto (
        Integer employeeNumber,
        String fullName,
        String email,
        String extension,
        String jobTitle,
        String officeCity,
        String officeCountry,
        String managerName
){

}
