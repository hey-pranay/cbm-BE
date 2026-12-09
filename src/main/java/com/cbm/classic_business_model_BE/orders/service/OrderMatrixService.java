package com.cbm.classic_business_model_BE.orders.service;

import com.cbm.classic_business_model_BE.orders.dto.OrderMatrixRow;
import com.cbm.classic_business_model_BE.orders.entity.OrderDetails;
import com.cbm.classic_business_model_BE.orders.entity.Orders;
import com.cbm.classic_business_model_BE.orders.repository.OrderMatrixRepository;
import com.cbm.classic_business_model_BE.orders.repository.OrdersRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class OrderMatrixService {

    private final OrderMatrixRepository orderMatrixRepository;
    private final OrdersRepository ordersRepository;

    public OrderMatrixService(
            OrderMatrixRepository orderMatrixRepository,
            OrdersRepository ordersRepository
    ) {
        this.orderMatrixRepository = orderMatrixRepository;
        this.ordersRepository = ordersRepository;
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

        Page<OrderDetails> detailsPage = orderMatrixRepository.findByIdOrderNumber(orderNumber, pageable);
        return mapToRows(detailsPage, pageable);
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

        Page<OrderDetails> detailsPage = orderMatrixRepository.findByIdProductCode(productCode.trim(), pageable);
        return mapToRows(detailsPage, pageable);
    }

    private Page<OrderMatrixRow> mapToRows(Page<OrderDetails> detailsPage, Pageable pageable) {
        List<OrderDetails> content = detailsPage.getContent();
        if (content.isEmpty()) {
            return Page.empty(pageable);
        }

        Set<Integer> orderNumbers = content.stream()
                .map(d -> d.getId().getOrderNumber())
                .collect(Collectors.toSet());

        Map<Integer, Orders> ordersMap = ordersRepository.findAllById(orderNumbers).stream()
                .collect(Collectors.toMap(Orders::getOrderNumber, o -> o));

        List<OrderMatrixRow> rows = content.stream()
                .filter(d -> ordersMap.containsKey(d.getId().getOrderNumber()))
                .map(d -> {
                    Orders o = ordersMap.get(d.getId().getOrderNumber());
                    BigDecimal lineTotal = d.getPriceEach().multiply(BigDecimal.valueOf(d.getQuantityOrdered()));
                    return new OrderMatrixRow(
                            o.getOrderNumber(),
                            d.getId().getProductCode(),
                            d.getOrderLineNumber(),
                            d.getQuantityOrdered(),
                            d.getPriceEach(),
                            lineTotal,
                            o.getOrderDate(),
                            o.getRequiredDate(),
                            o.getShippedDate(),
                            o.getStatus(),
                            o.getComments(),
                            o.getCustomerNumber()
                    );
                })
                .toList();

        return new PageImpl<>(rows, pageable, detailsPage.getTotalElements());
    }
}