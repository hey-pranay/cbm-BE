package com.cbm.classic_business_model_BE.orders.controller;

import com.cbm.classic_business_model_BE.orders.entity.Orders;
import com.cbm.classic_business_model_BE.orders.service.OrderService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrdersController {

    private final OrderService orderService;

    public OrdersController(OrderService orderService) {
        this.orderService = orderService;
    }

    // GET orders with pagination
    @GetMapping
    public ResponseEntity<Page<Orders>> getAllOrders(
            @RequestParam(name = "page", defaultValue = "0") int page) {
        Page<Orders> orders = orderService.getAllOrders(page);
        return ResponseEntity.ok(orders);
    }

    // GET single order by orderNumber
    @GetMapping("/{orderNumber}")
    public ResponseEntity<Orders> getOrderById(@PathVariable int orderNumber) {
        return orderService.getOrderById(orderNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET search all matching orders
    @GetMapping("/search")
    public ResponseEntity<List<Orders>> searchOrders(
            @RequestParam(name = "q", required = false) String query,
            @RequestParam(name = "orderNumber", required = false) Integer orderNumber,
            @RequestParam(name = "customerNumber", required = false) Integer customerNumber,
            @RequestParam(name = "status", required = false) String status) {
        return ResponseEntity.ok(orderService.searchOrders(query, orderNumber, customerNumber, status));
    }

    // POST create a new order
    @PostMapping
    public ResponseEntity<Orders> createOrder(@RequestBody Orders order) {
        Orders created = orderService.createOrder(order);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // PUT update an existing order
    @PutMapping("/{orderNumber}")
    public ResponseEntity<Orders> updateOrder(
            @PathVariable int orderNumber,
            @RequestBody Orders updatedOrder) {
        return orderService.updateOrder(orderNumber, updatedOrder)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}