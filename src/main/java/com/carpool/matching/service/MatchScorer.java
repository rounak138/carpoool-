package com.carpool.matching.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Ranks carpool matches using a multi-factor scoring formula incorporating
 * detour distance, departure time difference, and driver rating.
 */
@Component
public class MatchScorer {

    private final double detourWeight;
    private final double timeWeight;
    private final double ratingWeight;

    public MatchScorer(
            @Value("${app.matching.score.detour-weight:4.0}") double detourWeight,
            @Value("${app.matching.score.time-weight:0.5}") double timeWeight,
            @Value("${app.matching.score.rating-weight:5.0}") double ratingWeight) {
        this.detourWeight = detourWeight;
        this.timeWeight = timeWeight;
        this.ratingWeight = ratingWeight;
    }

    /**
     * Calculates a normalized match score between 0.0 and 100.0.
     * Higher score indicates a better match.
     *
     * @param detourKm              Estimated detour distance in kilometers.
     * @param timeDifferenceMinutes Absolute difference between passenger's preferred departure time and driver's departure time.
     * @param driverRating          Driver's current rating (1.0 - 5.0).
     * @return Score from 0.0 (worst) to 100.0 (perfect match).
     */
    public double calculateScore(double detourKm, long timeDifferenceMinutes, Double driverRating) {
        double rating = driverRating != null ? driverRating : 4.5;

        // Base score
        double score = 100.0;

        // Penalty for detour distance (e.g. -4 points per km detour)
        score -= (detourKm * detourWeight);

        // Penalty for departure time discrepancy (e.g. -0.5 points per minute difference)
        score -= (timeDifferenceMinutes * timeWeight);

        // Reward for high driver rating (+5 points for 5-star vs 4-star)
        score += ((rating - 4.0) * ratingWeight);

        // Clamp to [0.0, 100.0]
        double finalScore = Math.max(0.0, Math.min(100.0, score));

        // Round to 1 decimal place
        return Math.round(finalScore * 10.0) / 10.0;
    }
}

