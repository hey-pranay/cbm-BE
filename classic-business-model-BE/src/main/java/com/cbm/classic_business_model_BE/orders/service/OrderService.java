package com.cbm.classic_business_model_BE.orders.service;

import com.cbm.classic_business_model_BE.orders.entity.Orders;
import com.cbm.classic_business_model_BE.orders.repository.OrdersRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class OrderService {

    private final OrdersRepository ordersRepository;

    public OrderService(OrdersRepository ordersRepository) {
        this.ordersRepository = ordersRepository;
    }

    public List<Orders> getAllOrders() {
        return ordersRepository.findAll();
    }

    public Page<Orders> getAllOrders(int page) {
        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page number cannot be negative"
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                10,
                Sort.by("orderNumber").ascending()
        );

        return ordersRepository.findAll(pageable);
    }

    public Optional<Orders> getOrderById(int orderNumber) {
        return ordersRepository.findById(orderNumber);
    }

    public Orders createOrder(Orders order) {
        return ordersRepository.save(order);
    }

    public Optional<Orders> updateOrder(int orderNumber, Orders updatedOrder) {
        return ordersRepository.findById(orderNumber).map(existing -> {
            existing.setOrderDate(updatedOrder.getOrderDate());
            existing.setRequiredDate(updatedOrder.getRequiredDate());
            existing.setShippedDate(updatedOrder.getShippedDate());
            existing.setStatus(updatedOrder.getStatus());
            existing.setComments(updatedOrder.getComments());
            existing.setCustomerNumber(updatedOrder.getCustomerNumber());
            return ordersRepository.save(existing);
        });
    }

    public List<Orders> searchOrders(String query, Integer orderNumber, Integer customerNumber, String status) {
        String normalizedQuery = (query != null && !query.isBlank()) ? query.trim() : null;
        String normalizedStatus = (status != null && !status.isBlank()) ? status.trim() : null;

        if (normalizedQuery == null && orderNumber == null && customerNumber == null && normalizedStatus == null) {
            return ordersRepository.findAll(Sort.by("orderNumber").ascending());
        }

        return ordersRepository.searchOrders(normalizedQuery, orderNumber, customerNumber, normalizedStatus);
    }
}