package com.cbm.classic_business_model_BE.productlines.repository;

import com.cbm.classic_business_model_BE.productlines.entity.Productline;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductlineRepository extends JpaRepository<Productline, String> {
}