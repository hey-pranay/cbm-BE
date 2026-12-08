package com.cbm.classic_business_model_BE.productlines.dto;

import java.math.BigDecimal;

public class ProductLineStatisticsDTO {

    private long totalProducts;
    private long totalQuantityInStock;
    private BigDecimal averagePrice;
    private BigDecimal highestPrice;
    private BigDecimal lowestPrice;

    public ProductLineStatisticsDTO(
            long totalProducts,
            long totalQuantityInStock,
            BigDecimal averagePrice,
            BigDecimal highestPrice,
            BigDecimal lowestPrice) {

        this.totalProducts = totalProducts;
        this.totalQuantityInStock = totalQuantityInStock;
        this.averagePrice = averagePrice;
        this.highestPrice = highestPrice;
        this.lowestPrice = lowestPrice;
    }

    public long getTotalProducts() {
        return totalProducts;
    }

    public long getTotalQuantityInStock() {
        return totalQuantityInStock;
    }

    public BigDecimal getAveragePrice() {
        return averagePrice;
    }

    public BigDecimal getHighestPrice() {
        return highestPrice;
    }

    public BigDecimal getLowestPrice() {
        return lowestPrice;
    }
}