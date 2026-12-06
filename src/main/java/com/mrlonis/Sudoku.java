package com.mrlonis;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public final class Sudoku {
    private static final List<String> PUZZLES =
            List.of("/puzzles/first-puzzle.txt", "/puzzles/second-puzzle.txt", "/puzzles/third-puzzle.txt");

    private Sudoku() {}

    public static void main(String[] args) throws IOException {
        List<SudokuBoard> puzzles = loadPuzzles();
        SwingUtilities.invokeLater(() -> {
            JFrame window = new JFrame("Sudoku");
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            SudokuPanel game = new SudokuPanel(puzzles);
            window.setContentPane(game);
            window.setResizable(false);
            window.pack();
            window.setLocationRelativeTo(null);
            window.setVisible(true);
            game.focusGrid();
        });
    }

    static List<SudokuBoard> loadPuzzles() throws IOException {
        List<SudokuBoard> boards = new ArrayList<>();
        for (String puzzle : PUZZLES) {
            InputStream input = Sudoku.class.getResourceAsStream(puzzle);
            if (input == null) {
                throw new FileNotFoundException(puzzle);
            }
            try (var reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
                boards.add(SudokuBoard.load(reader));
            }
        }
        return List.copyOf(boards);
    }
}
