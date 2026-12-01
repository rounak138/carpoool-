package com.carpool.ride.service;

import com.carpool.common.exception.BadRequestException;
import com.carpool.common.exception.ResourceNotFoundException;
import com.carpool.common.exception.UnauthorizedException;
import com.carpool.ride.dto.CreateRideRequest;
import com.carpool.ride.dto.RideResponse;
import com.carpool.ride.dto.RoutePointDto;
import com.carpool.ride.dto.UpdateRideRequest;
import com.carpool.ride.entity.Ride;
import com.carpool.ride.entity.RideStatus;
import com.carpool.ride.entity.RoutePoint;
import com.carpool.ride.repository.RideRepository;
import com.carpool.user.entity.Role;
import com.carpool.user.entity.User;
import com.carpool.user.service.UserService;
import com.carpool.vehicle.entity.Vehicle;
import com.carpool.vehicle.service.VehicleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * Service managing ride creation, route waypoints, updates, cancellations, and searches.
 */
@Service
public class RideService {

    private final RideRepository rideRepository;
    private final UserService userService;
    private final VehicleService vehicleService;

    public RideService(RideRepository rideRepository,
                       UserService userService,
                       VehicleService vehicleService) {
        this.rideRepository = rideRepository;
        this.userService = userService;
        this.vehicleService = vehicleService;
    }

    /**
     * Posts a new ride instance with origin, destination, seats, and optional waypoints.
     */
    @Transactional
    public RideResponse createRide(CreateRideRequest request, String driverEmail) {
        User driver = userService.getUserEntityByEmail(driverEmail);

        if (driver.getRole() != Role.DRIVER && driver.getRole() != Role.BOTH) {
            throw new UnauthorizedException("Only registered drivers can post rides");
        }

        Vehicle vehicle = vehicleService.getVehicleEntityById(request.getVehicleId());

        if (!vehicle.getOwner().getId().equals(driver.getId())) {
            throw new UnauthorizedException("You can only post rides using your own vehicle");
        }

        if (request.getAvailableSeats() > vehicle.getTotalSeats()) {
            throw new BadRequestException("Available seats cannot exceed vehicle total capacity of "
                    + vehicle.getTotalSeats());
        }

        if (request.getDepartureTime().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Departure time must be in the future");
        }

        Ride ride = new Ride(
                driver,
                vehicle,
                request.getStartLocationName().trim(),
                request.getStartLatitude(),
                request.getStartLongitude(),
                request.getDestinationLocationName().trim(),
                request.getDestinationLatitude(),
                request.getDestinationLongitude(),
                request.getDepartureTime(),
                request.getAvailableSeats()
        );

        if (request.getWaypoints() != null && !request.getWaypoints().isEmpty()) {
            int seq = 1;
            for (RoutePointDto wpDto : request.getWaypoints()) {
                RoutePoint point = new RoutePoint(
                        wpDto.getSequenceOrder() != null ? wpDto.getSequenceOrder() : seq++,
                        wpDto.getLocationName() != null ? wpDto.getLocationName().trim() : "Waypoint " + seq,
                        wpDto.getLatitude(),
                        wpDto.getLongitude()
                );
                ride.addWaypoint(point);
            }
        }

        Ride savedRide = rideRepository.save(ride);
        return RideResponse.fromEntity(savedRide);
    }

    /**
     * Retrieves ride details by ID.
     */
    @Transactional(readOnly = true)
    public RideResponse getRideById(Long rideId) {
        Ride ride = getRideEntityById(rideId);
        return RideResponse.fromEntity(ride);
    }

    /**
     * Retrieves all rides posted by the authenticated driver.
     */
    @Transactional(readOnly = true)
    public List<RideResponse> getDriverRides(String driverEmail) {
        User driver = userService.getUserEntityByEmail(driverEmail);
        return rideRepository.findByDriverIdOrderByDepartureTimeDesc(driver.getId())
                .stream()
                .map(RideResponse::fromEntity)
                .toList();
    }

    /**
     * Searches rides by destination substring and target calendar date.
     */
    @Transactional(readOnly = true)
    public List<RideResponse> searchRides(String destination, LocalDate date) {
        LocalDateTime startTime = date.atStartOfDay();
        LocalDateTime endTime = date.atTime(LocalTime.MAX);

        return rideRepository.searchRides(destination, startTime, endTime, RideStatus.SCHEDULED)
                .stream()
                .map(RideResponse::fromEntity)
                .toList();
    }

    /**
     * Updates departure time or available seats of a scheduled ride.
     */
    @Transactional
    public RideResponse updateRide(Long rideId, UpdateRideRequest request, String driverEmail) {
        Ride ride = getRideEntityById(rideId);
        User driver = userService.getUserEntityByEmail(driverEmail);

        verifyRideOwnership(ride, driver);

        if (ride.getStatus() != RideStatus.SCHEDULED) {
            throw new BadRequestException("Cannot update a ride with status: " + ride.getStatus());
        }

        if (request.getDepartureTime() != null) {
            if (request.getDepartureTime().isBefore(LocalDateTime.now())) {
                throw new BadRequestException("Departure time must be in the future");
            }
            ride.setDepartureTime(request.getDepartureTime());
        }

        if (request.getAvailableSeats() != null) {
            if (request.getAvailableSeats() > ride.getVehicle().getTotalSeats()) {
                throw new BadRequestException("Available seats cannot exceed vehicle capacity: "
                        + ride.getVehicle().getTotalSeats());
            }
            ride.setAvailableSeats(request.getAvailableSeats());
        }

        Ride updated = rideRepository.save(ride);
        return RideResponse.fromEntity(updated);
    }

    /**
     * Cancels a ride. Enforces driver ownership.
     */
    @Transactional
    public void cancelRide(Long rideId, String driverEmail) {
        Ride ride = getRideEntityById(rideId);
        User driver = userService.getUserEntityByEmail(driverEmail);

        verifyRideOwnership(ride, driver);

        if (ride.getStatus() == RideStatus.COMPLETED || ride.getStatus() == RideStatus.CANCELLED) {
            throw new BadRequestException("Ride is already " + ride.getStatus());
        }

        ride.setStatus(RideStatus.CANCELLED);
        rideRepository.save(ride);
    }

    /**
     * Returns remaining available seats for a specific ride.
     */
    @Transactional(readOnly = true)
    public Integer getAvailableSeats(Long rideId) {
        Ride ride = getRideEntityById(rideId);
        return ride.getAvailableSeats();
    }

    /**
     * Internal entity loader for matching and booking services.
     */
    @Transactional(readOnly = true)
    public Ride getRideEntityById(Long rideId) {
        return rideRepository.findById(rideId)
                .orElseThrow(() -> new ResourceNotFoundException("Ride", "id", rideId));
    }

    /**
     * Acquires a pessimistic write lock on the Ride row for concurrency-safe booking.
     */
    @Transactional
    public Ride getRideEntityByIdWithLock(Long rideId) {
        return rideRepository.findByIdWithLock(rideId)
                .orElseThrow(() -> new ResourceNotFoundException("Ride", "id", rideId));
    }

    private void verifyRideOwnership(Ride ride, User user) {
        if (!ride.getDriver().getId().equals(user.getId())) {
            throw new UnauthorizedException("You are not authorized to modify this ride");
        }
    }
}

