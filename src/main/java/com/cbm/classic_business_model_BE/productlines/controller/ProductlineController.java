package com.cbm.classic_business_model_BE.productlines.controller;

import com.cbm.classic_business_model_BE.productlines.dto.ProductLineDTO;
import com.cbm.classic_business_model_BE.productlines.service.ProductlineService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/product-lines")
public class ProductlineController {

    private final ProductlineService productlineService;

    public ProductlineController(ProductlineService productlineService){
        this.productlineService = productlineService;
    }

    @GetMapping
    public List<ProductLineDTO> getAllProductlines(){
        return productlineService.getAllProductlines();
    }


}