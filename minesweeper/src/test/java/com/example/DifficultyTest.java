package com.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DifficultyTest {

    @Test
    void constructorRejectsInvalidDimensionsAndMineCounts() {
        assertThrows(IllegalArgumentException.class, () -> new Difficulty(0, 3, 0));
        assertThrows(IllegalArgumentException.class, () -> new Difficulty(3, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Difficulty(3, 3, -1));
        assertThrows(IllegalArgumentException.class, () -> new Difficulty(3, 3, 9));

        Difficulty difficulty = new Difficulty(3, 3, 8);
        assertEquals(3, difficulty.getRows());
        assertEquals(3, difficulty.getColumns());
        assertEquals(8, difficulty.getMineCount());
    }

    @Test
    void equalityComparesIdentityTypeAndEveryDifficultyField() {
        Difficulty difficulty = new Difficulty(5, 6, 7);
        Difficulty equivalent = new Difficulty(5, 6, 7);

        assertEquals(difficulty, difficulty);
        assertEquals(difficulty, equivalent);
        assertEquals(difficulty.hashCode(), equivalent.hashCode());
        assertNotEquals(difficulty, null);
        assertNotEquals(difficulty, "5x6 / 7 mines");
        assertNotEquals(difficulty, new Difficulty(4, 6, 7));
        assertNotEquals(difficulty, new Difficulty(5, 5, 7));
        assertNotEquals(difficulty, new Difficulty(5, 6, 6));
    }

    @Test
    void stringRepresentationIncludesDimensionsAndMineCount() {
        assertEquals("5x6 / 7 mines", new Difficulty(5, 6, 7).toString());
    }
}
