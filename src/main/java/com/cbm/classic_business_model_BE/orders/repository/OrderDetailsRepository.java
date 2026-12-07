package com.cbm.classic_business_model_BE.orders.repository;

import com.cbm.classic_business_model_BE.orders.entity.OrderDetails;
import com.cbm.classic_business_model_BE.orders.entity.OrderDetailsId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderDetailsRepository extends JpaRepository<OrderDetails, OrderDetailsId> {

    List<OrderDetails> findByIdOrderNumber(int orderNumber);

    List<OrderDetails> findByIdProductCode(String productCode);

    List<OrderDetails> findByIdOrderNumberOrderByOrderLineNumberAsc(int orderNumber);

    @Query("""
            SELECT od FROM OrderDetails od
            WHERE (:orderNumber IS NOT NULL AND od.id.orderNumber = :orderNumber)
               OR (:productCode IS NOT NULL AND LOWER(od.id.productCode) LIKE LOWER(CONCAT('%', :productCode, '%')))
               OR (:query IS NOT NULL AND (
                       LOWER(od.id.productCode) LIKE LOWER(CONCAT('%', :query, '%'))
                    OR CAST(od.id.orderNumber AS string) LIKE CONCAT('%', :query, '%')
                    OR CAST(od.quantityOrdered AS string) LIKE CONCAT('%', :query, '%')
                    OR CAST(od.priceEach AS string) LIKE CONCAT('%', :query, '%')
                    OR CAST(od.orderLineNumber AS string) LIKE CONCAT('%', :query, '%')
               ))
            ORDER BY od.id.orderNumber ASC, od.orderLineNumber ASC
            """)
    List<OrderDetails> searchOrderDetails(
            @Param("query") String query,
            @Param("orderNumber") Integer orderNumber,
            @Param("productCode") String productCode
    );
}