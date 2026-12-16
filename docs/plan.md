# Java Sudoku development plan

Java Sudoku is a playable 9×9 desktop game. Milestones 1–7 are complete. Milestone 8 is next.

## 1. Make one puzzle playable in tests

The plain Java board stores fixed clues separately from player entries, identifies duplicates in rows, columns, and 3×3 boxes, and recognizes a complete, conflict-free board. Tests play the [first puzzle](../src/main/resources/puzzles/first-puzzle.txt) from its 38 clues through all 43 moves in the [expected solution](../src/test/resources/puzzles/first-puzzle-solution.txt).

## 2. Play the same puzzle in a desktop window

The Swing window supports mouse and keyboard play, marks every cell involved in a conflict, announces a solved puzzle, and lets the player restart. The [README](../README.md#play) documents the launch command and controls.

## 3. Give players a reason to start another game

The first launch opens on the original puzzle. **New Game** cycles through three bundled puzzles, each with a verified unique solution. **Restart** restores the clues for the puzzle currently on screen.

Puzzle generation remains an optional future idea. If pursued, count solutions as clues are removed, use fixed random seeds to replay failures, and evaluate difficulty separately from uniqueness.

## 4. Highlight matching digits

Selecting a filled cell by mouse or arrow key highlights **every other occurrence of that digit anywhere on the board**. Matches use teal text on a pale teal background. Conflicting matches use dark red text on a coral background. Clues stay bold and player entries keep their regular font.

The selected cell keeps its blue border and its usual selection or conflict background. Selecting a different digit switches the highlights. Selecting an empty cell or erasing the selected entry clears them.

To check this on the first puzzle, enter a `4` in row 1, column 7, then click the given `4` in row 4, column 3. The clicked cell should have its usual selection appearance. Both the entered `4` and the given `4` in row 8, column 1 should change text and background colors. Move to an empty cell and check that the ordinary colors return.

## 5. Pencil marks

Players can toggle pencil mode with **Pencil** or **P** and use the existing digit controls to add or remove candidates in an empty, editable cell. Candidates appear as small digits in fixed positions in a 3×3 grid. Only placed digits participate in matching-digit highlights, conflicts, and completion.

Check by penciling `2` and `4` into one cell, toggling off the `2`, then switching to normal entry and placing a `4`. The cell should display the full-size entry and clear its notes. Restart and New Game should each open a board with no pencil marks.

## 6. Undo

Players can undo successive digit placements, replacements, erasures, and pencil-mark changes. Each undo restores the edited cell’s previous entry and notes, then refreshes matching digits, conflicts, and completion. The selection and pencil mode stay as the player set them. Restart and New Game start a fresh undo history.

Check by placing a digit over a pair of pencil marks, erasing it, and undoing twice. The first undo should restore the digit and the second should restore both notes. Undoing the final move of a solved puzzle should return it to play.

## 7. Save and resume

The game saves the active puzzle after every edit, including pencil-mark changes, erasures, and Undo. Restart and New Game also update the save so closing immediately after either action resumes the correct board. Because neither can be undone, both ask for confirmation when the current puzzle is unsolved and has entries or pencil marks. **Keep Playing** is the default choice. On launch, the game reopens the saved puzzle with its entries and pencil marks intact. Undo starts empty and becomes available after the first new edit.

The versioned save identifies the puzzle by its bundled resource name, such as `second-puzzle`. Only player entries and pencil marks are stored. The game reloads clues from the bundle, resolves the ID against the current puzzle order, and derives conflicts, matches, and completion from the restored board and selection.

Each edit writes a temporary file and atomically replaces the per-user save before the next window event. A missing save opens the original puzzle. An unreadable save or an unknown puzzle ID opens the original puzzle with an explanation.

### Acceptance checks

On the second puzzle, enter a `4` in row 1, column 2, which conflicts with the given `4` in column 1. Pencil `2` and `7` into row 1, column 3. Close immediately and relaunch. Both conflicting digits and both notes should reappear automatically, with Undo disabled. Erase the notes and undo that edit. Both notes should return and Undo should be disabled again.

Restart and relaunch to verify that only the second puzzle's original clues remain. Choose New Game and relaunch to verify that the third puzzle opens. Use a temporary save directory for automated tests. Also cover a reordered puzzle collection, a solved board, a missing or corrupt save, and a failed write that preserves the last successful save.

## 8. Put the game in a player's hands

Choose the first desktop operating system to support, package a build for it, and try it on a machine without a development checkout. A player should be able to launch the game, start a puzzle, and finish it using the instructions in the README.
