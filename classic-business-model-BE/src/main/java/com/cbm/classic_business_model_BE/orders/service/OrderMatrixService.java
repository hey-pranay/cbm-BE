package com.cbm.classic_business_model_BE.orders.service;

import com.cbm.classic_business_model_BE.orders.dto.OrderMatrixRow;
import com.cbm.classic_business_model_BE.orders.repository.OrderMatrixRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class OrderMatrixService {

    private final OrderMatrixRepository orderMatrixRepository;

    public OrderMatrixService(OrderMatrixRepository orderMatrixRepository) {
        this.orderMatrixRepository = orderMatrixRepository;
    }

    public List<OrderMatrixRow> getMatrixByOrderNumber(int orderNumber) {
        if (orderNumber <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "orderNumber must be positive");
        }
        return orderMatrixRepository.findRowsByOrderNumber(orderNumber);
    }

    public List<OrderMatrixRow> getMatrixByProductCode(String productCode) {
        if (productCode == null || productCode.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "productCode must not be blank");
        }
        return orderMatrixRepository.findRowsByProductCode(productCode.trim());
    }
}