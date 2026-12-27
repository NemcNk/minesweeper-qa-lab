# Minesweeper QA Lab

![Coverage](https://raw.githubusercontent.com/NemcNk/minesweeper-qa-lab/badges/coverage.svg)
![Mutation](https://raw.githubusercontent.com/NemcNk/minesweeper-qa-lab/badges/mutation.svg)

Minesweeper QA Lab is a practical QA engineering portfolio project built around a Java-based classic Minesweeper application with a JavaFX graphical interface as the system under test, taken through the full test cycle, from requirements to a release report.

The application follows a modular architecture with clearly defined component responsibilities, enabling isolated testing and supporting comprehensive quality validation.

<img src="docs/gameplay/Minesweeper-Gameplay.gif" alt="A game on Easy followed by the statistics screen" width="420">

## Results at a glance

| Requirements | Automated tests | Line coverage | Mutation score | Manual test cases | Defects fixed |
|:------------:|:---------------:|:-------------:|:--------------:|:-----------------:|:-------------:|
|      66      |       586       |     99.6%     |      97%       |        24         |       3       |

Figures are from the [Test Summary Report](docs/test-docs/Test-Summary-Report.md) (build 1.2.0).
Mutation testing covers the logic packages; the UI package is not mutated.

## Defects found

| Defect                                 | Severity | Found by             | What happened                                                                        |
|----------------------------------------|----------|----------------------|--------------------------------------------------------------------------------------|
| [BUG-003](docs/issues/bugs/BUG-003.md) | Critical | Manual test          | Valid statistics were lost on the second launch if one entry in the file was invalid |
| [BUG-002](docs/issues/bugs/BUG-002.md) | Major    | Writing manual tests | Ctrl-click on macOS opened a cell instead of placing a flag                          |
| [BUG-001](docs/issues/bugs/BUG-001.md) | Minor    | Writing unit tests   | The MINES counter changed after a loss                                               |

Each fix has regression tests and evidence of the run before and after it.

## How it is tested

| Level                  | What it checks                                                  |
|------------------------|-----------------------------------------------------------------|
| Unit                   | Rules, model, session and statistics in isolation               |
| Property (jqwik)       | Invariants over generated input                                 |
| Integration            | Game logic, session, timer and storage working together         |
| UI (TestFX)            | Screens, controls, texts and states                             |
| Smoke                  | Startup and the main flow of the real application               |
| E2E                    | Complete games with the real statistics file                    |
| Manual and exploratory | Real hardware, operating system, usability, abnormal conditions |

- **Deterministic core tests:** fixed mine layouts and a controllable time source.
- **Traceability:** tests are linked to requirements, and a generated matrix fails the build on gaps.
- **Testable design:** replaceable time source, mine placement, statistics storage and file operations.

## CI and quality gates

GitHub Actions runs build and tests, mutation testing, static analysis (Checkstyle, SpotBugs, PMD),
smoke and E2E tests, then builds the Allure report and the traceability matrix.

| Gate                 | Threshold                                                            |
|----------------------|----------------------------------------------------------------------|
| Automated tests      | 100% pass                                                            |
| Coverage per package | lines ≥ 90%, branches ≥ 80%                                          |
| Mutation score       | ≥ 90%                                                                |
| Static analysis      | no error-level violations                                            |
| Traceability         | no High requirement and no acceptance criterion left without a check |

Separate workflows build portable applications for Windows and macOS.

**Reports:** [Allure](https://nemcnk.github.io/minesweeper-qa-lab/) ·
[JaCoCo](https://nemcnk.github.io/minesweeper-qa-lab/jacoco/) ·
[PIT](https://nemcnk.github.io/minesweeper-qa-lab/pit/)

## Coverage by package

| Package   | Line coverage                                                                                              | Mutation score                                                                                          |
|-----------|------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------------|
| `core`    | ![core coverage](https://raw.githubusercontent.com/NemcNk/minesweeper-qa-lab/badges/jacoco/core.svg)       | ![core mutation](https://raw.githubusercontent.com/NemcNk/minesweeper-qa-lab/badges/pit/core.svg)       |
| `logging` | ![logging coverage](https://raw.githubusercontent.com/NemcNk/minesweeper-qa-lab/badges/jacoco/logging.svg) | ![logging mutation](https://raw.githubusercontent.com/NemcNk/minesweeper-qa-lab/badges/pit/logging.svg) |
| `session` | ![session coverage](https://raw.githubusercontent.com/NemcNk/minesweeper-qa-lab/badges/jacoco/session.svg) | ![session mutation](https://raw.githubusercontent.com/NemcNk/minesweeper-qa-lab/badges/pit/session.svg) |
| `model`   | ![model coverage](https://raw.githubusercontent.com/NemcNk/minesweeper-qa-lab/badges/jacoco/model.svg)     | ![model mutation](https://raw.githubusercontent.com/NemcNk/minesweeper-qa-lab/badges/pit/model.svg)     |
| `stats`   | ![stats coverage](https://raw.githubusercontent.com/NemcNk/minesweeper-qa-lab/badges/jacoco/stats.svg)     | ![stats mutation](https://raw.githubusercontent.com/NemcNk/minesweeper-qa-lab/badges/pit/stats.svg)     |
| `ui`      | ![ui coverage](https://raw.githubusercontent.com/NemcNk/minesweeper-qa-lab/badges/jacoco/ui.svg)           | not mutated                                                                                             |

## The game

- Five difficulty levels (Easy to God), each with a time limit.
- Safe first click and automatic opening of empty areas.
- Chord action on numbered cells.
- Flags limited to the number of mines.
- Countdown timer, pause and restart.
- Statistics saved between launches: wins, losses and best time.

## Getting started

Requirements: JDK 25, Maven 3.9+, a desktop environment that can run JavaFX.

```bash
# Run the game
mvn -pl minesweeper-app clean javafx:run

# Run all tests except Smoke (includes E2E with real mouse clicks)
mvn clean test

# Smoke or E2E tests only
mvn -pl minesweeper-app -Psmoke test
mvn -pl minesweeper-app -Pe2e test

# Full verification with coverage
mvn clean verify
```

On macOS, grant Accessibility access to your IDE or terminal before running tests that click in the real application.

<details>
<summary>Static analysis, mutation testing, Allure and badges</summary>

```bash
# Static analysis
mvn checkstyle:check
mvn compile spotbugs:check
mvn pmd:check

# Mutation testing
mvn -pl minesweeper-app -Pmutation test-compile org.pitest:pitest-maven:mutationCoverage

# Allure report for the application tests
mvn clean verify
mvn -pl minesweeper-app allure:serve

# Badges (after verify and mutation testing)
mvn -pl quality-tools -DskipTests compile
java -cp quality-tools/target/classes ci.JacocoBadgeGenerator
java -cp quality-tools/target/classes ci.PitBadgeGenerator
```

</details>

## Project structure

| Path                 | Contents                                                  |
|----------------------|-----------------------------------------------------------|
| `minesweeper-app/`   | The game and its tests                                    |
| `quality-tools/`     | Badge and traceability matrix generators with their tests |
| `config/`            | Checkstyle and SpotBugs configuration                     |
| `docs/`              | Requirements, architecture, test documentation, defects   |
| `.github/workflows/` | CI workflows                                              |

The two modules are independent: the application does not depend on `quality-tools`.

## Documentation

| Topic            | Documents                                                                                                                            |
|------------------|--------------------------------------------------------------------------------------------------------------------------------------|
| Requirements     | [BRD](docs/requirements/BRD.md) · [URD](docs/requirements/URD.md) · [SRS](docs/requirements/SRS.md)                                  |
| Design           | [Architecture](docs/architecture.md)                                                                                                 |
| Test planning    | [Test Strategy](docs/test-docs/Test-Strategy.md) · [Test Plan](docs/test-docs/Test-Plan.md)                                          |
| Test execution   | [Test cases](docs/test-docs/test-cases) · [Test runs](docs/test-docs/test-runs) · [Exploratory sessions](docs/test-docs/exploratory) |
| Results          | [Test Summary Report](docs/test-docs/Test-Summary-Report.md) · [Traceability Matrix](docs/test-docs/Traceability-Matrix.md)          |
| Defects and debt | [Defects](docs/issues/bugs) · [Technical debt](docs/issues/technical-debt)                                                           |
| Contributing     | [Test metadata conventions](CONTRIBUTING.md)                                                                                         |
