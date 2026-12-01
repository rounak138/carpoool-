package com.carpool.matching.controller;

import com.carpool.common.response.ApiResponse;
import com.carpool.matching.dto.MatchQueryRequest;
import com.carpool.matching.dto.MatchResult;
import com.carpool.matching.service.MatchingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controller exposing the Carpool Matching Engine search API.
 */
@RestController
@RequestMapping("/api/matching")
@Tag(name = "Matching Engine", description = "Endpoints for finding and ranking carpool routes")
@SecurityRequirement(name = "bearerAuth")
public class MatchingController {

    private final MatchingService matchingService;

    public MatchingController(MatchingService matchingService) {
        this.matchingService = matchingService;
    }

    @PostMapping("/search")
    @Operation(summary = "Search and rank matching drivers along passenger route")
    public ResponseEntity<ApiResponse<List<MatchResult>>> searchMatchingRides(
            @Valid @RequestBody MatchQueryRequest request) {
        List<MatchResult> results = matchingService.findMatchingRides(request);
        return ResponseEntity.ok(ApiResponse.success(
                String.format("Found %d matching rides along route", results.size()),
                results
        ));
    }
}

