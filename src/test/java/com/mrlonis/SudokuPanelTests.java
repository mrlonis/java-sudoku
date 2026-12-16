package com.mrlonis;

import static com.mrlonis.PuzzleFixtures.readFixture;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mrlonis.Sudoku.Puzzle;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import javax.swing.AbstractButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SudokuPanelTests {
    @TempDir
    Path saveDirectory;

    private SudokuPanel panel;
    private JTable grid;
    private JLabel status;
    private final List<String> prompts = new ArrayList<>();
    private boolean discardConfirmed = true;

    @BeforeEach
    void openPuzzle() throws Exception {
        openPuzzle(Sudoku.loadPuzzles());
    }

    private void openPuzzle(List<Puzzle> puzzles) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            panel = new SudokuPanel(puzzles, new GameSave(saveDirectory), (parent, action, message) -> {
                prompts.add(action);
                return discardConfirmed;
            });
            grid = controls(JTable.class).findFirst().orElseThrow();
            status = controls(JLabel.class).findFirst().orElseThrow();
        });
    }

    @Test
    void relaunchRestoresConflictsNotesAndOnlyNewUndoHistory() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            click("New Game");
            press(KeyEvent.VK_RIGHT);
            type('4');
            press(KeyEvent.VK_RIGHT);
            click("Pencil");
            type('2');
            type('7');
        });
        openPuzzle();
        SwingUtilities.invokeAndWait(() -> {
            assertEquals("4", cell(0, 0).getText());
            assertEquals("4", cell(0, 1).getText());
            assertTrue(cell(0, 0).getFont().isBold());
            assertFalse(cell(0, 1).getFont().isBold());
            assertRecolored(colors(0, 0), colors(0, 1)); // The selected clue and its conflicting match.
            grid.changeSelection(0, 2, false, false);
            assertEquals(cell(0, 0).getBackground(), cell(0, 1).getBackground());
            assertNotEquals(cell(0, 3).getBackground(), cell(0, 1).getBackground());
            assertPencilMarks(0, 2, 2, 7);
            assertFalse(button("Pencil").isSelected());
            assertFalse(button("Undo").isEnabled());
            click("Erase");
            assertEquals("", cell(0, 2).getText());
            assertTrue(button("Undo").isEnabled());
            click("Undo");
            assertPencilMarks(0, 2, 2, 7);
            assertFalse(button("Undo").isEnabled());
        });
        openPuzzle();
        SwingUtilities.invokeAndWait(() -> {
            assertPencilMarks(0, 2, 2, 7);
            grid.changeSelection(0, 2, false, false);
            click("Erase");
        });
        openPuzzle();
        SwingUtilities.invokeAndWait(() -> assertEquals("", cell(0, 2).getText()));
    }

    @Test
    void restartAndNewGameSaveImmediately() throws Exception {
        List<String> second = readFixture("second-puzzle.txt").lines().toList();
        List<String> third = readFixture("third-puzzle.txt").lines().toList();
        SwingUtilities.invokeAndWait(() -> {
            click("New Game");
            press(KeyEvent.VK_RIGHT);
            type('4');
            press(KeyEvent.VK_RIGHT);
            click("Pencil");
            type('7');
            click("Restart");
        });
        openPuzzle();
        SwingUtilities.invokeAndWait(() -> {
            assertFreshPuzzle(second);
            click("New Game");
        });
        openPuzzle();
        SwingUtilities.invokeAndWait(() -> assertFreshPuzzle(third));
    }

    @Test
    void restartAndNewGameAskBeforeClearingProgressAndKeepItWhenDeclined() throws Exception {
        List<String> first = readFixture("first-puzzle.txt").lines().toList();
        List<String> second = readFixture("second-puzzle.txt").lines().toList();
        SwingUtilities.invokeAndWait(() -> {
            click("Restart"); // Nothing to lose on a fresh board.
            assertEquals(List.of(), prompts);

            type('8');
            press(KeyEvent.VK_RIGHT);
            click("Pencil");
            type('2');
            discardConfirmed = false;
            click("Restart");
            click("New Game");
            assertEquals(List.of("Restart", "New Game"), prompts);
            assertEquals("8", cell(0, 0).getText());
            assertPencilMarks(0, 1, 2);
            assertTrue(button("Pencil").isSelected());
            assertEquals(1, grid.getSelectedColumn());
            assertTrue(button("Undo").isEnabled());
        });
        openPuzzle();
        SwingUtilities.invokeAndWait(() -> {
            assertEquals("8", cell(0, 0).getText());
            assertPencilMarks(0, 1, 2);
            discardConfirmed = true;
            click("Restart");
            assertFreshPuzzle(first);
            assertEquals(List.of("Restart", "New Game", "Restart"), prompts);

            press(KeyEvent.VK_RIGHT);
            click("Pencil");
            type('5'); // Pencil marks alone count as progress.
            click("New Game");
            assertFreshPuzzle(second);
            assertEquals(List.of("Restart", "New Game", "Restart", "New Game"), prompts);
        });
        openPuzzle();
        SwingUtilities.invokeAndWait(() -> assertFreshPuzzle(second));
    }

    @Test
    void reorderedCollectionResumesByIdAndAdvancesInTheNewOrder() throws Exception {
        List<String> first = readFixture("first-puzzle.txt").lines().toList();
        SwingUtilities.invokeAndWait(() -> {
            click("New Game");
            press(KeyEvent.VK_RIGHT);
            type('4');
        });
        List<Puzzle> puzzles = Sudoku.loadPuzzles();
        openPuzzle(List.of(puzzles.get(1), puzzles.get(0), puzzles.get(2)));
        SwingUtilities.invokeAndWait(() -> {
            assertEquals("4", cell(0, 0).getText());
            assertEquals("4", cell(0, 1).getText());
            click("New Game");
            assertFreshPuzzle(first);
        });
    }

    @Test
    void solvedBoardReopensWithItsCompletionMessageAndEmptyUndoHistory() throws Exception {
        List<String> solution = readFixture("first-puzzle-solution.txt").lines().toList();
        SwingUtilities.invokeAndWait(() -> solve(solution));
        openPuzzle();
        SwingUtilities.invokeAndWait(() -> {
            assertEquals(solution, rows());
            assertEquals("Puzzle solved!", status.getText());
            assertFalse(button("Undo").isEnabled());
        });
    }

    @Test
    void corruptAndUnknownSavesExplainTheProblemAndAllowFreshPlay() throws Exception {
        List<String> first = readFixture("first-puzzle.txt").lines().toList();
        Files.write(saveDirectory.resolve("game.sav"), new byte[] {1});
        openPuzzle();
        SwingUtilities.invokeAndWait(() -> {
            assertEquals(first, rows());
            assertTrue(status.getText().contains("Couldn't load"));
            assertEquals("Incomplete save file", status.getToolTipText());
        });
        var save = new GameSave(saveDirectory);
        save.write(new Puzzle("retired-puzzle", Sudoku.loadPuzzles().getFirst().board()));
        openPuzzle(Sudoku.loadPuzzles().reversed());
        SwingUtilities.invokeAndWait(() -> {
            assertEquals(first, rows());
            assertTrue(status.getToolTipText().contains("Unknown saved puzzle"));
            type('8');
        });
        openPuzzle();
        SwingUtilities.invokeAndWait(() -> {
            assertEquals("8", cell(0, 0).getText());
            assertEquals("Select a cell and enter a digit.", status.getText());
        });
    }

    @Test
    void failedSaveKeepsPlayAvailableAndNextEditRetriesAllProgress() throws Exception {
        Path blocked = Files.createDirectory(saveDirectory.resolve("game.sav"));
        SwingUtilities.invokeAndWait(() -> {
            type('8');
            assertEquals("8", cell(0, 0).getText());
            assertTrue(status.getText().contains("Couldn't save"));
            assertTrue(button("Undo").isEnabled());
        });
        Files.delete(blocked);
        SwingUtilities.invokeAndWait(() -> {
            press(KeyEvent.VK_RIGHT);
            type('5');
            assertEquals("Select a cell and enter a digit.", status.getText());
        });
        openPuzzle();
        SwingUtilities.invokeAndWait(() -> {
            assertEquals("8", cell(0, 0).getText());
            assertEquals("5", cell(0, 1).getText());
            assertFalse(button("Undo").isEnabled());
        });
    }

    @Test
    void pencilModeUsesKeysAndButtonsWithoutHighlightingCandidates() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Color selected = cell(0, 0).getBackground();
            Color plain = cell(0, 1).getBackground();
            CellColors givenFour = colors(3, 2);
            click("Pencil");
            type('2');
            click("4");
            assertPencilMarks(0, 0, 2, 4);
            assertEquals(selected, renderedCell(0, 0).getBackground());
            assertEquals(givenFour, colors(3, 2));
            type('2');
            assertPencilMarks(0, 0, 4);

            grid.changeSelection(3, 2, false, false); // Select a placed 4.
            assertEquals(plain, renderedCell(0, 0).getBackground());
            grid.changeSelection(0, 0, false, false);
            press(KeyEvent.VK_P);
            assertPencilMarks(0, 0, 4);
            click("4");
            assertEquals("4", cell(0, 0).getText());
            assertRecolored(givenFour, colors(3, 2));
            press(KeyEvent.VK_BACK_SPACE);
            assertEquals("", cell(0, 0).getText());

            press(KeyEvent.VK_P);
            type('9');
            assertPencilMarks(0, 0, 9);
            click("Erase");
            assertEquals("", cell(0, 0).getText());
        });
    }

    @Test
    void undoButtonAndShortcutsRestoreTheDigitThenBothNotesAndRefreshHighlights() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            CellColors clue = colors(0, 3);
            AbstractButton undo = button("Undo");
            assertFalse(undo.isEnabled());
            click("Pencil");
            type('2');
            type('4');
            click("Pencil");
            type('7');
            CellColors conflictingSeven = colors(0, 3);
            CellColors matchingSeven = colors(6, 1);
            assertRecolored(clue, conflictingSeven);
            assertRecolored(clue, matchingSeven);
            click("Erase");
            assertEquals(clue, colors(0, 3));
            assertEquals(clue, colors(6, 1));
            assertTrue(undo.isEnabled());

            click("Undo");
            assertEquals("7", cell(0, 0).getText());
            assertEquals(conflictingSeven, colors(0, 3));
            assertEquals(matchingSeven, colors(6, 1));
            key(panel, KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK));
            assertPencilMarks(0, 0, 2, 4);
            assertEquals(clue, colors(0, 3));
            assertEquals(clue, colors(6, 1));

            press(KeyEvent.VK_RIGHT);
            click("Pencil");
            key(panel, KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.META_DOWN_MASK));
            assertPencilMarks(0, 0, 2);
            assertEquals(1, grid.getSelectedColumn());
            assertTrue(button("Pencil").isSelected());
            click("Undo");
            assertEquals("", cell(0, 0).getText());
            assertFalse(undo.isEnabled());
        });
    }

    @Test
    void restartAndNewGameClearPencilMarksAndRestoreNormalEntry() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            click("Pencil");
            type('1');
            click("Restart");
            assertEquals("", cell(0, 0).getText());
            type('8');
            assertEquals("8", cell(0, 0).getText());

            press(KeyEvent.VK_RIGHT);
            click("Pencil");
            type('9');
            assertPencilMarks(0, 1, 9);
            click("New Game");
            press(KeyEvent.VK_RIGHT);
            assertEquals("", cell(0, 1).getText());
            type('9');
            assertEquals("9", cell(0, 1).getText());
            click("New Game");
            click("New Game");
            assertEquals("", cell(0, 0).getText());
            assertEquals("", cell(0, 1).getText());
        });
    }

    @Test
    void matchingDigitsFollowSelectionAcrossTheBoardAndClearOnErase() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            grid.changeSelection(0, 6, false, false);
            type('4');
            grid.changeSelection(3, 3, false, false);
            CellColors entry = colors(0, 6);
            CellColors clue = colors(7, 0);
            Color selected = cell(3, 3).getBackground();

            grid.changeSelection(3, 2, false, false);
            assertEquals(new CellColors(clue.text(), selected), colors(3, 2));
            assertRecolored(entry, colors(0, 6));
            assertFalse(cell(0, 6).getFont().isBold());
            assertRecolored(clue, colors(7, 0));
            assertTrue(cell(7, 0).getFont().isBold());
            assertEquals(clue, colors(6, 2)); // An 8.

            press(KeyEvent.VK_LEFT); // From the given 4 to the given 8.
            assertRecolored(clue, colors(6, 2));
            assertEquals(entry, colors(0, 6));
            assertEquals(clue, colors(7, 0));
            press(KeyEvent.VK_RIGHT);
            press(KeyEvent.VK_RIGHT); // Empty cell.
            assertEquals(clue, colors(6, 2));
            assertEquals(entry, colors(0, 6));
            assertEquals(clue, colors(7, 0));

            grid.changeSelection(0, 6, false, false);
            assertRecolored(clue, colors(7, 0));
            press(KeyEvent.VK_DELETE);
            assertEquals(clue, colors(7, 0));
        });
    }

    @Test
    void duplicateAndClueStayVisibleUntilTheirLastConflictIsFixed() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Color selected = cell(0, 0).getBackground();
            Border selectionRing = ((CompoundBorder) cell(0, 0).getBorder()).getInsideBorder();
            Color plain = cell(0, 3).getBackground();
            assertNotEquals(plain, selected);

            type('7');
            Color conflict = cell(0, 0).getBackground();
            assertNotEquals(selected, conflict);
            assertNotEquals(plain, conflict);
            assertEquals(selectionRing, ((CompoundBorder) cell(0, 0).getBorder()).getInsideBorder());
            CellColors matchingConflict = colors(0, 3);
            assertRecolored(colors(0, 0), matchingConflict);
            assertRecolored(colors(6, 1), matchingConflict); // Another 7, outside the conflict.
            assertEquals("7", cell(0, 0).getText());
            assertEquals("7", cell(0, 3).getText());
            assertFalse(cell(0, 0).getFont().isBold());
            assertTrue(cell(0, 3).getFont().isBold());

            grid.changeSelection(2, 0, false, false);
            click("7");
            assertEquals(conflict, cell(2, 0).getBackground());
            assertEquals(matchingConflict, colors(0, 0));
            click("1");
            assertEquals(selected, cell(2, 0).getBackground());
            assertEquals(conflict, cell(0, 0).getBackground());
            assertEquals(conflict, cell(0, 3).getBackground());
            assertRecolored(colors(0, 3), matchingConflict);
            grid.changeSelection(0, 0, false, false);
            type('8');
            assertEquals(selected, cell(0, 0).getBackground());
            assertEquals(plain, cell(0, 3).getBackground());
            assertEquals(plain, cell(2, 0).getBackground());
        });
    }

    @Test
    void arrowsDigitButtonsAndEraseKeysActOnTheSelectedCell() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Color selected = cell(0, 0).getBackground();
            press(KeyEvent.VK_RIGHT);
            assertEquals(selected, cell(0, 1).getBackground());
            press(KeyEvent.VK_DOWN);
            click("4");
            assertEquals("4", cell(1, 1).getText());
            press(KeyEvent.VK_BACK_SPACE);
            assertEquals("", cell(1, 1).getText());
            type('4');
            press(KeyEvent.VK_DELETE);
            assertEquals("", cell(1, 1).getText());
            press(KeyEvent.VK_LEFT);
            press(KeyEvent.VK_UP);
            type('8');
            assertEquals("8", cell(0, 0).getText());
            click("Erase");
            assertEquals("", cell(0, 0).getText());

            grid.changeSelection(0, 3, false, false);
            click("5");
            press(KeyEvent.VK_DELETE);
            assertEquals("7", cell(0, 3).getText());
        });
    }

    @Test
    void undoingTheLastDigitReopensThePuzzleAndAllowsFinishingAgain() throws Exception {
        List<String> solution = readFixture("first-puzzle-solution.txt").lines().toList();
        SwingUtilities.invokeAndWait(() -> {
            List<String> original = rows();
            solve(solution);
            int row = grid.getSelectedRow();
            int column = grid.getSelectedColumn();
            click("Undo");
            assertEquals("", cell(row, column).getText());
            assertEquals("Select a cell and enter a digit.", status.getText());
            type(solution.get(row).charAt(column));
            assertEquals("Puzzle solved!", status.getText());
            click("Restart");
            assertFreshPuzzle(original);
        });
    }

    @Test
    void newGameCyclesThroughThreePuzzlesAndRestartRestoresCurrentClues() throws Exception {
        List<String> first = readFixture("first-puzzle.txt").lines().toList();
        List<String> solution = readFixture("first-puzzle-solution.txt").lines().toList();
        List<String> second = readFixture("second-puzzle.txt").lines().toList();
        List<String> third = readFixture("third-puzzle.txt").lines().toList();
        SwingUtilities.invokeAndWait(() -> {
            assertFreshPuzzle(first);
            Color selected = cell(0, 0).getBackground();
            Color plain = cell(0, 1).getBackground();
            solve(solution);
            click("New Game");
            assertFreshPuzzle(second);
            assertEquals(List.of(), prompts); // A solved puzzle has nothing left to lose.

            press(KeyEvent.VK_RIGHT);
            type('4');
            assertEquals("4", cell(0, 1).getText());
            Color conflict = cell(0, 1).getBackground();
            assertNotEquals(selected, conflict);
            assertRecolored(colors(0, 1), colors(0, 0));
            click("Restart");
            assertFreshPuzzle(second);
            assertTrue(cell(0, 0).getFont().isBold());
            assertEquals(selected, cell(0, 0).getBackground());
            assertEquals(plain, cell(0, 1).getBackground());

            click("New Game");
            assertFreshPuzzle(third);
            press(KeyEvent.VK_RIGHT);
            type('2');
            assertEquals(conflict, cell(0, 1).getBackground());
            click("New Game");
            assertFreshPuzzle(first);
            assertEquals(selected, cell(0, 0).getBackground());
            assertEquals(plain, cell(0, 1).getBackground());
            assertEquals(List.of("Restart", "New Game"), prompts);
        });
    }

    private void solve(List<String> solution) {
        for (int row = 0; row < grid.getRowCount(); row++) {
            for (int col = 0; col < grid.getColumnCount(); col++) {
                if (cell(row, col).getText().isEmpty()) {
                    assertEquals("Select a cell and enter a digit.", status.getText());
                    grid.changeSelection(row, col, false, false);
                    type(solution.get(row).charAt(col));
                }
            }
        }
        assertEquals(solution, rows());
        assertEquals("Puzzle solved!", status.getText());
    }

    private void assertFreshPuzzle(List<String> clues) {
        assertEquals(clues, rows());
        assertFalse(button("Undo").isEnabled());
        assertEquals("Select a cell and enter a digit.", status.getText());
        assertEquals(0, grid.getSelectedRow());
        assertEquals(0, grid.getSelectedColumn());
    }

    private List<String> rows() {
        return IntStream.range(0, grid.getRowCount())
                .mapToObj(row -> {
                    StringBuilder digits = new StringBuilder();
                    for (int col = 0; col < grid.getColumnCount(); col++) {
                        String value = cell(row, col).getText();
                        digits.append(value.isEmpty() ? "X" : value);
                    }
                    return digits.toString();
                })
                .toList();
    }

    private void assertPencilMarks(int row, int column, Integer... digits) {
        JPanel marks = (JPanel) renderedCell(row, column);
        GridLayout layout = (GridLayout) marks.getLayout();
        assertEquals(3, layout.getRows());
        assertEquals(3, layout.getColumns());
        Set<Integer> expected = Set.of(digits);
        for (int digit = 1; digit <= 9; digit++) {
            JLabel label = (JLabel) marks.getComponent(digit - 1);
            assertEquals(expected.contains(digit) ? Integer.toString(digit) : "", label.getText());
        }
    }

    private Component renderedCell(int row, int column) {
        return grid.prepareRenderer(grid.getCellRenderer(row, column), row, column);
    }

    private JLabel cell(int row, int column) {
        return (JLabel) renderedCell(row, column);
    }

    private record CellColors(Color text, Color background) {}

    private CellColors colors(int row, int column) {
        JLabel label = cell(row, column);
        return new CellColors(label.getForeground(), label.getBackground());
    }

    private static void assertRecolored(CellColors original, CellColors highlighted) {
        assertNotEquals(original.text(), highlighted.text());
        assertNotEquals(original.background(), highlighted.background());
    }

    private void type(char digit) {
        key(grid, KeyStroke.getKeyStroke(digit));
    }

    private void press(int code) {
        key(grid, KeyStroke.getKeyStroke(code, 0));
    }

    private void key(JComponent component, KeyStroke stroke) {
        ActionListener action = component.getActionForKeyStroke(stroke);
        assertNotNull(action, stroke.toString());
        action.actionPerformed(new ActionEvent(component, ActionEvent.ACTION_PERFORMED, stroke.toString()));
    }

    private void click(String text) {
        button(text).doClick(0);
    }

    private AbstractButton button(String text) {
        return controls(AbstractButton.class)
                .filter(button -> text.equals(button.getText()))
                .findFirst()
                .orElseThrow();
    }

    private <T> Stream<T> controls(Class<T> type) {
        return children(panel).filter(type::isInstance).map(type::cast);
    }

    private static Stream<Component> children(Container parent) {
        return Arrays.stream(parent.getComponents())
                .flatMap(child -> child instanceof JPanel group ? children(group) : Stream.of(child));
    }
}
