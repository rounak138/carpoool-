package com.carpool.ride.controller;

import com.carpool.common.exception.GlobalExceptionHandler;
import com.carpool.ride.dto.CreateRideRequest;
import com.carpool.ride.dto.RideResponse;
import com.carpool.ride.dto.UpdateRideRequest;
import com.carpool.ride.entity.RideStatus;
import com.carpool.ride.service.RideService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RideControllerTest {

    private MockMvc mockMvc;
    private RideService rideService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        objectMapper.registerModule(new JavaTimeModule());
        rideService = Mockito.mock(RideService.class);

        HandlerMethodArgumentResolver authPrincipalResolver = new HandlerMethodArgumentResolver() {
            @Override
            public boolean supportsParameter(MethodParameter parameter) {
                return parameter.hasParameterAnnotation(AuthenticationPrincipal.class);
            }

            @Override
            public Object resolveArgument(MethodParameter parameter,
                                          ModelAndViewContainer mavContainer,
                                          NativeWebRequest webRequest,
                                          WebDataBinderFactory binderFactory) {
                return new User("driver@example.com", "password", Collections.emptyList());
            }
        };

        mockMvc = MockMvcBuilders.standaloneSetup(new RideController(rideService))
                .setCustomArgumentResolvers(authPrincipalResolver)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("POST /api/rides should return 201 Created on valid ride creation")
    void createRide_Success() throws Exception {
        CreateRideRequest request = new CreateRideRequest(
                1L, "Raj Nagar", 28.69, 77.43,
                "Mayur Vihar", 28.60, 77.29,
                LocalDateTime.now().plusDays(1), 3, null
        );

        RideResponse response = new RideResponse(
                100L, 10L, "Rohan Driver", 4.9, 1L, "Honda City", "DL01AB1234",
                "Raj Nagar", 28.69, 77.43, "Mayur Vihar", 28.60, 77.29,
                request.getDepartureTime(), 3, 3, RideStatus.SCHEDULED, List.of(), LocalDateTime.now()
        );

        when(rideService.createRide(any(CreateRideRequest.class), eq("driver@example.com")))
                .thenReturn(response);

        mockMvc.perform(post("/api/rides")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.startLocationName").value("Raj Nagar"))
                .andExpect(jsonPath("$.data.destinationLocationName").value("Mayur Vihar"))
                .andExpect(jsonPath("$.data.availableSeats").value(3));
    }

    @Test
    @DisplayName("GET /api/rides/my-rides should return list of rides for authenticated driver")
    void getMyRides_Success() throws Exception {
        RideResponse response = new RideResponse(
                100L, 10L, "Rohan Driver", 4.9, 1L, "Honda City", "DL01AB1234",
                "Raj Nagar", 28.69, 77.43, "Mayur Vihar", 28.60, 77.29,
                LocalDateTime.now().plusDays(1), 3, 3, RideStatus.SCHEDULED, List.of(), LocalDateTime.now()
        );

        when(rideService.getDriverRides("driver@example.com")).thenReturn(List.of(response));

        mockMvc.perform(get("/api/rides/my-rides"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].id").value(100L));
    }

    @Test
    @DisplayName("GET /api/rides/{id}/seats should return remaining available seats")
    void checkAvailableSeats_Success() throws Exception {
        when(rideService.getAvailableSeats(100L)).thenReturn(3);

        mockMvc.perform(get("/api/rides/100/seats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(3));
    }

    @Test
    @DisplayName("GET /api/rides/search should return list of matching rides")
    void searchRides_Success() throws Exception {
        LocalDate searchDate = LocalDate.now().plusDays(1);
        RideResponse response = new RideResponse(
                100L, 10L, "Rohan Driver", 4.9, 1L, "Honda City", "DL01AB1234",
                "Raj Nagar", 28.69, 77.43, "Mayur Vihar", 28.60, 77.29,
                searchDate.atTime(8, 0), 3, 3, RideStatus.SCHEDULED, List.of(), LocalDateTime.now()
        );

        when(rideService.searchRides(eq("Mayur Vihar"), any(LocalDate.class)))
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/rides/search")
                        .param("destination", "Mayur Vihar")
                        .param("date", searchDate.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].destinationLocationName").value("Mayur Vihar"));
    }

    @Test
    @DisplayName("PUT /api/rides/{id} should update ride details")
    void updateRide_Success() throws Exception {
        UpdateRideRequest request = new UpdateRideRequest(LocalDateTime.now().plusDays(2), 2);
        RideResponse response = new RideResponse(
                100L, 10L, "Rohan Driver", 4.9, 1L, "Honda City", "DL01AB1234",
                "Raj Nagar", 28.69, 77.43, "Mayur Vihar", 28.60, 77.29,
                request.getDepartureTime(), 3, 2, RideStatus.SCHEDULED, List.of(), LocalDateTime.now()
        );

        when(rideService.updateRide(eq(100L), any(UpdateRideRequest.class), eq("driver@example.com")))
                .thenReturn(response);

        mockMvc.perform(put("/api/rides/100")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.availableSeats").value(2));
    }

    @Test
    @DisplayName("DELETE /api/rides/{id} should cancel ride")
    void cancelRide_Success() throws Exception {
        mockMvc.perform(delete("/api/rides/100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Ride cancelled successfully"));

        verify(rideService).cancelRide(100L, "driver@example.com");
    }
}

