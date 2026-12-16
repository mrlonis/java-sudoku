package com.mrlonis;

import static com.mrlonis.PuzzleFixtures.readFixture;
import static com.mrlonis.SudokuBoard.SIZE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.Reader;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SudokuBoardTests {
    private String puzzle;
    private SudokuBoard board;

    @BeforeEach
    void loadPuzzle() throws IOException {
        puzzle = readFixture("first-puzzle.txt");
        board = SudokuBoard.load(Reader.of(puzzle));
    }

    @Test
    void clearingTopLeftSevenRemovesBothRowConflicts() {
        board.placeDigit(0, 0, 7);
        assertEquals(7, board.getValue(0, 0));
        assertConflicts(new Cell(0, 0), new Cell(0, 3));

        board.clearCell(0, 0);
        assertEquals(SudokuBoard.EMPTY, board.getValue(0, 0));
        assertEquals(7, board.getValue(0, 3));
        assertTrue(board.isClue(0, 3));
        assertConflicts();
    }

    @Test
    void marksEveryMatchingPeerAcrossRowColumnAndBox() {
        board.placeDigit(0, 0, 6);
        assertConflicts(new Cell(0, 0), new Cell(0, 8), new Cell(5, 0), new Cell(2, 2));
    }

    @Test
    void correctingOneEntryKeepsTheRemainingConflict() {
        board.placeDigit(0, 0, 7);
        board.placeDigit(2, 0, 7);
        assertConflicts(new Cell(0, 0), new Cell(0, 3), new Cell(2, 0));

        board.placeDigit(2, 0, 1);
        assertConflicts(new Cell(0, 0), new Cell(0, 3));

        board.placeDigit(0, 0, 8);
        assertConflicts();
    }

    @Test
    void clueSurvivesPlacementAndClearing() {
        board.placeDigit(0, 3, 1);
        assertEquals(7, board.getValue(0, 3));
        board.clearCell(0, 3);
        assertEquals(7, board.getValue(0, 3));
        assertTrue(board.isClue(0, 3));
        assertConflicts();
    }

    @Test
    void pencilMarksToggleIndependentlyAndOnlyInEmptyCells() {
        board.togglePencilMark(0, 0, 2);
        board.togglePencilMark(0, 0, 4);
        board.togglePencilMark(0, 1, 4);
        assertTrue(board.hasPencilMark(0, 0, 2));
        assertTrue(board.hasPencilMark(0, 0, 4));
        assertEquals(SudokuBoard.EMPTY, board.getValue(0, 0));
        assertConflicts(); // The row already contains a 2.

        board.togglePencilMark(0, 0, 2);
        assertFalse(board.hasPencilMark(0, 0, 2));
        assertTrue(board.hasPencilMark(0, 0, 4));
        board.placeDigit(0, 0, 4);
        board.togglePencilMark(0, 0, 2);
        assertEquals(4, board.getValue(0, 0));
        assertFalse(board.hasPencilMarks(0, 0));
        assertTrue(board.hasPencilMark(0, 1, 4));
        board.clearCell(0, 1);
        assertFalse(board.hasPencilMarks(0, 1));

        board.togglePencilMark(0, 3, 4);
        assertFalse(board.hasPencilMarks(0, 3));
        assertEquals(7, board.getValue(0, 3));
    }

    @Test
    void undoReversesEditsAcrossCellsAndSkipsAttemptsThatChangeNothing() {
        board.placeDigit(0, 0, 8);
        board.togglePencilMark(0, 1, 2);
        board.placeDigit(0, 0, 7);

        board.placeDigit(0, 0, 7);
        board.togglePencilMark(0, 0, 2);
        board.clearCell(1, 0);
        board.placeDigit(0, 3, 1);
        board.togglePencilMark(0, 3, 1);
        board.clearCell(0, 3);

        assertTrue(board.canUndo());
        board.undo();
        assertEquals(8, board.getValue(0, 0));
        assertTrue(board.hasPencilMark(0, 1, 2));
        board.undo();
        assertFalse(board.hasPencilMarks(0, 1));
        assertEquals(8, board.getValue(0, 0));
        board.undo();
        assertEquals(SudokuBoard.EMPTY, board.getValue(0, 0));
        assertFalse(board.canUndo());
        board.undo();
        assertOriginalPuzzle();
    }

    @Test
    void undoRestoresErasedNotesAndToggledOffCandidates() {
        board.togglePencilMark(0, 0, 2);
        board.togglePencilMark(0, 0, 4);
        board.togglePencilMark(0, 0, 2);
        board.clearCell(0, 0);

        board.undo();
        assertTrue(board.hasPencilMark(0, 0, 4));
        assertFalse(board.hasPencilMark(0, 0, 2));
        board.undo();
        assertTrue(board.hasPencilMark(0, 0, 2));
        assertTrue(board.hasPencilMark(0, 0, 4));
    }

    @Test
    void progressCountsPlayerEntriesAndPencilMarksButNotClues() {
        assertFalse(board.hasProgress());
        board.placeDigit(0, 3, 1); // Ignored on a clue.
        assertFalse(board.hasProgress());
        board.togglePencilMark(0, 0, 2);
        assertTrue(board.hasProgress());
        board.clearCell(0, 0);
        assertFalse(board.hasProgress());
        board.placeDigit(0, 0, 8);
        assertTrue(board.hasProgress());
        board.restart();
        assertFalse(board.hasProgress());
    }

    @Test
    void loadingAndRestartingLeaveOnlyTheOriginalClues() {
        assertOriginalPuzzle();
        board.placeDigit(0, 0, 7);
        board.placeDigit(8, 7, 7);
        board.togglePencilMark(0, 1, 9);
        board.togglePencilMark(8, 1, 1);
        board.restart();
        assertOriginalPuzzle();
    }

    @Test
    void completesOnlyAfterTheLastCorrectEntry() throws IOException {
        List<String> solution = readFixture("first-puzzle-solution.txt").lines().toList();
        int moves = 0;
        for (int row = 0; row < SudokuBoard.SIZE; row++) {
            for (int column = 0; column < SudokuBoard.SIZE; column++) {
                int digit = solution.get(row).charAt(column) - '0';
                if (board.isClue(row, column)) {
                    assertEquals(digit, board.getValue(row, column));
                } else {
                    assertFalse(board.isComplete());
                    board.placeDigit(row, column, digit);
                    moves++;
                }
            }
        }
        assertEquals(43, moves);
        assertTrue(board.isComplete());
        assertConflicts();

        board.placeDigit(0, 0, 7);
        assertFalse(board.isComplete());
        board.placeDigit(0, 0, 8);
        assertTrue(board.isComplete());
        board.clearCell(0, 0);
        board.togglePencilMark(0, 0, 8);
        assertFalse(board.isComplete());
        board.placeDigit(0, 0, 8);
        assertTrue(board.isComplete());
    }

    @Test
    void rejectsDigitsOutsideOneThroughNine() {
        board.placeDigit(0, 0, 8);
        assertThrows(IllegalArgumentException.class, () -> board.placeDigit(0, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> board.placeDigit(0, 0, 10));
        assertThrows(IllegalArgumentException.class, () -> board.togglePencilMark(0, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> board.togglePencilMark(0, 1, 10));
        assertFalse(board.hasPencilMarks(0, 1));
        assertEquals(8, board.getValue(0, 0));
    }

    @Test
    void rejectsMalformedPuzzles() {
        String eightRows = "XXXXXXXXX\n".repeat(8);
        assertThrows(IllegalArgumentException.class, () -> SudokuBoard.load(Reader.of(eightRows)));
        assertThrows(IllegalArgumentException.class, () -> SudokuBoard.load(Reader.of(eightRows + "XXX")));
        assertThrows(IllegalArgumentException.class, () -> SudokuBoard.load(Reader.of(eightRows + "XXXXXXXX0")));
        assertThrows(
                IllegalArgumentException.class, () -> SudokuBoard.load(Reader.of(eightRows + "XXXXXXXXX\nXXXXXXXXX")));
    }

    private void assertOriginalPuzzle() {
        List<String> rows = puzzle.lines().toList();
        int clues = 0;
        for (int row = 0; row < SudokuBoard.SIZE; row++) {
            for (int column = 0; column < SudokuBoard.SIZE; column++) {
                char cell = rows.get(row).charAt(column);
                assertEquals(cell != 'X', board.isClue(row, column));
                assertEquals(cell == 'X' ? SudokuBoard.EMPTY : cell - '0', board.getValue(row, column));
                assertFalse(board.hasPencilMarks(row, column));
                if (board.isClue(row, column)) {
                    clues++;
                }
            }
        }
        assertEquals(38, clues);
        assertConflicts();
        assertFalse(board.isComplete());
    }

    private record Cell(int row, int column) {}

    private void assertConflicts(Cell... expected) {
        Set<Cell> actual = new HashSet<>();
        for (int row = 0; row < SudokuBoard.SIZE; row++) {
            for (int column = 0; column < SudokuBoard.SIZE; column++) {
                if (board.hasConflict(row, column)) {
                    actual.add(new Cell(row, column));
                }
            }
        }
        assertEquals(Set.of(expected), actual);
    }

    @ParameterizedTest
    @ValueSource(strings = {"first-puzzle", "second-puzzle", "third-puzzle"})
    void bundledPuzzleHasExactlyItsExpectedSolution(String name) throws IOException {
        SudokuBoard puzzleBoard = SudokuBoard.load(Reader.of(readFixture(name + ".txt")));
        SudokuBoard solution = SudokuBoard.load(Reader.of(readFixture(name + "-solution.txt")));
        assertEquals(1, countSolutions(puzzleBoard, 0));
        for (int row = 0; row < SIZE; row++) {
            for (int column = 0; column < SIZE; column++) {
                int digit = solution.getValue(row, column);
                puzzleBoard.placeDigit(row, column, digit);
                assertEquals(digit, puzzleBoard.getValue(row, column));
            }
        }
        assertTrue(puzzleBoard.isComplete());
    }

    private static int countSolutions(SudokuBoard board, int cell) {
        if (cell == SIZE * SIZE) {
            return board.isComplete() ? 1 : 0;
        }
        int row = cell / SIZE;
        int column = cell % SIZE;
        if (board.isClue(row, column)) {
            return countSolutions(board, cell + 1);
        }
        int count = 0;
        for (int digit = 1; digit <= SIZE && count < 2; digit++) {
            board.placeDigit(row, column, digit);
            if (!board.hasConflict(row, column)) {
                count += countSolutions(board, cell + 1);
            }
        }
        board.clearCell(row, column);
        return count;
    }
}
