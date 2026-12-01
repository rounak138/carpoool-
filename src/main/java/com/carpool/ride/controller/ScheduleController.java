package com.carpool.ride.controller;

import com.carpool.common.response.ApiResponse;
import com.carpool.ride.dto.CreateScheduleRequest;
import com.carpool.ride.dto.ScheduleResponse;
import com.carpool.ride.service.RideScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controller exposing recurring schedule APIs.
 */
@RestController
@RequestMapping("/api/schedules")
@Tag(name = "Schedule", description = "Recurring ride schedule endpoints for drivers")
@SecurityRequirement(name = "bearerAuth")
public class ScheduleController {

    private final RideScheduleService scheduleService;

    public ScheduleController(RideScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DRIVER', 'BOTH')")
    @Operation(summary = "Create a weekly recurring ride schedule (Driver only)")
    public ResponseEntity<ApiResponse<ScheduleResponse>> createSchedule(
            @Valid @RequestBody CreateScheduleRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        ScheduleResponse response = scheduleService.createSchedule(request, userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Recurring schedule created and rides materialized", response));
    }

    @GetMapping
    @Operation(summary = "Get all recurring schedules of the authenticated driver")
    public ResponseEntity<ApiResponse<List<ScheduleResponse>>> getMySchedules(
            @AuthenticationPrincipal UserDetails userDetails) {
        List<ScheduleResponse> schedules = scheduleService.getMySchedules(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Schedules retrieved successfully", schedules));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get recurring schedule details by ID")
    public ResponseEntity<ApiResponse<ScheduleResponse>> getScheduleById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        ScheduleResponse schedule = scheduleService.getScheduleById(id, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Schedule details retrieved", schedule));
    }

    @PutMapping("/{id}/pause")
    @Operation(summary = "Pause a recurring schedule (Driver only)")
    public ResponseEntity<ApiResponse<ScheduleResponse>> pauseSchedule(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        ScheduleResponse response = scheduleService.pauseSchedule(id, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Schedule paused successfully", response));
    }

    @PutMapping("/{id}/resume")
    @Operation(summary = "Resume a recurring schedule (Driver only)")
    public ResponseEntity<ApiResponse<ScheduleResponse>> resumeSchedule(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        ScheduleResponse response = scheduleService.resumeSchedule(id, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Schedule resumed successfully", response));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a recurring schedule (Driver only)")
    public ResponseEntity<ApiResponse<Void>> deleteSchedule(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        scheduleService.deleteSchedule(id, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.empty("Schedule deleted successfully"));
    }
}

