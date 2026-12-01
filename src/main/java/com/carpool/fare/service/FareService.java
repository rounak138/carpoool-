package com.carpool.fare.service;

import com.carpool.common.exception.BadRequestException;
import com.carpool.common.exception.ConflictException;
import com.carpool.common.exception.ResourceNotFoundException;
import com.carpool.common.exception.UnauthorizedException;
import com.carpool.fare.dto.FareEstimateRequest;
import com.carpool.fare.dto.FareResponse;
import com.carpool.fare.entity.Fare;
import com.carpool.fare.repository.FareRepository;
import com.carpool.request.entity.RequestStatus;
import com.carpool.request.entity.RideRequest;
import com.carpool.request.repository.RequestRepository;
import com.carpool.security.service.UserPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Service for calculating, persisting, and querying fares for carpool rides.
 */
@Service
public class FareService {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final FareRepository fareRepository;
    private final RequestRepository requestRepository;
    private final FareCalculator fareCalculator;

    public FareService(FareRepository fareRepository,
                       RequestRepository requestRepository,
                       FareCalculator fareCalculator) {
        this.fareRepository = fareRepository;
        this.requestRepository = requestRepository;
        this.fareCalculator = fareCalculator;
    }

    /**
     * Estimates the fare before booking, without persisting to database.
     * Used by passenger to preview cost before submitting request.
     */
    public FareResponse estimateFare(FareEstimateRequest req) {
        if (req.getPickupLatitude() == null || req.getPickupLongitude() == null
                || req.getDropLatitude() == null || req.getDropLongitude() == null) {
            throw new BadRequestException("Pickup and drop coordinates are required for fare estimation");
        }

        int seats = req.getSeats() != null ? req.getSeats() : 1;
        double distanceKm = fareCalculator.calculateDistanceKm(
                req.getPickupLatitude(), req.getPickupLongitude(),
                req.getDropLatitude(), req.getDropLongitude()
        );
        double total = fareCalculator.calculateTotalFare(distanceKm, seats);

        String breakdown = buildBreakdown(distanceKm, fareCalculator.getBaseFare(),
                fareCalculator.getRatePerKm(), seats, total);

        return new FareResponse(distanceKm, fareCalculator.getBaseFare(),
                fareCalculator.getRatePerKm(), seats, total, breakdown);
    }

    /**
     * Calculates and persists the fare for an ACCEPTED booking request.
     * Can only be called once per request (idempotency check via existsByRequestId).
     */
    @Transactional
    public FareResponse calculateAndSaveFare(Long requestId, UserPrincipal currentUser) {
        RideRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("RideRequest", "id", requestId));

        // Only the passenger who made the booking can generate their fare
        if (!Objects.equals(request.getPassenger().getId(), currentUser.getId())) {
            throw new UnauthorizedException("Only the passenger of this booking can view their fare");
        }

        // Fare only makes sense for ACCEPTED bookings
        if (request.getStatus() != RequestStatus.ACCEPTED) {
            throw new BadRequestException("Fare can only be calculated for ACCEPTED booking requests (current status: "
                    + request.getStatus() + ")");
        }

        // Idempotency: return existing fare if already calculated
        if (fareRepository.existsByRequestId(requestId)) {
            Fare existing = fareRepository.findByRequestId(requestId)
                    .orElseThrow(() -> new ResourceNotFoundException("Fare", "requestId", requestId));
            return mapToResponse(existing);
        }

        // Determine actual distance: use passenger pickup/drop if available, else full driver route
        double distanceKm;
        if (request.getPickupLatitude() != null && request.getDropLatitude() != null) {
            distanceKm = fareCalculator.calculateDistanceKm(
                    request.getPickupLatitude(), request.getPickupLongitude(),
                    request.getDropLatitude(), request.getDropLongitude()
            );
        } else {
            distanceKm = fareCalculator.calculateDistanceKm(
                    request.getRide().getStartLatitude(), request.getRide().getStartLongitude(),
                    request.getRide().getDestinationLatitude(), request.getRide().getDestinationLongitude()
            );
        }

        double total = fareCalculator.calculateTotalFare(distanceKm, request.getSeatsRequested());

        Fare fare = new Fare(
                request,
                request.getRide(),
                request.getPassenger(),
                distanceKm,
                fareCalculator.getBaseFare(),
                fareCalculator.getRatePerKm(),
                request.getSeatsRequested(),
                total
        );

        Fare saved = fareRepository.save(fare);
        return mapToResponse(saved);
    }

    /**
     * Returns all fares for the logged-in passenger.
     */
    @Transactional(readOnly = true)
    public List<FareResponse> getMyFares(UserPrincipal currentUser) {
        return fareRepository.findByPassengerIdOrderByCalculatedAtDesc(currentUser.getId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Returns all fares associated with a specific ride (accessible by driver or any passenger).
     */
    @Transactional(readOnly = true)
    public List<FareResponse> getFaresForRide(Long rideId, UserPrincipal currentUser) {
        List<Fare> fares = fareRepository.findByRideIdOrderByCalculatedAtDesc(rideId);
        if (fares.isEmpty()) {
            return List.of();
        }

        // Allow driver of the ride OR the passenger in each fare to access
        Long driverId = fares.get(0).getRide().getDriver().getId();
        boolean isDriver = Objects.equals(driverId, currentUser.getId());
        if (!isDriver) {
            fares = fares.stream()
                    .filter(f -> Objects.equals(f.getPassenger().getId(), currentUser.getId()))
                    .collect(Collectors.toList());
        }

        return fares.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    /**
     * Gets a specific fare by its booking request ID.
     */
    @Transactional(readOnly = true)
    public FareResponse getFareByRequestId(Long requestId, UserPrincipal currentUser) {
        Fare fare = fareRepository.findByRequestId(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Fare", "requestId", requestId));

        boolean isPassenger = Objects.equals(fare.getPassenger().getId(), currentUser.getId());
        boolean isDriver = Objects.equals(fare.getRide().getDriver().getId(), currentUser.getId());

        if (!isPassenger && !isDriver) {
            throw new UnauthorizedException("You do not have permission to view this fare");
        }
        return mapToResponse(fare);
    }

    private FareResponse mapToResponse(Fare fare) {
        String breakdown = buildBreakdown(
                fare.getDistanceKm(), fare.getBaseFare(),
                fare.getRatePerKm(), fare.getSeatsBooked(), fare.getTotalAmount()
        );
        return new FareResponse(
                fare.getId(),
                fare.getRequest().getId(),
                fare.getRide().getId(),
                fare.getPassenger().getId(),
                fare.getPassenger().getFullName(),
                fare.getDistanceKm(),
                fare.getBaseFare(),
                fare.getRatePerKm(),
                fare.getSeatsBooked(),
                fare.getTotalAmount(),
                fare.getPaymentStatus().name(),
                fare.getCalculatedAt().format(FORMATTER),
                breakdown
        );
    }

    private String buildBreakdown(double distanceKm, double baseFare,
                                   double ratePerKm, int seats, double total) {
        return String.format(
                "Base fare: ₹%.2f + (%.2f km × ₹%.2f/km × %d seat(s)) = ₹%.2f",
                baseFare, distanceKm, ratePerKm, seats, total
        );
    }
}

