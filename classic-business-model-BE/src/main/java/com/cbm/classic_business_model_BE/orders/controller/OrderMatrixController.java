package com.cbm.classic_business_model_BE.orders.controller;

import com.cbm.classic_business_model_BE.orders.dto.OrderMatrixRow;
import com.cbm.classic_business_model_BE.orders.service.OrderMatrixService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders-matrix")
public class OrderMatrixController {

    private final OrderMatrixService orderMatrixService;

    public OrderMatrixController(OrderMatrixService orderMatrixService) {
        this.orderMatrixService = orderMatrixService;
    }

    // Input one orderNumber -> get all orders x orderdetails rows for every productCode in that order
    @GetMapping("/by-order/{orderNumber}")
    public ResponseEntity<List<OrderMatrixRow>> getByOrderNumber(@PathVariable int orderNumber) {
        return ResponseEntity.ok(orderMatrixService.getMatrixByOrderNumber(orderNumber));
    }

    // Input one productCode -> get all orders x orderdetails rows for every orderNumber containing that product
    @GetMapping("/by-product/{productCode}")
    public ResponseEntity<List<OrderMatrixRow>> getByProductCode(@PathVariable String productCode) {
        return ResponseEntity.ok(orderMatrixService.getMatrixByProductCode(productCode));
    }
}