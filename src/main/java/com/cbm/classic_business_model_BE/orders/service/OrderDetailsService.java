package com.cbm.classic_business_model_BE.orders.service;

import com.cbm.classic_business_model_BE.orders.entity.OrderDetails;
import com.cbm.classic_business_model_BE.orders.entity.OrderDetailsId;
import com.cbm.classic_business_model_BE.orders.repository.OrderDetailsRepository;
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
public class OrderDetailsService {

    private final OrderDetailsRepository orderDetailsRepository;

    public OrderDetailsService(OrderDetailsRepository orderDetailsRepository) {
        this.orderDetailsRepository = orderDetailsRepository;
    }

    public Page<OrderDetails> getAllOrderDetails(int page, int size) {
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
                Sort.by("id.orderNumber").ascending()
                        .and(Sort.by("id.productCode").ascending())
        );

        return orderDetailsRepository.findAll(pageable);
    }

    public Optional<OrderDetails> getOrderDetailById(int orderNumber, String productCode) {
        OrderDetailsId id = new OrderDetailsId(orderNumber, productCode);
        return orderDetailsRepository.findById(id);
    }

    public List<OrderDetails> getOrderDetailsByOrderNumber(int orderNumber) {
        return orderDetailsRepository.findByIdOrderNumberOrderByOrderLineNumberAsc(orderNumber);
    }

    public List<OrderDetails> getOrderDetailsByProductCode(String productCode) {
        return orderDetailsRepository.findByIdProductCode(productCode);
    }

    public OrderDetails createOrderDetail(OrderDetails orderDetails) {
        return orderDetailsRepository.save(orderDetails);
    }

    public Optional<OrderDetails> updateOrderDetail(int orderNumber, String productCode, OrderDetails updatedDetails) {
        OrderDetailsId id = new OrderDetailsId(orderNumber, productCode);
        return orderDetailsRepository.findById(id).map(existing -> {
            existing.setQuantityOrdered(updatedDetails.getQuantityOrdered());
            existing.setPriceEach(updatedDetails.getPriceEach());
            existing.setOrderLineNumber(updatedDetails.getOrderLineNumber());
            return orderDetailsRepository.save(existing);
        });
    }

    public List<OrderDetails> searchOrderDetails(String query, Integer orderNumber, String productCode) {
        String normalizedQuery = (query != null && !query.isBlank()) ? query.trim() : null;
        String normalizedProductCode = (productCode != null && !productCode.isBlank()) ? productCode.trim() : null;

        if (normalizedQuery == null && orderNumber == null && normalizedProductCode == null) {
            return orderDetailsRepository.findAll(
                    Sort.by("id.orderNumber").ascending()
                            .and(Sort.by("orderLineNumber").ascending())
            );
        }

        return orderDetailsRepository.searchOrderDetails(normalizedQuery, orderNumber, normalizedProductCode);
    }
}