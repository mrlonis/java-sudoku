# Java Sudoku development plan

Java Sudoku is a playable 9×9 desktop game. Milestones 1–3 are complete. Milestone 4 is next.

## 1. Make one puzzle playable in tests

The plain Java board stores fixed clues separately from player entries, identifies duplicates in rows, columns, and 3×3 boxes, and recognizes a complete, conflict-free board. Tests play the [first puzzle](../src/main/resources/puzzles/first-puzzle.txt) from its 38 clues through all 43 moves in the [expected solution](../src/test/resources/puzzles/first-puzzle-solution.txt).

## 2. Play the same puzzle in a desktop window

The Swing window supports mouse and keyboard play, marks every cell involved in a conflict, announces a solved puzzle, and lets the player restart. The [README](../README.md#play) documents the launch command and controls.

## 3. Give players a reason to start another game

The game opens on the original puzzle. **New Game** cycles through three bundled puzzles, each with a verified unique solution. **Restart** restores the clues for the puzzle currently on screen.

Puzzle generation remains an optional future idea. If pursued, count solutions as clues are removed, use fixed random seeds to replay failures, and evaluate difficulty separately from uniqueness.

## 4. Highlight matching digits

When the player clicks a filled cell, highlight **every other occurrence of that digit anywhere on the board**. Change both the digit's text color and the cell's background color for each match, including fixed clues and player entries. The clicked cell keeps its usual blue border and pale blue background. If it already contains a duplicate, keep its existing conflict background and blue border. Keep the clue and entry fonts distinguishable.

Follow the selection when the player uses the arrow keys. Selecting a different digit switches the highlights. Selecting an empty cell or erasing the selected entry clears them. If another matching cell is also in conflict, use a distinct pair of text and background colors for that combination so the duplicate is still visible.

To check this on the first puzzle, enter a `4` in row 1, column 7, then click the given `4` in row 4, column 3. The clicked cell should have its usual selection appearance. Both the entered `4` and the given `4` in row 8, column 1 should change text and background colors. Move to an empty cell and check that the ordinary colors return.

## 5. Pencil marks

Let players toggle pencil mode and use the existing digit controls to add or remove candidates in an empty, editable cell. Show the candidates as small digits arranged in a 3×3 grid. Only placed digits participate in matching-digit highlights, conflicts, and completion.

Check by penciling `2` and `4` into one cell, toggling off the `2`, then switching to normal entry and placing a `4`. The cell should display the full-size entry and clear its notes. Restart and New Game should each open a board with no pencil marks.

## 6. Undo

Let players undo successive edits to the current puzzle, including placement, replacement, erasure, and pencil-mark changes. Restore the cell's prior contents and refresh matching digits, conflicts, and completion after each undo. Start a fresh undo history on Restart and New Game.

Check by placing a digit over a pair of pencil marks, erasing it, and undoing twice. The first undo should restore the digit and the second should restore both notes. Undoing the final move of a solved puzzle should return it to play.

## 7. Save and resume

Let players close the game and resume the same puzzle with their entries and pencil marks intact. Identify the puzzle in the save so progress can be restored even if the order of the bundled puzzles changes. When loading, derive conflicts and completion from the restored board. Decide during this milestone whether saving is automatic or player-initiated and whether undo history carries across sessions.

Check by starting the second puzzle, making a conflicting entry and a pencil mark in separate cells, saving, and closing the application. Relaunch and resume. Verify the puzzle, entry, conflict, and note, then use Restart to restore that puzzle's original clues.

## 8. Put the game in a player's hands

Choose the first desktop operating system to support, package a build for it, and try it on a machine without a development checkout. A player should be able to launch the game, start a puzzle, and finish it using the instructions in the README.
