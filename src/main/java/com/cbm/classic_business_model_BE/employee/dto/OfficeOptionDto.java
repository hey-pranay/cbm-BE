package com.cbm.classic_business_model_BE.employee.dto;

//Allows users to select an existing office instead of manually entering an office code.

public record OfficeOptionDto(
        String officeCode,
        String city,
        String country
) {
}