package com.carpool.request.controller;

import com.carpool.common.exception.GlobalExceptionHandler;
import com.carpool.request.dto.BookingResponse;
import com.carpool.request.dto.CreateBookingRequest;
import com.carpool.request.dto.RejectRequest;
import com.carpool.request.entity.RequestStatus;
import com.carpool.request.service.RequestService;
import com.carpool.security.service.UserPrincipal;
import com.carpool.user.entity.Role;
import com.carpool.user.entity.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RequestControllerTest {

    private MockMvc mockMvc;
    private RequestService requestService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private UserPrincipal mockPrincipal;
    private BookingResponse sampleResponse;

    @BeforeEach
    void setUp() {
        objectMapper.registerModule(new JavaTimeModule());
        requestService = Mockito.mock(RequestService.class);

        User mockUser = new User("user@carpool.com", "pass", "Test User", "+919999999999", Role.BOTH);
        mockUser.setId(10L);
        mockPrincipal = UserPrincipal.create(mockUser);

        sampleResponse = new BookingResponse(
                500L, 100L, 1L, "Rohan Driver", 10L, "Test User", 2,
                RequestStatus.PENDING, "Raj Nagar", 28.69, 77.43, "Mayur Vihar", 28.60, 77.29,
                LocalDateTime.now(), LocalDateTime.now().plusMinutes(15), null, null
        );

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
                return mockPrincipal;
            }
        };

        RequestController controller = new RequestController(requestService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setCustomArgumentResolvers(authPrincipalResolver)
                .build();
    }

    @Test
    @DisplayName("POST /api/requests creates a new booking request and returns 201 Created")
    void createRequest_Success() throws Exception {
        CreateBookingRequest requestDto = new CreateBookingRequest(
                100L, 2, "Raj Nagar", 28.69, 77.43, "Mayur Vihar", 28.60, 77.29
        );

        when(requestService.createRequest(any(CreateBookingRequest.class), any(UserPrincipal.class)))
                .thenReturn(sampleResponse);

        mockMvc.perform(post("/api/requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(500L))
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andExpect(jsonPath("$.data.seatsRequested").value(2));
    }

    @Test
    @DisplayName("PUT /api/requests/{id}/accept accepts booking request and returns 200 OK")
    void acceptRequest_Success() throws Exception {
        sampleResponse.setStatus(RequestStatus.ACCEPTED);
        sampleResponse.setRespondedAt(LocalDateTime.now());

        when(requestService.acceptRequest(eq(500L), any(UserPrincipal.class)))
                .thenReturn(sampleResponse);

        mockMvc.perform(put("/api/requests/500/accept"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("ACCEPTED"));
    }

    @Test
    @DisplayName("PUT /api/requests/{id}/reject rejects booking request and returns 200 OK")
    void rejectRequest_Success() throws Exception {
        sampleResponse.setStatus(RequestStatus.REJECTED);
        sampleResponse.setRejectionReason("Not enough space");

        when(requestService.rejectRequest(eq(500L), any(), any(UserPrincipal.class)))
                .thenReturn(sampleResponse);

        RejectRequest rejectDto = new RejectRequest("Not enough space");

        mockMvc.perform(put("/api/requests/500/reject")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(rejectDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("REJECTED"))
                .andExpect(jsonPath("$.data.rejectionReason").value("Not enough space"));
    }

    @Test
    @DisplayName("DELETE /api/requests/{id} cancels booking request and returns 200 OK")
    void cancelRequest_Success() throws Exception {
        sampleResponse.setStatus(RequestStatus.CANCELLED);

        when(requestService.cancelRequest(eq(500L), any(UserPrincipal.class)))
                .thenReturn(sampleResponse);

        mockMvc.perform(delete("/api/requests/500"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("CANCELLED"));
    }

    @Test
    @DisplayName("GET /api/requests/my-requests returns passenger requests")
    void getMyRequests_Success() throws Exception {
        when(requestService.getMyRequests(any(UserPrincipal.class)))
                .thenReturn(List.of(sampleResponse));

        mockMvc.perform(get("/api/requests/my-requests"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].id").value(500L));
    }
}

