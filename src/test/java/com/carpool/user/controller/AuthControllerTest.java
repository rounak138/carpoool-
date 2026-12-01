package com.carpool.user.controller;

import com.carpool.common.exception.GlobalExceptionHandler;
import com.carpool.user.dto.AuthResponse;
import com.carpool.user.dto.LoginRequest;
import com.carpool.user.dto.RegisterRequest;
import com.carpool.user.entity.Role;
import com.carpool.user.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthControllerTest {

    private MockMvc mockMvc;
    private UserService userService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        userService = Mockito.mock(UserService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new AuthController(userService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("POST /api/auth/register should return 201 Created on valid input")
    void register_ValidPayload_Returns201() throws Exception {
        RegisterRequest request = new RegisterRequest(
                "rohan@example.com",
                "password123",
                "Rohan Sharma",
                "9876543210",
                Role.DRIVER
        );

        AuthResponse authResponse = new AuthResponse(
                "test-jwt-token",
                1L,
                "rohan@example.com",
                "Rohan Sharma",
                Role.DRIVER
        );

        when(userService.register(any(RegisterRequest.class))).thenReturn(authResponse);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("User registered successfully"))
                .andExpect(jsonPath("$.data.accessToken").value("test-jwt-token"))
                .andExpect(jsonPath("$.data.userId").value(1L))
                .andExpect(jsonPath("$.data.email").value("rohan@example.com"))
                .andExpect(jsonPath("$.data.role").value("DRIVER"));
    }

    @Test
    @DisplayName("POST /api/auth/register should return 400 Bad Request with field errors when email is invalid")
    void register_InvalidEmail_Returns400() throws Exception {
        RegisterRequest request = new RegisterRequest(
                "not-an-email",
                "pwd",
                "",
                null,
                null
        );

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error").value("Validation Failed"))
                .andExpect(jsonPath("$.validationErrors.email").exists())
                .andExpect(jsonPath("$.validationErrors.role").exists());
    }

    @Test
    @DisplayName("POST /api/auth/login should return 200 OK on valid credentials")
    void login_ValidCredentials_Returns200() throws Exception {
        LoginRequest request = new LoginRequest("rohan@example.com", "password123");
        AuthResponse authResponse = new AuthResponse(
                "login-jwt-token",
                1L,
                "rohan@example.com",
                "Rohan Sharma",
                Role.DRIVER
        );

        when(userService.login(any(LoginRequest.class))).thenReturn(authResponse);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Login successful"))
                .andExpect(jsonPath("$.data.accessToken").value("login-jwt-token"));
    }
}

