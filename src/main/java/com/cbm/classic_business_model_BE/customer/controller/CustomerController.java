package com.cbm.classic_business_model_BE.customer.controller;

import com.cbm.classic_business_model_BE.customer.entity.Customer;
import com.cbm.classic_business_model_BE.customer.service.CustomerService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    // Get all customers
    // Get customers with pagination
    @GetMapping
    public Page<Customer> getAllCustomers(
            @RequestParam(name = "page", defaultValue = "0") int page) {

        return customerService.getAllCustomers(page);
    }


}