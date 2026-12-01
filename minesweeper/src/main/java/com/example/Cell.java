package com.example;

/**
 * Represents one square on a Minesweeper board.
 * A cell tracks whether it contains a mine and whether it is revealed or flagged.
 */
public class Cell {
    private boolean isMine;
    private boolean isRevealed;
    private boolean isFlagged;
    private int adjacentMineCount;

    /**
     * Creates an empty, unrevealed, and unflagged cell.
     */
    public Cell() {
        this.isMine = false;
        this.isRevealed = false;
        this.isFlagged = false;
        this.adjacentMineCount = 0;
    }

    /**
     * Toggles this cell's flag if it has not been revealed.
     */
    public void toggleFlag() {
        if (!isRevealed) {
            isFlagged = !isFlagged;
        }
    }

    /**
     * Reveals this cell unless it is currently flagged.
     */
    public void reveal() {
        if (!isFlagged) {
            isRevealed = true;
        }
    }

    /**
     * Sets whether this cell contains a mine.
     *
     * @param value {@code true} to place a mine; {@code false} to remove it
     */
    public void setMine(boolean value) {
        isMine = value;
    }

    /**
     * Sets the number of mines next to this cell.
     *
     * @param count the adjacent mine count
     */
    public void setAdjacentMineCount(int count) {
        adjacentMineCount = count;
    }

    /**
     * Returns whether this cell contains a mine.
     *
     * @return {@code true} if this cell contains a mine
     */
    public boolean isMine() {
        return isMine;
    }

    /**
     * Returns whether this cell has been revealed.
     *
     * @return {@code true} if this cell is revealed
     */
    public boolean isRevealed() {
        return isRevealed;
    }

    /**
     * Returns whether this cell has been flagged.
     *
     * @return {@code true} if this cell is flagged
     */
    public boolean isFlagged() {
        return isFlagged;
    }

    /**
     * Returns the number of mines in adjacent cells.
     *
     * @return the adjacent mine count
     */
    public int getAdjacentMineCount() {
        return adjacentMineCount;
    }
}
