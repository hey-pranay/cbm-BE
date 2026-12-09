package com.cbm.classic_business_model_BE.customer.repository;

import com.cbm.classic_business_model_BE.customer.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Integer> {
    List<Customer> findByCustomerNameContainingIgnoreCase(String customerName);
    List<Customer> findByCountryContainingIgnoreCase(String country);
    List<Customer> findByCityContainingIgnoreCase(String city);
    Optional<Customer> findFirstByOrderByCustomerNumberDesc();
}
