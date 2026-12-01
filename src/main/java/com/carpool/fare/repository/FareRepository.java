package com.carpool.fare.repository;

import com.carpool.fare.entity.Fare;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for Fare entity.
 */
@Repository
public interface FareRepository extends JpaRepository<Fare, Long> {

    Optional<Fare> findByRequestId(Long requestId);

    List<Fare> findByPassengerIdOrderByCalculatedAtDesc(Long passengerId);

    List<Fare> findByRideIdOrderByCalculatedAtDesc(Long rideId);

    boolean existsByRequestId(Long requestId);
}

