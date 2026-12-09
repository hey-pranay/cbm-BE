package com.cbm.classic_business_model_BE.customer.controller;

import com.cbm.classic_business_model_BE.customer.entity.Customer;
import com.cbm.classic_business_model_BE.customer.dto.SalesRepresentativeDto;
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



    @GetMapping
    public Page<Customer> getAllCustomers(
            @RequestParam(name = "page", defaultValue = "0")
            int page) {

        return customerService.getAllCustomers(page);
    }



    @GetMapping("/representatives")
    public List<SalesRepresentativeDto> getSalesRepresentatives() {
        return customerService.getSalesRepresentatives();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Customer> getCustomerById(
            @PathVariable("id") Integer id) {

        return customerService.getCustomerById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.notFound().build());
    }



    @GetMapping("/search")
    public List<Customer> searchCustomers(
            @RequestParam("name") String name) {

        return customerService.searchCustomers(name);
    }



    @GetMapping("/country/{country}")
    public List<Customer> getCustomersByCountry(
            @PathVariable("country") String country) {

        return customerService.getCustomersByCountry(country);
    }



    @GetMapping("/city/{city}")
    public List<Customer> getCustomersByCity(
            @PathVariable("city") String city) {

        return customerService.getCustomersByCity(city);
    }



    @PostMapping
    public ResponseEntity<Customer> createCustomer(
            @RequestBody Customer customer) {

        Customer savedCustomer =
                customerService.createCustomer(customer);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedCustomer);
    }


    @PutMapping("/{id}")
    public ResponseEntity<Customer> updateCustomer(
            @PathVariable("id") Integer id,
            @RequestBody Customer customer) {

        Customer updatedCustomer =
                customerService.updateCustomer(id, customer);

        return ResponseEntity.ok(updatedCustomer);
    }

}
