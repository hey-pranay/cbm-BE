package com.cbm.classic_business_model_BE.productlines.service;

import com.cbm.classic_business_model_BE.productlines.dto.ProductLineDTO;
import com.cbm.classic_business_model_BE.productlines.entity.Productline;
import com.cbm.classic_business_model_BE.productlines.repository.ProductlineRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductlineService {

    private final ProductlineRepository productlineRepository;

    public ProductlineService(ProductlineRepository productlineRepository) {
        this.productlineRepository = productlineRepository;
    }


    // // Retrieves all product lines and converts them into DTO.
    public List<ProductLineDTO> getAllProductlines() {
        List<Productline> productlines = productlineRepository.findAll();

        return productlines.stream().map(
                productline -> {
                    ProductLineDTO dto = new ProductLineDTO();

                    dto.setProductLine(productline.getProductLine());
                    dto.setTextDescription(productline.getTextDescription());
                    dto.setHtmlDescription(productline.getHtmlDescription());
                    dto.setImage(productline.getImage());

                    return dto;
                }
        ).toList();
    }
}