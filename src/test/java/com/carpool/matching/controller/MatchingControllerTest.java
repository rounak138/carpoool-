package com.carpool.matching.controller;

import com.carpool.common.exception.GlobalExceptionHandler;
import com.carpool.matching.dto.MatchQueryRequest;
import com.carpool.matching.dto.MatchResult;
import com.carpool.matching.service.MatchingService;
import com.carpool.ride.dto.RideResponse;
import com.carpool.ride.entity.RideStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MatchingControllerTest {

    private MockMvc mockMvc;
    private MatchingService matchingService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        objectMapper.registerModule(new JavaTimeModule());
        matchingService = Mockito.mock(MatchingService.class);

        mockMvc = MockMvcBuilders.standaloneSetup(new MatchingController(matchingService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("POST /api/matching/search should return 200 OK with ranked matching rides")
    void searchMatchingRides_Success() throws Exception {
        MatchQueryRequest request = new MatchQueryRequest(
                "Raj Nagar", 28.6942, 77.4378,
                "Mayur Vihar", 28.6083, 77.2954,
                LocalDateTime.now().plusDays(1).withHour(6).withMinute(0),
                60, 1, 5.0
        );

        RideResponse mockRide = new RideResponse(
                100L, 1L, "Rohan Driver", 4.9, 10L, "Honda City", "DL01AB1234",
                "Raj Nagar", 28.6942, 77.4378, "Mayur Vihar", 28.6083, 77.2954,
                request.getPreferredDepartureTime(), 3, 2, RideStatus.SCHEDULED, List.of(), LocalDateTime.now()
        );

        MatchResult matchResult = new MatchResult(
                mockRide, 0.45, 0.35, 0.95, 5, 94.2, "Close match along route"
        );

        when(matchingService.findMatchingRides(any(MatchQueryRequest.class)))
                .thenReturn(List.of(matchResult));

        mockMvc.perform(post("/api/matching/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].matchScore").value(94.2))
                .andExpect(jsonPath("$.data[0].estimatedDetourKm").value(0.95))
                .andExpect(jsonPath("$.data[0].ride.driverName").value("Rohan Driver"));
    }

    @Test
    @DisplayName("POST /api/matching/search should return 400 Bad Request when required coordinates are missing")
    void searchMatchingRides_MissingCoordinates_Returns400() throws Exception {
        MatchQueryRequest invalidRequest = new MatchQueryRequest();
        invalidRequest.setPreferredDepartureTime(LocalDateTime.now().plusDays(1));

        mockMvc.perform(post("/api/matching/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error").value("Validation Failed"))
                .andExpect(jsonPath("$.validationErrors.pickupLatitude").exists())
                .andExpect(jsonPath("$.validationErrors.dropLatitude").exists());
    }
}

