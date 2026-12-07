package com.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Stores and manages the cells, mines, and revealing behavior of a Minesweeper board.
 */
public class GameBoard {
    private final Cell[][] cells;
    private final int rows;
    private final int columns;
    private final int mineCount;
    private boolean minesPlaced;
    private final Random random;

    /**
     * Creates a board using the dimensions and mine count from a difficulty.
     *
     * @param difficulty the difficulty settings for the board
     * @throws IllegalArgumentException if {@code difficulty} is {@code null}
     */
    public GameBoard(Difficulty difficulty) {
        if (difficulty == null) {
            throw new IllegalArgumentException("Difficulty cannot be null.");
        }

        rows = difficulty.getRows();
        columns = difficulty.getColumns();
        mineCount = difficulty.getMineCount();
        cells = new Cell[rows][columns];
        minesPlaced = false;
        random = new Random();
        createBoard();
    }

    /**
     * Replaces every cell with an empty, unmodified cell and marks the mines as
     * not yet placed.
     */
    public void createBoard() {
        minesPlaced = false;
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                cells[row][column] = new Cell();
            }
        }
    }

    /**
     * Places mines after the player's first click, keeping that area safe.
     * If mines are already placed or the safe position is out of bounds, no action is taken.
     *
     * @param safeRow the row of the first-clicked cell
     * @param safeCol the column of the first-clicked cell
     * @throws IllegalArgumentException if too few positions remain outside the protected
     *         first-click area for the configured mine count
     */
    public void placeMines(int safeRow, int safeCol) {
        if (minesPlaced) {
            return;
        }
        if (!isInBounds(safeRow, safeCol)) {
            return;
        }

        List<int[]> candidates = new ArrayList<int[]>();
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                cells[row][column].setMine(false);
                if (!isInProtectedArea(row, column, safeRow, safeCol)) {
                    candidates.add(new int[]{row, column});
                }
            }
        }

        if (candidates.size() < mineCount) {
            throw new IllegalArgumentException(
                    "Mine count cannot fit outside the protected first-click area.");
        }

        for (int index = candidates.size() - 1; index > 0; index--) {
            int swapIndex = random.nextInt(index + 1);
            int[] temporary = candidates.get(index);
            candidates.set(index, candidates.get(swapIndex));
            candidates.set(swapIndex, temporary);
        }

        for (int index = 0; index < mineCount; index++) {
            int[] position = candidates.get(index);
            cells[position[0]][position[1]].setMine(true);
        }

        calculateAllAdjacentMines();
        minesPlaced = true;
    }

    /**
     * Counts mines in the up to eight neighboring cells around a board position.
     * The position itself is not counted.
     *
     * @param row the row to inspect
     * @param col the column to inspect
     * @return the number of adjacent mines, or zero if the position is out of bounds
     */
    public int countAdjacentMines(int row, int col) {
        if (!isInBounds(row, col)) {
            return 0;
        }

        int count = 0;
        for (int rowOffset = -1; rowOffset <= 1; rowOffset++) {
            for (int columnOffset = -1; columnOffset <= 1; columnOffset++) {
                if (rowOffset == 0 && columnOffset == 0) {
                    continue;
                }

                int neighborRow = row + rowOffset;
                int neighborColumn = col + columnOffset;
                if (isInBounds(neighborRow, neighborColumn)
                        && cells[neighborRow][neighborColumn].isMine()) {
                    count++;
                }
            }
        }
        return count;
    }

    /**
     * Calculates and stores the adjacent mine count for every cell. Mine cells
     * are assigned an adjacent count of zero.
     */
    public void calculateAllAdjacentMines() {
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                if (cells[row][column].isMine()) {
                    cells[row][column].setAdjacentMineCount(0);
                } else {
                    cells[row][column].setAdjacentMineCount(
                            countAdjacentMines(row, column));
                }
            }
        }
    }

    /**
     * Reveals an in-bounds cell unless it is flagged or already revealed. If the
     * cell is safe and has no adjacent mines, this also reveals neighboring safe
     * cells, including numbered cells around the empty area. A revealed mine does
     * not expand to its neighbors.
     *
     * @param row the row of the cell to reveal
     * @param col the column of the cell to reveal
     */
    public void revealCell(int row, int col) {
        if (!isInBounds(row, col)) {
            return;
        }

        Cell cell = cells[row][col];
        if (cell.isFlagged() || cell.isRevealed()) {
            return;
        }

        cell.reveal();
        if (cell.isMine() || cell.getAdjacentMineCount() != 0) {
            return;
        }

        for (int rowOffset = -1; rowOffset <= 1; rowOffset++) {
            for (int columnOffset = -1; columnOffset <= 1; columnOffset++) {
                if (rowOffset == 0 && columnOffset == 0) {
                    continue;
                }

                int neighborRow = row + rowOffset;
                int neighborColumn = col + columnOffset;
                if (isInBounds(neighborRow, neighborColumn)) {
                    Cell neighbor = cells[neighborRow][neighborColumn];
                    if (!neighbor.isRevealed() && !neighbor.isFlagged()
                            && !neighbor.isMine()) {
                        revealCell(neighborRow, neighborColumn);
                    }
                }
            }
        }
    }

    /**
     * Returns the cell at a board position.
     *
     * @param row the requested row
     * @param col the requested column
     * @return the cell at the position, or {@code null} if the position is out of bounds
     */
    public Cell getCell(int row, int col) {
        if (!isInBounds(row, col)) {
            return null;
        }
        return cells[row][col];
    }

    /**
     * Reports whether mines have been placed on this board.
     *
     * @return {@code true} if mines have been placed
     */
    public boolean hasMinesPlaced() {
        return minesPlaced;
    }

    /**
     * Returns the number of rows on this board.
     *
     * @return the board row count
     */
    public int getRows() {
        return rows;
    }

    /**
     * Returns the number of columns on this board.
     *
     * @return the board column count
     */
    public int getColumns() {
        return columns;
    }

    /**
     * Returns the number of mines configured for this board.
     *
     * @return the mine count
     */
    public int getMineCount() {
        return mineCount;
    }

    private boolean isInProtectedArea(int row, int col, int safeRow, int safeCol) {
        return Math.abs(row - safeRow) <= 1
                && Math.abs(col - safeCol) <= 1;
    }

    private boolean isInBounds(int row, int col) {
        return row >= 0 && row < rows && col >= 0 && col < columns;
    }
}
