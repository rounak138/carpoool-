package com.carpool.integration;

import com.carpool.matching.dto.MatchQueryRequest;
import com.carpool.ride.dto.CreateRideRequest;
import com.carpool.user.dto.LoginRequest;
import com.carpool.user.dto.RegisterRequest;
import com.carpool.user.entity.Role;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration test: Ride posting by driver → Matching search by passenger full flow.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@DisplayName("Integration: Driver posts ride → Passenger matches and searches")
class RideMatchingIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    private String driverToken;
    private String passengerToken;
    private Long vehicleId;
    private Long rideId;

    @BeforeAll
    void setup() throws Exception {
        // Register driver
        RegisterRequest driverReq = new RegisterRequest(
                "driver.it@carpool.com", "Password123!", "IT Driver", "+919111111110", Role.DRIVER
        );
        MvcResult driverResult = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(driverReq)))
                .andReturn();
        driverToken = objectMapper.readTree(driverResult.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();

        // Register passenger
        RegisterRequest passengerReq = new RegisterRequest(
                "passenger.it@carpool.com", "Password123!", "IT Passenger", "+919111111111", Role.RIDER
        );
        MvcResult passengerResult = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(passengerReq)))
                .andReturn();
        passengerToken = objectMapper.readTree(passengerResult.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();
    }

    @Test
    @Order(1)
    @DisplayName("Driver adds a vehicle → 201 Created")
    void driver_AddsVehicle() throws Exception {
        String vehicleJson = """
                {
                  "registrationNumber": "DL01IT9999",
                  "model": "Honda City",
                  "totalSeats": 4,
                  "color": "White"
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/vehicles")
                        .header("Authorization", "Bearer " + driverToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vehicleJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.registrationNumber").value("DL01IT9999"))
                .andReturn();

        vehicleId = objectMapper.readTree(result.getResponse().getContentAsString())
                .path("data").path("id").asLong();
    }

    @Test
    @Order(2)
    @DisplayName("Driver posts a ride → 201 Created with ride details")
    void driver_PostsRide() throws Exception {
        LocalDateTime departure = LocalDateTime.now().plusDays(1).withHour(6).withMinute(0).withSecond(0).withNano(0);

        CreateRideRequest rideReq = new CreateRideRequest(
                vehicleId, "Raj Nagar", 28.6942, 77.4378,
                "Mayur Vihar", 28.6083, 77.2954,
                departure, 3, List.of()
        );

        MvcResult result = mockMvc.perform(post("/api/rides")
                        .header("Authorization", "Bearer " + driverToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(rideReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.startLocationName").value("Raj Nagar"))
                .andExpect(jsonPath("$.data.destinationLocationName").value("Mayur Vihar"))
                .andExpect(jsonPath("$.data.availableSeats").value(3))
                .andReturn();

        rideId = objectMapper.readTree(result.getResponse().getContentAsString())
                .path("data").path("id").asLong();
    }

    @Test
    @Order(3)
    @DisplayName("Passenger searches rides using matching engine → 200 OK with results")
    void passenger_SearchesMatchingRides() throws Exception {
        LocalDateTime departure = LocalDateTime.now().plusDays(1).withHour(6).withMinute(0).withSecond(0).withNano(0);

        MatchQueryRequest query = new MatchQueryRequest();
        query.setPickupLatitude(28.6910);
        query.setPickupLongitude(77.4350);
        query.setDropLatitude(28.6100);
        query.setDropLongitude(77.2970);
        query.setPreferredDepartureTime(departure);
        query.setTimeWindowMinutes(60);
        query.setSeatsNeeded(1);

        mockMvc.perform(post("/api/matching/search")
                        .header("Authorization", "Bearer " + passengerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(query)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @Order(4)
    @DisplayName("Driver views their own rides → 200 OK")
    void driver_ViewsOwnRides() throws Exception {
        mockMvc.perform(get("/api/rides/my-rides")
                        .header("Authorization", "Bearer " + driverToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @Order(5)
    @DisplayName("Passenger estimates fare before booking → 200 OK with breakdown")
    void passenger_EstimatesFare() throws Exception {
        String estimateJson = """
                {
                  "pickupLatitude": 28.6910,
                  "pickupLongitude": 77.4350,
                  "dropLatitude": 28.6100,
                  "dropLongitude": 77.2970,
                  "seats": 1
                }
                """;

        mockMvc.perform(post("/api/fares/estimate")
                        .header("Authorization", "Bearer " + passengerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(estimateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalAmount").isNumber())
                .andExpect(jsonPath("$.data.breakdown").isString());
    }
}
