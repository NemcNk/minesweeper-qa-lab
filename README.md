# Minesweeper (QA Lab)
![Coverage](https://raw.githubusercontent.com/NemcNk/minesweeper-qa-lab/badges/coverage.svg)
![Mutation](https://raw.githubusercontent.com/NemcNk/minesweeper-qa-lab/badges/mutation.svg)

A test engineering pet project focused on software quality assurance and test automation, using a modular Java implementation of the classic Minesweeper game with a JavaFX graphical interface as the system under test.

The application follows a modular architecture with clearly defined component responsibilities, enabling isolated testing and supporting comprehensive quality validation.

The project  provides a practical environment for applying unit and integration testing, property-based testing, mutation testing, code coverage analysis, static code analysis, automated quality checks, and CI workflows.

## Features

- Five difficulty levels (Easy to God) with a time limit per level.
- Safe first click.
- Automatic opening of adjacent empty cells (flood fill).
- Chord action: opening neighboring cells around a numbered cell.
- Flags with a limit equal to the number of bombs.
- Countdown timer, pause, and restart. 
- Win and loss screens.
- Persistent session statistics: wins, losses, and best completion time.

## Architecture

The application follows a layered architecture that separates game rules, session management, statistics, and presentation.

| Package   | Responsibility                                                                                             |
|-----------|------------------------------------------------------------------------------------------------------------|
| `model`   | Game data and domain objects: `Coord`, `CellContent`, `CellState`, `GameState`, `GameConfig`, `Difficulty` |
| `core`    | Core game engine, board geometry, bomb placement, and game rules                                           |
| `session` | Game session lifecycle, timer management, pause, restart, and game results                                 |
| `stats`   | Statistics management and persistence through StatsRepository                                              |
| `logging` | Application logging abstractions                                                                           |
| `ui`      | JavaFX screens, rendering, input handling, and UI identifiers                                              |
| `app`     | Application entry point and initialization                                                                 |

The main architectural principle is the separation of game logic from JavaFX. Core game rules can be tested independently of the graphical interface.

## Quality Assurance

Quality assurance is an integral part of this project.

The testing infrastructure combines automated tests, code coverage analysis, mutation testing, and Allure reporting.

### Quality Dashboard

| Tool             | Purpose                               | Report           |
|------------------|---------------------------------------|------------------|
| `JUnit6`         | Automated test execution              | Surefire         |
| `AssertJ`        | Fluent assertions                     | Test results     |
| `jqwik`          | Property-based testing                | Allure           |
| `JaCoCo`         | Code coverage analysis                | Coverage Report  |
| `PIT`            | Mutation testing                      | Mutation Reports |
| `Allure`         | Test execution reporting              | Allure Report    |
| `GitHub Actions` | Continuous integration and automation | Workflows        |

### Allure Test Report

The project uses Allure to provide a structured view of automated test execution.

#### Open Allure Test Report

The report organizes test results using the following hierarchy:

**Behaviors**
* Epic
* Feature
* Story

**Suites**
* Existing test class structure.

**Tags**
* Unit 
* Integration 
* Property 
* Regression

**Severity**
* BLOCKER 
* CRITICAL 
* NORMAL 
* MINOR 
* TRIVIAL

**Test Cases**
* DisplayName 
* Description 
* Execution status and test details.

The classification is based on the responsibility of each test class and the actual behavior verified by individual test scenarios.

### JaCoCo — Code Coverage

JaCoCo measures line coverage across application packages.

| Package   | Coverage                                                                                          |
|-----------|---------------------------------------------------------------------------------------------------|
| `core`    | ![Core](https://raw.githubusercontent.com/NemcNk/minesweeper-qa-lab/badges/jacoco/core.svg)       |
| `logging` | ![Logging](https://raw.githubusercontent.com/NemcNk/minesweeper-qa-lab/badges/jacoco/logging.svg) |
| `session` | ![Session](https://raw.githubusercontent.com/NemcNk/minesweeper-qa-lab/badges/jacoco/session.svg) |
| `model`   | ![Model](https://raw.githubusercontent.com/NemcNk/minesweeper-qa-lab/badges/jacoco/model.svg)     |
| `stats`   | ![Stats](https://raw.githubusercontent.com/NemcNk/minesweeper-qa-lab/badges/jacoco/stats.svg)     |
| `ui`      | ![Ui](https://raw.githubusercontent.com/NemcNk/minesweeper-qa-lab/badges/jacoco/ui.svg)           |

Coverage reports are generated during the Maven verification lifecycle.

The main XML report is available at:

target/site/jacoco/jacoco.xml

### PIT — Mutation Testing

PIT evaluates the effectiveness of the test suite by introducing artificial changes (mutations) into application code.

The mutation score indicates how effectively the tests detect these changes.

| Package   | Mutation score                                                                                 |
|-----------|------------------------------------------------------------------------------------------------|
| `core`    | ![Core](https://raw.githubusercontent.com/NemcNk/minesweeper-qa-lab/badges/pit/core.svg)       |
| `logging` | ![Logging](https://raw.githubusercontent.com/NemcNk/minesweeper-qa-lab/badges/pit/logging.svg) |
| `session` | ![Session](https://raw.githubusercontent.com/NemcNk/minesweeper-qa-lab/badges/pit/session.svg) |
| `model`   | ![Model](https://raw.githubusercontent.com/NemcNk/minesweeper-qa-lab/badges/pit/model.svg)     |
| `stats`   | ![Stats](https://raw.githubusercontent.com/NemcNk/minesweeper-qa-lab/badges/pit/stats.svg)     |

Mutation testing is executed separately from the standard Maven verification lifecycle using the mutation profile.

## Test Strategy

The project uses several testing approaches.

| Test Type   | Purpose                                                     |
|-------------|-------------------------------------------------------------|
| Unit        | Verify individual classes and isolated application behavior |
| Integration | Verify interactions between application components          |
| Property    | Verify general invariants across generated input data       |
| Regression  | Protect previously verified behavior against regressions    |

### Testing Principles

* Deterministic scenarios: Core game tests use fixed bomb layouts, ensuring predictable results.
* No JavaFX dependency in core tests: Game logic is tested independently of the graphical interface.
* Controlled time: Timer behavior is tested through the Ticker abstraction without real-time delays.
* Isolated persistence tests: Statistics repositories are tested using temporary files and directories.
* Property-based testing: jqwik generates multiple input combinations to verify general behavioral invariants.

### Allure Metadata Standard

New test classes should follow a consistent metadata convention.

**For JUnit 6 tests:**
* @Epic identifies the application domain. 
* @Feature identifies the functional area. 
* @Story identifies the tested behavior. 
* @Severity defines scenario criticality. 
* @Tag identifies the test type. 
* @DisplayName provides a readable test case name. 
* @Description explains the expected behavior being verified.

JUnit tests should use:
org.junit.jupiter.api.Tag

**For jqwik property-based tests:**
* Use @Property without JUnit test annotations.
* Use @Label instead of @DisplayName.
* Use net.jqwik.api.Tag instead of the JUnit Tag.
* Place common metadata at class level where supported by the Allure adapter.
* Use method-level @Story and @Description only after compatibility with the configured adapter version has been verified.

## Continuous Integration

The project uses GitHub Actions to automate testing and quality verification.

Workflow:

.github/workflows/ci-quality-checks.yml

### CI Pipeline

| Stage              | Description                                        |
|--------------------|----------------------------------------------------|
| Build & Test       | Maven verification and automated test execution    |
| JaCoCo             | Code coverage generation                           |
| Allure             | Test result collection and HTML report generation  |
| PIT                | Mutation testing                                   |
| Badge Generation   | Automated SVG badge generation                     |
| Badge Publication  | Publication of quality badges to the badges branch |
| Allure Publication | Deployment of the Allure report to GitHub Pages    |

### Published Reports
#### Allure Report
https://nemcnk.github.io/minesweeper-qa-lab/

Published to the gh-pages branch and accessible through GitHub Pages.

The pipeline restores previous Allure history when available, allowing historical test trends to be maintained between report generations.

#### Quality Badges
Published to the badges branch:

* Overall core coverage.
* Package-level JaCoCo coverage.
* Overall mutation score.
* Package-level PIT mutation scores.

The CI pipeline verifies generated reports and badges before publication.

Reports and build artifacts are also uploaded to GitHub Actions and retained according to the workflow configuration.

## Requirements

* JDK 25
* Maven 3.9+
* JavaFX-compatible desktop environment for running the application

## Build, test, run

#### Build and run tests
```
mvn clean test 
```
#### Full verification
```
mvn clean verify site 
```
Runs the Maven verification lifecycle, including automated tests and configured quality checks such as JaCoCo.

#### Mutation Testing
```
mvn -B -ntp -Pmutation \
  test-compile \
  org.pitest:pitest-maven:mutationCoverage
```
#### Generate Allure report locally
```
mvn allure:report
```
The generated report is available at:

target/site/allure-maven-plugin/index.html

#### Run the application
Launch app/Main from your IDE

## Project Documentation

Known and fixed defects, including their descriptions and resolutions, are documented in: [`docs/qa/bugs`](docs/qa/bugs).

**Project:** Minesweeper — QA Lab

**Focus:** Java · Automated Testing · Quality Engineering · CI/CD