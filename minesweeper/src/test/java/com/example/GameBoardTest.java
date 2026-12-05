package com.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameBoardTest {

    @Test
    void expertDifficultyUsesThirtyByThirtyGrid() {
        assertEquals(30, Difficulty.EXPERT.getRows());
        assertEquals(30, Difficulty.EXPERT.getColumns());
    }

    @Test
    void revealingZeroCellRevealsItsSafeNeighbors() {
        GameBoard board = createBoardWithMines(new int[][]{{4, 4}});

        board.revealCell(0, 0);

        assertTrue(board.getCell(0, 0).isRevealed());
        assertTrue(board.getCell(0, 1).isRevealed());
        assertTrue(board.getCell(1, 0).isRevealed());
        assertTrue(board.getCell(1, 1).isRevealed());
    }

    @Test
    void revealingZeroCellsContinuesOutwardAcrossConnectedEmptyArea() {
        GameBoard board = createBoardWithMines(new int[][]{{4, 4}});

        board.revealCell(0, 0);

        assertTrue(board.getCell(3, 0).isRevealed());
    }

    @Test
    void numberedCellsRevealWithoutExpandingFurther() {
        GameBoard board = createBoardWithMines(new int[][]{
                {2, 2}, {2, 4}, {3, 2}, {3, 3}, {3, 4}
        });

        board.revealCell(0, 0);

        assertTrue(board.getCell(1, 2).getAdjacentMineCount() > 0);
        assertTrue(board.getCell(1, 2).isRevealed());
        assertFalse(board.getCell(2, 3).isMine());
        assertTrue(board.getCell(2, 3).getAdjacentMineCount() > 0);
        assertFalse(board.getCell(2, 3).isRevealed());
    }

    @Test
    void automaticRevealNeverRevealsMineCells() {
        GameBoard board = createBoardWithMines(new int[][]{{4, 4}});

        board.revealCell(0, 0);

        assertTrue(board.getCell(4, 4).isMine());
        assertFalse(board.getCell(4, 4).isRevealed());
    }

    @Test
    void automaticRevealDoesNotRevealFlaggedCells() {
        GameBoard board = createBoardWithMines(new int[][]{{4, 4}});
        Cell flaggedCell = board.getCell(0, 1);
        flaggedCell.toggleFlag();

        board.revealCell(0, 0);

        assertTrue(flaggedCell.isFlagged());
        assertFalse(flaggedCell.isRevealed());
    }

    private GameBoard createBoardWithMines(int[][] minePositions) {
        GameBoard board = new GameBoard(
                new Difficulty(5, 5, minePositions.length));
        for (int[] position : minePositions) {
            board.getCell(position[0], position[1]).setMine(true);
        }
        board.calculateAllAdjacentMines();
        return board;
    }
}
