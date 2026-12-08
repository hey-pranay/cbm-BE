package com.cbm.classic_business_model_BE.productlines.repository;

import com.cbm.classic_business_model_BE.product.entity.Product;
import com.cbm.classic_business_model_BE.productlines.entity.Productline;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductlineRepository extends JpaRepository<Productline, String> {

    List<Productline> findByProductLineContainingIgnoreCase(String keyword);

}