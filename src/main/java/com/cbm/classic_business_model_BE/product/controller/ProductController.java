package com.cbm.classic_business_model_BE.product.controller;

import com.cbm.classic_business_model_BE.product.dto.ProductDTO;
import com.cbm.classic_business_model_BE.product.service.ProductService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<ProductDTO> getAllProducts() {
        return productService.getAllProducts();
    }
}