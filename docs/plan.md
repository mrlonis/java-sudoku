# Java Sudoku development plan

The goal is a 2D Java desktop game for classic 9×9 Sudoku. The proposed first playable version opens one bundled puzzle, lets a player work through it with a mouse or keyboard, and recognizes a valid finish. Starting with one known puzzle gives us a way to judge how the board feels before investing in puzzle generation.

## 1. Make one puzzle playable in tests

Keep the puzzle and its rules in plain Java within the existing Maven module. Store the original clues separately from the player's entries so clearing a cell or restarting cannot erase a clue. The UI will ask this model to place or clear a digit and to identify conflicts and completion.

Keep a duplicate entry and identify every cell that shares its digit in the same row, column, or 3×3 box. Recompute conflicts when an entry changes. A board is solved when all 81 cells are filled with digits 1–9 and all groups are conflict-free.

Use the [first puzzle](../src/main/resources/puzzles/first-puzzle.txt) and its [expected solution](../src/test/resources/puzzles/first-puzzle-solution.txt) for the board tests. Each line represents a row, with `X` for an empty cell. The puzzle has 38 clues and one solution.

For the first test, enter `7` in the top-left cell. The entry stays on the board and conflicts with the given `7` in row 1, column 4. Clear the entry and check that both conflict markers disappear and the clue is intact. Then cover column and box conflicts, fixing one conflict while another remains, and attempting to change a clue. Finish by filling the 43 empty cells from the expected solution and checking that the board reports completion only after the last move.

## 2. Play the same puzzle in a desktop window

Swing is the proposed starting point. It comes with JDK 25 and can display the grid, handle focus, and bind keys without a new runtime dependency. If learning JavaFX is a project goal, choose it at this point and keep the same tested model. [JDK desktop APIs](https://docs.oracle.com/en/java/javase/25/docs/api/java.desktop/module-summary.html) · [JavaFX Maven setup](https://openjfx.io/openjfx-docs/)

Draw clear 3×3 boundaries and distinguish clues, player entries, and the selected cell. Let players click a cell or move with the arrow keys, enter digits 1–9, and erase an entry. Highlight the cells involved in a conflict as soon as a duplicate is entered. A cell's highlight clears once all its conflicts are resolved. Route keyboard and mouse actions through the same game rules.

This is the first playable milestone. From a fresh checkout, follow the launch command added to the README, enter and correct a move, finish the puzzle, and restart it with only the original clues showing.

## 3. Give players a reason to start another game

Start with a small collection of bundled puzzles and a New Game action. Playing a few puzzles will tell us whether pencil marks, undo, or save and resume would improve the experience most. Pick the next feature from playtesting.

If we want generated puzzles, first build a solver that can distinguish zero, one, and multiple solutions. Then generate puzzles by removing clues while preserving a unique solution. Test with fixed random seeds so failures can be replayed. Decide how to rate difficulty separately from checking uniqueness.

## 4. Put the game in a player's hands

Choose the first desktop operating system to support, package a build for it, and try it on a machine without a development checkout. A player should be able to launch the game, start a puzzle, and finish it using the instructions in the README.
