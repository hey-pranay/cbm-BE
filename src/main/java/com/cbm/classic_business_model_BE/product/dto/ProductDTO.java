package com.cbm.classic_business_model_BE.product.dto;

import java.math.BigDecimal;

public record ProductDTO(

        String productCode,

        String productName,

        String productLine,

        String productScale,

        String productVendor,

        String productDescription,

        BigDecimal buyPrice,

        BigDecimal msrp

) {
}
