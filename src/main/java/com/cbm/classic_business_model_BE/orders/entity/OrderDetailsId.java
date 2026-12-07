package com.cbm.classic_business_model_BE.orders.entity;



import jakarta.persistence.Column;

import jakarta.persistence.Embeddable;

import java.io.Serializable;

import java.util.Objects;



@Embeddable

public class OrderDetailsId implements Serializable {



    @Column(name = "orderNumber", nullable = false)

    private int orderNumber;



    @Column(name = "productCode", nullable = false, length = 15)

    private String productCode;



// Default Constructor

    public OrderDetailsId() {

    }



// Parameterized Constructor

    public OrderDetailsId(int orderNumber, String productCode) {

        this.orderNumber = orderNumber;

        this.productCode = productCode;

    }



// Getters and Setters

    public int getOrderNumber() {

        return orderNumber;

    }



    public void setOrderNumber(int orderNumber) {

        this.orderNumber = orderNumber;

    }



    public String getProductCode() {

        return productCode;

    }



    public void setProductCode(String productCode) {

        this.productCode = productCode;

    }



// equals and hashCode are required by JPA for composite keys

    @Override

    public boolean equals(Object o) {

        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        OrderDetailsId that = (OrderDetailsId) o;

        return orderNumber == that.orderNumber && Objects.equals(productCode, that.productCode);

    }



    @Override

    public int hashCode() {

        return Objects.hash(orderNumber, productCode);

    }

}

