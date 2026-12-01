package com.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CellTest {

    @Test
    void toggleFlagFlagsAnUnrevealedCell() {
        Cell cell = new Cell();

        cell.toggleFlag();

        assertTrue(cell.isFlagged());
        assertFalse(cell.isRevealed());
    }

    @Test
    void toggleFlagRemovesAnExistingFlag() {
        Cell cell = new Cell();
        cell.toggleFlag();

        cell.toggleFlag();

        assertFalse(cell.isFlagged());
    }

    @Test
    void revealedCellCannotBeFlagged() {
        Cell cell = new Cell();
        cell.reveal();

        cell.toggleFlag();

        assertTrue(cell.isRevealed());
        assertFalse(cell.isFlagged());
    }

    @Test
    void flaggedCellCannotBeRevealedUntilItsFlagIsRemoved() {
        Cell cell = new Cell();
        cell.toggleFlag();

        cell.reveal();

        assertTrue(cell.isFlagged());
        assertFalse(cell.isRevealed());

        cell.toggleFlag();
        cell.reveal();

        assertFalse(cell.isFlagged());
        assertTrue(cell.isRevealed());
    }
}
