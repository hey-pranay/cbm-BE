package com.cbm.classic_business_model_BE.product.dto;

import java.math.BigDecimal;

public class ProductDTO {

    private String productCode;
    private String productName;
    private String productLine;
    private BigDecimal buyPrice;

    public ProductDTO(String productCode,
                      String productName,
                      String productLine,
                      BigDecimal buyPrice) {

        this.productCode = productCode;
        this.productName = productName;
        this.productLine = productLine;
        this.buyPrice = buyPrice;
    }

    public String getProductCode() {
        return productCode;
    }

    public String getProductName() {
        return productName;
    }

    public String getProductLine() {
        return productLine;
    }

    public BigDecimal getBuyPrice() {
        return buyPrice;
    }
}