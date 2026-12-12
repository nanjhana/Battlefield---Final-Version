package com.battleship.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Immutable representation of a 0-indexed coordinate on a 10x10 naval grid.
 */
public final class Coordinate implements Serializable {

    private static final long serialVersionUID = 1L;public static final int GRID_SIZE = 10;

    private final int row;
    private final int col;

    public Coordinate(int row, int col) {
        if (!isValid(row, col)) {
            throw new IllegalArgumentException(
                    "Coordinate out of bounds: (" + row + ", " + col + "). Must be within 0..9."
            );
        }
        this.row = row;
        this.col = col;
    }

    public static boolean isValid(int row, int col) {
        return row >= 0 && row < GRID_SIZE && col >= 0 && col < GRID_SIZE;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    /**
     * Converts coordinate to naval grid notation (e.g., A1 through J10).
     */
    public String toNotation() {
        char columnLetter = (char) ('A' + col);
        int rowNumber = row + 1;
        return columnLetter + String.valueOf(rowNumber);
    }

    public Coordinate offset(int dRow, int dCol) {
        return new Coordinate(row + dRow, col + dCol);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Coordinate other)) {
            return false;
        }
        return row == other.row && col == other.col;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, col);
    }

    @Override
    public String toString() {
        return toNotation() + " [" + row + "," + col + "]";
    }
}
