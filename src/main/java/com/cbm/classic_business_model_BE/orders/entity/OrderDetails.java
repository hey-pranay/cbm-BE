package com.cbm.classic_business_model_BE.orders.entity;



import jakarta.persistence.*;

import java.math.BigDecimal;



@Entity

@Table(name = "orderdetails")

public class OrderDetails {



    @EmbeddedId // composite primary key (orderNumber + productCode)

    private OrderDetailsId id;



    @Column(name = "quantityOrdered", nullable = false) // number of units ordered

    private int quantityOrdered;



    @Column(name = "priceEach", nullable = false, precision = 10, scale = 2) // price per unit

    private BigDecimal priceEach;



    @Column(name = "orderLineNumber", nullable = false) // line item sequence number within the order

    private short orderLineNumber;



// Default Constructor

    public OrderDetails() {

    }



// Getters and Setters

    public OrderDetailsId getId() {

        return id;

    }



    public void setId(OrderDetailsId id) {

        this.id = id;

    }



    public int getQuantityOrdered() {

        return quantityOrdered;

    }



    public void setQuantityOrdered(int quantityOrdered) {

        this.quantityOrdered = quantityOrdered;

    }



    public BigDecimal getPriceEach() {

        return priceEach;

    }



    public void setPriceEach(BigDecimal priceEach) {

        this.priceEach = priceEach;

    }



    public short getOrderLineNumber() {

        return orderLineNumber;

    }



    public void setOrderLineNumber(short orderLineNumber) {

        this.orderLineNumber = orderLineNumber;

    }

}