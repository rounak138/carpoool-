package com.carpool.vehicle.controller;

import com.carpool.common.exception.GlobalExceptionHandler;
import com.carpool.vehicle.dto.VehicleRequest;
import com.carpool.vehicle.dto.VehicleResponse;
import com.carpool.vehicle.service.VehicleService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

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

class VehicleControllerTest {

    private MockMvc mockMvc;
    private VehicleService vehicleService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        vehicleService = Mockito.mock(VehicleService.class);

        // HandlerMethodArgumentResolver to inject mock authenticated user into @AuthenticationPrincipal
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

        mockMvc = MockMvcBuilders.standaloneSetup(new VehicleController(vehicleService))
                .setCustomArgumentResolvers(authPrincipalResolver)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("POST /api/vehicles should return 201 Created on valid vehicle payload")
    void addVehicle_Success() throws Exception {
        VehicleRequest request = new VehicleRequest("DL01AB1234", "Honda City", 4, "White");
        VehicleResponse response = new VehicleResponse(
                1L, 10L, "Rohan Driver", "DL01AB1234", "Honda City", 4, "White", LocalDateTime.now()
        );

        when(vehicleService.createVehicle(any(VehicleRequest.class), eq("driver@example.com")))
                .thenReturn(response);

        mockMvc.perform(post("/api/vehicles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.registrationNumber").value("DL01AB1234"))
                .andExpect(jsonPath("$.data.model").value("Honda City"));
    }

    @Test
    @DisplayName("GET /api/vehicles should return authenticated driver's vehicles")
    void getMyVehicles_Success() throws Exception {
        VehicleResponse response = new VehicleResponse(
                1L, 10L, "Rohan Driver", "DL01AB1234", "Honda City", 4, "White", LocalDateTime.now()
        );

        when(vehicleService.getMyVehicles("driver@example.com")).thenReturn(List.of(response));

        mockMvc.perform(get("/api/vehicles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].registrationNumber").value("DL01AB1234"));
    }

    @Test
    @DisplayName("GET /api/vehicles/{id} should return vehicle details")
    void getVehicleById_Success() throws Exception {
        VehicleResponse response = new VehicleResponse(
                1L, 10L, "Rohan Driver", "DL01AB1234", "Honda City", 4, "White", LocalDateTime.now()
        );

        when(vehicleService.getVehicleById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/vehicles/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1L));
    }

    @Test
    @DisplayName("PUT /api/vehicles/{id} should return updated vehicle")
    void updateVehicle_Success() throws Exception {
        VehicleRequest request = new VehicleRequest("DL01AB1234", "Honda City Mod", 5, "Black");
        VehicleResponse response = new VehicleResponse(
                1L, 10L, "Rohan Driver", "DL01AB1234", "Honda City Mod", 5, "Black", LocalDateTime.now()
        );

        when(vehicleService.updateVehicle(eq(1L), any(VehicleRequest.class), eq("driver@example.com")))
                .thenReturn(response);

        mockMvc.perform(put("/api/vehicles/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.model").value("Honda City Mod"));
    }

    @Test
    @DisplayName("DELETE /api/vehicles/{id} should return success envelope")
    void deleteVehicle_Success() throws Exception {
        mockMvc.perform(delete("/api/vehicles/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Vehicle deleted successfully"));

        verify(vehicleService).deleteVehicle(1L, "driver@example.com");
    }
}

