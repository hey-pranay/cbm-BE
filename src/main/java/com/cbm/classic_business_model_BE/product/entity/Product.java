package com.cbm.classic_business_model_BE.product.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @Column(name = "productCode", length = 15, nullable = false)
    private String productCode;

    @Column(name = "productName", length = 70, nullable = false)
    private String productName;

    @Column(name = "productLine", length = 50, nullable = false)
    private String productLine;

    @Column(name = "productScale", length = 10, nullable = false)
    private String productScale;

    @Column(name = "productVendor", length = 50, nullable = false)
    private String productVendor;

    @Column(name = "productDescription",
            columnDefinition = "TEXT", nullable = false)
    private String productDescription;

    @Column(name = "quantityInStock", nullable = false)
    private Short quantityInStock = 0;

    @Column(name = "buyPrice",
            precision = 10, scale = 2, nullable = false)
    private BigDecimal buyPrice;

    @Column(name = "MSRP",
            precision = 10, scale = 2, nullable = false)
    private BigDecimal msrp;

    public Product() {
    }

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getProductLine() {
        return productLine;
    }

    public void setProductLine(String productLine) {
        this.productLine = productLine;
    }

    public String getProductScale() {
        return productScale;
    }

    public void setProductScale(String productScale) {
        this.productScale = productScale;
    }

    public String getProductVendor() {
        return productVendor;
    }

    public void setProductVendor(String productVendor) {
        this.productVendor = productVendor;
    }

    public String getProductDescription() {
        return productDescription;
    }

    public void setProductDescription(String productDescription) {
        this.productDescription = productDescription;
    }

    public Short getQuantityInStock() {
        return quantityInStock;
    }

    public void setQuantityInStock(Short quantityInStock) {
        this.quantityInStock = quantityInStock;
    }

    public BigDecimal getBuyPrice() {
        return buyPrice;
    }

    public void setBuyPrice(BigDecimal buyPrice) {
        this.buyPrice = buyPrice;
    }

    public BigDecimal getMsrp() {
        return msrp;
    }

    public void setMsrp(BigDecimal msrp) {
        this.msrp = msrp;
    }
}
