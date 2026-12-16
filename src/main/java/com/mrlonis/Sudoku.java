package com.mrlonis;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public final class Sudoku {
    static final String ORIGINAL_PUZZLE = "first-puzzle";
    private static final List<String> PUZZLES = List.of(ORIGINAL_PUZZLE, "second-puzzle", "third-puzzle");

    record Puzzle(String id, SudokuBoard board) {}

    private Sudoku() {}

    public static void main(String[] args) throws IOException {
        List<Puzzle> puzzles = loadPuzzles();
        Path directory = Path.of(System.getProperty(
                "sudoku.saveDir",
                Path.of(System.getProperty("user.home"), ".java-sudoku").toString()));
        GameSave save = new GameSave(directory);
        SwingUtilities.invokeLater(() -> {
            JFrame window = new JFrame("Sudoku");
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            SudokuPanel game = new SudokuPanel(puzzles, save, SudokuPanel::askPlayer);
            window.setContentPane(game);
            window.setResizable(false);
            window.pack();
            window.setLocationRelativeTo(null);
            window.setVisible(true);
            game.focusGrid();
        });
    }

    static List<Puzzle> loadPuzzles() throws IOException {
        List<Puzzle> boards = new ArrayList<>();
        for (String id : PUZZLES) {
            String resource = "/puzzles/" + id + ".txt";
            InputStream input = Sudoku.class.getResourceAsStream(resource);
            if (input == null) {
                throw new FileNotFoundException(resource);
            }
            try (var reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
                boards.add(new Puzzle(id, SudokuBoard.load(reader)));
            }
        }
        return List.copyOf(boards);
    }

    static int puzzleIndex(List<Puzzle> puzzles, String id) {
        for (int index = 0; index < puzzles.size(); index++) {
            if (puzzles.get(index).id().equals(id)) {
                return index;
            }
        }
        return -1;
    }
}
