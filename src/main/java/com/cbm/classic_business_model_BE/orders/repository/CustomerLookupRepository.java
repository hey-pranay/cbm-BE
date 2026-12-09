package com.cbm.classic_business_model_BE.orders.repository;

import com.cbm.classic_business_model_BE.orders.entity.Orders;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface CustomerLookupRepository extends Repository<Orders, Integer> {

    interface CustomerNumberName {
        Integer getCustomerNumber();
        String getCustomerName();
    }

    @Query(
            value = "SELECT customerNumber AS customerNumber, customerName AS customerName FROM customers WHERE customerNumber IN (:ids)",
            nativeQuery = true
    )
    List<CustomerNumberName> findCustomerNamesByIds(@Param("ids") Collection<Integer> ids);
}