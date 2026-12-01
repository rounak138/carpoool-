package com.carpool.integration;

import com.carpool.user.dto.LoginRequest;
import com.carpool.user.dto.RegisterRequest;
import com.carpool.user.entity.Role;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration test: verifies the full register → login → JWT auth → protected resource flow
 * against a real Spring application context backed by H2 (PostgreSQL-compatibility mode).
 *
 * Note on Testcontainers:
 *   For CI/CD with a real PostgreSQL container, replace the H2 test datasource with:
 *
 *   @Container
 *   static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
 *       .withDatabaseName("carpool_it_db")
 *       .withUsername("test")
 *       .withPassword("test");
 *
 *   @DynamicPropertySource
 *   static void registerProperties(DynamicPropertyRegistry registry) {
 *       registry.add("spring.datasource.url", postgres::getJdbcUrl);
 *       registry.add("spring.datasource.username", postgres::getUsername);
 *       registry.add("spring.datasource.password", postgres::getPassword);
 *   }
 *
 *   Dependencies needed:
 *   <dependency>
 *       <groupId>org.testcontainers</groupId>
 *       <artifactId>postgresql</artifactId>
 *       <scope>test</scope>
 *   </dependency>
 *   <dependency>
 *       <groupId>org.springframework.boot</groupId>
 *       <artifactId>spring-boot-testcontainers</artifactId>
 *       <scope>test</scope>
 *   </dependency>
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Integration: Full Register → Login → JWT → Protected Resource Flow")
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // Shared across ordered test methods
    private static String jwtToken;

    @Test
    @Order(1)
    @DisplayName("POST /api/auth/register → 201 Created with token and user details")
    void register_ReturnsCreatedWithJwt() throws Exception {
        RegisterRequest request = new RegisterRequest(
                "integration@carpool.com",
                "Password123!",
                "Integration Tester",
                "+919000000001",
                Role.RIDER
        );

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.email").value("integration@carpool.com"))
                .andExpect(jsonPath("$.data.fullName").value("Integration Tester"))
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        jwtToken = objectMapper.readTree(responseBody).path("data").path("accessToken").asText();
        assertThat(jwtToken).isNotBlank();
    }

    @Test
    @Order(2)
    @DisplayName("POST /api/auth/register duplicate email → 409 Conflict")
    void register_DuplicateEmail_Returns409() throws Exception {
        RegisterRequest request = new RegisterRequest(
                "integration@carpool.com",
                "Password123!",
                "Duplicate User",
                "+919000000002",
                Role.RIDER
        );

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @Order(3)
    @DisplayName("POST /api/auth/login → 200 OK with valid JWT")
    void login_ReturnsJwtToken() throws Exception {
        LoginRequest loginRequest = new LoginRequest("integration@carpool.com", "Password123!");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty());
    }

    @Test
    @Order(4)
    @DisplayName("POST /api/auth/login invalid password → 401 Unauthorized")
    void login_WrongPassword_Returns401() throws Exception {
        LoginRequest loginRequest = new LoginRequest("integration@carpool.com", "WrongPassword!");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(5)
    @DisplayName("GET /api/users/me with valid JWT → 200 OK with user profile")
    void getProfile_WithValidJwt_Returns200() throws Exception {
        assertThat(jwtToken).isNotBlank();

        mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "Bearer " + jwtToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.email").value("integration@carpool.com"));
    }

    @Test
    @Order(6)
    @DisplayName("GET /api/users/me without JWT → 401 Unauthorized")
    void getProfile_WithoutJwt_Returns401() throws Exception {
        mockMvc.perform(get("/api/users/me"))
                .andExpect(status().isUnauthorized());
    }
}
