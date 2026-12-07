package com.cbm.classic_business_model_BE.orders.repository;

import com.cbm.classic_business_model_BE.orders.dto.OrderMatrixRow;
import com.cbm.classic_business_model_BE.orders.entity.OrderDetails;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderMatrixRepository extends JpaRepository<OrderDetails, Object> {

    @Query("""
            SELECT new com.cbm.classic_business_model_BE.orders.dto.OrderMatrixRow(
                o.orderNumber,
                od.id.productCode,
                od.orderLineNumber,
                od.quantityOrdered,
                od.priceEach,
                (od.priceEach * od.quantityOrdered),
                o.orderDate,
                o.requiredDate,
                o.shippedDate,
                o.status,
                o.comments,
                o.customerNumber
            )
            FROM OrderDetails od
            JOIN Orders o ON od.id.orderNumber = o.orderNumber
            WHERE o.orderNumber = :orderNumber
            """)
    Page<OrderMatrixRow> findRowsByOrderNumber(@Param("orderNumber") int orderNumber, Pageable pageable);

    @Query("""
            SELECT new com.cbm.classic_business_model_BE.orders.dto.OrderMatrixRow(
                o.orderNumber,
                od.id.productCode,
                od.orderLineNumber,
                od.quantityOrdered,
                od.priceEach,
                (od.priceEach * od.quantityOrdered),
                o.orderDate,
                o.requiredDate,
                o.shippedDate,
                o.status,
                o.comments,
                o.customerNumber
            )
            FROM OrderDetails od
            JOIN Orders o ON od.id.orderNumber = o.orderNumber
            WHERE o.orderNumber = :orderNumber
               OR od.id.productCode IN (
                   SELECT DISTINCT sub.id.productCode
                   FROM OrderDetails sub
                   WHERE sub.id.orderNumber = :orderNumber
               )
            """)
    Page<OrderMatrixRow> findMatrixRowsByOrderNumber(@Param("orderNumber") int orderNumber, Pageable pageable);

    @Query("""
            SELECT new com.cbm.classic_business_model_BE.orders.dto.OrderMatrixRow(
                o.orderNumber,
                od.id.productCode,
                od.orderLineNumber,
                od.quantityOrdered,
                od.priceEach,
                (od.priceEach * od.quantityOrdered),
                o.orderDate,
                o.requiredDate,
                o.shippedDate,
                o.status,
                o.comments,
                o.customerNumber
            )
            FROM OrderDetails od
            JOIN Orders o ON od.id.orderNumber = o.orderNumber
            WHERE od.id.productCode = :productCode
            """)
    Page<OrderMatrixRow> findRowsByProductCode(@Param("productCode") String productCode, Pageable pageable);

    @Query("""
            SELECT new com.cbm.classic_business_model_BE.orders.dto.OrderMatrixRow(
                o.orderNumber,
                od.id.productCode,
                od.orderLineNumber,
                od.quantityOrdered,
                od.priceEach,
                (od.priceEach * od.quantityOrdered),
                o.orderDate,
                o.requiredDate,
                o.shippedDate,
                o.status,
                o.comments,
                o.customerNumber
            )
            FROM OrderDetails od
            JOIN Orders o ON od.id.orderNumber = o.orderNumber
            WHERE od.id.productCode = :productCode
               OR o.orderNumber IN (
                   SELECT DISTINCT sub.id.orderNumber
                   FROM OrderDetails sub
                   WHERE sub.id.productCode = :productCode
               )
            """)
    Page<OrderMatrixRow> findMatrixRowsByProductCode(@Param("productCode") String productCode, Pageable pageable);
}