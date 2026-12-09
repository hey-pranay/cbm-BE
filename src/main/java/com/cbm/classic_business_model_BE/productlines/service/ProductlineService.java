package com.cbm.classic_business_model_BE.productlines.service;

import com.cbm.classic_business_model_BE.product.entity.Product;
import com.cbm.classic_business_model_BE.product.repository.ProductRepository;
import com.cbm.classic_business_model_BE.productlines.dto.ProductLineDTO;
import com.cbm.classic_business_model_BE.productlines.dto.ProductLinePageResponse;
import com.cbm.classic_business_model_BE.productlines.dto.ProductLineStatisticsDTO;
import com.cbm.classic_business_model_BE.productlines.entity.Productline;
import com.cbm.classic_business_model_BE.productlines.repository.ProductlineRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class ProductlineService {

    private final ProductlineRepository productlineRepository;
    private final ProductRepository productRepository;

    public ProductlineService(
            ProductlineRepository productlineRepository,
            ProductRepository productRepository
    ) {
        this.productlineRepository = productlineRepository;
        this.productRepository = productRepository;
    }

    // Retrieves all product lines and converts them into DTOs.
    public List<ProductLineDTO> getAllProductlines() {

        List<Productline> productlines = productlineRepository.findAll();

        return productlines.stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Retrieves a product line using its ID.
    public ProductLineDTO getProductlineById(String productLine) {

        Productline productline = productlineRepository.findById(productLine)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product line not found"));

        return convertToDTO(productline);
    }

    // Adds a new product line.
    public ProductLineDTO addProductline(ProductLineDTO dto) {

        if (productlineRepository.existsById(dto.getProductLine())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Product line already exists");
        }

        Productline productline = new Productline();

        productline.setProductLine(dto.getProductLine());
        productline.setTextDescription(dto.getTextDescription());
        productline.setHtmlDescription(dto.getHtmlDescription());
        productline.setImage(dto.getImage());

        Productline savedProductline = productlineRepository.save(productline);

        return convertToDTO(savedProductline);
    }

    // Updates an existing product line.
    public ProductLineDTO updateProductline(String productLine, ProductLineDTO dto) {

        Productline existingProductline = productlineRepository.findById(productLine)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product line not found"));

        existingProductline.setTextDescription(dto.getTextDescription());
        existingProductline.setHtmlDescription(dto.getHtmlDescription());
        existingProductline.setImage(dto.getImage());

        Productline updatedProductline = productlineRepository.save(existingProductline);

        return convertToDTO(updatedProductline);
    }

    // Searches product lines by name and converts the results into DTOs.
    public List<ProductLineDTO> searchProductlines(String keyword) {

        List<Productline> productlines =
                productlineRepository.findByProductLineContainingIgnoreCase(keyword);

        if (productlines.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No product lines found matching: " + keyword
            );
        }

        return productlines.stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Retrieves product lines in the requested sorting order.
    public List<ProductLineDTO> getAllProductlinesSorted(String sortBy, String direction) {

        // Validate sorting field.
        if (!sortBy.equals("productLine")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sorting field: " + sortBy
            );
        }

        // Validate sorting direction.
        if (!direction.equalsIgnoreCase("asc")
                && !direction.equalsIgnoreCase("desc")) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sorting direction: " + direction
            );
        }

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(Direction.DESC, sortBy)
                : Sort.by(Direction.ASC, sortBy);

        List<Productline> productlines = productlineRepository.findAll(sort);

        return productlines.stream()
                .map(this::convertToDTO)
                .toList();
    }

    public ProductLinePageResponse getProductlinesPaginated(int page, int size) {

        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page number cannot be negative"
            );
        }

        if (size <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page size must be greater than zero"
            );
        }

        Pageable pageable = PageRequest.of(page, size);

        Page<Productline> productlinePage =
                productlineRepository.findAll(pageable);

        List<ProductLineDTO> content = productlinePage.getContent()
                .stream()
                .map(this::convertToDTO)
                .toList();

        return new ProductLinePageResponse(
                content,
                productlinePage.getNumber(),
                productlinePage.getSize(),
                productlinePage.getTotalElements(),
                productlinePage.getTotalPages(),
                productlinePage.isLast()
        );
    }


    public ProductLineStatisticsDTO getProductLineStatistics(String productLine) {

        // Verify that the product line exists.
        getProductlineById(productLine);

        List<Product> products =
                productRepository.findByProductLine(productLine);

        long totalProducts = products.size();

        if (totalProducts == 0) {
            return new ProductLineStatisticsDTO(
                    0,
                    0,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO
            );
        }

        long totalQuantityInStock = 0;
        BigDecimal totalPrice = BigDecimal.ZERO;
        BigDecimal highestPrice = null;
        BigDecimal lowestPrice = null;

        for (Product product : products) {

            totalQuantityInStock += product.getQuantityInStock();

            BigDecimal price = product.getMsrp();

            totalPrice = totalPrice.add(price);

            if (highestPrice == null || price.compareTo(highestPrice) > 0) {
                highestPrice = price;
            }

            if (lowestPrice == null || price.compareTo(lowestPrice) < 0) {
                lowestPrice = price;
            }
        }

        BigDecimal averagePrice = totalPrice.divide(
                BigDecimal.valueOf(totalProducts),
                2,
                RoundingMode.HALF_UP
        );

        return new ProductLineStatisticsDTO(
                totalProducts,
                totalQuantityInStock,
                averagePrice,
                highestPrice,
                lowestPrice
        );
    }


    public ProductLinePageResponse getProductlines(
            int page,
            int size,
            String sortBy,
            String direction,
            String keyword
    ) {

        // Validate page number.
        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page number cannot be negative"
            );
        }

        // Validate page size.
        if (size != 5 && size != 10 && size != 20 && size != 50) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page size must be 5, 10, 20 or 50"
            );
        }

        // Validate sorting field.
        if (!"productLine".equals(sortBy)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sorting field: " + sortBy
            );
        }

        // Validate sorting direction.
        if (!"asc".equalsIgnoreCase(direction)
                && !"desc".equalsIgnoreCase(direction)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sorting direction: " + direction
            );
        }

        // Create sorting configuration.
        Sort sort;

        if ("desc".equalsIgnoreCase(direction)) {
            sort = Sort.by(Direction.DESC, sortBy);
        } else {
            sort = Sort.by(Direction.ASC, sortBy);
        }

        // Create pagination configuration.
        Pageable pageable = PageRequest.of(page, size, sort);

        // Retrieve records from the database.
        Page<Productline> productlinePage;

        if (keyword == null || keyword.trim().isEmpty()) {
            productlinePage = productlineRepository.findAll(pageable);
        } else {
            productlinePage =
                    productlineRepository.findByProductLineContainingIgnoreCase(
                            keyword.trim(),
                            pageable
                    );
        }

        // Convert entities into DTOs.
        List<ProductLineDTO> content = productlinePage.getContent()
                .stream()
                .map(this::convertToDTO)
                .toList();

        // Prepare pagination response.
        return new ProductLinePageResponse(
                content,
                productlinePage.getNumber(),
                productlinePage.getSize(),
                productlinePage.getTotalElements(),
                productlinePage.getTotalPages(),
                productlinePage.isLast()
        );
    }

    // Converts Productline entity into ProductLineDTO.
    private ProductLineDTO convertToDTO(Productline productline) {

        ProductLineDTO dto = new ProductLineDTO();

        dto.setProductLine(productline.getProductLine());
        dto.setTextDescription(productline.getTextDescription());
        dto.setHtmlDescription(productline.getHtmlDescription());
        dto.setImage(productline.getImage());

        return dto;
    }
}