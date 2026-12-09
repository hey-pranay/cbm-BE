package com.cbm.classic_business_model_BE.customer.controller;

import com.cbm.classic_business_model_BE.customer.entity.Payment;
import com.cbm.classic_business_model_BE.customer.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping("/{id}/payments")
    public ResponseEntity<List<Payment>> getCustomerPayments(
            @PathVariable("id") Integer id) {

        List<Payment> payments =
                paymentService.getCustomerPayments(id);

        return ResponseEntity.ok(payments);
    }
}