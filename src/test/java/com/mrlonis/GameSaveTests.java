package com.mrlonis;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mrlonis.Sudoku.Puzzle;
import com.mrlonis.SudokuBoard.CellState;
import java.io.IOException;
import java.io.UTFDataFormatException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GameSaveTests {
    @TempDir
    Path directory;

    @Test
    void failedWriteLeavesLastSuccessfulSaveIntactAndCleansUpStagingFile() throws IOException {
        GameSave save = new GameSave(directory);
        Puzzle original = Sudoku.loadPuzzles().getFirst();
        original.board().placeDigit(0, 0, 8);
        save.write(original);
        Path file = directory.resolve("game.sav");
        byte[] lastSave = Files.readAllBytes(file);

        original.board().clearCell(0, 0);
        // Exceed the format's UTF limit to force an I/O failure after writing the version.
        Puzzle unwritable = new Puzzle("x".repeat(65536), original.board());
        assertThrows(UTFDataFormatException.class, () -> save.write(unwritable));
        assertArrayEquals(lastSave, Files.readAllBytes(file));
        try (var files = Files.list(directory)) {
            assertEquals(List.of(file), files.toList());
        }
        List<Puzzle> reopened = Sudoku.loadPuzzles();
        assertEquals(0, save.resume(reopened));
        assertEquals(8, reopened.getFirst().board().getValue(0, 0));
        assertFalse(reopened.getFirst().board().canUndo());
    }

    @Test
    void invalidSavedCellsCannotPartiallyReplaceProgressOrClues() throws IOException {
        SudokuBoard board = Sudoku.loadPuzzles().getFirst().board();
        board.placeDigit(0, 0, 8);
        CellState valid = new CellState(0, 1, 5, 0);
        for (CellState invalid : List.of(
                valid,
                new CellState(0, 3, 5, 0),
                new CellState(9, 0, 1, 0),
                new CellState(0, 0, 10, 0),
                new CellState(0, 0, 0, 1),
                new CellState(0, 0, 1, 4))) {
            assertThrows(IllegalArgumentException.class, () -> board.restoreProgress(List.of(valid, invalid)));
            assertEquals(8, board.getValue(0, 0));
            assertEquals(SudokuBoard.EMPTY, board.getValue(0, 1));
            assertEquals(7, board.getValue(0, 3));
            assertTrue(board.canUndo());
        }
    }
}
