package com.cbm.classic_business_model_BE.productlines.controller;

import com.cbm.classic_business_model_BE.productlines.dto.ProductLineDTO;
import com.cbm.classic_business_model_BE.productlines.service.ProductlineService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/product-lines")
public class ProductlineController {

    private final ProductlineService productlineService;

    public ProductlineController(ProductlineService productlineService){
        this.productlineService = productlineService;
    }

    // Retrieves all product lines with optional sorting.
    @GetMapping
    public List<ProductLineDTO> getAllProductlines(
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String direction) {

        if (sortBy == null && direction == null) {
            return productlineService.getAllProductlines();
        }

        if (sortBy == null) {
            sortBy = "productLine";
        }

        if (direction == null) {
            direction = "asc";
        }

        return productlineService.getAllProductlinesSorted(sortBy, direction);
    }


    // Retrieves a product line by ID.
    @GetMapping("/{id}")
    public ProductLineDTO getProductlineById(@PathVariable("id") String productLine) {
        return productlineService.getProductlineById(productLine);
    }


    // Adds a new product line.
    @PostMapping
    public ProductLineDTO addProductline(@Valid @RequestBody ProductLineDTO dto) {
        return productlineService.addProductline(dto);
    }


    // Updates an existing product line.
    @PutMapping("/{id}")
    public ProductLineDTO updateProductline(
            @PathVariable("id") String productLine,
            @Valid @RequestBody ProductLineDTO dto) {

        return productlineService.updateProductline(productLine, dto);
    }

    // Searches product lines using a keyword.
    @GetMapping("/search")
    public List<ProductLineDTO> searchProductlines(
            @RequestParam("keyword") String keyword) {

        return productlineService.searchProductlines(keyword);
    }

}