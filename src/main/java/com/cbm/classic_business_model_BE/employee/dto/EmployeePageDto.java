package com.cbm.classic_business_model_BE.employee.dto;

import java.util.List;

public record EmployeePageDto(
        List<EmployeeDto> content,
        int currentPage,
        int pageSize,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
}