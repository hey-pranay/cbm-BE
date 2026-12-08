package com.cbm.classic_business_model_BE.customer.service;

import com.cbm.classic_business_model_BE.customer.entity.Payment;
import com.cbm.classic_business_model_BE.customer.repository.CustomerRepository;
import com.cbm.classic_business_model_BE.customer.repository.PaymentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    private final CustomerRepository customerRepository;

    public PaymentService(
            PaymentRepository paymentRepository,
            CustomerRepository customerRepository) {

        this.paymentRepository = paymentRepository;
        this.customerRepository = customerRepository;
    }

    // Retrieve payment history of a specific customer
    public List<Payment> getCustomerPayments(Integer customerNumber) {

        // Validate customer number
        if (customerNumber == null || customerNumber <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Customer number must be positive");
        }

        // Check whether the customer exists
        if (!customerRepository.existsById(customerNumber)) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Customer not found with ID: " + customerNumber);
        }

        // Retrieve associated payments
        return paymentRepository
                .findByCustomerNumberOrderByPaymentDateDesc(
                        customerNumber);
    }
}