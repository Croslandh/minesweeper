package com.example;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScoreManagerTest {

    @Test
    void ignoresNullDifficultiesAndNegativeTimes() {
        ScoreManager scores = new ScoreManager();

        scores.saveBestTime(null, 30);
        scores.saveBestTime(Difficulty.BEGINNER, -1);

        assertEquals(ScoreManager.NO_BEST_TIME, scores.getBestTime(null));
        assertEquals(ScoreManager.NO_BEST_TIME,
                scores.getBestTime(Difficulty.BEGINNER));
        assertTrue(scores.getBestTimes().isEmpty());
    }

    @Test
    void savesFirstTimeAndOnlyReplacesItWithAFasterTime() {
        ScoreManager scores = new ScoreManager();

        scores.saveBestTime(Difficulty.BEGINNER, 90);
        scores.saveBestTime(Difficulty.BEGINNER, 120);
        scores.saveBestTime(Difficulty.BEGINNER, 90);

        assertEquals(90, scores.getBestTime(Difficulty.BEGINNER));

        scores.saveBestTime(Difficulty.BEGINNER, 60);
        assertEquals(60, scores.getBestTime(Difficulty.BEGINNER));
    }

    @Test
    void returnsNoBestTimeForAnUnsavedDifficulty() {
        ScoreManager scores = new ScoreManager();

        assertEquals(ScoreManager.NO_BEST_TIME,
                scores.getBestTime(Difficulty.EXPERT));
    }

    @Test
    void returnsAnIndependentCopyOfSavedTimes() {
        ScoreManager scores = new ScoreManager();
        scores.saveBestTime(Difficulty.BEGINNER, 90);

        Map<Difficulty, Integer> snapshot = scores.getBestTimes();
        snapshot.put(Difficulty.EXPERT, 30);
        snapshot.clear();

        assertEquals(90, scores.getBestTime(Difficulty.BEGINNER));
        assertEquals(ScoreManager.NO_BEST_TIME,
                scores.getBestTime(Difficulty.EXPERT));
        assertEquals(1, scores.getBestTimes().size());
    }
}
