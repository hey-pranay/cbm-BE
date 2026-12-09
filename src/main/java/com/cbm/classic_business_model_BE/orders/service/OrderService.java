package com.cbm.classic_business_model_BE.orders.service;

import com.cbm.classic_business_model_BE.orders.entity.Orders;
import com.cbm.classic_business_model_BE.orders.repository.CustomerLookupRepository;
import com.cbm.classic_business_model_BE.orders.repository.OrdersRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrdersRepository ordersRepository;
    private final CustomerLookupRepository customerLookupRepository;

    public OrderService(
            OrdersRepository ordersRepository,
            CustomerLookupRepository customerLookupRepository
    ) {
        this.ordersRepository = ordersRepository;
        this.customerLookupRepository = customerLookupRepository;
    }

    public List<Orders> getAllOrders() {
        List<Orders> orders = ordersRepository.findAll();
        enrichCustomerNames(orders);
        return orders;
    }

    public Page<Orders> getAllOrders(int page, int size) {
        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page number cannot be negative"
            );
        }
        int safeSize = (size <= 0) ? 10 : Math.min(size, 200);

        Pageable pageable = PageRequest.of(
                page,
                safeSize,
                Sort.by("orderNumber").ascending()
        );

        Page<Orders> ordersPage = ordersRepository.findAll(pageable);
        enrichCustomerNames(ordersPage.getContent());
        return ordersPage;
    }

    public Optional<Orders> getOrderById(int orderNumber) {
        Optional<Orders> orderOpt = ordersRepository.findById(orderNumber);
        orderOpt.ifPresent(this::enrichCustomerName);
        return orderOpt;
    }

    public Orders createOrder(Orders order) {
        Orders saved = ordersRepository.save(order);
        enrichCustomerName(saved);
        return saved;
    }

    public Optional<Orders> updateOrder(int orderNumber, Orders updatedOrder) {
        return ordersRepository.findById(orderNumber).map(existing -> {
            existing.setOrderDate(updatedOrder.getOrderDate());
            existing.setRequiredDate(updatedOrder.getRequiredDate());
            existing.setShippedDate(updatedOrder.getShippedDate());
            existing.setStatus(updatedOrder.getStatus());
            existing.setComments(updatedOrder.getComments());
            existing.setCustomerNumber(updatedOrder.getCustomerNumber());
            Orders saved = ordersRepository.save(existing);
            enrichCustomerName(saved);
            return saved;
        });
    }

    public List<Orders> searchOrders(String query, Integer orderNumber, Integer customerNumber, String status) {
        String normalizedQuery = (query != null && !query.isBlank()) ? query.trim() : null;
        String normalizedStatus = (status != null && !status.isBlank()) ? status.trim() : null;

        List<Orders> results;
        if (normalizedQuery == null && orderNumber == null && customerNumber == null && normalizedStatus == null) {
            results = ordersRepository.findAll(Sort.by("orderNumber").ascending());
        } else {
            results = ordersRepository.searchOrders(normalizedQuery, orderNumber, customerNumber, normalizedStatus);
        }

        enrichCustomerNames(results);
        return results;
    }

    private void enrichCustomerName(Orders order) {
        if (order == null) return;
        enrichCustomerNames(List.of(order));
    }

    private void enrichCustomerNames(List<Orders> orders) {
        if (orders == null || orders.isEmpty()) return;

        Set<Integer> ids = orders.stream()
                .map(Orders::getCustomerNumber)
                .collect(Collectors.toSet());

        if (ids.isEmpty()) return;

        Map<Integer, String> namesMap = customerLookupRepository.findCustomerNamesByIds(ids).stream()
                .collect(Collectors.toMap(
                        CustomerLookupRepository.CustomerNumberName::getCustomerNumber,
                        c -> (c.getCustomerName() != null && !c.getCustomerName().isBlank()) ? c.getCustomerName() : "—",
                        (a, b) -> a
                ));

        for (Orders order : orders) {
            order.setCustomerName(namesMap.getOrDefault(order.getCustomerNumber(), "—"));
        }
    }
}