# Java Sudoku

Play three classic 9×9 Sudoku puzzles in a Java Swing desktop window. The board highlights duplicate digits as you play and shows a message when you solve the puzzle. See the [development plan](docs/plan.md) for future milestones.

## Set up

Install Git, JDK 25, and Node.js with npm. The project pins the Java and Node versions in [.java-version](.java-version) and [.nvmrc](.nvmrc). The Maven Wrapper supplies Maven.

```sh
git clone --recurse-submodules https://github.com/mrlonis/java-sudoku.git
cd java-sudoku
```

On Windows, use `mvnw.cmd` in place of `./mvnw`.

## Play

From the repository root in a desktop session, compile and launch the game.

```sh
./mvnw compile && java -cp target/classes com.mrlonis.Sudoku
```

Click a cell or use the arrow keys to select it. Type a digit from 1 to 9 or click a digit below the grid. Bold digits are fixed clues.

Click **Pencil** or press **P** to toggle pencil mode. In an empty cell, type or click a digit to add it to the small 3×3 grid of candidates. Enter the same digit again to remove it. Switch off pencil mode and place a digit to replace that cell’s notes. Backspace, Delete, and **Erase** clear the selected cell’s entry or notes in either mode.

Selecting a filled cell highlights every other occurrence of its digit in teal. Matches involved in a conflict appear in red. Select an empty cell or erase the selected entry to clear the matching-digit highlights.

Click **Undo** or press **Ctrl+Z** (**⌘Z** on macOS) to reverse the most recent edit. Repeat to step back through earlier edits. Undoing a digit placed over pencil marks restores all the notes it replaced.

The first launch opens the original puzzle. After each edit, including erasing a cell or using **Undo**, the game saves your entries and pencil marks. Close the window and launch it again to pick up the same puzzle. Undo history starts fresh each time you launch.

**New Game** advances to the next puzzle and wraps back to the first after the third. **Restart** starts the current puzzle over. Both actions clear entries, notes, and undo history, turn off pencil mode, select the top-left cell, and save immediately. Neither can be undone, so if the puzzle is unsolved and has any entries or notes, both ask first. **Keep Playing** is the default choice and leaves the board as it is.

Your save is `.java-sudoku/game.sav` under your home directory. To play in a separate save directory, add `-Dsudoku.saveDir=/path/to/directory` to the `java` command before `-cp`. If the game cannot read a save, it opens the original puzzle and shows a message below the grid. Hover over the message for details.

## Build and test

Run `./mvnw clean verify` to run the tests and check formatting. In a Git clone, the build updates the [.hooks](.hooks) submodule and installs the Git commit hooks. A source archive without Git metadata skips both steps. To apply formatting, run `./mvnw spotless:apply` from the repository root.
