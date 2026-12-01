package com.carpool.fare.controller;

import com.carpool.common.response.ApiResponse;
import com.carpool.fare.dto.FareEstimateRequest;
import com.carpool.fare.dto.FareResponse;
import com.carpool.fare.service.FareService;
import com.carpool.security.service.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for fare estimation and confirmed fare retrieval.
 */
@RestController
@RequestMapping("/api/fares")
@Tag(name = "Fare", description = "APIs for fare estimation and retrieval")
@SecurityRequirement(name = "bearerAuth")
public class FareController {

    private final FareService fareService;

    public FareController(FareService fareService) {
        this.fareService = fareService;
    }

    @PostMapping("/estimate")
    @Operation(summary = "Estimate fare before booking (no DB write; preview only)")
    public ResponseEntity<ApiResponse<FareResponse>> estimateFare(
            @RequestBody FareEstimateRequest request) {
        FareResponse response = fareService.estimateFare(request);
        return ResponseEntity.ok(ApiResponse.success("Fare estimate calculated", response));
    }

    @PostMapping("/requests/{requestId}/calculate")
    @Operation(summary = "Calculate and persist the fare for an ACCEPTED booking request (idempotent)")
    public ResponseEntity<ApiResponse<FareResponse>> calculateFare(
            @PathVariable Long requestId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        FareResponse response = fareService.calculateAndSaveFare(requestId, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Fare calculated and saved", response));
    }

    @GetMapping("/requests/{requestId}")
    @Operation(summary = "Retrieve the fare for a specific booking request")
    public ResponseEntity<ApiResponse<FareResponse>> getFareByRequest(
            @PathVariable Long requestId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        FareResponse response = fareService.getFareByRequestId(requestId, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Fare retrieved", response));
    }

    @GetMapping("/my-fares")
    @Operation(summary = "Get all fares for the logged-in passenger")
    public ResponseEntity<ApiResponse<List<FareResponse>>> getMyFares(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        List<FareResponse> responses = fareService.getMyFares(currentUser);
        return ResponseEntity.ok(ApiResponse.success("Passenger fares retrieved", responses));
    }

    @GetMapping("/ride/{rideId}")
    @Operation(summary = "Get all fares for a specific ride (driver sees all; passenger sees own)")
    public ResponseEntity<ApiResponse<List<FareResponse>>> getFaresForRide(
            @PathVariable Long rideId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        List<FareResponse> responses = fareService.getFaresForRide(rideId, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Ride fares retrieved", responses));
    }
}

