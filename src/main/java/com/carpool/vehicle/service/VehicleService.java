package com.carpool.vehicle.service;

import com.carpool.common.exception.ConflictException;
import com.carpool.common.exception.ResourceNotFoundException;
import com.carpool.common.exception.UnauthorizedException;
import com.carpool.user.entity.Role;
import com.carpool.user.entity.User;
import com.carpool.user.service.UserService;
import com.carpool.vehicle.dto.VehicleRequest;
import com.carpool.vehicle.dto.VehicleResponse;
import com.carpool.vehicle.entity.Vehicle;
import com.carpool.vehicle.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service managing vehicle registration, modification, ownership checks, and queries.
 */
@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final UserService userService;

    public VehicleService(VehicleRepository vehicleRepository, UserService userService) {
        this.vehicleRepository = vehicleRepository;
        this.userService = userService;
    }

    /**
     * Registers a new vehicle for the authenticated driver.
     */
    @Transactional
    public VehicleResponse createVehicle(VehicleRequest request, String ownerEmail) {
        User owner = userService.getUserEntityByEmail(ownerEmail);

        if (owner.getRole() != Role.DRIVER && owner.getRole() != Role.BOTH) {
            throw new UnauthorizedException("Only registered drivers can add vehicles");
        }

        String normalizedRegNumber = request.getRegistrationNumber().trim().toUpperCase();

        if (vehicleRepository.existsByRegistrationNumber(normalizedRegNumber)) {
            throw new ConflictException("Vehicle with registration number already exists: " + normalizedRegNumber);
        }

        Vehicle vehicle = new Vehicle(
                owner,
                normalizedRegNumber,
                request.getModel().trim(),
                request.getTotalSeats(),
                request.getColor() != null ? request.getColor().trim() : null
        );

        Vehicle saved = vehicleRepository.save(vehicle);
        return VehicleResponse.fromEntity(saved);
    }

    /**
     * Retrieves vehicle by ID.
     */
    @Transactional(readOnly = true)
    public VehicleResponse getVehicleById(Long vehicleId) {
        Vehicle vehicle = getVehicleEntityById(vehicleId);
        return VehicleResponse.fromEntity(vehicle);
    }

    /**
     * Retrieves all vehicles owned by the authenticated driver.
     */
    @Transactional(readOnly = true)
    public List<VehicleResponse> getMyVehicles(String ownerEmail) {
        User owner = userService.getUserEntityByEmail(ownerEmail);
        return vehicleRepository.findByOwnerId(owner.getId())
                .stream()
                .map(VehicleResponse::fromEntity)
                .toList();
    }

    /**
     * Updates vehicle details. Enforces that only the owner can modify their vehicle.
     */
    @Transactional
    public VehicleResponse updateVehicle(Long vehicleId, VehicleRequest request, String ownerEmail) {
        Vehicle vehicle = getVehicleEntityById(vehicleId);
        User owner = userService.getUserEntityByEmail(ownerEmail);

        verifyVehicleOwnership(vehicle, owner);

        String normalizedRegNumber = request.getRegistrationNumber().trim().toUpperCase();

        if (vehicleRepository.existsByRegistrationNumberAndIdNot(normalizedRegNumber, vehicleId)) {
            throw new ConflictException("Vehicle registration number is already in use: " + normalizedRegNumber);
        }

        vehicle.setRegistrationNumber(normalizedRegNumber);
        vehicle.setModel(request.getModel().trim());
        vehicle.setTotalSeats(request.getTotalSeats());
        vehicle.setColor(request.getColor() != null ? request.getColor().trim() : null);

        Vehicle updated = vehicleRepository.save(vehicle);
        return VehicleResponse.fromEntity(updated);
    }

    /**
     * Deletes vehicle. Enforces that only the owner can delete their vehicle.
     */
    @Transactional
    public void deleteVehicle(Long vehicleId, String ownerEmail) {
        Vehicle vehicle = getVehicleEntityById(vehicleId);
        User owner = userService.getUserEntityByEmail(ownerEmail);

        verifyVehicleOwnership(vehicle, owner);

        vehicleRepository.delete(vehicle);
    }

    /**
     * Internal helper to load Vehicle entity by ID for downstream modules (e.g. Ride).
     */
    @Transactional(readOnly = true)
    public Vehicle getVehicleEntityById(Long vehicleId) {
        return vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle", "id", vehicleId));
    }

    private void verifyVehicleOwnership(Vehicle vehicle, User user) {
        if (!vehicle.getOwner().getId().equals(user.getId())) {
            throw new UnauthorizedException("You are not authorized to modify this vehicle");
        }
    }
}

