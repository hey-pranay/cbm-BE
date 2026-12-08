package com.cbm.classic_business_model_BE.productlines.service;

import com.cbm.classic_business_model_BE.productlines.dto.ProductLineDTO;
import com.cbm.classic_business_model_BE.productlines.dto.ProductLinePageResponse;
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

import java.util.List;

@Service
public class ProductlineService {

    private final ProductlineRepository productlineRepository;

    public ProductlineService(ProductlineRepository productlineRepository) {
        this.productlineRepository = productlineRepository;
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