package com.carpool.fare.service;

import com.carpool.matching.service.DistanceCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FareCalculatorTest {

    @Mock
    private DistanceCalculator distanceCalculator;

    private FareCalculator fareCalculator;

    @BeforeEach
    void setUp() {
        fareCalculator = new FareCalculator(distanceCalculator);
        // Simulate @Value injection in tests
        ReflectionTestUtils.setField(fareCalculator, "baseFare", 20.0);
        ReflectionTestUtils.setField(fareCalculator, "ratePerKm", 8.0);
    }

    @Test
    @DisplayName("calculateTotalFare: 1 seat, 12 km → ₹20 + (8 × 12) = ₹116.00")
    void calculateTotalFare_OneSeat() {
        double fare = fareCalculator.calculateTotalFare(12.0, 1);
        assertThat(fare).isEqualTo(116.0);
    }

    @Test
    @DisplayName("calculateTotalFare: 2 seats, 12 km → ₹20 + (8 × 12 × 2) = ₹212.00")
    void calculateTotalFare_TwoSeats() {
        double fare = fareCalculator.calculateTotalFare(12.0, 2);
        assertThat(fare).isEqualTo(212.0);
    }

    @Test
    @DisplayName("calculateTotalFare: 0 km distance → only base fare returned = ₹20.00")
    void calculateTotalFare_ZeroDistance() {
        double fare = fareCalculator.calculateTotalFare(0.0, 1);
        assertThat(fare).isEqualTo(20.0);
    }

    @Test
    @DisplayName("calculateTotalFare: Fractional km rounds correctly to 2 decimal places")
    void calculateTotalFare_FractionalKm() {
        double fare = fareCalculator.calculateTotalFare(5.75, 1);
        // 20 + 8 * 5.75 = 20 + 46 = 66.0
        assertThat(fare).isEqualTo(66.0);
    }

    @Test
    @DisplayName("calculateDistanceKm: Delegates to DistanceCalculator and returns its result")
    void calculateDistanceKm_DelegatesToDistanceCalculator() {
        when(distanceCalculator.calculateDistance(28.69, 77.43, 28.60, 77.29)).thenReturn(14.5);

        double dist = fareCalculator.calculateDistanceKm(28.69, 77.43, 28.60, 77.29);
        assertThat(dist).isEqualTo(14.5);
    }

    @Test
    @DisplayName("estimateFareFromDriverRoute: Uses full route distance as proxy")
    void estimateFareFromDriverRoute_UsesRouteDistance() {
        when(distanceCalculator.calculateDistance(28.69, 77.43, 28.60, 77.29)).thenReturn(14.5);

        double fare = fareCalculator.estimateFareFromDriverRoute(28.69, 77.43, 28.60, 77.29, 1);
        // 20 + 8 * 14.5 = 20 + 116 = 136.0
        assertThat(fare).isEqualTo(136.0);
    }
}

