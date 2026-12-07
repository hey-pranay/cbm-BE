package com.cbm.classic_business_model_BE.orders.service;

import com.cbm.classic_business_model_BE.orders.dto.OrderMatrixRow;
import com.cbm.classic_business_model_BE.orders.repository.OrderMatrixRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderMatrixService {

    private final OrderMatrixRepository orderMatrixRepository;

    public OrderMatrixService(OrderMatrixRepository orderMatrixRepository) {
        this.orderMatrixRepository = orderMatrixRepository;
    }

    private void validatePage(int page) {
        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page number cannot be negative"
            );
        }
    }

    public Page<OrderMatrixRow> getMatrixByOrderNumber(int orderNumber, int page) {
        if (orderNumber <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "orderNumber must be positive");
        }
        validatePage(page);

        Pageable pageable = PageRequest.of(
                page,
                10,
                Sort.by("orderLineNumber").ascending()
        );

        return orderMatrixRepository.findRowsByOrderNumber(orderNumber, pageable);
    }

    public Page<OrderMatrixRow> getMatrixByProductCode(String productCode, int page) {
        if (productCode == null || productCode.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "productCode must not be blank");
        }
        validatePage(page);

        Pageable pageable = PageRequest.of(
                page,
                10,
                Sort.by("id.orderNumber").ascending()
                        .and(Sort.by("orderLineNumber").ascending())
        );

        return orderMatrixRepository.findRowsByProductCode(productCode.trim(), pageable);
    }
}