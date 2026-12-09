package com.cbm.classic_business_model_BE.customer.repository;

import com.cbm.classic_business_model_BE.customer.entity.Payment;
import com.cbm.classic_business_model_BE.customer.entity.PaymentId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentRepository
        extends JpaRepository<Payment, PaymentId> {

    List<Payment> findByCustomerNumberOrderByPaymentDateDesc(
            Integer customerNumber);
}