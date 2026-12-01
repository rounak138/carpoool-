package com.carpool.ride.service;

import com.carpool.common.exception.BadRequestException;
import com.carpool.common.exception.UnauthorizedException;
import com.carpool.ride.dto.CreateRideRequest;
import com.carpool.ride.dto.RideResponse;
import com.carpool.ride.dto.RoutePointDto;
import com.carpool.ride.dto.UpdateRideRequest;
import com.carpool.ride.entity.Ride;
import com.carpool.ride.entity.RideStatus;
import com.carpool.ride.repository.RideRepository;
import com.carpool.user.entity.Role;
import com.carpool.user.entity.User;
import com.carpool.user.service.UserService;
import com.carpool.vehicle.entity.Vehicle;
import com.carpool.vehicle.service.VehicleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RideServiceTest {

    private RideRepository rideRepository;
    private UserService userService;
    private VehicleService vehicleService;
    private RideService rideService;

    @BeforeEach
    void setUp() {
        rideRepository = Mockito.mock(RideRepository.class);
        userService = Mockito.mock(UserService.class);
        vehicleService = Mockito.mock(VehicleService.class);
        rideService = new RideService(rideRepository, userService, vehicleService);
    }

    @Test
    @DisplayName("createRide should post ride successfully when driver owns vehicle and seats are valid")
    void createRide_Success() {
        User driver = new User("driver@example.com", "hash", "Rohan Driver", "9876543210", Role.DRIVER);
        driver.setId(10L);

        Vehicle vehicle = new Vehicle(driver, "DL01AB1234", "Honda City", 4, "White");
        vehicle.setId(50L);

        CreateRideRequest request = new CreateRideRequest(
                50L,
                "Raj Nagar", 28.69, 77.43,
                "Mayur Vihar", 28.60, 77.29,
                LocalDateTime.now().plusDays(1),
                3,
                List.of(new RoutePointDto(1, "Akshardham", 28.61, 77.30))
        );

        when(userService.getUserEntityByEmail("driver@example.com")).thenReturn(driver);
        when(vehicleService.getVehicleEntityById(50L)).thenReturn(vehicle);

        Ride savedRide = new Ride(
                driver, vehicle,
                "Raj Nagar", 28.69, 77.43,
                "Mayur Vihar", 28.60, 77.29,
                request.getDepartureTime(), 3
        );
        savedRide.setId(100L);

        when(rideRepository.save(any(Ride.class))).thenReturn(savedRide);

        RideResponse response = rideService.createRide(request, "driver@example.com");

        assertNotNull(response);
        assertEquals(100L, response.getId());
        assertEquals("Raj Nagar", response.getStartLocationName());
        assertEquals("Mayur Vihar", response.getDestinationLocationName());
        assertEquals(3, response.getAvailableSeats());
        assertEquals(RideStatus.SCHEDULED, response.getStatus());
    }

    @Test
    @DisplayName("createRide should throw UnauthorizedException if caller has RIDER role")
    void createRide_RiderRole_ThrowsUnauthorized() {
        User rider = new User("rider@example.com", "hash", "Amit Rider", "9876543210", Role.RIDER);
        rider.setId(20L);

        CreateRideRequest request = new CreateRideRequest(
                50L, "A", 28.0, 77.0, "B", 28.5, 77.5, LocalDateTime.now().plusDays(1), 2, null
        );

        when(userService.getUserEntityByEmail("rider@example.com")).thenReturn(rider);

        UnauthorizedException ex = assertThrows(UnauthorizedException.class,
                () -> rideService.createRide(request, "rider@example.com"));
        assertEquals("Only registered drivers can post rides", ex.getMessage());
    }

    @Test
    @DisplayName("createRide should throw UnauthorizedException if vehicle does not belong to driver")
    void createRide_VehicleNotOwned_ThrowsUnauthorized() {
        User driver = new User("driver@example.com", "hash", "Rohan Driver", "9876543210", Role.DRIVER);
        driver.setId(10L);

        User otherUser = new User("other@example.com", "hash", "Other", "111", Role.DRIVER);
        otherUser.setId(99L);

        Vehicle otherVehicle = new Vehicle(otherUser, "DL01XY9999", "Sedan", 4, "Red");
        otherVehicle.setId(88L);

        CreateRideRequest request = new CreateRideRequest(
                88L, "A", 28.0, 77.0, "B", 28.5, 77.5, LocalDateTime.now().plusDays(1), 2, null
        );

        when(userService.getUserEntityByEmail("driver@example.com")).thenReturn(driver);
        when(vehicleService.getVehicleEntityById(88L)).thenReturn(otherVehicle);

        UnauthorizedException ex = assertThrows(UnauthorizedException.class,
                () -> rideService.createRide(request, "driver@example.com"));
        assertEquals("You can only post rides using your own vehicle", ex.getMessage());
    }

    @Test
    @DisplayName("createRide should throw BadRequestException if available seats exceed vehicle total capacity")
    void createRide_SeatsExceedCapacity_ThrowsBadRequest() {
        User driver = new User("driver@example.com", "hash", "Rohan Driver", "9876543210", Role.DRIVER);
        driver.setId(10L);

        Vehicle vehicle = new Vehicle(driver, "DL01AB1234", "Hatchback", 4, "White");
        vehicle.setId(50L);

        CreateRideRequest request = new CreateRideRequest(
                50L, "A", 28.0, 77.0, "B", 28.5, 77.5, LocalDateTime.now().plusDays(1), 6, null
        );

        when(userService.getUserEntityByEmail("driver@example.com")).thenReturn(driver);
        when(vehicleService.getVehicleEntityById(50L)).thenReturn(vehicle);

        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> rideService.createRide(request, "driver@example.com"));
        assertEquals("Available seats cannot exceed vehicle total capacity of 4", ex.getMessage());
    }

    @Test
    @DisplayName("updateRide should allow modifying departure time and seats for scheduled ride")
    void updateRide_Success() {
        User driver = new User("driver@example.com", "hash", "Rohan Driver", "9876543210", Role.DRIVER);
        driver.setId(10L);

        Vehicle vehicle = new Vehicle(driver, "DL01AB1234", "Honda City", 4, "White");
        vehicle.setId(50L);

        Ride ride = new Ride(driver, vehicle, "A", 28.0, 77.0, "B", 28.5, 77.5,
                LocalDateTime.now().plusDays(1), 2);
        ride.setId(1L);

        when(rideRepository.findById(1L)).thenReturn(Optional.of(ride));
        when(userService.getUserEntityByEmail("driver@example.com")).thenReturn(driver);
        when(rideRepository.save(any(Ride.class))).thenReturn(ride);

        UpdateRideRequest updateReq = new UpdateRideRequest(LocalDateTime.now().plusDays(2), 3);

        RideResponse response = rideService.updateRide(1L, updateReq, "driver@example.com");

        assertNotNull(response);
        assertEquals(3, ride.getAvailableSeats());
    }

    @Test
    @DisplayName("cancelRide should set ride status to CANCELLED")
    void cancelRide_Success() {
        User driver = new User("driver@example.com", "hash", "Rohan Driver", "9876543210", Role.DRIVER);
        driver.setId(10L);

        Vehicle vehicle = new Vehicle(driver, "DL01AB1234", "Honda City", 4, "White");
        vehicle.setId(50L);

        Ride ride = new Ride(driver, vehicle, "A", 28.0, 77.0, "B", 28.5, 77.5,
                LocalDateTime.now().plusDays(1), 2);
        ride.setId(1L);

        when(rideRepository.findById(1L)).thenReturn(Optional.of(ride));
        when(userService.getUserEntityByEmail("driver@example.com")).thenReturn(driver);

        rideService.cancelRide(1L, "driver@example.com");

        assertEquals(RideStatus.CANCELLED, ride.getStatus());
        verify(rideRepository).save(ride);
    }

    @Test
    @DisplayName("getAvailableSeats should return current seat count")
    void getAvailableSeats_Success() {
        User driver = new User("driver@example.com", "hash", "Rohan Driver", "9876543210", Role.DRIVER);
        Vehicle vehicle = new Vehicle(driver, "DL01AB1234", "Honda City", 4, "White");
        Ride ride = new Ride(driver, vehicle, "A", 28.0, 77.0, "B", 28.5, 77.5,
                LocalDateTime.now().plusDays(1), 3);
        ride.setId(1L);

        when(rideRepository.findById(1L)).thenReturn(Optional.of(ride));

        Integer seats = rideService.getAvailableSeats(1L);
        assertEquals(3, seats);
    }
}

