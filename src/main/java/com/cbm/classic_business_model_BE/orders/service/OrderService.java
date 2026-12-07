package com.cbm.classic_business_model_BE.orders.service;

import com.cbm.classic_business_model_BE.orders.entity.Orders;
import com.cbm.classic_business_model_BE.orders.repository.OrdersRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService {
    private final OrdersRepository ordersRepository;

    public OrderService(OrdersRepository ordersRepository) {
        this.ordersRepository = ordersRepository;
    }

    public List<Orders> getAllOrders() {
        return ordersRepository.findAll();
    }
}
