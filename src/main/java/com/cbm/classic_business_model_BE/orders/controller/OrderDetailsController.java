package com.cbm.classic_business_model_BE.orders.controller;

import com.cbm.classic_business_model_BE.orders.entity.OrderDetails;
import com.cbm.classic_business_model_BE.orders.service.OrderDetailsService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/order-details")
public class OrderDetailsController {

    private final OrderDetailsService orderDetailsService;

    public OrderDetailsController(OrderDetailsService orderDetailsService) {
        this.orderDetailsService = orderDetailsService;
    }

    // GET order details with pagination
    @GetMapping
    public Page<OrderDetails> getAllOrderDetails(
            @RequestParam(name = "page", defaultValue = "0") int page) {
        return orderDetailsService.getAllOrderDetails(page);
    }

    // GET search all matching order details
    @GetMapping("/search")
    public ResponseEntity<List<OrderDetails>> searchOrderDetails(
            @RequestParam(name = "q", required = false) String query,
            @RequestParam(name = "orderNumber", required = false) Integer orderNumber,
            @RequestParam(name = "productCode", required = false) String productCode) {
        return ResponseEntity.ok(orderDetailsService.searchOrderDetails(query, orderNumber, productCode));
    }

    // GET a specific line item by composite key (orderNumber + productCode)
    @GetMapping("/{orderNumber}/{productCode}")
    public ResponseEntity<OrderDetails> getOrderDetailById(
            @PathVariable int orderNumber,
            @PathVariable String productCode) {
        return orderDetailsService.getOrderDetailById(orderNumber, productCode)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET all line items for a specific order (sorted by line number)
    @GetMapping("/order/{orderNumber}")
    public ResponseEntity<List<OrderDetails>> getByOrderNumber(@PathVariable int orderNumber) {
        return ResponseEntity.ok(orderDetailsService.getOrderDetailsByOrderNumber(orderNumber));
    }

    // GET all order entries for a specific product
    @GetMapping("/product/{productCode}")
    public ResponseEntity<List<OrderDetails>> getByProductCode(@PathVariable String productCode) {
        return ResponseEntity.ok(orderDetailsService.getOrderDetailsByProductCode(productCode));
    }

    // POST create a new order detail
    @PostMapping
    public ResponseEntity<OrderDetails> createOrderDetail(@RequestBody OrderDetails orderDetails) {
        OrderDetails created = orderDetailsService.createOrderDetail(orderDetails);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // PUT update an existing order detail
    @PutMapping("/{orderNumber}/{productCode}")
    public ResponseEntity<OrderDetails> updateOrderDetail(
            @PathVariable int orderNumber,
            @PathVariable String productCode,
            @RequestBody OrderDetails updatedDetails) {
        return orderDetailsService.updateOrderDetail(orderNumber, productCode, updatedDetails)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}