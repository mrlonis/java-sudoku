package com.mrlonis;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public final class Sudoku {
    private static final String PUZZLE = "/puzzles/first-puzzle.txt";

    private Sudoku() {}

    public static void main(String[] args) throws IOException {
        SudokuBoard board = loadPuzzle();
        SwingUtilities.invokeLater(() -> {
            JFrame window = new JFrame("Sudoku");
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            SudokuPanel game = new SudokuPanel(board);
            window.setContentPane(game);
            window.setResizable(false);
            window.pack();
            window.setLocationRelativeTo(null);
            window.setVisible(true);
            game.focusGrid();
        });
    }

    static SudokuBoard loadPuzzle() throws IOException {
        InputStream input = Sudoku.class.getResourceAsStream(PUZZLE);
        if (input == null) {
            throw new FileNotFoundException(PUZZLE);
        }
        try (var reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
            return SudokuBoard.load(reader);
        }
    }
}
