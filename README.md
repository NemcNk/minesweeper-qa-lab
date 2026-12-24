# Minesweeper (QA Lab)
![Coverage](https://raw.githubusercontent.com/NemcNk/minesweeper-qa-lab/badges/coverage.svg)
![Mutation](https://raw.githubusercontent.com/NemcNk/minesweeper-qa-lab/badges/mutation.svg)

Minesweeper QA Lab is practical QA engineering portfolio project built around a Java-based classic Minesweeper application with a JavaFX graphical interface as the system under test. Its primary purpose is to demonstrate practical QA engineering skills through the design, implementation, and maintenance of a comprehensive automated testing and quality assurance infrastructure.

The application follows a modular architecture with clearly defined component responsibilities, enabling isolated testing and supporting comprehensive quality validation.

The project showcases experience with unit and integration testing, property-based testing, mutation testing, code coverage analysis, static code analysis, automated quality gates, and CI/CD workflows.


## Features

- Five difficulty levels (Easy to God) with a time limit per level.
- Safe first click.
- Automatic opening of adjacent empty cells (flood fill).
- Chord action: opening neighboring cells around a numbered cell.
- Flags with a limit equal to the number of bombs.
- Countdown timer, pause, and restart. 
- Win and loss screens.
- Persistent session statistics: wins, losses, and best completion time.

## Project Structure

The project is a Maven multi-module build. Product code and quality infrastructure are separated, so the application artifact contains only what the game needs.

| Module            | Responsibility                                                                                           |
|-------------------|----------------------------------------------------------------------------------------------------------|
| `minesweeper-app` | The JavaFX game and all its tests (unit, integration, property-based, smoke, UI). Packaged as the app.   |
| `quality-tools`   | Quality infrastructure: JaCoCo and PIT badge generators (ci package) and their tests.                    |

```text

minesweeper-qa-lab/
│
├── .github/
│   └── workflows/       # CI workflows
│
├── config/              # Shared Checkstyle and SpotBugs configuration
│
├── minesweeper-app/     # Game application and tests
│
├── quality-tools/       # Badge generators and tests
│
├── badges/              # Generated SVG badges
│
├── docs/                # Project documentation
│
├── packaging/           # Packaging resources
│
└── pom.xml              # Parent POM: versions, plugin management, modules

```
The two modules are independent: the application does not depend on quality-tools, and product tests run without the infrastructure tests (and vice versa).

## Architecture

The project architecture is documented in [docs/architecture.md](docs/architecture.md), covering the repository structure, module responsibilities, build and quality pipeline, package dependencies, and runtime component ownership.

The document provides an outside-in view of the system:

* **Modules and subordination** — Maven module boundaries, responsibilities, dependencies, and separation of product code from quality infrastructure.
* **Quality pipeline** — build, testing, JaCoCo coverage, PIT mutation testing, static analysis, smoke tests, and publishing of reports and badges.
* **Package dependencies** — application layers, package responsibilities, and dependency direction.
* **Runtime ownership and control** — object creation, component ownership, screen navigation, game execution, event handling, and statistics persistence.
* **Test seams** — interfaces and abstractions that make game logic, timers, persistence, and event handling independently testable.

All architecture diagrams are written in Mermaid and rendered directly by GitHub.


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
* `Epic`
* `Feature`
* `Story`

**Suites**
* Existing test class structure.

**Tags**
* `Unit` 
* `Integration` 
* `Property`
* `Regression`

**Severity**
* `BLOCKER` 
* `CRITICAL` 
* `NORMAL` 
* `MINOR`
* `TRIVIAL`

**Test Cases**
* `DisplayName` 
* `Description`
* Execution status and test details.

The classification is based on the responsibility of each test class and the actual behavior verified by individual test scenarios.

### JaCoCo — Code Coverage

JaCoCo measures line coverage across the packages of the `minesweeper-app` module. A separate report is produced for the application only; the infrastructure module is not part of the product coverage.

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

`minesweeper-app/target/site/jacoco/jacoco.xml`

### PIT — Mutation Testing

PIT evaluates the effectiveness of the test suite by introducing artificial changes (mutations) into application code. It analyzes only the product packages of `minesweeper-app`; the badge generators in `quality-tools` are not mutated.

The mutation score indicates how effectively the tests detect these changes.

| Package   | Mutation score                                                                                 |
|-----------|------------------------------------------------------------------------------------------------|
| `core`    | ![Core](https://raw.githubusercontent.com/NemcNk/minesweeper-qa-lab/badges/pit/core.svg)       |
| `logging` | ![Logging](https://raw.githubusercontent.com/NemcNk/minesweeper-qa-lab/badges/pit/logging.svg) |
| `session` | ![Session](https://raw.githubusercontent.com/NemcNk/minesweeper-qa-lab/badges/pit/session.svg) |
| `model`   | ![Model](https://raw.githubusercontent.com/NemcNk/minesweeper-qa-lab/badges/pit/model.svg)     |
| `stats`   | ![Stats](https://raw.githubusercontent.com/NemcNk/minesweeper-qa-lab/badges/pit/stats.svg)     |

Mutation testing is executed separately from the standard Maven verification lifecycle using the mutation profile of the minesweeper-app module. The XML report is available at:

`minesweeper-app/target/pit-reports/mutations.xml`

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
* `@Epic` identifies the application domain. 
* `@Feature` identifies the functional area. 
* `@Story` identifies the tested behavior. 
* `@Severity` defines scenario criticality. 
* `@Tag` identifies the test type. 
* `@DisplayName` provides a readable test case name. 
* `@Description` explains the expected behavior being verified.

JUnit tests should use: `org.junit.jupiter.api.Tag`

**For jqwik property-based tests:**
* Use `@Property` without JUnit test annotations.
* Use `@Label` instead of `@DisplayName`.
* Use `net.jqwik.api.Tag` instead of the `JUnit Tag`.
* Place common metadata at class level where supported by the Allure adapter.
* Use method-level @Story and @Description only after compatibility with the configured adapter version has been verified.

## Continuous Integration

GitHub Actions is used to automate application builds, test execution, and software quality checks.

The project includes the following workflows:

* **Quality Checks**: .`github/workflows/ci-quality-checks.yml` — automated testing and quality verification.
* **macOS Build**: `.github/workflows/build-macos.yml` — automated application build for macOS.
* **Windows Build**: `.github/workflows/build-windows.yml` — automated application build for Windows.

### CI Pipeline

| Stage              | Description                                                                      |
|--------------------|----------------------------------------------------------------------------------|
| Build & Test       | Maven verification and automated test execution                                  |
| Artifact check     | Verifies the application jar contains no `ci` classes                            |
| JaCoCo             | Code coverage generation                                                         |
| Allure             | Test result collection and HTML report generation                                |
| PIT                | Mutation testing                                                                 |
| Static analysis    | Checkstyle, SpotBugs, and PDM for all modules                                    |
| Smoke tests        | Real app: startup, first move, menu and statistics navigation (`-Psmoke`)        |
| E2E tests          | Real app and real stats file: full random games, restart, real timer (`-Pe2e`)   |
| Badge Generation   | Automated SVG badge generation                                                   |
| Badge Publication  | Publication of quality badges to the badges branch                               |
| Allure Publication | Deployment of the Allure report to GitHub Pages                                  |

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
#### Run test of a single module
```
mvn -pl minesweeper-app clean test
mvn -pl quality-tools clean test 
```
#### Full verification
```
mvn clean verify site 
```
Runs the Maven verification lifecycle for all modules, including automated tests and configured quality checks such as JaCoCo

#### Static analysis
```
mvn checkstyle:check
mvn compile spotbugs:check
mvn pmd:check
```
Checkstyle and SpotBugs configuration is stored in `config/` and applies to all modules.

#### Mutation Testing
```
mvn -B -ntp -pl minesweeper-app -Pmutation \
  test-compile \
  org.pitest:pitest-maven:mutationCoverage
```

#### Generate badges locally
Build the tools module first, then run the generators from the repository root:
```
mvn -pl quality-tools -DskipTests compile
java -cp quality-tools/target/classes ci.JacocoBadgeGenerator   # after mvn verify
java -cp quality-tools/target/classes ci.PitBadgeGenerator      # after mutation testing
```
#### Generate Allure report locally
```
mvn clean verify // step 1
mvn -pl minesweeper-app allure:report // step 2
mvn -pl minesweeper-app allure:serve // step 3
```
Collect the module results into target/allure-results first (the CI workflow does this by copying minesweeper-app/target/allure-results + quality-tools/target/allure-results).

The generated report is available at:

target/site/allure-maven-plugin/index.html

#### Run the application
```
mvn -pl minesweeper-app clean javafx:run
```
Or launch app.Main from your IDE.

## Project Documentation

* **Defect Reports** — Known and fixed defects, including their descriptions and resolutions, are documented in: [`docs/issues/bugs`](docs/issues/bugs).
* **Technical Dept** - Identified technical debt items, including their descriptions, impact, and proposed improvements, are documented in:[`docs/issues/technical-debt`](docs/issues/technical-debt).

**Project:** Minesweeper — QA Lab

**Focus:** Java · Automated Testing · Quality Engineering · CI/CD