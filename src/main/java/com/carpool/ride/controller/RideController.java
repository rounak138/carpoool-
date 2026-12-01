package com.carpool.ride.controller;

import com.carpool.common.response.ApiResponse;
import com.carpool.ride.dto.CreateRideRequest;
import com.carpool.ride.dto.RideResponse;
import com.carpool.ride.dto.UpdateRideRequest;
import com.carpool.ride.service.RideService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * Controller exposing Ride management APIs.
 */
@RestController
@RequestMapping("/api/rides")
@Tag(name = "Ride", description = "Ride posting, lifecycle, and search endpoints")
@SecurityRequirement(name = "bearerAuth")
public class RideController {

    private final RideService rideService;

    public RideController(RideService rideService) {
        this.rideService = rideService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DRIVER', 'BOTH')")
    @Operation(summary = "Post a new ride (Driver only)")
    public ResponseEntity<ApiResponse<RideResponse>> createRide(
            @Valid @RequestBody CreateRideRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        RideResponse response = rideService.createRide(request, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Ride posted successfully", response));
    }

    @GetMapping("/my-rides")
    @Operation(summary = "Get all rides posted by the authenticated driver")
    public ResponseEntity<ApiResponse<List<RideResponse>>> getMyRides(
            @AuthenticationPrincipal UserDetails userDetails) {
        List<RideResponse> rides = rideService.getDriverRides(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Driver rides retrieved successfully", rides));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get ride details by ID")
    public ResponseEntity<ApiResponse<RideResponse>> getRideById(@PathVariable Long id) {
        RideResponse ride = rideService.getRideById(id);
        return ResponseEntity.ok(ApiResponse.success("Ride details retrieved", ride));
    }

    @GetMapping("/{id}/seats")
    @Operation(summary = "Check available seats for a ride")
    public ResponseEntity<ApiResponse<Integer>> checkAvailableSeats(@PathVariable Long id) {
        Integer seats = rideService.getAvailableSeats(id);
        return ResponseEntity.ok(ApiResponse.success("Available seats retrieved", seats));
    }

    @GetMapping("/search")
    @Operation(summary = "Search rides by destination and date")
    public ResponseEntity<ApiResponse<List<RideResponse>>> searchRides(
            @RequestParam String destination,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<RideResponse> rides = rideService.searchRides(destination, date);
        return ResponseEntity.ok(ApiResponse.success("Rides found", rides));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update departure time or seats of a scheduled ride (Driver only)")
    public ResponseEntity<ApiResponse<RideResponse>> updateRide(
            @PathVariable Long id,
            @Valid @RequestBody UpdateRideRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        RideResponse updated = rideService.updateRide(id, request, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Ride updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancel a ride (Driver only)")
    public ResponseEntity<ApiResponse<Void>> cancelRide(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        rideService.cancelRide(id, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.empty("Ride cancelled successfully"));
    }
}

