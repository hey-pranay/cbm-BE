package com.cbm.classic_business_model_BE.orders.controller;

import com.cbm.classic_business_model_BE.orders.dto.OrderMatrixRow;
import com.cbm.classic_business_model_BE.orders.service.OrderMatrixService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders-matrix")
public class OrderMatrixController {

    private final OrderMatrixService orderMatrixService;

    public OrderMatrixController(OrderMatrixService orderMatrixService) {
        this.orderMatrixService = orderMatrixService;
    }

    @GetMapping("/by-order/{orderNumber}")
    public ResponseEntity<Page<OrderMatrixRow>> getByOrderNumber(
            @PathVariable int orderNumber,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {
        return ResponseEntity.ok(orderMatrixService.getMatrixByOrderNumber(orderNumber, page, size));
    }

    @GetMapping("/by-product/{productCode}")
    public ResponseEntity<Page<OrderMatrixRow>> getByProductCode(
            @PathVariable String productCode,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {
        return ResponseEntity.ok(orderMatrixService.getMatrixByProductCode(productCode, page, size));
    }
}