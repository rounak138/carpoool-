package com.carpool.ride.service;

import com.carpool.common.exception.BadRequestException;
import com.carpool.common.exception.ResourceNotFoundException;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service managing weekly recurring schedules and automated ride instance generation.
 */
@Service
public class RideScheduleService {

    private static final Logger log = LoggerFactory.getLogger(RideScheduleService.class);

    private final RideScheduleRepository scheduleRepository;
    private final RideRepository rideRepository;
    private final UserService userService;
    private final VehicleService vehicleService;

    public RideScheduleService(RideScheduleRepository scheduleRepository,
                               RideRepository rideRepository,
                               UserService userService,
                               VehicleService vehicleService) {
        this.scheduleRepository = scheduleRepository;
        this.rideRepository = rideRepository;
        this.userService = userService;
        this.vehicleService = vehicleService;
    }

    /**
     * Creates a weekly recurring schedule and automatically materializes ride instances
     * for the upcoming 7 days.
     */
    @Transactional
    public ScheduleResponse createSchedule(CreateScheduleRequest request, String driverEmail) {
        User driver = userService.getUserEntityByEmail(driverEmail);

        if (driver.getRole() != Role.DRIVER && driver.getRole() != Role.BOTH) {
            throw new UnauthorizedException("Only registered drivers can create recurring schedules");
        }

        Vehicle vehicle = vehicleService.getVehicleEntityById(request.getVehicleId());

        if (!vehicle.getOwner().getId().equals(driver.getId())) {
            throw new UnauthorizedException("You can only schedule rides with your own vehicle");
        }

        if (request.getAvailableSeats() > vehicle.getTotalSeats()) {
            throw new BadRequestException("Available seats cannot exceed vehicle capacity: "
                    + vehicle.getTotalSeats());
        }

        if (request.getEndDate() != null && request.getStartDate() != null
                && request.getEndDate().isBefore(request.getStartDate())) {
            throw new BadRequestException("Schedule end date cannot be before start date");
        }

        RideSchedule schedule = new RideSchedule(
                driver,
                vehicle,
                request.getStartLocationName().trim(),
                request.getStartLatitude(),
                request.getStartLongitude(),
                request.getDestinationLocationName().trim(),
                request.getDestinationLatitude(),
                request.getDestinationLongitude(),
                request.getDepartureTime(),
                request.getAvailableSeats(),
                request.getRecurringDays(),
                request.getStartDate() != null ? request.getStartDate() : LocalDate.now(),
                request.getEndDate()
        );

        RideSchedule saved = scheduleRepository.save(schedule);

        // Generate ride instances for the coming week immediately upon creation
        int generatedCount = generateRidesForSchedule(saved, LocalDate.now(), 7);
        log.info("Schedule #{} created. Materialized {} ride instances.", saved.getId(), generatedCount);

        return ScheduleResponse.fromEntity(saved);
    }

    /**
     * Retrieves all recurring schedules owned by the driver.
     */
    @Transactional(readOnly = true)
    public List<ScheduleResponse> getMySchedules(String driverEmail) {
        User driver = userService.getUserEntityByEmail(driverEmail);
        return scheduleRepository.findByDriverId(driver.getId())
                .stream()
                .map(ScheduleResponse::fromEntity)
                .toList();
    }

    /**
     * Retrieves a single schedule by ID.
     */
    @Transactional(readOnly = true)
    public ScheduleResponse getScheduleById(Long id, String driverEmail) {
        RideSchedule schedule = getScheduleEntity(id);
        User driver = userService.getUserEntityByEmail(driverEmail);
        verifyOwnership(schedule, driver);
        return ScheduleResponse.fromEntity(schedule);
    }

    /**
     * Pauses recurring schedule generation.
     */
    @Transactional
    public ScheduleResponse pauseSchedule(Long id, String driverEmail) {
        RideSchedule schedule = getScheduleEntity(id);
        User driver = userService.getUserEntityByEmail(driverEmail);
        verifyOwnership(schedule, driver);

        schedule.setActive(false);
        RideSchedule updated = scheduleRepository.save(schedule);
        return ScheduleResponse.fromEntity(updated);
    }

    /**
     * Resumes recurring schedule generation and materializes upcoming instances.
     */
    @Transactional
    public ScheduleResponse resumeSchedule(Long id, String driverEmail) {
        RideSchedule schedule = getScheduleEntity(id);
        User driver = userService.getUserEntityByEmail(driverEmail);
        verifyOwnership(schedule, driver);

        schedule.setActive(true);
        RideSchedule updated = scheduleRepository.save(schedule);

        generateRidesForSchedule(updated, LocalDate.now(), 7);
        return ScheduleResponse.fromEntity(updated);
    }

    /**
     * Deletes a recurring schedule. (Existing already-materialized ride instances remain intact).
     */
    @Transactional
    public void deleteSchedule(Long id, String driverEmail) {
        RideSchedule schedule = getScheduleEntity(id);
        User driver = userService.getUserEntityByEmail(driverEmail);
        verifyOwnership(schedule, driver);

        scheduleRepository.delete(schedule);
    }

    /**
     * Generates upcoming ride instances for all active schedules across the system.
     * Invoked daily by background scheduler.
     */
    @Transactional
    public int generateRidesForAllActiveSchedules(int daysAhead) {
        List<RideSchedule> activeSchedules = scheduleRepository.findAllActiveSchedules();
        int totalGenerated = 0;
        LocalDate today = LocalDate.now();

        for (RideSchedule schedule : activeSchedules) {
            totalGenerated += generateRidesForSchedule(schedule, today, daysAhead);
        }

        return totalGenerated;
    }

    /**
     * Generates individual Ride entities for a single schedule over a target window,
     * enforcing day-of-week match, date bounds, and strict duplicate prevention.
     */
    @Transactional
    public int generateRidesForSchedule(RideSchedule schedule, LocalDate fromDate, int daysAhead) {
        if (!schedule.isActive()) {
            return 0;
        }

        int count = 0;

        for (int i = 0; i <= daysAhead; i++) {
            LocalDate targetDate = fromDate.plusDays(i);

            // Verify active date window
            if (schedule.getStartDate() != null && targetDate.isBefore(schedule.getStartDate())) {
                continue;
            }
            if (schedule.getEndDate() != null && targetDate.isAfter(schedule.getEndDate())) {
                continue;
            }

            // Verify day of week matches recurring schedule days
            if (!schedule.getRecurringDays().contains(targetDate.getDayOfWeek())) {
                continue;
            }

            LocalDateTime departureDateTime = targetDate.atTime(schedule.getDepartureTime());

            // Do not generate rides in the past
            if (departureDateTime.isBefore(LocalDateTime.now())) {
                continue;
            }

            // Prevent duplicate ride generation: Check if a ride was already generated for this schedule & timestamp
            if (rideRepository.existsByScheduleIdAndDepartureTime(schedule.getId(), departureDateTime)) {
                continue;
            }

            // Materialize the concrete Ride instance
            Ride ride = new Ride(
                    schedule.getDriver(),
                    schedule.getVehicle(),
                    schedule.getStartLocationName(),
                    schedule.getStartLatitude(),
                    schedule.getStartLongitude(),
                    schedule.getDestinationLocationName(),
                    schedule.getDestinationLatitude(),
                    schedule.getDestinationLongitude(),
                    departureDateTime,
                    schedule.getAvailableSeats()
            );
            ride.setSchedule(schedule);

            rideRepository.save(ride);
            count++;
        }

        return count;
    }

    private RideSchedule getScheduleEntity(Long id) {
        return scheduleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("RideSchedule", "id", id));
    }

    private void verifyOwnership(RideSchedule schedule, User driver) {
        if (!schedule.getDriver().getId().equals(driver.getId())) {
            throw new UnauthorizedException("You are not authorized to modify this schedule");
        }
    }
}

