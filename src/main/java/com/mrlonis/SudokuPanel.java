package com.mrlonis;

import static com.mrlonis.SudokuBoard.SIZE;

import com.mrlonis.Sudoku.Puzzle;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.util.List;
import java.util.StringJoiner;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;

@SuppressWarnings("serial")
final class SudokuPanel extends JPanel {
    private static final int CELL_SIZE = 48;
    private static final Color INK = new Color(0x243547);
    private static final Color BLUE = new Color(0x185A9B);
    private static final Color SELECTED = new Color(0xE2EFFC);
    private static final Color CONFLICT = new Color(0xFFDAD4);
    private static final Color MATCH_TEXT = new Color(0x00594F);
    private static final Color MATCH_BACKGROUND = new Color(0xCBF0E5);
    private static final Color CONFLICT_MATCH_TEXT = new Color(0x821D24);
    private static final Color CONFLICT_MATCH_BACKGROUND = new Color(0xFFAC9F);
    private static final Border SELECTION_RING = BorderFactory.createLineBorder(BLUE, 2);
    private static final Border NO_SELECTION = BorderFactory.createEmptyBorder(2, 2, 2, 2);

    private final List<Puzzle> puzzles;
    private final GameSave save;
    private int puzzleIndex;
    private String saveWarning;
    private final GridModel model = new GridModel();
    private final JTable grid;
    private final JLabel status = new JLabel();
    private final JToggleButton pencilMode = new JToggleButton("Pencil");
    private final Action undo = new AbstractAction("Undo") {
        @Override
        public void actionPerformed(ActionEvent event) {
            currentBoard().undo();
            saveAndRefresh();
            focusGrid();
        }
    };

    SudokuPanel(List<Puzzle> puzzles, GameSave save) {
        super(new BorderLayout(0, 10));
        this.puzzles = puzzles;
        this.save = save;
        puzzleIndex = Sudoku.puzzleIndex(puzzles, Sudoku.ORIGINAL_PUZZLE);
        try {
            puzzleIndex = save.resume(puzzles);
        } catch (NoSuchFileException ignored) {
            // First launch starts on the original puzzle.
        } catch (IOException e) {
            saveWarning = "Couldn't load the saved game. Starting a fresh puzzle.";
            status.setToolTipText(e.getMessage());
        }
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        grid = new JTable(model);
        grid.getAccessibleContext().setAccessibleName("Sudoku grid");
        grid.setCellSelectionEnabled(true);
        grid.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        grid.setRowHeight(CELL_SIZE);
        grid.setPreferredSize(new Dimension(SIZE * CELL_SIZE, SIZE * CELL_SIZE));
        grid.setIntercellSpacing(new Dimension(0, 0));
        grid.setShowGrid(false);
        grid.setDefaultRenderer(Object.class, new CellRenderer());
        ListSelectionListener repaintMatches = event -> grid.repaint();
        grid.getSelectionModel().addListSelectionListener(repaintMatches);
        grid.getColumnModel().getSelectionModel().addListSelectionListener(repaintMatches);
        add(grid, BorderLayout.CENTER);

        JPanel digits = new JPanel(new GridLayout(1, SIZE, 3, 0));
        for (int digit = 1; digit <= SIZE; digit++) {
            int value = digit;
            Runnable enter = () -> changeEntry(value);
            digits.add(button(Integer.toString(digit), enter));
            bind(KeyStroke.getKeyStroke(Character.forDigit(digit, 10)), enter);
        }
        digits.setPreferredSize(new Dimension(SIZE * CELL_SIZE, digits.getPreferredSize().height));
        Runnable erase = () -> changeEntry(SudokuBoard.EMPTY);
        bind(KeyStroke.getKeyStroke(KeyEvent.VK_BACK_SPACE, 0), erase);
        bind(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), erase);

        pencilMode.setToolTipText("Toggle pencil mode (P)");
        pencilMode.addActionListener(event -> {
            refresh();
            focusGrid();
        });
        bind(KeyStroke.getKeyStroke(KeyEvent.VK_P, 0), () -> pencilMode.doClick(0));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.TRAILING, 4, 0));
        actions.add(button("Erase", erase));
        actions.add(new JButton(undo));
        getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK), "undo");
        getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.META_DOWN_MASK), "undo");
        getActionMap().put("undo", undo);
        JButton restart = button("Restart", () -> startPuzzle(puzzleIndex));
        restart.setMnemonic(KeyEvent.VK_R);
        actions.add(restart);
        JButton newGame = button("New Game", () -> startPuzzle((puzzleIndex + 1) % puzzles.size()));
        newGame.setMnemonic(KeyEvent.VK_N);
        actions.add(newGame);

        JPanel footer = new JPanel(new BorderLayout(0, 4));
        footer.add(pencilMode, BorderLayout.LINE_START);
        footer.add(actions, BorderLayout.LINE_END);
        footer.add(status, BorderLayout.PAGE_END);
        JPanel controls = new JPanel(new BorderLayout(0, 8));
        controls.add(digits, BorderLayout.CENTER);
        controls.add(footer, BorderLayout.PAGE_END);
        add(controls, BorderLayout.PAGE_END);
        resetSelection();
        refresh();
    }

    private SudokuBoard currentBoard() {
        return puzzles.get(puzzleIndex).board();
    }

    private int selectedDigit() {
        int row = grid.getSelectedRow();
        int column = grid.getSelectedColumn();
        return row < 0 || column < 0 ? SudokuBoard.EMPTY : currentBoard().getValue(row, column);
    }

    private void startPuzzle(int index) {
        puzzleIndex = index;
        currentBoard().restart();
        resetSelection();
        saveAndRefresh();
    }

    private void resetSelection() {
        pencilMode.setSelected(false);
        grid.changeSelection(0, 0, false, false);
    }

    void focusGrid() {
        grid.requestFocusInWindow();
    }

    private JButton button(String name, Runnable move) {
        JButton button = new JButton(name);
        button.addActionListener(event -> {
            move.run();
            focusGrid();
        });
        return button;
    }

    private void bind(KeyStroke stroke, Runnable move) {
        grid.getInputMap().put(stroke, stroke);
        grid.getActionMap().put(stroke, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                move.run();
            }
        });
    }

    private void changeEntry(int digit) {
        int row = grid.getSelectedRow();
        int column = grid.getSelectedColumn();
        if (row < 0 || column < 0) {
            return;
        }
        SudokuBoard board = currentBoard();
        boolean changed;
        if (digit == SudokuBoard.EMPTY) {
            changed = board.clearCell(row, column);
        } else if (pencilMode.isSelected()) {
            changed = board.togglePencilMark(row, column, digit);
        } else {
            changed = board.placeDigit(row, column, digit);
        }
        if (changed) {
            saveAndRefresh();
        }
    }

    private void saveAndRefresh() {
        try {
            save.write(puzzles.get(puzzleIndex));
            saveWarning = null;
            status.setToolTipText(null);
        } catch (IOException e) {
            saveWarning = "Couldn't save this game. Check the save directory.";
            status.setToolTipText(e.getMessage());
        }
        refresh();
    }

    private void refresh() {
        model.fireTableRowsUpdated(0, SIZE - 1);
        undo.setEnabled(currentBoard().canUndo());
        String instruction = pencilMode.isSelected()
                ? "Select an empty cell and toggle a pencil mark."
                : "Select a cell and enter a digit.";
        String boardStatus = currentBoard().isComplete() ? "Puzzle solved!" : instruction;
        status.setText(saveWarning == null ? boardStatus : saveWarning);
    }

    private final class GridModel extends AbstractTableModel {
        @Override
        public int getRowCount() {
            return SIZE;
        }

        @Override
        public int getColumnCount() {
            return SIZE;
        }

        @Override
        public String getValueAt(int row, int column) {
            int digit = currentBoard().getValue(row, column);
            return digit == SudokuBoard.EMPTY ? "" : Integer.toString(digit);
        }
    }

    private final class CellRenderer extends DefaultTableCellRenderer {
        private final Font entryFont = grid.getFont().deriveFont(Font.PLAIN, 24f);
        private final Font clueFont = entryFont.deriveFont(Font.BOLD);
        private final JPanel pencilGrid = new JPanel(new GridLayout(3, 3));
        private final JLabel[] pencilDigits = new JLabel[SIZE];

        CellRenderer() {
            setHorizontalAlignment(SwingConstants.CENTER);
            Font pencilFont = entryFont.deriveFont(11f);
            for (int i = 0; i < SIZE; i++) {
                JLabel label = new JLabel("", SwingConstants.CENTER);
                label.setFont(pencilFont);
                label.setForeground(INK);
                pencilDigits[i] = label;
                pencilGrid.add(label);
            }
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean selected, boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, focused, row, column);
            SudokuBoard board = currentBoard();
            boolean clue = board.isClue(row, column);
            boolean conflict = board.hasConflict(row, column);
            int digit = board.getValue(row, column);
            setFont(clue ? clueFont : entryFont);
            if (!selected && digit != SudokuBoard.EMPTY && digit == selectedDigit()) {
                setForeground(conflict ? CONFLICT_MATCH_TEXT : MATCH_TEXT);
                setBackground(conflict ? CONFLICT_MATCH_BACKGROUND : MATCH_BACKGROUND);
            } else {
                setForeground(clue ? INK : BLUE);
                setBackground(conflict ? CONFLICT : selected ? SELECTED : Color.WHITE);
            }
            Border lines = BorderFactory.createMatteBorder(
                    row == 0 ? 3 : 0,
                    column == 0 ? 3 : 0,
                    (row + 1) % 3 == 0 ? 3 : 1,
                    (column + 1) % 3 == 0 ? 3 : 1,
                    INK);
            setBorder(BorderFactory.createCompoundBorder(lines, selected ? SELECTION_RING : NO_SELECTION));
            return board.hasPencilMarks(row, column) ? renderPencilMarks(board, row, column) : this;
        }

        private JPanel renderPencilMarks(SudokuBoard board, int row, int column) {
            pencilGrid.setBorder(getBorder());
            pencilGrid.setBackground(getBackground());
            StringJoiner marks = new StringJoiner(", ", "Pencil marks ", "");
            for (int digit = 1; digit <= SIZE; digit++) {
                String text = board.hasPencilMark(row, column, digit) ? Integer.toString(digit) : "";
                pencilDigits[digit - 1].setText(text);
                if (!text.isEmpty()) {
                    marks.add(text);
                }
            }
            pencilGrid.getAccessibleContext().setAccessibleName(marks.toString());
            return pencilGrid;
        }
    }
}
