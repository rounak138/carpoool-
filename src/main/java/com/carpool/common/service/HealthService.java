package com.carpool.common.service;

import com.carpool.common.dto.HealthCheckResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Service demonstrating business logic isolation and constructor injection.
 */
@Service
public class HealthService {

    private final String applicationName;

    // Explicit constructor injection
    public HealthService(@Value("${spring.application.name:carpool-backend}") String applicationName) {
        this.applicationName = applicationName;
    }

    public HealthCheckResponse getHealthStatus() {
        return new HealthCheckResponse(
                "UP",
                applicationName,
                "Production-Ready Scaffold",
                LocalDateTime.now()
        );
    }
}
