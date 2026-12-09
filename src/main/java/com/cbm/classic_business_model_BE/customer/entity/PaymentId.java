package com.cbm.classic_business_model_BE.customer.entity;

import java.io.Serializable;
import java.util.Objects;

public class PaymentId implements Serializable {

    private Integer customerNumber;
    private String checkNumber;


    public PaymentId() {
    }


    public PaymentId(Integer customerNumber, String checkNumber) {
        this.customerNumber = customerNumber;
        this.checkNumber = checkNumber;
    }

    public Integer getCustomerNumber() {
        return customerNumber;
    }

    public void setCustomerNumber(Integer customerNumber) {
        this.customerNumber = customerNumber;
    }

    public String getCheckNumber() {
        return checkNumber;
    }

    public void setCheckNumber(String checkNumber) {
        this.checkNumber = checkNumber;
    }

    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (!(obj instanceof PaymentId)) {
            return false;
        }

        PaymentId paymentId = (PaymentId) obj;

        return Objects.equals(customerNumber, paymentId.customerNumber)
                && Objects.equals(checkNumber, paymentId.checkNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(customerNumber, checkNumber);
    }
}