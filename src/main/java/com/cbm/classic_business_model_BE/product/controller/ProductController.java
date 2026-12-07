package com.cbm.classic_business_model_BE.product.controller;

import com.cbm.classic_business_model_BE.product.dto.ProductDTO;
import com.cbm.classic_business_model_BE.product.service.ProductService;

import org.springframework.data.domain.Page;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }


    // PAGE 1: PRODUCT LIST

    @GetMapping
    public ResponseEntity<PagedModel<ProductDTO>> getAllProducts(

            @RequestParam(name = "page", defaultValue = "0")
            int page,

            @RequestParam(name = "search", defaultValue = "")
            String search,

            @RequestParam(name = "category", defaultValue = "")
            String category
    ) {

        Page<ProductDTO> products =
                productService.getAllProducts(
                        page,
                        search,
                        category
                );

        return ResponseEntity.ok(
                new PagedModel<>(products)
        );
    }


    // PAGE 3: PRODUCT DETAILS

    @GetMapping("/{productCode}")
    public ResponseEntity<ProductDTO> getProductByCode(

            @PathVariable("productCode")
            String productCode
    ) {

        return ResponseEntity.ok(
                productService.getProductByCode(productCode)
        );
    }


    // PAGE 2: ADD PRODUCT

    @PostMapping
    public ResponseEntity<ProductDTO> addProduct(

            @RequestBody ProductDTO productDTO
    ) {

        ProductDTO product =
                productService.addProduct(productDTO);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(product);
    }


    // PAGE 2: EDIT PRODUCT

    @PutMapping("/{productCode}")
    public ResponseEntity<ProductDTO> updateProduct(

            @PathVariable("productCode")
            String productCode,

            @RequestBody ProductDTO productDTO
    ) {

        return ResponseEntity.ok(
                productService.updateProduct(
                        productCode,
                        productDTO
                )
        );
    }
}