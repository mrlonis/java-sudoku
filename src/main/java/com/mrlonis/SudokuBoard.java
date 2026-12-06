package com.mrlonis;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.Arrays;

/** A classic Sudoku board. Rows and columns are zero-based, and an empty cell has value {@link #EMPTY}. */
public final class SudokuBoard {
    public static final int SIZE = 9;
    public static final int EMPTY = 0;
    private static final int BOX_SIZE = 3;

    private final int[][] clues;
    private final int[][] entries = new int[SIZE][SIZE];
    // Bit d is set when the player has penciled digit d in the cell.
    private final int[][] pencilMarks = new int[SIZE][SIZE];

    private SudokuBoard(int[][] clues) {
        this.clues = clues;
    }

    /** Reads nine rows of digits and Xs. The caller owns the reader. */
    public static SudokuBoard load(Reader puzzle) throws IOException {
        BufferedReader reader = new BufferedReader(puzzle);
        int[][] clues = new int[SIZE][SIZE];
        for (int row = 0; row < SIZE; row++) {
            String line = reader.readLine();
            if (line == null || line.length() != SIZE) {
                throw new IllegalArgumentException("Expected nine cells in puzzle row " + (row + 1));
            }
            for (int column = 0; column < SIZE; column++) {
                char cell = line.charAt(column);
                if (cell == 'X') {
                    continue;
                }
                if (cell < '1' || cell > '9') {
                    throw new IllegalArgumentException("Invalid puzzle cell '" + cell + "' in row " + (row + 1));
                }
                clues[row][column] = cell - '0';
            }
        }
        if (reader.readLine() != null) {
            throw new IllegalArgumentException("Expected only nine puzzle rows");
        }
        return new SudokuBoard(clues);
    }

    public boolean isClue(int row, int column) {
        return clues[row][column] != EMPTY;
    }

    public int getValue(int row, int column) {
        return isClue(row, column) ? clues[row][column] : entries[row][column];
    }

    private static void checkDigit(int digit) {
        if (digit < 1 || digit > SIZE) {
            throw new IllegalArgumentException("A Sudoku digit must be between 1 and 9");
        }
    }

    public boolean hasPencilMarks(int row, int column) {
        return pencilMarks[row][column] != 0;
    }

    public boolean hasPencilMark(int row, int column, int digit) {
        checkDigit(digit);
        return (pencilMarks[row][column] & (1 << digit)) != 0;
    }

    /** Adds or removes a pencil mark in an empty cell. */
    public void togglePencilMark(int row, int column, int digit) {
        checkDigit(digit);
        if (getValue(row, column) == EMPTY) {
            pencilMarks[row][column] ^= 1 << digit;
        }
    }

    /** Places or replaces a player entry and clears that cell's pencil marks. Moves on clues are ignored. */
    public void placeDigit(int row, int column, int digit) {
        checkDigit(digit);
        if (!isClue(row, column)) {
            entries[row][column] = digit;
            pencilMarks[row][column] = 0;
        }
    }

    /** Clears a player entry and any pencil marks. Original clues are kept separately. */
    public void clearCell(int row, int column) {
        entries[row][column] = EMPTY;
        pencilMarks[row][column] = 0;
    }

    public void restart() {
        for (int row = 0; row < SIZE; row++) {
            Arrays.fill(entries[row], EMPTY);
            Arrays.fill(pencilMarks[row], 0);
        }
    }

    public boolean hasConflict(int row, int column) {
        int digit = getValue(row, column);
        if (digit == EMPTY) {
            return false;
        }
        for (int index = 0; index < SIZE; index++) {
            if (index != column && getValue(row, index) == digit) {
                return true;
            }
            if (index != row && getValue(index, column) == digit) {
                return true;
            }
        }
        int boxRow = row - row % BOX_SIZE;
        int boxColumn = column - column % BOX_SIZE;
        for (int r = boxRow; r < boxRow + BOX_SIZE; r++) {
            for (int c = boxColumn; c < boxColumn + BOX_SIZE; c++) {
                if ((r != row || c != column) && getValue(r, c) == digit) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean isComplete() {
        for (int row = 0; row < SIZE; row++) {
            for (int column = 0; column < SIZE; column++) {
                if (getValue(row, column) == EMPTY || hasConflict(row, column)) {
                    return false;
                }
            }
        }
        return true;
    }
}
