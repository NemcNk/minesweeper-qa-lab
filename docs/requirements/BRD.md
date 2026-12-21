# Business Requirements Document (BRD)

**Minesweeper QA Lab**

| Field | Value                                                |
|------------------|------------------------------------------------------|
| Version | 2.0                                                  |
| Date | 2026-11-10                                           |
| Status | Approved                                             |
| Project type | QA Pet Project                                       |
| Domain | Software Quality Assurance                           |
| Application type | Desktop Application                                  |
| Target platforms | Windows, macOS                                       |
| Related documents | URD (user requirements), SRS (software requirements) |

## 1. Business Context

Minesweeper QA Lab is an educational and demonstration (pet) project. It is built around the classic Minesweeper game as a desktop application with a graphical interface. The game serves as a testable product on which practical software quality assurance skills are demonstrated.

The product includes several functional areas: game logic, game session management, the user interface and statistics storage. The areas have clearly defined responsibilities and can be tested independently.

The main value of the project is not only the implementation of functionality but the demonstration of a complete quality assurance process: test design, test automation, defect detection and tracking, code coverage assessment, control of test suite robustness and documentation of results.

## 2. Stakeholders

| ID | Stakeholder        | Interest |
|------|--------------------|------------------------------------|
| SH-01 | QA Engineer        | Demonstrating QA competences; maintaining the project |
| SH-02 | Reviewer / QA Lead | Assessing the quality of QA processes, automation and documentation |
| SH-03 | Player (end user)  | A correct, understandable and stable game |

## 3. Business Goals

| ID | Goal | Achievement indicator |
|----|------------------------------------|--------------------|
| BG-01 | Demonstrate QA skills: functional and non-functional, manual and automated testing | Success criteria SC-02, SC-08 are met |
| BG-02 | Ensure functional quality: the application conforms to the requirements and game rules | Success criteria SC-01, SC-02 are met |
| BG-03 | Assess testing effectiveness with coverage and mutation testing metrics | Success criteria SC-03, SC-04 are met |
| BG-04 | Ensure maintainability: static analysis, automation of checks and builds | Success criteria SC-05, SC-06, SC-07 are met |

## 4. Business Requirements

Every requirement is stated independently of tools; the list of tools is given in section 8 as a constraint. Priority: High — without it the project goals are not achieved; Medium — significantly increases value; Low — desirable.

**BR-01. Product testability**

- Goal: BG-02, BG-04. Priority: High.
- Requirement: the main functional areas (game logic, session management, statistics, user interface) shall allow independent testing.
- Acceptance criteria: for each area there is an automated test set that can be run separately from the others; game logic tests run without launching the graphical interface.

**BR-02. Working product**

- Goal: BG-02. Priority: High.
- Requirement: the project shall include a Minesweeper application with five difficulty levels, a time limit, pause, win and loss detection and persistent per-level statistics.
- Acceptance criteria: the full scenario «select a level → play → result → view statistics» can be completed on each of the five levels; the behaviour is described in the SRS and confirmed by automated checks.

**BR-03. Test automation**

- Goal: BG-01, BG-02. Priority: High.
- Requirement: the project shall contain automated tests of the following kinds: unit, integration, property-based, smoke and end-to-end.
- Acceptance criteria: tests of every kind are present in the repository and run automatically; the execution results are available as a report.

**BR-04. Test coverage control**

- Goal: BG-03. Priority: High.
- Requirement: the project shall measure source code coverage by automated tests and enforce its target values.
- Acceptance criteria: line coverage of at least 90% and branch coverage of at least 80% for every product package; the values are published in the report and on badges; if coverage falls below the threshold, the quality check fails.

**BR-05. Test suite quality assessment**

- Goal: BG-03. Priority: High.
- Requirement: the project shall apply mutation testing to assess the ability of the tests to detect changes in logic.
- Acceptance criteria: the mutation score is at least 90%; the result is published in the report and on badges.

**BR-06. Static code analysis**

- Goal: BG-04. Priority: Medium.
- Requirement: the project shall automatically check source code for compliance with coding standards and detect potential defects.
- Acceptance criteria: the check runs for all modules; the number of violations at the level that fails the check is 0.

**BR-07. Defect management**

- Goal: BG-01. Priority: Medium.
- Requirement: detected defects shall be documented.
- Acceptance criteria: a defect record contains an identifier, description, reproduction conditions, steps, actual and expected result, severity, priority, status and a reference to regression tests (if any).

**BR-08. Quality control automation**

- Goal: BG-04. Priority: High.
- Requirement: quality checks shall run automatically when source code changes, as part of a continuous integration (CI) process.
- Acceptance criteria: on every change (push, pull request) the build, tests, coverage analysis, mutation testing and static analysis run automatically; the results are published.

**BR-09. Cross-platform build**

- Goal: BG-04. Priority: Medium.
- Requirement: automatic building of the application for Windows and macOS shall be provided.
- Acceptance criteria: for each of the two platforms the build process completes successfully and produces an installable artifact.

**BR-10. QA process documentation and traceability**

- Goal: BG-01. Priority: Medium.
- Requirement: the project documentation shall make it possible to trace the link «business goal → user requirement → software requirement → check → defect».
- Acceptance criteria: every URD requirement references its source in the BRD; every SRS requirement references its source in the URD and contains acceptance criteria; a summary traceability matrix (requirement ↔ test ↔ defect) is issued as a separate document.

**BR-11. Technical debt tracking**

- Goal: BG-04. Priority: Low.
- Requirement: identified technical debt items shall be documented.
- Acceptance criteria: a record contains an identifier, category, description, impact, proposed solution and status.

## 5. Quality Objectives

| Indicator | Target value | Link |
|--------------------------|--------------------------|--------|
| Line coverage | ≥ 90% in every product package | BR-04 |
| Branch coverage | ≥ 80% in every product package | BR-04 |
| Mutation score | ≥ 90% | BR-05 |
| Automated test success | 100% of tests pass in CI | BR-03, BR-08 |
| Static analysis result | 0 violations at the «error» level | BR-06 |
| CI status | The main branch build succeeds | BR-08 |
| Open Blocker and Critical defects at release | 0 *(proposed)* | BR-07 |

The thresholds correspond to the project build configuration at the date of this document and change only together with an update of this document.

## 6. Project Scope

**In Scope:**

- Development of a testable Minesweeper application.
- Functional, integration, smoke and end-to-end testing.
- Test scenario automation, including property-based testing.
- Checking boundary and negative scenarios.
- Code coverage measurement and mutation testing.
- Static code analysis.
- Automation of checks and builds (CI).
- Documenting requirements, defects and technical debt.
- Building the application for Windows and macOS.

**Out of Scope:**

- Development of a commercial game product.
- Multiplayer and network modes.
- Cloud infrastructure and data synchronization between devices.
- Online services and user authentication.
- Monetization and promotion of the application.

## 7. Business Success Criteria

| ID | Criterion | Goals | Requirements |
|----|---------------------------------------------|----|------|
| SC-01 | The full game scenario («select a level → play → result → statistics») completes without errors on all five difficulty levels | BG-02 | BR-02 |
| SC-02 | All automated tests (unit, integration, property-based, smoke, end-to-end) pass in CI | BG-01, BG-02 | BR-01, BR-03 |
| SC-03 | Code coverage is not below the target values of section 5 | BG-03 | BR-04 |
| SC-04 | Mutation score is not below the target value of section 5 | BG-03 | BR-05 |
| SC-05 | Static analysis completes with no violations at the «error» level | BG-04 | BR-06 |
| SC-06 | Quality checks run automatically on every change and the reports are published | BG-04 | BR-08 |
| SC-07 | The build for Windows and macOS succeeds | BG-04 | BR-09 |
| SC-08 | The BRD, URD, SRS, defect and technical debt records are available in the repository; every SRS requirement has a source and acceptance criteria | BG-01 | BR-07, BR-10, BR-11 |

## 8. Constraints, Assumptions and Risks

**Constraints**

| ID | Constraint |
|-----|-------------------------------------------------------|
| BC-01 | The project is carried out individually as a QA Pet Project; its goal is to demonstrate QA competences. |
| BC-02 | The application is intended for local use by a single player; results are stored on the user's device. |
| BC-03 | The scope of functionality is limited to the tasks of demonstrating quality assurance processes; commercial use is not intended. |
| BC-04 | Technologies and tools: Java and JavaFX; Maven build; JUnit, AssertJ, jqwik tests; JaCoCo coverage; PIT mutation testing; Checkstyle, SpotBugs, PMD static analysis; Allure reports; GitHub Actions CI. Replacing a tool does not change the business requirements. |

**Assumptions**

| ID | Assumption |
|-----|-------------------------------------------------------|
| BA-01 | Windows and macOS are verified by the CI build; manual verification on physical devices is not part of the mandatory scope. |
| BA-02 | Readers of the documentation (Reviewer) have access to the project repository. |

**Risks**

| ID | Risk | Mitigation |
|---|-----------------------|----------------------------------|
| BRK-01 | Documentation and code diverge as the project evolves | Update requirements together with code; issue the traceability matrix; check the SRS against behaviour on every change |
| BRK-02 | The quality infrastructure grows at the expense of the product itself | Keep the infrastructure in a separate module that is not included in the application |
| BRK-03 | False sense of quality because of high coverage | Complement coverage with mutation testing (BR-05) |

## 9. Traceability

| Goal | Business requirements | Success criteria |
|----------|-------------------------------|--------------------|
| BG-01 | BR-03, BR-07, BR-10 | SC-02, SC-08 |
| BG-02 | BR-01, BR-02, BR-03 | SC-01, SC-02 |
| BG-03 | BR-04, BR-05 | SC-03, SC-04 |
| BG-04 | BR-01, BR-06, BR-08, BR-09, BR-11 | SC-05, SC-06, SC-07 |

Business requirements are elaborated in the URD (the «Source» field of every user requirement). The summary traceability matrix «requirement ↔ test ↔ defect» is issued as a separate document.
