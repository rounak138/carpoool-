package com.carpool.vehicle.service;

import com.carpool.common.exception.ConflictException;
import com.carpool.common.exception.UnauthorizedException;
import com.carpool.user.entity.Role;
import com.carpool.user.entity.User;
import com.carpool.user.service.UserService;
import com.carpool.vehicle.dto.VehicleRequest;
import com.carpool.vehicle.dto.VehicleResponse;
import com.carpool.vehicle.entity.Vehicle;
import com.carpool.vehicle.repository.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class VehicleServiceTest {

    private VehicleRepository vehicleRepository;
    private UserService userService;
    private VehicleService vehicleService;

    @BeforeEach
    void setUp() {
        vehicleRepository = Mockito.mock(VehicleRepository.class);
        userService = Mockito.mock(UserService.class);
        vehicleService = new VehicleService(vehicleRepository, userService);
    }

    @Test
    @DisplayName("createVehicle should register vehicle when user is DRIVER")
    void createVehicle_Success() {
        User driver = new User("driver@example.com", "hash", "Rohan Driver", "9876543210", Role.DRIVER);
        driver.setId(10L);

        VehicleRequest request = new VehicleRequest("DL01AB1234", "Honda City", 4, "White");

        when(userService.getUserEntityByEmail("driver@example.com")).thenReturn(driver);
        when(vehicleRepository.existsByRegistrationNumber("DL01AB1234")).thenReturn(false);

        Vehicle savedVehicle = new Vehicle(driver, "DL01AB1234", "Honda City", 4, "White");
        savedVehicle.setId(100L);
        when(vehicleRepository.save(any(Vehicle.class))).thenReturn(savedVehicle);

        VehicleResponse response = vehicleService.createVehicle(request, "driver@example.com");

        assertNotNull(response);
        assertEquals(100L, response.getId());
        assertEquals("DL01AB1234", response.getRegistrationNumber());
        assertEquals("Honda City", response.getModel());
        assertEquals(4, response.getTotalSeats());
        assertEquals(10L, response.getOwnerId());
    }

    @Test
    @DisplayName("createVehicle should throw UnauthorizedException when user has RIDER role")
    void createVehicle_RiderRole_ThrowsUnauthorized() {
        User rider = new User("rider@example.com", "hash", "Amit Rider", "9876543210", Role.RIDER);
        rider.setId(20L);

        VehicleRequest request = new VehicleRequest("DL01AB1234", "Honda City", 4, "White");

        when(userService.getUserEntityByEmail("rider@example.com")).thenReturn(rider);

        UnauthorizedException ex = assertThrows(UnauthorizedException.class,
                () -> vehicleService.createVehicle(request, "rider@example.com"));
        assertEquals("Only registered drivers can add vehicles", ex.getMessage());
    }

    @Test
    @DisplayName("createVehicle should throw ConflictException if registration number already exists")
    void createVehicle_DuplicatePlate_ThrowsConflict() {
        User driver = new User("driver@example.com", "hash", "Rohan Driver", "9876543210", Role.DRIVER);
        driver.setId(10L);

        VehicleRequest request = new VehicleRequest("DL01AB1234", "Honda City", 4, "White");

        when(userService.getUserEntityByEmail("driver@example.com")).thenReturn(driver);
        when(vehicleRepository.existsByRegistrationNumber("DL01AB1234")).thenReturn(true);

        ConflictException ex = assertThrows(ConflictException.class,
                () -> vehicleService.createVehicle(request, "driver@example.com"));
        assertEquals("Vehicle with registration number already exists: DL01AB1234", ex.getMessage());
    }

    @Test
    @DisplayName("updateVehicle should throw UnauthorizedException when caller is not the owner")
    void updateVehicle_NonOwner_ThrowsUnauthorized() {
        User owner = new User("owner@example.com", "hash", "Owner", "111", Role.DRIVER);
        owner.setId(1L);

        User attacker = new User("attacker@example.com", "hash", "Attacker", "222", Role.DRIVER);
        attacker.setId(2L);

        Vehicle vehicle = new Vehicle(owner, "DL01AB1234", "Honda City", 4, "White");
        vehicle.setId(50L);

        when(vehicleRepository.findById(50L)).thenReturn(Optional.of(vehicle));
        when(userService.getUserEntityByEmail("attacker@example.com")).thenReturn(attacker);

        VehicleRequest updateReq = new VehicleRequest("DL01AB1234", "Honda City Mod", 4, "Black");

        UnauthorizedException ex = assertThrows(UnauthorizedException.class,
                () -> vehicleService.updateVehicle(50L, updateReq, "attacker@example.com"));
        assertEquals("You are not authorized to modify this vehicle", ex.getMessage());
    }

    @Test
    @DisplayName("deleteVehicle should remove vehicle if caller is the owner")
    void deleteVehicle_Success() {
        User owner = new User("owner@example.com", "hash", "Owner", "111", Role.DRIVER);
        owner.setId(1L);

        Vehicle vehicle = new Vehicle(owner, "DL01AB1234", "Honda City", 4, "White");
        vehicle.setId(50L);

        when(vehicleRepository.findById(50L)).thenReturn(Optional.of(vehicle));
        when(userService.getUserEntityByEmail("owner@example.com")).thenReturn(owner);

        vehicleService.deleteVehicle(50L, "owner@example.com");

        verify(vehicleRepository).delete(vehicle);
    }

    @Test
    @DisplayName("getMyVehicles should return list of vehicles owned by caller")
    void getMyVehicles_Success() {
        User owner = new User("owner@example.com", "hash", "Owner", "111", Role.DRIVER);
        owner.setId(1L);

        Vehicle v1 = new Vehicle(owner, "DL01AB1234", "Honda City", 4, "White");
        v1.setId(101L);

        when(userService.getUserEntityByEmail("owner@example.com")).thenReturn(owner);
        when(vehicleRepository.findByOwnerId(1L)).thenReturn(List.of(v1));

        List<VehicleResponse> list = vehicleService.getMyVehicles("owner@example.com");

        assertEquals(1, list.size());
        assertEquals("DL01AB1234", list.get(0).getRegistrationNumber());
    }
}

