package com.carpool.common.config;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI 3.0 / Swagger configuration with JWT Security Scheme.
 */
@Configuration
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        bearerFormat = "JWT",
        scheme = "bearer"
)
public class OpenApiConfig {

    @Bean
    public OpenAPI carpoolOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Carpool Matching Backend API")
                        .description("REST API for Carpool Matching, Routes, Bookings, and Fares")
                        .version("1.0.0"));
    }
}

