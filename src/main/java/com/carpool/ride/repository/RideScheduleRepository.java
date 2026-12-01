package com.carpool.ride.repository;

import com.carpool.ride.entity.RideSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for recurring RideSchedule entity.
 */
@Repository
public interface RideScheduleRepository extends JpaRepository<RideSchedule, Long> {

    List<RideSchedule> findByDriverId(Long driverId);

    @Query("SELECT s FROM RideSchedule s WHERE s.active = true")
    List<RideSchedule> findAllActiveSchedules();

    Optional<RideSchedule> findByIdAndDriverId(Long id, Long driverId);
}

