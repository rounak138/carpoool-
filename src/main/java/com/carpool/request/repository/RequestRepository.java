package com.carpool.request.repository;

import com.carpool.request.entity.RideRequest;
import com.carpool.request.entity.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * Spring Data JPA repository for RideRequest entity.
 */
@Repository
public interface RequestRepository extends JpaRepository<RideRequest, Long> {

    List<RideRequest> findByPassengerIdOrderByRequestedAtDesc(Long passengerId);

    List<RideRequest> findByRideIdOrderByRequestedAtDesc(Long rideId);

    List<RideRequest> findByRideIdAndStatus(Long rideId, RequestStatus status);

    /**
     * Prevents duplicate active requests by the same passenger on the same ride.
     */
    boolean existsByRideIdAndPassengerIdAndStatusIn(Long rideId, Long passengerId, Collection<RequestStatus> statuses);

    /**
     * Used by the automatic expiration worker to inspect pending requests that exceeded SLA.
     */
    @Query("SELECT r FROM RideRequest r WHERE r.status = :status AND r.expiresAt <= :now")
    List<RideRequest> findExpiredPendingRequests(@Param("status") RequestStatus status, @Param("now") LocalDateTime now);

    /**
     * Concurrency-safe bulk update marking all expired pending requests in a single database roundtrip.
     */
    @Modifying(clearAutomatically = true)
    @Query("UPDATE RideRequest r SET r.status = :newStatus WHERE r.status = :pendingStatus AND r.expiresAt <= :now")
    int bulkExpirePendingRequests(@Param("pendingStatus") RequestStatus pendingStatus,
                                  @Param("newStatus") RequestStatus newStatus,
                                  @Param("now") LocalDateTime now);
}

