package com.carpool.fare.service;

import com.carpool.common.exception.BadRequestException;
import com.carpool.common.exception.ConflictException;
import com.carpool.common.exception.UnauthorizedException;
import com.carpool.fare.dto.FareEstimateRequest;
import com.carpool.fare.dto.FareResponse;
import com.carpool.fare.entity.Fare;
import com.carpool.fare.repository.FareRepository;
import com.carpool.request.entity.RequestStatus;
import com.carpool.request.entity.RideRequest;
import com.carpool.request.repository.RequestRepository;
import com.carpool.ride.entity.Ride;
import com.carpool.ride.entity.RideStatus;
import com.carpool.security.service.UserPrincipal;
import com.carpool.user.entity.Role;
import com.carpool.user.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FareServiceTest {

    @Mock private FareRepository fareRepository;
    @Mock private RequestRepository requestRepository;
    @Mock private FareCalculator fareCalculator;

    @InjectMocks
    private FareService fareService;

    private User driver;
    private User passenger;
    private UserPrincipal passengerPrincipal;
    private UserPrincipal driverPrincipal;
    private Ride ride;
    private RideRequest request;

    @BeforeEach
    void setUp() {
        driver = new User("driver@carpool.com", "enc", "Rohan Driver", "+9100", Role.DRIVER);
        driver.setId(1L);

        passenger = new User("pass@carpool.com", "enc", "Amit Passenger", "+9101", Role.RIDER);
        passenger.setId(2L);

        passengerPrincipal = UserPrincipal.create(passenger);
        driverPrincipal = UserPrincipal.create(driver);

        ride = new Ride(driver, null,
                "Raj Nagar", 28.6942, 77.4378,
                "Mayur Vihar", 28.6083, 77.2954,
                LocalDateTime.now().plusDays(1), 3);
        ride.setId(100L);

        request = new RideRequest(
                ride, passenger, 2,
                "Raj Nagar Gate", 28.6910, 77.4350,
                "Mayur Vihar Ph1", 28.6100, 77.2970,
                LocalDateTime.now(), LocalDateTime.now().plusMinutes(15)
        );
        request.setId(500L);
        request.setStatus(RequestStatus.ACCEPTED);
    }

    @Test
    @DisplayName("estimateFare: Returns fare breakdown without persisting")
    void estimateFare_Success() {
        FareEstimateRequest req = new FareEstimateRequest(28.69, 77.43, 28.60, 77.29, 2);

        when(fareCalculator.calculateDistanceKm(28.69, 77.43, 28.60, 77.29)).thenReturn(12.0);
        when(fareCalculator.calculateTotalFare(12.0, 2)).thenReturn(212.0);
        when(fareCalculator.getBaseFare()).thenReturn(20.0);
        when(fareCalculator.getRatePerKm()).thenReturn(8.0);

        FareResponse response = fareService.estimateFare(req);

        assertThat(response.getTotalAmount()).isEqualTo(212.0);
        assertThat(response.getDistanceKm()).isEqualTo(12.0);
        assertThat(response.getSeatsBooked()).isEqualTo(2);
        assertThat(response.getBreakdown()).contains("₹212.00");
        verify(fareRepository, never()).save(any());
    }

    @Test
    @DisplayName("estimateFare: Throws BadRequest when coordinates missing")
    void estimateFare_MissingCoords_ThrowsBadRequest() {
        FareEstimateRequest req = new FareEstimateRequest(null, null, null, null, 1);
        assertThatThrownBy(() -> fareService.estimateFare(req))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("coordinates are required");
    }

    @Test
    @DisplayName("calculateAndSaveFare: Calculates and persists fare for ACCEPTED request")
    void calculateAndSaveFare_Success() {
        when(requestRepository.findById(500L)).thenReturn(Optional.of(request));
        when(fareRepository.existsByRequestId(500L)).thenReturn(false);
        when(fareCalculator.calculateDistanceKm(28.6910, 77.4350, 28.6100, 77.2970)).thenReturn(10.0);
        when(fareCalculator.calculateTotalFare(10.0, 2)).thenReturn(180.0);
        when(fareCalculator.getBaseFare()).thenReturn(20.0);
        when(fareCalculator.getRatePerKm()).thenReturn(8.0);
        when(fareRepository.save(any(Fare.class))).thenAnswer(inv -> {
            Fare f = inv.getArgument(0);
            f.setId(999L);
            return f;
        });

        FareResponse response = fareService.calculateAndSaveFare(500L, passengerPrincipal);

        assertThat(response.getFareId()).isEqualTo(999L);
        assertThat(response.getTotalAmount()).isEqualTo(180.0);
        assertThat(response.getSeatsBooked()).isEqualTo(2);
        verify(fareRepository).save(any(Fare.class));
    }

    @Test
    @DisplayName("calculateAndSaveFare: Returns existing fare idempotently without double write")
    void calculateAndSaveFare_Idempotent_ReturnsExisting() {
        Fare existingFare = new Fare(request, ride, passenger, 10.0, 20.0, 8.0, 2, 180.0);
        existingFare.setId(999L);

        when(requestRepository.findById(500L)).thenReturn(Optional.of(request));
        when(fareRepository.existsByRequestId(500L)).thenReturn(true);
        when(fareRepository.findByRequestId(500L)).thenReturn(Optional.of(existingFare));

        FareResponse response = fareService.calculateAndSaveFare(500L, passengerPrincipal);

        assertThat(response.getFareId()).isEqualTo(999L);
        verify(fareRepository, never()).save(any());
    }

    @Test
    @DisplayName("calculateAndSaveFare: Throws BadRequest for non-ACCEPTED request")
    void calculateAndSaveFare_NotAccepted_ThrowsBadRequest() {
        request.setStatus(RequestStatus.PENDING);
        when(requestRepository.findById(500L)).thenReturn(Optional.of(request));

        assertThatThrownBy(() -> fareService.calculateAndSaveFare(500L, passengerPrincipal))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("ACCEPTED");
    }

    @Test
    @DisplayName("calculateAndSaveFare: Throws Unauthorized if another user requests fare")
    void calculateAndSaveFare_WrongUser_ThrowsUnauthorized() {
        when(requestRepository.findById(500L)).thenReturn(Optional.of(request));

        assertThatThrownBy(() -> fareService.calculateAndSaveFare(500L, driverPrincipal))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessageContaining("Only the passenger");
    }
}

