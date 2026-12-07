package com.cbm.classic_business_model_BE.product.service;

import com.cbm.classic_business_model_BE.product.dto.ProductDTO;
import com.cbm.classic_business_model_BE.product.entity.Product;
import com.cbm.classic_business_model_BE.product.repository.ProductRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;

    private static final int PAGE_SIZE = 10;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // PAGE 1: PRODUCT LIST WITH PAGINATION

    public Page<ProductDTO> getAllProducts(
            int page,
            String search,
            String category
    ) {

        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page number cannot be negative"
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                PAGE_SIZE,
                Sort.by("productCode").ascending()
        );

        String keyword = search == null ? "" : search.trim();

        String productLine = category == null
                ? "" : category.trim();

        boolean hasSearch = !keyword.isEmpty();

        boolean hasCategory = !productLine.isEmpty()
                && !productLine.equalsIgnoreCase("All");

        Page<Product> products;

        if (hasSearch && hasCategory) {

            products = productRepository
                    .findByProductLineIgnoreCaseAndProductNameContainingIgnoreCaseOrProductLineIgnoreCaseAndProductCodeContainingIgnoreCase(
                            productLine,
                            keyword,
                            productLine,
                            keyword,
                            pageable
                    );

        } else if (hasSearch) {

            products = productRepository
                    .findByProductNameContainingIgnoreCaseOrProductCodeContainingIgnoreCase(
                            keyword,
                            keyword,
                            pageable
                    );

        } else if (hasCategory) {

            products = productRepository
                    .findByProductLineIgnoreCase(
                            productLine,
                            pageable
                    );

        } else {

            products = productRepository.findAll(pageable);
        }

        return products.map(this::convertToDTO);
    }


    // PAGE 3: GET PRODUCT DETAILS

    public ProductDTO getProductByCode(String productCode) {

        Product product = findProduct(productCode);

        return convertToDTO(product);
    }


    // PAGE 2: ADD NEW PRODUCT

    @Transactional
    public ProductDTO addProduct(ProductDTO dto) {

        validateProduct(dto);

        validateText(dto.productCode(), "Product code", 15);

        if (productRepository.existsById(dto.productCode())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Product code already exists"
            );
        }

        Product product = new Product();

        product.setProductCode(dto.productCode());

        setProductData(product, dto);

        // Required by the existing database.
        product.setQuantityInStock((short) 0);

        return saveProduct(product);
    }


    // PAGE 2: UPDATE EXISTING PRODUCT

    @Transactional
    public ProductDTO updateProduct(
            String productCode,
            ProductDTO dto
    ) {

        Product product = findProduct(productCode);

        validateProduct(dto);

        if (dto.productCode() != null
                && !productCode.equals(dto.productCode())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Product code cannot be changed"
            );
        }

        setProductData(product, dto);

        // Existing quantityInStock remains unchanged.

        return saveProduct(product);
    }


    // FIND PRODUCT

    private Product findProduct(String productCode) {

        return productRepository.findById(productCode)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Product not found: " + productCode
                        )
                );
    }


    // SAVE PRODUCT

    private ProductDTO saveProduct(Product product) {

        try {

            Product savedProduct =
                    productRepository.saveAndFlush(product);

            return convertToDTO(savedProduct);

        } catch (DataIntegrityViolationException exception) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Product could not be saved. Check product code and category."
            );
        }
    }


    // DTO TO ENTITY

    private void setProductData(
            Product product,
            ProductDTO dto
    ) {

        product.setProductName(dto.productName());

        product.setProductLine(dto.productLine());

        product.setProductScale(dto.productScale());

        product.setProductVendor(dto.productVendor());

        product.setProductDescription(
                dto.productDescription()
        );

        product.setBuyPrice(dto.buyPrice());

        product.setMsrp(dto.msrp());
    }


    // ENTITY TO DTO

    private ProductDTO convertToDTO(Product product) {

        return new ProductDTO(

                product.getProductCode(),

                product.getProductName(),

                product.getProductLine(),

                product.getProductScale(),

                product.getProductVendor(),

                product.getProductDescription(),

                product.getBuyPrice(),

                product.getMsrp()
        );
    }


    // VALIDATION WITHOUT EXTRA DEPENDENCY

    private void validateProduct(ProductDTO dto) {

        if (dto == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Product data is required"
            );
        }

        validateText(dto.productName(), "Product name", 70);

        validateText(dto.productLine(), "Category", 50);

        validateText(dto.productScale(), "Product scale", 10);

        validateText(dto.productVendor(), "Product vendor", 50);

        if (dto.productDescription() == null
                || dto.productDescription().isBlank()
                || dto.productDescription().length() > 65535) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Enter a valid product description"
            );
        }

        validatePrice(dto.buyPrice(), "Buy price");

        validatePrice(dto.msrp(), "MSRP");
    }


    private void validateText(
            String value,
            String field,
            int maxLength
    ) {

        if (value == null
                || value.isBlank()
                || value.length() > maxLength) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    field + " is required and must not exceed "
                            + maxLength + " characters"
            );
        }
    }


    private void validatePrice(
            BigDecimal price,
            String field
    ) {

        if (price == null
                || price.signum() < 0
                || price.scale() > 2
                || price.compareTo(
                new BigDecimal("99999999.99")
        ) > 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid " + field
            );
        }
    }
}