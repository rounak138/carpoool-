package com.carpool.request.service;

import com.carpool.common.exception.BadRequestException;
import com.carpool.common.exception.ConflictException;
import com.carpool.common.exception.ResourceNotFoundException;
import com.carpool.common.exception.UnauthorizedException;
import com.carpool.request.dto.BookingResponse;
import com.carpool.request.dto.CreateBookingRequest;
import com.carpool.request.dto.RejectRequest;
import com.carpool.request.entity.RequestStatus;
import com.carpool.request.entity.RideRequest;
import com.carpool.request.repository.RequestRepository;
import com.carpool.ride.entity.Ride;
import com.carpool.ride.entity.RideStatus;
import com.carpool.ride.repository.RideRepository;
import com.carpool.security.service.UserPrincipal;
import com.carpool.user.entity.User;
import com.carpool.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Service managing carpool booking requests, driver accept/reject decisions,
 * passenger cancellations, and concurrency-safe seat allocations.
 */
@Service
public class RequestService {

    private final RequestRepository requestRepository;
    private final RideRepository rideRepository;
    private final UserRepository userRepository;

    public RequestService(RequestRepository requestRepository,
                          RideRepository rideRepository,
                          UserRepository userRepository) {
        this.requestRepository = requestRepository;
        this.rideRepository = rideRepository;
        this.userRepository = userRepository;
    }

    /**
     * Creates a new booking request by a passenger.
     */
    @Transactional
    public BookingResponse createRequest(CreateBookingRequest requestDto, UserPrincipal currentUser) {
        User passenger = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", currentUser.getId()));

        Ride ride = rideRepository.findById(requestDto.getRideId())
                .orElseThrow(() -> new ResourceNotFoundException("Ride", "id", requestDto.getRideId()));

        // Business Rule: Driver cannot book their own ride
        if (Objects.equals(ride.getDriver().getId(), passenger.getId())) {
            throw new BadRequestException("Driver cannot request a seat on their own ride");
        }

        // Business Rule: Ride must be scheduled and not departed
        if (ride.getStatus() != RideStatus.SCHEDULED) {
            throw new BadRequestException("Cannot request seats on a ride with status: " + ride.getStatus());
        }
        if (ride.getDepartureTime().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Cannot request a ride that has already departed");
        }

        // Business Rule: Check if sufficient seats currently exist
        if (ride.getAvailableSeats() < requestDto.getSeatsRequested()) {
            throw new BadRequestException(String.format(
                    "Not enough available seats: %d requested, but only %d currently available",
                    requestDto.getSeatsRequested(), ride.getAvailableSeats()
            ));
        }

        // Business Rule: Prevent duplicate active requests by the same passenger
        boolean hasActiveRequest = requestRepository.existsByRideIdAndPassengerIdAndStatusIn(
                ride.getId(),
                passenger.getId(),
                List.of(RequestStatus.PENDING, RequestStatus.ACCEPTED)
        );
        if (hasActiveRequest) {
            throw new ConflictException("You already have an active request or confirmed booking for this ride");
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = now.plusMinutes(15);

        RideRequest rideRequest = new RideRequest(
                ride,
                passenger,
                requestDto.getSeatsRequested(),
                requestDto.getPickupLocationName(),
                requestDto.getPickupLatitude(),
                requestDto.getPickupLongitude(),
                requestDto.getDropLocationName(),
                requestDto.getDropLatitude(),
                requestDto.getDropLongitude(),
                now,
                expiresAt
        );

        RideRequest saved = requestRepository.save(rideRequest);
        return mapToResponse(saved);
    }

    /**
     * Driver accepts a booking request.
     * Uses pessimistic locking (SELECT ... FOR UPDATE) on the Ride entity to prevent race conditions
     * and overbooking when multiple concurrent requests are accepted.
     */
    @Transactional
    public BookingResponse acceptRequest(Long requestId, UserPrincipal currentUser) {
        RideRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("RideRequest", "id", requestId));

        // SLA Check: 15-minute expiration
        if (request.getStatus() == RequestStatus.PENDING && request.isExpired()) {
            request.setStatus(RequestStatus.EXPIRED);
            requestRepository.save(request);
            throw new BadRequestException("This booking request has expired because the 15-minute window passed");
        }

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new BadRequestException("Cannot accept request with status: " + request.getStatus());
        }

        // Concurrency-safe: Acquire PESSIMISTIC_WRITE lock on Ride row
        Ride ride = rideRepository.findByIdWithLock(request.getRide().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Ride", "id", request.getRide().getId()));

        // Ownership check: Only the ride driver can accept requests
        if (!Objects.equals(ride.getDriver().getId(), currentUser.getId())) {
            throw new UnauthorizedException("Only the driver of the ride can accept booking requests");
        }

        if (ride.getStatus() != RideStatus.SCHEDULED) {
            throw new BadRequestException("Ride is not scheduled for passengers (status: " + ride.getStatus() + ")");
        }

        // Check seat availability under database lock
        if (ride.getAvailableSeats() < request.getSeatsRequested()) {
            throw new ConflictException(String.format(
                    "Insufficient seats available: requested %d, but only %d remaining",
                    request.getSeatsRequested(), ride.getAvailableSeats()
            ));
        }

        // Deduct seats
        ride.setAvailableSeats(ride.getAvailableSeats() - request.getSeatsRequested());
        rideRepository.save(ride);

        request.setStatus(RequestStatus.ACCEPTED);
        request.setRespondedAt(LocalDateTime.now());
        RideRequest saved = requestRepository.save(request);

        return mapToResponse(saved);
    }

    /**
     * Driver rejects a booking request.
     */
    @Transactional
    public BookingResponse rejectRequest(Long requestId, RejectRequest rejectDto, UserPrincipal currentUser) {
        RideRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("RideRequest", "id", requestId));

        Ride ride = request.getRide();
        if (!Objects.equals(ride.getDriver().getId(), currentUser.getId())) {
            throw new UnauthorizedException("Only the driver of the ride can reject booking requests");
        }

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new BadRequestException("Cannot reject request with status: " + request.getStatus());
        }

        request.setStatus(RequestStatus.REJECTED);
        request.setRespondedAt(LocalDateTime.now());
        if (rejectDto != null && rejectDto.getReason() != null) {
            request.setRejectionReason(rejectDto.getReason().trim());
        }

        RideRequest saved = requestRepository.save(request);
        return mapToResponse(saved);
    }

    /**
     * Passenger cancels their booking request.
     * If the request was previously ACCEPTED, reserved seats are safely returned to the Ride.
     */
    @Transactional
    public BookingResponse cancelRequest(Long requestId, UserPrincipal currentUser) {
        RideRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("RideRequest", "id", requestId));

        if (!Objects.equals(request.getPassenger().getId(), currentUser.getId())) {
            throw new UnauthorizedException("Only the passenger who booked this ride can cancel the request");
        }

        if (request.getStatus() == RequestStatus.CANCELLED ||
            request.getStatus() == RequestStatus.REJECTED ||
            request.getStatus() == RequestStatus.EXPIRED) {
            throw new BadRequestException("Cannot cancel request already in status: " + request.getStatus());
        }

        // If the booking was previously accepted, return reserved seats to the ride
        if (request.getStatus() == RequestStatus.ACCEPTED) {
            Ride ride = rideRepository.findByIdWithLock(request.getRide().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Ride", "id", request.getRide().getId()));
            ride.setAvailableSeats(ride.getAvailableSeats() + request.getSeatsRequested());
            rideRepository.save(ride);
        }

        request.setStatus(RequestStatus.CANCELLED);
        RideRequest saved = requestRepository.save(request);
        return mapToResponse(saved);
    }

    /**
     * Retrieves request by ID for authenticated passenger or driver.
     */
    @Transactional(readOnly = true)
    public BookingResponse getRequestById(Long requestId, UserPrincipal currentUser) {
        RideRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("RideRequest", "id", requestId));

        boolean isPassenger = Objects.equals(request.getPassenger().getId(), currentUser.getId());
        boolean isDriver = Objects.equals(request.getRide().getDriver().getId(), currentUser.getId());

        if (!isPassenger && !isDriver) {
            throw new UnauthorizedException("You do not have permission to view this booking request");
        }

        return mapToResponse(request);
    }

    /**
     * Returns all requests made by the current passenger.
     */
    @Transactional(readOnly = true)
    public List<BookingResponse> getMyRequests(UserPrincipal currentUser) {
        return requestRepository.findByPassengerIdOrderByRequestedAtDesc(currentUser.getId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Returns all requests for a specific ride (driver only).
     */
    @Transactional(readOnly = true)
    public List<BookingResponse> getRideRequests(Long rideId, UserPrincipal currentUser) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new ResourceNotFoundException("Ride", "id", rideId));

        if (!Objects.equals(ride.getDriver().getId(), currentUser.getId())) {
            throw new UnauthorizedException("Only the driver of this ride can view its booking requests");
        }

        return requestRepository.findByRideIdOrderByRequestedAtDesc(rideId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public BookingResponse mapToResponse(RideRequest request) {
        return new BookingResponse(
                request.getId(),
                request.getRide().getId(),
                request.getRide().getDriver().getId(),
                request.getRide().getDriver().getFullName(),
                request.getPassenger().getId(),
                request.getPassenger().getFullName(),
                request.getSeatsRequested(),
                request.getStatus(),
                request.getPickupLocationName(),
                request.getPickupLatitude(),
                request.getPickupLongitude(),
                request.getDropLocationName(),
                request.getDropLatitude(),
                request.getDropLongitude(),
                request.getRequestedAt(),
                request.getExpiresAt(),
                request.getRespondedAt(),
                request.getRejectionReason()
        );
    }
}

