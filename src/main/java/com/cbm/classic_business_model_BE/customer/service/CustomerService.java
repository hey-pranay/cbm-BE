package com.cbm.classic_business_model_BE.customer.service;

import com.cbm.classic_business_model_BE.customer.entity.Customer;
import com.cbm.classic_business_model_BE.customer.repository.CustomerRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    // Get all customers
    // Retrieve customers with pagination
    public Page<Customer> getAllCustomers(int page) {

        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page number cannot be negative");
        }

        Pageable pageable = PageRequest.of(
                page,
                10,
                Sort.by("customerNumber").ascending()
        );

        return customerRepository.findAll(pageable);
    }


}