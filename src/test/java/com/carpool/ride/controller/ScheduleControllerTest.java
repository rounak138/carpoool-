package com.carpool.ride.controller;

import com.carpool.common.exception.GlobalExceptionHandler;
import com.carpool.ride.dto.CreateScheduleRequest;
import com.carpool.ride.dto.ScheduleResponse;
import com.carpool.ride.service.RideScheduleService;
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

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Set;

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

class ScheduleControllerTest {

    private MockMvc mockMvc;
    private RideScheduleService scheduleService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        objectMapper.registerModule(new JavaTimeModule());
        scheduleService = Mockito.mock(RideScheduleService.class);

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

        mockMvc = MockMvcBuilders.standaloneSetup(new ScheduleController(scheduleService))
                .setCustomArgumentResolvers(authPrincipalResolver)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("POST /api/schedules should return 201 Created on valid schedule creation")
    void createSchedule_Success() throws Exception {
        Set<DayOfWeek> days = Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY);

        CreateScheduleRequest request = new CreateScheduleRequest(
                1L, "Raj Nagar", 28.69, 77.43,
                "Mayur Vihar", 28.60, 77.29,
                LocalTime.of(6, 0), 3,
                days, LocalDate.now(), null
        );

        ScheduleResponse response = new ScheduleResponse(
                10L, 1L, "Rohan Driver", 1L, "Honda City", "DL01AB1234",
                "Raj Nagar", 28.69, 77.43, "Mayur Vihar", 28.60, 77.29,
                LocalTime.of(6, 0), 3, days, true, LocalDate.now(), null, LocalDateTime.now()
        );

        when(scheduleService.createSchedule(any(CreateScheduleRequest.class), eq("driver@example.com")))
                .thenReturn(response);

        mockMvc.perform(post("/api/schedules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(10L))
                .andExpect(jsonPath("$.data.startLocationName").value("Raj Nagar"))
                .andExpect(jsonPath("$.data.active").value(true));
    }

    @Test
    @DisplayName("GET /api/schedules should return driver's recurring schedules")
    void getMySchedules_Success() throws Exception {
        ScheduleResponse response = new ScheduleResponse(
                10L, 1L, "Rohan Driver", 1L, "Honda City", "DL01AB1234",
                "Raj Nagar", 28.69, 77.43, "Mayur Vihar", 28.60, 77.29,
                LocalTime.of(6, 0), 3, Set.of(DayOfWeek.MONDAY), true,
                LocalDate.now(), null, LocalDateTime.now()
        );

        when(scheduleService.getMySchedules("driver@example.com")).thenReturn(List.of(response));

        mockMvc.perform(get("/api/schedules"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].id").value(10L));
    }

    @Test
    @DisplayName("PUT /api/schedules/{id}/pause should pause schedule")
    void pauseSchedule_Success() throws Exception {
        ScheduleResponse response = new ScheduleResponse(
                10L, 1L, "Rohan Driver", 1L, "Honda City", "DL01AB1234",
                "Raj Nagar", 28.69, 77.43, "Mayur Vihar", 28.60, 77.29,
                LocalTime.of(6, 0), 3, Set.of(DayOfWeek.MONDAY), false,
                LocalDate.now(), null, LocalDateTime.now()
        );

        when(scheduleService.pauseSchedule(eq(10L), eq("driver@example.com"))).thenReturn(response);

        mockMvc.perform(put("/api/schedules/10/pause"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.active").value(false));
    }

    @Test
    @DisplayName("PUT /api/schedules/{id}/resume should resume schedule")
    void resumeSchedule_Success() throws Exception {
        ScheduleResponse response = new ScheduleResponse(
                10L, 1L, "Rohan Driver", 1L, "Honda City", "DL01AB1234",
                "Raj Nagar", 28.69, 77.43, "Mayur Vihar", 28.60, 77.29,
                LocalTime.of(6, 0), 3, Set.of(DayOfWeek.MONDAY), true,
                LocalDate.now(), null, LocalDateTime.now()
        );

        when(scheduleService.resumeSchedule(eq(10L), eq("driver@example.com"))).thenReturn(response);

        mockMvc.perform(put("/api/schedules/10/resume"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.active").value(true));
    }

    @Test
    @DisplayName("DELETE /api/schedules/{id} should delete schedule")
    void deleteSchedule_Success() throws Exception {
        mockMvc.perform(delete("/api/schedules/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Schedule deleted successfully"));

        verify(scheduleService).deleteSchedule(10L, "driver@example.com");
    }
}

