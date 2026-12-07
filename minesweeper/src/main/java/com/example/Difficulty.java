package com.example;

import java.util.Objects;

/**
 * Defines the board size and mine count for a Minesweeper difficulty level.
 */
public class Difficulty {
    /** The beginner difficulty: 9 rows, 9 columns, and 10 mines. */
    public static final Difficulty BEGINNER = new Difficulty(9, 9, 10);
    /** The intermediate difficulty: 16 rows, 16 columns, and 40 mines. */
    public static final Difficulty INTERMEDIATE = new Difficulty(16, 16, 40);
    /** The expert difficulty: 30 rows, 30 columns, and 99 mines. */
    public static final Difficulty EXPERT = new Difficulty(30, 30, 99);

    private final int rows;
    private final int columns;
    private final int mineCount;

    /**
     * Creates a difficulty with the supplied board dimensions and mine count.
     *
     * @param rows the number of board rows; must be positive
     * @param columns the number of board columns; must be positive
     * @param mineCount the number of mines; must be nonnegative and less than the
     *        total number of board cells
     * @throws IllegalArgumentException if either dimension is not positive, or if
     *         the mine count is negative or at least the number of board cells
     */
    public Difficulty(int rows, int columns, int mineCount) {
        if (rows <= 0 || columns <= 0) {
            throw new IllegalArgumentException("Board dimensions must be positive.");
        }
        if (mineCount < 0 || mineCount >= rows * columns) {
            throw new IllegalArgumentException("Mine count must fit on the board.");
        }

        this.rows = rows;
        this.columns = columns;
        this.mineCount = mineCount;
    }

    /**
     * Returns the number of rows.
     *
     * @return the board row count
     */
    public int getRows() {
        return rows;
    }

    /**
     * Returns the number of columns.
     *
     * @return the board column count
     */
    public int getColumns() {
        return columns;
    }

    /**
     * Returns the number of mines.
     *
     * @return the mine count
     */
    public int getMineCount() {
        return mineCount;
    }

    /**
     * Compares this difficulty with another object.
     *
     * @param object the object to compare
     * @return {@code true} if the object has the same dimensions and mine count
     */
    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof Difficulty)) {
            return false;
        }

        Difficulty other = (Difficulty) object;
        return rows == other.rows
                && columns == other.columns
                && mineCount == other.mineCount;
    }

    /**
     * Returns a hash code based on the rows, columns, and mine count.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(rows, columns, mineCount);
    }

    /**
     * Returns a readable description of this difficulty.
     *
     * @return a description containing the dimensions and mine count
     */
    @Override
    public String toString() {
        return rows + "x" + columns + " / " + mineCount + " mines";
    }
}
