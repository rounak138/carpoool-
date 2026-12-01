package com.carpool.request.service;

import com.carpool.common.exception.BadRequestException;
import com.carpool.common.exception.ConflictException;
import com.carpool.common.exception.UnauthorizedException;
import com.carpool.request.dto.BookingResponse;
import com.carpool.request.dto.CreateBookingRequest;
import com.carpool.request.dto.RejectRequest;
import com.carpool.request.entity.RequestStatus;
import com.carpool.request.entity.RideRequest;
import com.carpool.request.repository.RequestRepository;
import com.carpool.ride.entity.Ride;
import com.carpool.ride.entity.RideStatus;
import com.carpool.ride.repository.RideRepository;
import com.carpool.security.service.UserPrincipal;
import com.carpool.user.entity.Role;
import com.carpool.user.entity.User;
import com.carpool.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RequestServiceTest {

    @Mock
    private RequestRepository requestRepository;

    @Mock
    private RideRepository rideRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private RequestService requestService;

    private User driver;
    private User passenger;
    private UserPrincipal driverPrincipal;
    private UserPrincipal passengerPrincipal;
    private Ride ride;

    @BeforeEach
    void setUp() {
        driver = new User("driver@carpool.com", "encodedPass", "Rohan Driver", "+919876543210", Role.DRIVER);
        driver.setId(1L);

        passenger = new User("passenger@carpool.com", "encodedPass", "Amit Passenger", "+919876543211", Role.RIDER);
        passenger.setId(2L);

        driverPrincipal = UserPrincipal.create(driver);
        passengerPrincipal = UserPrincipal.create(passenger);

        ride = new Ride(
                driver, null,
                "Raj Nagar", 28.6942, 77.4378,
                "Mayur Vihar", 28.6083, 77.2954,
                LocalDateTime.now().plusDays(1),
                3
        );
        ride.setId(100L);
    }

    @Test
    @DisplayName("createRequest: Passenger successfully submits a booking request")
    void createRequest_Success() {
        CreateBookingRequest dto = new CreateBookingRequest(
                100L, 2, "Raj Nagar Gate", 28.6940, 77.4370, "Mayur Vihar Ph 1", 28.6080, 77.2950
        );

        when(userRepository.findById(2L)).thenReturn(Optional.of(passenger));
        when(rideRepository.findById(100L)).thenReturn(Optional.of(ride));
        when(requestRepository.existsByRideIdAndPassengerIdAndStatusIn(eq(100L), eq(2L), any())).thenReturn(false);
        when(requestRepository.save(any(RideRequest.class))).thenAnswer(invocation -> {
            RideRequest r = invocation.getArgument(0);
            r.setId(500L);
            return r;
        });

        BookingResponse response = requestService.createRequest(dto, passengerPrincipal);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(500L);
        assertThat(response.getStatus()).isEqualTo(RequestStatus.PENDING);
        assertThat(response.getSeatsRequested()).isEqualTo(2);
        assertThat(response.getDriverName()).isEqualTo("Rohan Driver");
        assertThat(response.getPassengerName()).isEqualTo("Amit Passenger");
        assertThat(response.getExpiresAt()).isAfter(response.getRequestedAt());
    }

    @Test
    @DisplayName("createRequest: Driver cannot book seats on their own ride")
    void createRequest_DriverCannotBookOwnRide() {
        CreateBookingRequest dto = new CreateBookingRequest(100L, 1, null, null, null, null, null, null);

        when(userRepository.findById(1L)).thenReturn(Optional.of(driver));
        when(rideRepository.findById(100L)).thenReturn(Optional.of(ride));

        assertThatThrownBy(() -> requestService.createRequest(dto, driverPrincipal))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Driver cannot request a seat on their own ride");
    }

    @Test
    @DisplayName("createRequest: Fails if passenger already has an active booking request")
    void createRequest_DuplicateActiveRequest_ThrowsConflict() {
        CreateBookingRequest dto = new CreateBookingRequest(100L, 1, null, null, null, null, null, null);

        when(userRepository.findById(2L)).thenReturn(Optional.of(passenger));
        when(rideRepository.findById(100L)).thenReturn(Optional.of(ride));
        when(requestRepository.existsByRideIdAndPassengerIdAndStatusIn(eq(100L), eq(2L), any())).thenReturn(true);

        assertThatThrownBy(() -> requestService.createRequest(dto, passengerPrincipal))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already have an active request");
    }

    @Test
    @DisplayName("acceptRequest: Driver accepts request, decrements seats with pessimistic lock")
    void acceptRequest_Success() {
        RideRequest request = new RideRequest(
                ride, passenger, 2, "Raj Nagar", 28.69, 77.43, "Mayur Vihar", 28.60, 77.29,
                LocalDateTime.now(), LocalDateTime.now().plusMinutes(15)
        );
        request.setId(500L);

        when(requestRepository.findById(500L)).thenReturn(Optional.of(request));
        when(rideRepository.findByIdWithLock(100L)).thenReturn(Optional.of(ride));
        when(requestRepository.save(any(RideRequest.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BookingResponse response = requestService.acceptRequest(500L, driverPrincipal);

        assertThat(response.getStatus()).isEqualTo(RequestStatus.ACCEPTED);
        assertThat(response.getRespondedAt()).isNotNull();
        // Ride had 3 seats, requested 2 -> remaining 1
        assertThat(ride.getAvailableSeats()).isEqualTo(1);
        verify(rideRepository).save(ride);
    }

    @Test
    @DisplayName("acceptRequest: Fails with ConflictException when insufficient seats remain")
    void acceptRequest_InsufficientSeats_ThrowsConflict() {
        RideRequest request = new RideRequest(
                ride, passenger, 4, "Raj Nagar", 28.69, 77.43, "Mayur Vihar", 28.60, 77.29,
                LocalDateTime.now(), LocalDateTime.now().plusMinutes(15)
        );
        request.setId(500L);

        when(requestRepository.findById(500L)).thenReturn(Optional.of(request));
        when(rideRepository.findByIdWithLock(100L)).thenReturn(Optional.of(ride));

        // Available is 3, requested 4
        assertThatThrownBy(() -> requestService.acceptRequest(500L, driverPrincipal))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Insufficient seats available");
    }

    @Test
    @DisplayName("acceptRequest: Non-driver cannot accept booking request")
    void acceptRequest_NonDriver_ThrowsUnauthorized() {
        RideRequest request = new RideRequest(
                ride, passenger, 1, "Raj Nagar", 28.69, 77.43, "Mayur Vihar", 28.60, 77.29,
                LocalDateTime.now(), LocalDateTime.now().plusMinutes(15)
        );
        request.setId(500L);

        when(requestRepository.findById(500L)).thenReturn(Optional.of(request));
        when(rideRepository.findByIdWithLock(100L)).thenReturn(Optional.of(ride));

        // Passenger tries to accept
        assertThatThrownBy(() -> requestService.acceptRequest(500L, passengerPrincipal))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessageContaining("Only the driver of the ride can accept");
    }

    @Test
    @DisplayName("acceptRequest: Fails if 15-minute SLA expiration window passed")
    void acceptRequest_ExpiredRequest_ThrowsBadRequest() {
        RideRequest request = new RideRequest(
                ride, passenger, 1, "Raj Nagar", 28.69, 77.43, "Mayur Vihar", 28.60, 77.29,
                LocalDateTime.now().minusMinutes(20), LocalDateTime.now().minusMinutes(5)
        );
        request.setId(500L);

        when(requestRepository.findById(500L)).thenReturn(Optional.of(request));

        assertThatThrownBy(() -> requestService.acceptRequest(500L, driverPrincipal))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("expired because the 15-minute window passed");

        assertThat(request.getStatus()).isEqualTo(RequestStatus.EXPIRED);
        verify(requestRepository).save(request);
    }

    @Test
    @DisplayName("rejectRequest: Driver rejects request with reason")
    void rejectRequest_Success() {
        RideRequest request = new RideRequest(
                ride, passenger, 1, "Raj Nagar", 28.69, 77.43, "Mayur Vihar", 28.60, 77.29,
                LocalDateTime.now(), LocalDateTime.now().plusMinutes(15)
        );
        request.setId(500L);

        when(requestRepository.findById(500L)).thenReturn(Optional.of(request));
        when(requestRepository.save(any(RideRequest.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BookingResponse response = requestService.rejectRequest(500L, new RejectRequest("Route full"), driverPrincipal);

        assertThat(response.getStatus()).isEqualTo(RequestStatus.REJECTED);
        assertThat(response.getRejectionReason()).isEqualTo("Route full");
        assertThat(response.getRespondedAt()).isNotNull();
    }

    @Test
    @DisplayName("cancelRequest: Passenger cancels PENDING request without modifying seats")
    void cancelRequest_Pending_Success() {
        RideRequest request = new RideRequest(
                ride, passenger, 1, "Raj Nagar", 28.69, 77.43, "Mayur Vihar", 28.60, 77.29,
                LocalDateTime.now(), LocalDateTime.now().plusMinutes(15)
        );
        request.setId(500L);

        when(requestRepository.findById(500L)).thenReturn(Optional.of(request));
        when(requestRepository.save(any(RideRequest.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BookingResponse response = requestService.cancelRequest(500L, passengerPrincipal);

        assertThat(response.getStatus()).isEqualTo(RequestStatus.CANCELLED);
        verify(rideRepository, never()).findByIdWithLock(any());
    }

    @Test
    @DisplayName("cancelRequest: Passenger cancels ACCEPTED request, safely restoring seats to ride")
    void cancelRequest_Accepted_RestoresSeatsToRide() {
        RideRequest request = new RideRequest(
                ride, passenger, 2, "Raj Nagar", 28.69, 77.43, "Mayur Vihar", 28.60, 77.29,
                LocalDateTime.now(), LocalDateTime.now().plusMinutes(15)
        );
        request.setId(500L);
        request.setStatus(RequestStatus.ACCEPTED);
        ride.setAvailableSeats(1); // was 3, 2 were booked

        when(requestRepository.findById(500L)).thenReturn(Optional.of(request));
        when(rideRepository.findByIdWithLock(100L)).thenReturn(Optional.of(ride));
        when(requestRepository.save(any(RideRequest.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BookingResponse response = requestService.cancelRequest(500L, passengerPrincipal);

        assertThat(response.getStatus()).isEqualTo(RequestStatus.CANCELLED);
        // Restored 1 + 2 = 3
        assertThat(ride.getAvailableSeats()).isEqualTo(3);
        verify(rideRepository).save(ride);
    }
}

