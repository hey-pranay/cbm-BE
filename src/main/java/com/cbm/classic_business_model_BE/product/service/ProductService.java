package com.cbm.classic_business_model_BE.product.service;

import com.cbm.classic_business_model_BE.product.entity.Product;
import com.cbm.classic_business_model_BE.product.dto.ProductDTO;
import com.cbm.classic_business_model_BE.product.repository.ProductRepository;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<ProductDTO> getAllProducts() {

        List<Product> products =
                productRepository.findAllByOrderByProductCodeAsc();

        List<ProductDTO> productList = new ArrayList<>();

        for (Product product : products) {

            ProductDTO dto = new ProductDTO(
                    product.getProductCode(),
                    product.getProductName(),
                    product.getProductLine(),
                    product.getBuyPrice()
            );

            productList.add(dto);
        }

        return productList;
    }
}