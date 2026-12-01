package com.carpool.ride.repository;

import com.carpool.ride.entity.Ride;
import com.carpool.ride.entity.RideStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for Ride entity.
 */
@Repository
public interface RideRepository extends JpaRepository<Ride, Long> {

    List<Ride> findByDriverIdOrderByDepartureTimeDesc(Long driverId);

    boolean existsByScheduleIdAndDepartureTime(Long scheduleId, LocalDateTime departureTime);

    @Query("SELECT r FROM Ride r WHERE r.status = :status " +
           "AND LOWER(r.destinationLocationName) LIKE LOWER(CONCAT('%', :destination, '%')) " +
           "AND r.departureTime BETWEEN :startTime AND :endTime " +
           "ORDER BY r.departureTime ASC")
    List<Ride> searchRides(
            @Param("destination") String destination,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("status") RideStatus status
    );

    @Query("SELECT r FROM Ride r LEFT JOIN FETCH r.waypoints WHERE r.status = :status " +
           "AND r.availableSeats >= :minSeats " +
           "AND r.departureTime BETWEEN :fromTime AND :toTime")
    List<Ride> findActiveRidesInTimeWindow(
            @Param("fromTime") LocalDateTime fromTime,
            @Param("toTime") LocalDateTime toTime,
            @Param("minSeats") Integer minSeats,
            @Param("status") RideStatus status
    );

    /**
     * Acquires a pessimistic write lock (SELECT ... FOR UPDATE)
     * to prevent race conditions during seat reservations.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Ride r WHERE r.id = :rideId")
    Optional<Ride> findByIdWithLock(@Param("rideId") Long rideId);
}

