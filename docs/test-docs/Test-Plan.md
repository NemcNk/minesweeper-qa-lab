# Test Plan

**Minesweeper QA Lab**

| Field | Value                             |
|----------------|-----------------------------------|
| Version | 2.0                               |
| Date | 2026-11-10                        |
| Status | Approved                          |
| Basis | SRS 2.0, URD 2.0, BRD 2.0         |
| Test item | Minesweeper (desktop application) |
| Deadline | 2026-12-31                        |

## 1. Introduction

### 1.1 Purpose

This document defines what is tested in the Minesweeper QA Lab project, how, with what tools and in what order, which conditions allow testing to start and finish, and how the result is assessed. The plan is built on the SRS 2.0 software requirements: the scope and depth of testing are driven by the epics and priorities of the requirements.

### 1.2 References

- BRD 2.0 — quality objectives (section 5), success criteria SC-01 – SC-08.
- URD 2.0 — user requirements.
- SRS 2.0 — 66 software requirements with acceptance criteria (AC), product acceptance criteria PA-01 – PA-05.
- Defect and technical debt records (the [docs/issues](/docs/issues) directory of the repository).

### 1.3 Definitions

| Term | Definition |
|--------|----------------------------------------------------|
| Test level | Kind of testing by the object under test: Unit, Integration, Property, UI, Smoke, E2E |
| Property-based test | Checking an invariant on a set of automatically generated inputs |
| AC | An acceptance criterion of an SRS requirement (AC-1, AC-2, …) |
| Severity | The degree of a defect's impact on the product |
| Test harness | Test implementations of dependencies: a controllable time source, in-memory statistics storage, a fixed mine layout |

## 2. Test Item

The Minesweeper application: game logic, game session management, the user interface and statistics storage. The version built from the current main branch of the repository is tested; the build number is recorded in the test report.

## 3. Features to Be Tested

The depth of testing depends on the requirement priority: **High** — all AC, including boundary and negative ones, with automated tests; **Medium** — all AC; **Low** — the main AC, automated where it is inexpensive.

| Epic | SRS requirements | Priorities | Main test levels |
|--------------------|------------|----------|------------------|
| EPIC-01 Game session | REQ-001 – REQ-006 | H 4 / M 2 / L 0 | Unit, Integration, UI, Smoke, E2E |
| EPIC-02 Board and rules | REQ-007 – REQ-020 | H 10 / M 4 / L 0 | Unit, Property |
| EPIC-03 Gameplay: counter, time, pause | REQ-021 – REQ-029 | H 5 / M 4 / L 0 | Unit, Integration, UI, Manual |
| EPIC-04 Game result | REQ-030 – REQ-038 | H 7 / M 1 / L 1 | Unit, Integration, UI, E2E |
| EPIC-05 Statistics and data storage | REQ-039 – REQ-053 | H 5 / M 8 / L 2 | Unit, Integration, UI, E2E |
| EPIC-06 User interface | REQ-054 – REQ-058 | H 3 / M 2 / L 0 | UI, Smoke, Manual |
| EPIC-07 Reliability and maintainability | REQ-059 – REQ-066 | H 1 / M 5 / L 2 | Unit, Smoke, E2E, Manual |

The assignment of levels to each requirement is given in appendix A.

## 4. Features Not to Be Tested

| Area | Reason |
|-------------------------|-----------------------------------|
| Visual effects and animations | Not requirements (SRS 1.2) |
| Operating system versions | Not defined in SRS 2.0 (section 2.4) |
| Minimum screen resolution | Not defined (assumption A-04) |
| Running several copies at once | Not considered (assumption A-02) |
| Security, accessibility, localization | Outside the product scope (BRD, section 6) |
| Process requirements BR-03 – BR-11 | Controlled by CI quality checks (section 7), not by product tests |

## 5. Test Approach

### 5.1 Test Levels

| Level | What it verifies | Tag | Tools                                      |
|-----|---------------------------------|-----|--------------------------------------------|
| Unit | Game rules, model, session, statistics in isolation | Unit | JUnit 6, AssertJ, Mockito                  |
| Integration | Interaction of logic, session, timer and storage; game result flows | Integration | JUnit 6, AssertJ, controllable time source |
| Property | Game invariants on many random layouts and move sequences | Property | jqwik                                      |
| UI | Screens and controls, texts, button states | UI | TestFX, Monocle (headless)                 |
| Smoke | Application startup and the main game flow | Smoke | JUnit 6, TestFX                            |
| E2E | A complete game from level selection to statistics | E2E | JUnit 6, TestFX                            |
| Regression | Verification of fixed defects | Regression | JUnit 6; link to the defect record         |
| Manual | Visual checks, real time, platform specifics | — | Checklists                                 |

Smoke and E2E run as separate build stages.

### 5.2 Test Design Techniques

- **Equivalence classes and boundary values:** number of flags (0, 1, mines − 1, mines, mines + 1); first-move cell (corner, edge, interior); remaining time (limit, 0:01, 0:00); the five difficulty levels.
- **State transition testing:** the game (before the first move, active, paused, finished), the cell (closed, flagged, opened).
- **Decision tables:** chord (number of flags less than, equal to or greater than the cell number); game outcomes (win, mine, time-out).
- **Property-based:** first-move safety, number of mines, correctness of numbers, flag limits, single outcome.
- **Negative testing and error guessing:** damaged, empty and unsupported-version statistics file, a non-writable folder, input in inappropriate states (pause, finished game, flagged cell).

### 5.3 Test Data and Harness

- Fixed mine layouts for reproducible checks of numbers, area opening, chord and results (REQ-064).
- A controllable time source lets limits, pause and time-out be verified without waiting (REQ-062).
- In-memory statistics storage and temporary directories for file checks (REQ-063).
- A prepared set of statistics files: empty, unreadable, with an invalid level, with an unsupported version.

### 5.4 Non-functional Testing

Stability: end-to-end scenarios on all levels without unhandled exceptions (REQ-059). Response: measuring the display time of a heavy opening on the 24×24 board (REQ-060). Testability and extensibility: verified by the test suite itself (REQ-061 – REQ-065).

### 5.5 Static Checks and Quality Metrics

Static analysis, coverage measurement and mutation testing run in CI (BR-04 – BR-06) and serve as exit criteria (section 6).

## 6. Criteria

### 6.1 Entry Criteria

- The SRS and this plan are approved.
- The project builds without errors.
- The test environment (section 8) and the test harness are available.

### 6.2 Test Pass/Fail Criteria

A test passes if all checks in it are satisfied and there are no unhandled exceptions. A requirement is considered confirmed if the tests for all of its AC pass.

### 6.3 Suspension and Resumption Criteria

- Suspension: the build does not run; the application crashes in the main flow (Blocker); the test environment is unavailable.
- Resumption: the defect is fixed and confirmed by smoke tests; the environment is restored.

### 6.4 Exit Criteria

The product acceptance criteria from the SRS (section 4.1) and the quality objectives from the BRD (section 5):

| ID | Criteria |
|------  |------------------------------------------------------|
| EX-01  | All AC of High requirements are met (PA-01) |
| EX-02  | AC of Medium and Low requirements are met, or each unmet one is registered as a defect with an owner decision (PA-02) |
| EX-03  | No open Blocker and Critical defects (PA-03) |
| EX-04  | The full scenario is completed on each of the five levels (PA-04) |
| EX-05  | Every AC has at least one check (PA-05) |
| EX-06  | 100% of automated tests pass in CI |
| EX-07  | Coverage ≥ 90% by lines and ≥ 80% by branches in every package |
| EX-08  | Mutation score ≥ 90% |
| EX-09  | Static analysis with no violations at the «error» level |

## 7. Automation and CI

Checks run automatically on every code change: build and tests, coverage analysis, Allure report, mutation testing and static analysis; separate processes build the application for Windows and macOS. Violating the coverage or mutation thresholds fails the check.

Rules for automated tests:

- a level tag (Unit, Integration, Property, UI, Smoke, E2E, Regression);
- a requirement link `@TmsLink("REQ-xxx")` (repeated if several); a defect link `@Issue("BUG-xxx")`;
- the criterion number in `@DisplayName`: «AC-2: …»;
- report steps only in end-to-end tests (E2E, Smoke);
- the summary traceability matrix is produced by a script from the Allure results (a separate document).

## 8. Test Environment

| Environment | Purpose | Configuration |
|----------|---------------------------|-----------------------|
| CI Windows and macOS | Verification of the application build for the platforms | GitHub Actions build processes |
| Local | Test development and debugging | JDK 25, Maven |
| Manual (as needed) | Visual and platform checks | A physical computer with Windows or macOS |

Manual checks on physical devices are not part of the mandatory scope (BRD, assumption BA-01).

## 9. Roles and Responsibilities

| Role | Responsibility |
|--------------|----------------------------------------------|
| QA Engineer | Test design, automation, manual checks, defect registration, reporting |
| Developer | Fixing defects, supporting testability (test harness) |
| Reviewer | Assessing the plan, reports and quality indicators |

The project is carried out individually; roles may be combined.

## 10. Work Stages

The project owner sets the dates; the plan defines the order and the results of the stages.

| Stage | Content | Result |
|------------|-----------------------------------|-------------|
| 1. Analysis and design | SRS analysis, choice of levels and techniques, data preparation | Appendix A, test sets |
| 2. Implementation | Automated tests, manual checklists, `@TmsLink` annotation | Tests in the repository |
| 3. Integration | Running in CI, quality thresholds, reports | Working CI |
| 4. Execution | Runs, manual checks, defect registration and re-verification | Reports, defect records |
| 5. Reporting | Traceability matrix, test report | Final documents |

## 11. Defect Management

Every defect is documented (BR-07): identifier, description, reproduction conditions, steps, actual and expected result, severity, priority, status, a reference to the regression test.

| Severity | Definition |
|------|------------------------------------------------------|
| Blocker | The application does not start or the main game flow is impossible, no workaround |
| Critical | Gross violation of a High requirement: wrong game result, loss or corruption of statistics, crash |
| Major | Violation of a requirement with a workaround |
| Minor | A rare or barely noticeable case not affecting the main flow |
| Trivial | A cosmetic flaw |

Statuses: New → Confirmed → Fixed → Verified → Closed (Rejected and Reopened are possible). For a fixed defect a regression test with the Regression tag and an `@Issue` link is added.

## 12. Test Deliverables

- This plan and appendix A.
- Automated tests and manual checklists.
- The Allure report, coverage and mutation testing reports, static analysis results.
- Defect and technical debt records.
- The traceability matrix (a separate document, planned).
- A test report for each run.

## 13. Metrics

| Metric | Target |
|---------------------------------------|---------------------|
| Share of passing automated tests | 100% |
| Code coverage by lines / branches | ≥ 90% / ≥ 80% |
| Mutation score | ≥ 90% |
| Requirement coverage (requirements with at least one check) | 100% |
| Acceptance criteria coverage (AC with a check) | 100% for High, ≥ 90% for Medium and Low *(proposed)* |
| Open Blocker and Critical defects at release | 0 |

## 14. Risks

| ID | Risk | Impact | Mitigation |
|---|-------------------------|---------|-----------------------|
| TR-01 | UI tests are unstable on a virtual display | False failures in CI | Isolate UI tests; re-run; focus mainly on the Unit and Integration levels |
| TR-02 | Tests that depend on real time | Instability and a long run | Controllable time source; real time only in manual checks |
| TR-03 | SRS and code diverge | False defects or misses | Check the SRS on every change; traceability matrix |
| TR-04 | High coverage does not guarantee check quality | False confidence | Mutation testing (BR-05) |
| TR-05 | The mapping of existing tests to requirements is done manually | Inaccurate links | Owner review; the script shows requirements without tests |
| TR-06 | Platform differences (for example, the secondary mouse button on macOS) are not covered automatically | Missed defects | Manual check when needed (assumption A-01) |

## Appendix A. Requirement Coverage Plan

Level codes: U — Unit, I — Integration, P — Property, UI — UI, S — Smoke, E — E2E, M — Manual. The distribution is planned; the actual binding of tests is recorded through `@TmsLink` and the traceability matrix.

| Requirement | Feature | Priority | Levels |
|----------|-------------------------------|---------|---------|
| REQ-001 | Difficulty levels | High | U |
| REQ-002 | Difficulty selection | High | UI |
| REQ-003 | Starting a new game | High | I, UI, S, E |
| REQ-004 | No start without a selected level | Medium | I, UI |
| REQ-005 | Restarting the game | High | I, UI, E |
| REQ-006 | Return to the main menu | Medium | I, UI |
| REQ-007 | Neighbouring cells | High | U, P |
| REQ-008 | Cell states | High | U |
| REQ-009 | Number and placement of mines | High | U, P |
| REQ-010 | Safe first move | High | U, P |
| REQ-011 | Opening a cell | High | U |
| REQ-012 | Numeric hint | High | U, P |
| REQ-013 | Automatic opening of empty areas | High | U, P |
| REQ-014 | Opening neighbours around a number (chord) | Medium | U, I |
| REQ-015 | Pressing an opened empty cell | Medium | U |
| REQ-016 | A flagged cell cannot be opened | Medium | U |
| REQ-017 | Placing a flag | High | U |
| REQ-018 | Removing a flag | High | U |
| REQ-019 | Flag limit | High | U, P |
| REQ-020 | Flag on an opened cell | Medium | U |
| REQ-021 | MINES counter | Medium | U, UI |
| REQ-022 | Remaining time display | High | U, UI |
| REQ-023 | Timer start | High | U, I |
| REQ-024 | Countdown | High | U |
| REQ-025 | Timer stop on completion | High | U |
| REQ-026 | Pause availability | Medium | I, UI |
| REQ-027 | Pausing the game | Medium | I, UI, M |
| REQ-028 | Resuming the game | Medium | I, UI |
| REQ-029 | Elapsed time | High | U, I |
| REQ-030 | Win condition | High | U, E |
| REQ-031 | Loss by opening a mine | High | U, I, E |
| REQ-032 | Loss by time-out | High | U, I |
| REQ-033 | Game completion | High | U, I |
| REQ-034 | Single outcome | Medium | U, P |
| REQ-035 | Result message | High | I, UI |
| REQ-036 | Time on the result screen | High | I, UI |
| REQ-037 | Result screen buttons | High | UI |
| REQ-038 | Face button states | Low | UI |
| REQ-039 | Statistics data | High | U |
| REQ-040 | Recording a win | High | U, I, E |
| REQ-041 | Recording a loss | High | U, I |
| REQ-042 | Counted exactly once | High | I |
| REQ-043 | Unfinished games excluded | Medium | I |
| REQ-044 | Opening the statistics screen | Medium | UI |
| REQ-045 | Statistics table | Medium | UI |
| REQ-046 | Reset confirmation request | Medium | UI |
| REQ-047 | Performing the reset | Medium | U, UI |
| REQ-048 | Persistence between launches | High | I, E |
| REQ-049 | First launch without data | Medium | U, I |
| REQ-050 | Damaged statistics data | Medium | U, I |
| REQ-051 | Partially invalid data | Low | U |
| REQ-052 | Unsupported data format version | Low | U |
| REQ-053 | Statistics write failure | Medium | I |
| REQ-054 | Main menu | High | UI, S |
| REQ-055 | Game screen | High | UI, M |
| REQ-056 | Cell visuals | High | UI, M |
| REQ-057 | Application window | Medium | UI, M |
| REQ-058 | Ease of starting a game | Medium | UI |
| REQ-059 | Stability | High | S, E, M |
| REQ-060 | Response time | Medium | M |
| REQ-061 | Logic independent of the UI | Medium | U |
| REQ-062 | Replaceable time source | Medium | U |
| REQ-063 | Replaceable statistics storage | Medium | U |
| REQ-064 | Reproducible checks | Medium | U |
| REQ-065 | Extensible levels | Low | U |
| REQ-066 | Game event logging | Low | U |
