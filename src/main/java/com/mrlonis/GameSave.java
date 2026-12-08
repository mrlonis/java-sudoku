package com.mrlonis;

import com.mrlonis.Sudoku.Puzzle;
import com.mrlonis.SudokuBoard.CellState;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

final class GameSave {
    private static final int VERSION = 1;
    private final Path directory;
    private final Path file;

    GameSave(Path directory) {
        this.directory = directory;
        file = directory.resolve("game.sav");
    }

    int resume(List<Puzzle> puzzles) throws IOException {
        try (var in = new DataInputStream(new BufferedInputStream(Files.newInputStream(file)))) {
            if (in.readUnsignedByte() != VERSION) {
                throw new IOException("Unsupported save format");
            }
            String id = in.readUTF();
            int index = Sudoku.puzzleIndex(puzzles, id);
            if (index < 0) {
                throw new IOException("Unknown saved puzzle: " + id);
            }
            int count = in.readUnsignedByte();
            List<CellState> cells = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                cells.add(new CellState(
                        in.readUnsignedByte(), in.readUnsignedByte(), in.readUnsignedByte(), in.readUnsignedShort()));
            }
            if (in.read() != -1) {
                throw new IOException("Unexpected data after saved cells");
            }
            puzzles.get(index).board().restoreProgress(cells);
            return index;
        } catch (EOFException e) {
            throw new IOException("Incomplete save file", e);
        } catch (IllegalArgumentException e) {
            throw new IOException(e.getMessage(), e);
        }
    }

    void write(Puzzle puzzle) throws IOException {
        Files.createDirectories(directory);
        Path temporary = Files.createTempFile(directory, "game-", ".tmp");
        try {
            try (var out = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(temporary)))) {
                out.writeByte(VERSION);
                out.writeUTF(puzzle.id());
                List<CellState> cells = puzzle.board().progress();
                out.writeByte(cells.size());
                for (CellState cell : cells) {
                    out.writeByte(cell.row());
                    out.writeByte(cell.column());
                    out.writeByte(cell.entry());
                    out.writeShort(cell.marks());
                }
            }
            Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
