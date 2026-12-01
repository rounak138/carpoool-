package com.carpool.common.controller;

import com.carpool.common.dto.HealthCheckResponse;
import com.carpool.common.response.ApiResponse;
import com.carpool.common.service.HealthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Health check controller demonstrating constructor injection,
 * API envelopes, and separation of concerns.
 */
@RestController
@RequestMapping("/api/health")
@Tag(name = "Health", description = "System health check endpoints")
public class HealthController {

    private final HealthService healthService;

    // Constructor injection
    public HealthController(HealthService healthService) {
        this.healthService = healthService;
    }

    @GetMapping
    @Operation(summary = "Check backend service status")
    public ResponseEntity<ApiResponse<HealthCheckResponse>> checkHealth() {
        HealthCheckResponse health = healthService.getHealthStatus();
        return ResponseEntity.ok(ApiResponse.success("Carpool Backend is healthy", health));
    }
}

