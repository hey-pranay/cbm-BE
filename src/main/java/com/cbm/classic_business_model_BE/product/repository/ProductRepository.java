package com.cbm.classic_business_model_BE.product.repository;

import com.cbm.classic_business_model_BE.product.entity.Product;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository
        extends JpaRepository<Product, String> {

    Page<Product> findByProductNameContainingIgnoreCaseOrProductCodeContainingIgnoreCase(
            String productName,
            String productCode,
            Pageable pageable
    );

    Page<Product> findByProductLineIgnoreCase(
            String productLine,
            Pageable pageable
    );

    Page<Product> findByProductLineIgnoreCaseAndProductNameContainingIgnoreCaseOrProductLineIgnoreCaseAndProductCodeContainingIgnoreCase(
            String productLine1,
            String productName,
            String productLine2,
            String productCode,
            Pageable pageable
    );

    List<Product> findByProductLine(String productLine);
}