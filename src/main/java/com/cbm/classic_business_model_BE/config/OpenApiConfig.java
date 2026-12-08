package com.cbm.classic_business_model_BE.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI classicBusinessModelOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("Classic Business Model API")
                        .description("REST API documentation for the Classic Business Model application")
                        .version("1.0.0"));
    }
}