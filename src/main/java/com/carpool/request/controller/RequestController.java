package com.carpool.request.controller;

import com.carpool.common.response.ApiResponse;
import com.carpool.request.dto.BookingResponse;
import com.carpool.request.dto.CreateBookingRequest;
import com.carpool.request.dto.RejectRequest;
import com.carpool.request.service.RequestService;
import com.carpool.security.service.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for managing ride booking requests, driver accept/reject decisions,
 * and passenger booking cancellations.
 */
@RestController
@RequestMapping("/api/requests")
@Tag(name = "Booking Requests", description = "APIs for passenger ride booking requests and driver accept/reject decisions")
@SecurityRequirement(name = "bearerAuth")
public class RequestController {

    private final RequestService requestService;

    public RequestController(RequestService requestService) {
        this.requestService = requestService;
    }

    @PostMapping
    @Operation(summary = "Submit a booking request for a ride (Passenger)")
    public ResponseEntity<ApiResponse<BookingResponse>> createRequest(
            @Valid @RequestBody CreateBookingRequest requestDto,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        BookingResponse response = requestService.createRequest(requestDto, currentUser);
        return new ResponseEntity<>(ApiResponse.success("Booking request submitted successfully", response), HttpStatus.CREATED);
    }

    @PutMapping("/{id}/accept")
    @Operation(summary = "Accept a booking request (Driver only, concurrency-safe)")
    public ResponseEntity<ApiResponse<BookingResponse>> acceptRequest(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        BookingResponse response = requestService.acceptRequest(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Booking request accepted and seat reserved", response));
    }

    @PutMapping("/{id}/reject")
    @Operation(summary = "Reject a booking request (Driver only)")
    public ResponseEntity<ApiResponse<BookingResponse>> rejectRequest(
            @PathVariable("id") Long id,
            @RequestBody(required = false) RejectRequest rejectDto,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        BookingResponse response = requestService.rejectRequest(id, rejectDto, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Booking request rejected", response));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancel a booking request (Passenger only; releases reserved seat if accepted)")
    public ResponseEntity<ApiResponse<BookingResponse>> cancelRequest(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        BookingResponse response = requestService.cancelRequest(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Booking request cancelled successfully", response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get booking request details by ID (Passenger or Driver)")
    public ResponseEntity<ApiResponse<BookingResponse>> getRequestById(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        BookingResponse response = requestService.getRequestById(id, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Booking request retrieved", response));
    }

    @GetMapping("/my-requests")
    @Operation(summary = "Get all booking requests made by the logged-in passenger")
    public ResponseEntity<ApiResponse<List<BookingResponse>>> getMyRequests(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        List<BookingResponse> responses = requestService.getMyRequests(currentUser);
        return ResponseEntity.ok(ApiResponse.success("User booking requests retrieved", responses));
    }

    @GetMapping("/ride/{rideId}")
    @Operation(summary = "Get all booking requests for a specific ride (Driver only)")
    public ResponseEntity<ApiResponse<List<BookingResponse>>> getRideRequests(
            @PathVariable("rideId") Long rideId,
            @AuthenticationPrincipal UserPrincipal currentUser) {
        List<BookingResponse> responses = requestService.getRideRequests(rideId, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Ride booking requests retrieved", responses));
    }
}

