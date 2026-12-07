package com.cbm.classic_business_model_BE.orders.repository;

import com.cbm.classic_business_model_BE.orders.dto.OrderMatrixRow;
import com.cbm.classic_business_model_BE.orders.entity.OrderDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderMatrixRepository extends JpaRepository<OrderDetails, Object> {

    // Exact rows for a given orderNumber joined with Orders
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
            ORDER BY od.orderLineNumber ASC
            """)
    List<OrderMatrixRow> findRowsByOrderNumber(@Param("orderNumber") int orderNumber);

    // Rows for a given orderNumber PLUS any row whose productCode appears in :orderNumber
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
            ORDER BY o.orderNumber ASC, od.orderLineNumber ASC
            """)
    List<OrderMatrixRow> findMatrixRowsByOrderNumber(@Param("orderNumber") int orderNumber);

    // Exact rows for a given productCode joined with Orders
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
            ORDER BY o.orderNumber ASC, od.orderLineNumber ASC
            """)
    List<OrderMatrixRow> findRowsByProductCode(@Param("productCode") String productCode);

    // Rows for a given productCode PLUS all line items in orders that contain :productCode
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
            ORDER BY o.orderNumber ASC, od.orderLineNumber ASC
            """)
    List<OrderMatrixRow> findMatrixRowsByProductCode(@Param("productCode") String productCode);
}