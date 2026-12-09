package com.cbm.classic_business_model_BE.orders.repository;

import com.cbm.classic_business_model_BE.orders.entity.OrderDetails;
import com.cbm.classic_business_model_BE.orders.entity.OrderDetailsId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface OrderMatrixRepository extends JpaRepository<OrderDetails, OrderDetailsId> {

    Page<OrderDetails> findByIdOrderNumber(int orderNumber, Pageable pageable);

    List<OrderDetails> findByIdOrderNumber(int orderNumber);

    Page<OrderDetails> findByIdProductCode(String productCode, Pageable pageable);

    List<OrderDetails> findByIdProductCode(String productCode);

    List<OrderDetails> findByIdProductCodeIn(Collection<String> productCodes);

    List<OrderDetails> findByIdOrderNumberIn(Collection<Integer> orderNumbers);
}