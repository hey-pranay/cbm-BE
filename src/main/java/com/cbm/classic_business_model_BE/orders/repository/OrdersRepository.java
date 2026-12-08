package com.cbm.classic_business_model_BE.orders.repository;

import com.cbm.classic_business_model_BE.orders.entity.Orders;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrdersRepository extends JpaRepository<Orders, Integer> {

    @Query("""
            SELECT o FROM Orders o
            WHERE (:orderNumber IS NOT NULL AND o.orderNumber = :orderNumber)
               OR (:customerNumber IS NOT NULL AND o.customerNumber = :customerNumber)
               OR (:status IS NOT NULL AND LOWER(o.status) LIKE LOWER(CONCAT('%', :status, '%')))
               OR (:query IS NOT NULL AND (
                       LOWER(o.status) LIKE LOWER(CONCAT('%', :query, '%'))
                    OR LOWER(COALESCE(o.comments, '')) LIKE LOWER(CONCAT('%', :query, '%'))
                    OR CAST(o.orderNumber AS string) LIKE CONCAT('%', :query, '%')
                    OR CAST(o.customerNumber AS string) LIKE CONCAT('%', :query, '%')
               ))
            ORDER BY o.orderNumber ASC
            """)
    List<Orders> searchOrders(
            @Param("query") String query,
            @Param("orderNumber") Integer orderNumber,
            @Param("customerNumber") Integer customerNumber,
            @Param("status") String status
    );
}