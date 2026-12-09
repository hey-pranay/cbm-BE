package com.cbm.classic_business_model_BE.orders.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OrderMatrixRow(
        int orderNumber,
        String productCode,
        short orderLineNumber,
        int quantityOrdered,
        BigDecimal priceEach,
        BigDecimal lineTotal,
        LocalDate orderDate,
        LocalDate requiredDate,
        LocalDate shippedDate,
        String status,
        String comments,
        int customerNumber,
        String customerName
) {
}