package com.carpool.common;

import com.carpool.common.controller.HealthController;
import com.carpool.common.dto.HealthCheckResponse;
import com.carpool.common.exception.GlobalExceptionHandler;
import com.carpool.common.service.HealthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class HealthControllerTest {

    private MockMvc mockMvc;
    private HealthService healthService;

    @BeforeEach
    void setUp() {
        healthService = Mockito.mock(HealthService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new HealthController(healthService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("GET /api/health should return 200 with standard ApiResponse envelope")
    void shouldReturnHealthStatus() throws Exception {
        HealthCheckResponse mockResponse = new HealthCheckResponse(
                "UP",
                "carpool-backend",
                "Test",
                LocalDateTime.now()
        );

        when(healthService.getHealthStatus()).thenReturn(mockResponse);

        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Carpool Backend is healthy"))
                .andExpect(jsonPath("$.data.status").value("UP"))
                .andExpect(jsonPath("$.data.application").value("carpool-backend"));
    }
}
