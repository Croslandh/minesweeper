package com.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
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

    @Test
    void constructorRejectsNullDifficulty() {
        assertThrows(IllegalArgumentException.class, () -> new GameBoard(null));
    }

    @Test
    void placeMinesPreservesTheProtectedAreaAndPlacesTheConfiguredCount() {
        GameBoard board = new GameBoard(new Difficulty(5, 5, 3));

        assertEquals(3, board.getMineCount());
        assertFalse(board.hasMinesPlaced());

        board.placeMines(2, 2);

        assertTrue(board.hasMinesPlaced());
        int actualMineCount = 0;
        for (int row = 0; row < board.getRows(); row++) {
            for (int column = 0; column < board.getColumns(); column++) {
                Cell cell = board.getCell(row, column);
                if (cell.isMine()) {
                    actualMineCount++;
                    assertFalse(Math.abs(row - 2) <= 1 && Math.abs(column - 2) <= 1);
                    assertEquals(0, cell.getAdjacentMineCount());
                } else {
                    assertEquals(board.countAdjacentMines(row, column),
                            cell.getAdjacentMineCount());
                }
            }
        }
        assertEquals(3, actualMineCount);
    }

    @Test
    void placeMinesIgnoresOutOfBoundsSafePositionsAndRepeatedPlacement() {
        GameBoard board = new GameBoard(new Difficulty(5, 5, 2));

        board.placeMines(-1, 0);
        board.placeMines(5, 0);

        assertFalse(board.hasMinesPlaced());
        assertEquals(0, countMines(board));

        board.placeMines(2, 2);
        boolean[][] minePositions = captureMinePositions(board);
        board.placeMines(0, 0);

        assertTrue(board.hasMinesPlaced());
        assertMinePositionsEqual(minePositions, board);
    }

    @Test
    void placeMinesRejectsBoardsWithTooFewEligiblePositions() {
        GameBoard board = new GameBoard(new Difficulty(3, 3, 1));

        assertThrows(IllegalArgumentException.class, () -> board.placeMines(1, 1));

        assertFalse(board.hasMinesPlaced());
        assertEquals(0, countMines(board));
    }

    @Test
    void outOfBoundsQueriesReturnNoCellOrAdjacentMines() {
        GameBoard board = createBoardWithMines(new int[][]{{1, 1}});

        assertNull(board.getCell(-1, 0));
        assertNull(board.getCell(0, board.getColumns()));
        assertEquals(1, board.countAdjacentMines(0, 0));
        assertEquals(0, board.countAdjacentMines(-1, 0));
        assertEquals(0, board.countAdjacentMines(board.getRows(), 0));
    }

    @Test
    void revealCellDoesNotChangeFlaggedRevealedOrMineCells() {
        GameBoard board = createBoardWithMines(new int[][]{{4, 4}});
        Cell flaggedCell = board.getCell(0, 1);
        Cell revealedCell = board.getCell(1, 0);
        Cell mine = board.getCell(4, 4);
        flaggedCell.toggleFlag();
        revealedCell.reveal();

        board.revealCell(-1, 0);
        board.revealCell(0, 1);
        board.revealCell(1, 0);
        board.revealCell(4, 4);

        assertTrue(flaggedCell.isFlagged());
        assertFalse(flaggedCell.isRevealed());
        assertTrue(revealedCell.isRevealed());
        assertTrue(mine.isRevealed());
        assertFalse(board.getCell(3, 3).isRevealed());
    }

    private int countMines(GameBoard board) {
        int count = 0;
        for (int row = 0; row < board.getRows(); row++) {
            for (int column = 0; column < board.getColumns(); column++) {
                if (board.getCell(row, column).isMine()) {
                    count++;
                }
            }
        }
        return count;
    }

    private boolean[][] captureMinePositions(GameBoard board) {
        boolean[][] positions = new boolean[board.getRows()][board.getColumns()];
        for (int row = 0; row < board.getRows(); row++) {
            for (int column = 0; column < board.getColumns(); column++) {
                positions[row][column] = board.getCell(row, column).isMine();
            }
        }
        return positions;
    }

    private void assertMinePositionsEqual(boolean[][] expected, GameBoard board) {
        for (int row = 0; row < board.getRows(); row++) {
            for (int column = 0; column < board.getColumns(); column++) {
                assertEquals(expected[row][column], board.getCell(row, column).isMine());
            }
        }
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
