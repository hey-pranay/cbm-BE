package com.cbm.classic_business_model_BE.product.repository;

import com.cbm.classic_business_model_BE.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository
        extends JpaRepository<Product, String> {

    List<Product> findAllByOrderByProductCodeAsc();
}