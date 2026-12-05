# Working on Java Sudoku

- Use the Maven Wrapper from the repository root. Match the JDK in `.java-version` and the Node.js version in `.nvmrc`. Spotless uses npm for its Prettier formatters.
- Keep `README.md` focused on what the project does and how to set it up, build it, and run it. Record proposed milestones and open design decisions in [docs/plan.md](docs/plan.md).
- The shared Git hooks come from the `.hooks` submodule. Maven refreshes it from its remote branch with `--force` during initialization, so make hook changes in the upstream hooks repository.

## Before calling work done

1. After the last edit, run `./mvnw spotless:apply` from the root for **all files covered by Spotless**, including on documentation-only changes. Use the full command without a file or staged-change filter.
2. Review the resulting diff. Run `./mvnw spotless:check` to confirm formatting, or `./mvnw clean verify` to run the formatting check and tests together. Use the full build for code or build changes.
3. If you edit a file after formatting, repeat the formatting and verification steps. Report any check that could not finish.
