package com.cbm.classic_business_model_BE.orders.repository;

import com.cbm.classic_business_model_BE.orders.entity.Orders;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrdersRepository extends JpaRepository<Orders, Integer> {
}
