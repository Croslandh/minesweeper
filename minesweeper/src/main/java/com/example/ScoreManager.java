package com.example;

import java.util.HashMap;
import java.util.Map;

/**
 * Tracks the best completion time recorded for each difficulty.
 */
public class ScoreManager {
    /** The value returned when no best time has been saved. */
    public static final int NO_BEST_TIME = -1;

    private final Map<Difficulty, Integer> bestTimes;

    /**
     * Creates an empty score manager.
     */
    public ScoreManager() {
        bestTimes = new HashMap<Difficulty, Integer>();
    }

    /**
     * Saves a time if it is valid and is better than the current best time.
     * A null difficulty or a negative time is ignored.
     *
     * @param difficulty the difficulty for the saved time
     * @param time the completion time in whatever unit is supplied by the caller
     */
    public void saveBestTime(Difficulty difficulty, int time) {
        if (difficulty == null || time < 0) {
            return;
        }

        Integer currentBest = bestTimes.get(difficulty);
        if (currentBest == null || time < currentBest.intValue()) {
            bestTimes.put(difficulty, Integer.valueOf(time));
        }
    }

    /**
     * Returns the best time recorded for a difficulty.
     *
     * @param difficulty the difficulty to look up
     * @return the best time, or {@link #NO_BEST_TIME} if none is available
     */
    public int getBestTime(Difficulty difficulty) {
        if (difficulty == null) {
            return NO_BEST_TIME;
        }

        Integer bestTime = bestTimes.get(difficulty);
        if (bestTime == null) {
            return NO_BEST_TIME;
        }
        return bestTime.intValue();
    }

    /**
     * Returns a copy of all currently saved best times.
     *
     * @return a map containing difficulty-to-best-time entries
     */
    public Map<Difficulty, Integer> getBestTimes() {
        return new HashMap<Difficulty, Integer>(bestTimes);
    }
}
