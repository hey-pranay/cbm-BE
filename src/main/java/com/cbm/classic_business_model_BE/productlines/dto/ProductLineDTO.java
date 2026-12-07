package com.cbm.classic_business_model_BE.productlines.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ProductLineDTO {

    @NotBlank(message = "Product line name is required")
    @Size(max = 50, message = "Product line name cannot exceed 50 characters")
    private String productLine;

    @Size(max = 4000, message = "Text description cannot exceed 4000 characters")
    private String textDescription;

    private String htmlDescription;
    private byte[] image;

    public String getProductLine() {
        return productLine;
    }

    public void setProductLine(String productLine) {
        this.productLine = productLine;
    }

    public String getTextDescription() {
        return textDescription;
    }

    public void setTextDescription(String textDescription) {
        this.textDescription = textDescription;
    }

    public String getHtmlDescription() {
        return htmlDescription;
    }

    public void setHtmlDescription(String htmlDescription) {
        this.htmlDescription = htmlDescription;
    }

    public byte[] getImage() {
        return image;
    }

    public void setImage(byte[] image) {
        this.image = image;
    }
}