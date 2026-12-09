package com.cbm.classic_business_model_BE.orders.entity;



import jakarta.persistence.*;

import java.time.LocalDate;



@Entity

@Table(name = "orders")

public class Orders {



    @Id//primary key

    @Column(name = "orderNumber", nullable = false)//unique identifier for each order

    private int orderNumber;



    @Column(name = "orderDate", nullable = false)//date of the order

    private LocalDate orderDate;



    @Column(name = "requiredDate", nullable = false)//date by which the order is required to be delivered

    private LocalDate requiredDate;



    @Column(name = "shippedDate")//date when the order was shipped

    private LocalDate shippedDate;



    @Column(name = "status", nullable = false, length = 15)//status of the order (e.g., "Shipped", "Cancelled", etc.)

    private String status;



    @Column(name = "comments", columnDefinition = "TEXT")//additional comments or notes about the order

    private String comments;



    @Column(name = "customerNumber", nullable = false)//foreign key referencing the customer who placed the order

    private int customerNumber;



// Default Constructor

    public Orders() {

    }



// Getters and Setters



    public int getOrderNumber() {

        return orderNumber;

    }



    public void setOrderNumber(int orderNumber) {

        this.orderNumber = orderNumber;

    }



    public LocalDate getOrderDate() {

        return orderDate;

    }



    public void setOrderDate(LocalDate orderDate) {

        this.orderDate = orderDate;

    }



    public LocalDate getRequiredDate() {

        return requiredDate;

    }



    public void setRequiredDate(LocalDate requiredDate) {

        this.requiredDate = requiredDate;

    }



    public LocalDate getShippedDate() {

        return shippedDate;

    }



    public void setShippedDate(LocalDate shippedDate) {

        this.shippedDate = shippedDate;

    }



    public String getStatus() {

        return status;

    }



    public void setStatus(String status) {

        this.status = status;

    }



    public String getComments() {

        return comments;

    }



    public void setComments(String comments) {

        this.comments = comments;

    }



    public int getCustomerNumber() {

        return customerNumber;

    }



    public void setCustomerNumber(int customerNumber) {

        this.customerNumber = customerNumber;

    }
    @Transient
    private String customerName;

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

}