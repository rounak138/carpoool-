package com.carpool.matching.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MatchScorerTest {

    private MatchScorer scorer;

    @BeforeEach
    void setUp() {
        // detourWeight: 4.0, timeWeight: 0.5, ratingWeight: 5.0
        scorer = new MatchScorer(4.0, 0.5, 5.0);
    }

    @Test
    @DisplayName("calculateScore should return maximum score for 5-star driver with zero detour and exact time match")
    void calculateScore_PerfectMatch() {
        double score = scorer.calculateScore(0.0, 0, 5.0);

        // Base 100 - 0 - 0 + (5.0 - 4.0) * 5.0 = 105 -> clamped to 100.0
        assertEquals(100.0, score);
    }

    @Test
    @DisplayName("calculateScore should penalize large detours and time differences")
    void calculateScore_PenalizesDetourAndTime() {
        // Detour 5 km (-20 pts), 30 min diff (-15 pts), 4.0 rating (0 pts)
        // Score = 100 - 20 - 15 = 65.0
        double score = scorer.calculateScore(5.0, 30, 4.0);

        assertEquals(65.0, score);
    }

    @Test
    @DisplayName("Driver with smaller detour and closer departure time should score strictly higher")
    void calculateScore_RankingOrder() {
        double driverA_Score = scorer.calculateScore(1.0, 5, 4.8); // 1 km detour, 5 min diff
        double driverB_Score = scorer.calculateScore(6.0, 45, 4.2); // 6 km detour, 45 min diff

        assertTrue(driverA_Score > driverB_Score, "Driver A should score higher than Driver B");
    }
}

