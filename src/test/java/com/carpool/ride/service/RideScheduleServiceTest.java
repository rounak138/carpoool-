package com.carpool.ride.service;

import com.carpool.common.exception.UnauthorizedException;
import com.carpool.ride.dto.CreateScheduleRequest;
import com.carpool.ride.dto.ScheduleResponse;
import com.carpool.ride.entity.Ride;
import com.carpool.ride.entity.RideSchedule;
import com.carpool.ride.repository.RideRepository;
import com.carpool.ride.repository.RideScheduleRepository;
import com.carpool.user.entity.Role;
import com.carpool.user.entity.User;
import com.carpool.user.service.UserService;
import com.carpool.vehicle.entity.Vehicle;
import com.carpool.vehicle.service.VehicleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RideScheduleServiceTest {

    private RideScheduleRepository scheduleRepository;
    private RideRepository rideRepository;
    private UserService userService;
    private VehicleService vehicleService;
    private RideScheduleService scheduleService;

    @BeforeEach
    void setUp() {
        scheduleRepository = Mockito.mock(RideScheduleRepository.class);
        rideRepository = Mockito.mock(RideRepository.class);
        userService = Mockito.mock(UserService.class);
        vehicleService = Mockito.mock(VehicleService.class);

        scheduleService = new RideScheduleService(
                scheduleRepository,
                rideRepository,
                userService,
                vehicleService
        );
    }

    @Test
    @DisplayName("createSchedule should persist schedule and generate upcoming ride instances")
    void createSchedule_Success() {
        User driver = new User("driver@example.com", "hash", "Rohan Driver", "9876543210", Role.DRIVER);
        driver.setId(10L);

        Vehicle vehicle = new Vehicle(driver, "DL01AB1234", "Honda City", 4, "White");
        vehicle.setId(50L);

        Set<DayOfWeek> weekdays = Set.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY);

        CreateScheduleRequest request = new CreateScheduleRequest(
                50L,
                "Raj Nagar", 28.69, 77.43,
                "Mayur Vihar", 28.60, 77.29,
                LocalTime.of(6, 0), 3,
                weekdays,
                LocalDate.now(), null
        );

        when(userService.getUserEntityByEmail("driver@example.com")).thenReturn(driver);
        when(vehicleService.getVehicleEntityById(50L)).thenReturn(vehicle);

        RideSchedule savedSchedule = new RideSchedule(
                driver, vehicle, "Raj Nagar", 28.69, 77.43, "Mayur Vihar", 28.60, 77.29,
                LocalTime.of(6, 0), 3, weekdays, LocalDate.now(), null
        );
        savedSchedule.setId(1L);

        when(scheduleRepository.save(any(RideSchedule.class))).thenReturn(savedSchedule);
        when(rideRepository.existsByScheduleIdAndDepartureTime(any(), any())).thenReturn(false);

        ScheduleResponse response = scheduleService.createSchedule(request, "driver@example.com");

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Raj Nagar", response.getStartLocationName());
        assertEquals("Mayur Vihar", response.getDestinationLocationName());
        assertTrue(response.isActive());
        assertEquals(weekdays, response.getRecurringDays());

        // Verifies rides were saved
        verify(rideRepository, Mockito.atLeastOnce()).save(any(Ride.class));
    }

    @Test
    @DisplayName("createSchedule should throw UnauthorizedException if caller has RIDER role")
    void createSchedule_RiderRole_ThrowsUnauthorized() {
        User rider = new User("rider@example.com", "hash", "Amit Rider", "9876543210", Role.RIDER);
        rider.setId(20L);

        CreateScheduleRequest request = new CreateScheduleRequest(
                50L, "A", 28.0, 77.0, "B", 28.5, 77.5,
                LocalTime.of(8, 0), 2, Set.of(DayOfWeek.MONDAY), LocalDate.now(), null
        );

        when(userService.getUserEntityByEmail("rider@example.com")).thenReturn(rider);

        UnauthorizedException ex = assertThrows(UnauthorizedException.class,
                () -> scheduleService.createSchedule(request, "rider@example.com"));
        assertEquals("Only registered drivers can create recurring schedules", ex.getMessage());
    }

    @Test
    @DisplayName("generateRidesForSchedule should prevent duplicate ride generation")
    void generateRidesForSchedule_PreventsDuplicates() {
        User driver = new User("driver@example.com", "hash", "Rohan", "111", Role.DRIVER);
        driver.setId(10L);
        Vehicle vehicle = new Vehicle(driver, "DL01AB1234", "Honda", 4, "White");

        RideSchedule schedule = new RideSchedule(
                driver, vehicle, "A", 28.0, 77.0, "B", 28.5, 77.5,
                LocalTime.of(18, 0), 3,
                Set.of(DayOfWeek.values()), // All days
                LocalDate.now(), null
        );
        schedule.setId(100L);

        // Simulate that today's ride already exists in DB
        LocalDateTime existingTime = LocalDate.now().atTime(18, 0);
        when(rideRepository.existsByScheduleIdAndDepartureTime(eq(100L), eq(existingTime))).thenReturn(true);
        // And other days do not exist
        when(rideRepository.existsByScheduleIdAndDepartureTime(eq(100L), Mockito.argThat(t -> !t.equals(existingTime))))
                .thenReturn(false);

        int count = scheduleService.generateRidesForSchedule(schedule, LocalDate.now(), 2);

        // 3 days evaluated (today + 2 days). 1 day already exists, so 2 new rides are generated.
        assertEquals(2, count);
        verify(rideRepository, times(2)).save(any(Ride.class));
    }

    @Test
    @DisplayName("pauseSchedule should set active to false")
    void pauseSchedule_Success() {
        User driver = new User("driver@example.com", "hash", "Rohan", "111", Role.DRIVER);
        driver.setId(10L);
        Vehicle vehicle = new Vehicle(driver, "DL01AB1234", "Honda", 4, "White");

        RideSchedule schedule = new RideSchedule(
                driver, vehicle, "A", 28.0, 77.0, "B", 28.5, 77.5,
                LocalTime.of(6, 0), 3, Set.of(DayOfWeek.MONDAY), LocalDate.now(), null
        );
        schedule.setId(1L);

        when(scheduleRepository.findById(1L)).thenReturn(Optional.of(schedule));
        when(userService.getUserEntityByEmail("driver@example.com")).thenReturn(driver);
        when(scheduleRepository.save(any(RideSchedule.class))).thenReturn(schedule);

        ScheduleResponse response = scheduleService.pauseSchedule(1L, "driver@example.com");

        assertFalse(response.isActive());
        verify(scheduleRepository).save(schedule);
    }

    @Test
    @DisplayName("resumeSchedule should set active to true and generate upcoming rides")
    void resumeSchedule_Success() {
        User driver = new User("driver@example.com", "hash", "Rohan", "111", Role.DRIVER);
        driver.setId(10L);
        Vehicle vehicle = new Vehicle(driver, "DL01AB1234", "Honda", 4, "White");

        RideSchedule schedule = new RideSchedule(
                driver, vehicle, "A", 28.0, 77.0, "B", 28.5, 77.5,
                LocalTime.of(6, 0), 3, Set.of(DayOfWeek.MONDAY), LocalDate.now(), null
        );
        schedule.setId(1L);
        schedule.setActive(false);

        when(scheduleRepository.findById(1L)).thenReturn(Optional.of(schedule));
        when(userService.getUserEntityByEmail("driver@example.com")).thenReturn(driver);
        when(scheduleRepository.save(any(RideSchedule.class))).thenReturn(schedule);

        ScheduleResponse response = scheduleService.resumeSchedule(1L, "driver@example.com");

        assertTrue(response.isActive());
    }
}

