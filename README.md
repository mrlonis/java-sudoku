# Java Sudoku

Java Sudoku is a 2D desktop Sudoku game in early development. The repository currently contains a Maven project and a sample JUnit test. The first playable milestone is a classic 9×9 puzzle you can solve with a mouse and keyboard. See the [development plan](docs/plan.md).

## Set up and run the build

Install Git, JDK 25, and Node.js with npm. The project pins the Java and Node versions in [.java-version](.java-version) and [.nvmrc](.nvmrc). The Maven Wrapper supplies Maven.

```sh
git clone --recurse-submodules https://github.com/mrlonis/java-sudoku.git
cd java-sudoku
./mvnw clean verify
```

On Windows, use `mvnw.cmd` in place of `./mvnw`. The build updates the [.hooks](.hooks) submodule, installs the Git commit hooks, runs the tests, and checks formatting. To apply formatting yourself, run `./mvnw spotless:apply` from the repository root.

The build and tests are runnable today. Game launch instructions will appear here with the first playable window.
