# Test Strategy

**Minesweeper QA Lab**

| Field | Value                                    |
|--------------|------------------------------------------|
| Version | 2.0                                      |
| Date | 2026-11-10                               |
| Status | Approved                                 |
| Basis | BRD 2.0, URD 2.0, SRS 2.0, Test Plan 2.0 |
| Product | Minesweeper (desktop application)        |

## 1. Introduction

### 1.1 Purpose

This document defines the general approach to testing the Minesweeper QA Lab project: which kinds of checks are used, why, how they share the work, and by which rules they are carried out. The approach is stable from release to release. What exactly is tested in a particular run is defined by the Test Plan; the result of a run is recorded in the test report.

| Document | Question it answers | Changes                                |
|------------|------------------------------|----------------------------------------|
| Test Strategy | How do we approach quality in general? | Rarely: when tools or approach change  |
| Test Plan | What, when and with what depth do we test in this project? | When the scope of requirements changes |
| Test report | What was tested in a run and what is the result? | After every run                        |

### 1.2 References

- BRD 2.0: quality objectives (section 5), success criteria SC-01 – SC-08, assumption BA-01.
- URD 2.0: user requirements.
- SRS 2.0: 66 requirements with acceptance criteria (AC), product acceptance criteria PA-01 – PA-05.
- Test Plan 2.0: scope, levels, entry and exit criteria, defect management, risks.

### 1.3 Scope

The strategy covers the automated, manual and exploratory testing of the application and the test infrastructure: the test code, the CI process, the quality reports and the traceability matrix. Performance, security, accessibility and localization testing are outside the scope, as in the Test Plan (section 4).

## 2. Principles

| ID | Principle | What it means in practice                                                                                                                                 |
|--------|---------------|-----------------------------------------------------------------------------------------------------------------------------------------------------------|
| TSP-01 | Risk-based testing | The depth of testing follows the requirement priority and the risk of the epic (section 3)                                                                |
| TSP-02 | The cheapest effective level | A defect is looked for at the lowest level where it can be seen: rules in Unit and Property tests, screens in UI tests, the whole flow in a few E2E tests |
| TSP-03 | Deterministic tests | No dependence on real time, random layouts or the order of tests: a controllable time source, fixed mine layouts, in-memory storage                       |
| TSP-04 | Traceability | Every automated test is linked to a requirement; a requirement without a check is visible in the traceability matrix                                      |
| TSP-05 | Automation confirms, people explore | Automated tests confirm known behaviour; manual and exploratory testing look for what nobody described                                                    |
| TSP-06 | Blocking quality gates | Coverage, mutation score, static analysis and the traceability check fail the build when a threshold is not met                                           |
| TSP-07 | Every defect leaves a test | A fixed defect gets a regression test linked to it                                                                                                        |
| TSP-08 | No duplication | A manual check is not written for what a deterministic automated test already verifies                                                                    |

## 3. Risk-Based Approach

The depth of testing by requirement priority is set in the Test Plan (section 3). The strategy adds the emphasis by epic: where a defect hurts the player most and what finds it best.

| Epic | Main risk | Emphasis of the strategy                                                                      |
|-----------------|------------------|-----------------------------------------------------------------------------------------------|
| EPIC-01 Game session | The game cannot be started or restarted | Integration, UI, Smoke and E2E tests; manual release checklist                                |
| EPIC-02 Board and rules | A wrong rule gives a wrong result of the game | Unit and Property tests as the main level; mutation testing                                   |
| EPIC-03 Gameplay: counter, time, pause | Wrong time, a lost pause, drift of the timer | Controllable time source; manual and exploratory checks of real time and the operating system |
| EPIC-04 Game result | A wrong win or loss, a wrong text | Unit, Integration and UI tests; E2E for the full flow                                         |
| EPIC-05 Statistics and data storage | Loss or corruption of the player's data (Critical) | Integration and negative tests on files; exploratory testing of abnormal conditions           |
| EPIC-06 User interface | Unclear or inconvenient screens, wrong display | UI tests for texts and states; manual visual checks and a usability walkthrough               |
| EPIC-07 Reliability and maintainability | Crashes, slow response, a design that is hard to change | Smoke and E2E on every run; review and measurements for what tests cannot confirm             |

## 4. Test Levels

| Level | Purpose | Tag | Share of effort                             |
|-------------|--------------------------------|-------------|---------------------------------------------|
| Unit | Rules, model, session and statistics in isolation | Unit | The largest part                            |
| Property | Invariants on many random layouts and move sequences | Property | Targeted: rules with many cases             |
| Integration | Interaction of logic, session, timer and storage; game result flows | Integration | Medium                                      |
| UI | Screens, controls, texts, button states | UI | Medium, headless                            |
| Smoke | Startup and the main flow of the built application | Smoke | A few tests, separate stage                 |
| E2E | A complete game from level selection to statistics | E2E | A few scenarios, step by step in the report |
| Regression | Fixed defects | Regression | One test per defect                         |
| Manual | What a person judges or what needs a real environment | none | Release checklist (section 6)               |
| Exploratory | Discovery of unknown defects and gaps | none | Sessions (section 7)                        |

The suite has the shape of a pyramid: many fast and isolated tests at the bottom, few slow ones on top. A test is moved to a lower level when the same defect can be caught there.

## 5. Automation Strategy

### 5.1 What Is Automated and What Is Not

A check is automated when its result is unambiguous, it is repeated on every change, and it can be made deterministic. Everything else stays manual or exploratory.

| Not automated | Reason | How it is verified                                    |
|---------------------|------------------|-------------------------------------------------------|
| Appearance, readability, contrast | A person judges the result | Manual visual check (section 6)                       |
| Behaviour on a real display, scaling | Automated UI tests run on a virtual display | Manual check on a physical computer                   |
| Real mouse, rapid input | A virtual display does not reproduce how it feels | Manual check, exploratory testing                     |
| Sleep, minimizing, change of the system clock | Hard to reproduce reliably | Manual and exploratory checks                         |
| Usability (REQ-058) | Needs people | Usability walkthrough                                 |
| Design requirements REQ-061, REQ-062, REQ-063, REQ-065 | A structural property, not a behaviour | Review; an architecture test may be added later       |
| Stability and response time (REQ-059, REQ-060) | Depend on the machine | Measurement and a long session on a physical computer |

### 5.2 Test Code Structure

- Test packages mirror the packages of the application (core, model, session, stats, ui, logging, app).
- Cross-cutting scenarios are separate: flow (interaction of parts), smoke, e2e.
- Shared test infrastructure is in the support package and next to the tests that use it: fixed mine layouts, a controllable time source, in-memory statistics storage.
- Smoke tests are excluded from the default run by the Smoke group and run as a separate stage; E2E tests also have a separate stage.

### 5.3 Tools

| Area | Tool                                                            |
|--------------------|-----------------------------------------------------------------|
| Test framework | JUnit (Jupiter), AssertJ, Mockito                               |
| Property-based testing | jqwik                                                           |
| UI testing | TestFX with Monocle (headless)                                  |
| Reports | Allure                                                          |
| Coverage | JaCoCo                                                          |
| Mutation testing | PIT                                                             |
| Static analysis | Checkstyle, SpotBugs, PMD                                       |
| Build and CI | Maven, GitHub Actions                                           |
| Traceability matrix | The generator of the quality-tools module (Jackson, Apache POI) |

### 5.4 Rules for Automated Tests

- A level tag: Unit, Integration, Property, UI, Smoke, E2E or Regression.
- A requirement link `@TmsLink("REQ-xxx")`; if a test checks several requirements, the link is repeated. A defect link `@Issue("BUG-xxx")` for regression tests.
- The criterion number in the display name: «AC-2: …».
- Allure annotations: Epic, Feature, Story, Severity and Description.
- Report steps (`Allure.step`) only in E2E and Smoke tests, where the readable course of the scenario is useful.
- A test is independent: it does not rely on the order of tests or on state left by another test, and uses temporary directories for files.
- No pauses by time (sleep): time is controlled by the test time source.
- A test is not disabled without a link to a defect or a reason in the code.

### 5.5 Test Data and Harness

- Fixed mine layouts for reproducible checks of numbers, area opening, chord and results (REQ-064).
- A controllable time source for limits, pause and time-out without waiting (REQ-062).
- In-memory statistics storage and temporary directories for file checks (REQ-063).
- A prepared set of statistics files: empty, unreadable, with an invalid level, with an unsupported version.

### 5.6 CI Pipeline

| Stage | Content | Result                                  |
|--------------|--------------------------------|-----------------------------------------|
| Build and tests | Compilation, unit, integration, property, UI and E2E tests, JaCoCo | Test and coverage reports               |
| Mutation testing | PIT on the logic packages | Mutation score                          |
| Static analysis | Checkstyle, SpotBugs, PMD | Violations                              |
| Smoke | Separate stage with the Smoke group | Startup and main flow                   |
| E2E | Separate stage with the E2E group | Full scenarios                          |
| Allure report | Merges the results of the test and smoke stages | Report with steps and requirement links |
| Traceability matrix | Reads the merged results and the SRS | Matrix in Markdown and Excel            |
| Badges and publication | Quality badges, publication of the Allure report | Published results                       |

Separate processes build the application for Windows and macOS.

### 5.7 Quality Gates

| ID | Gate | Threshold | Effect                 |
|-------|--------------------------------|------------|------------------------|
| QG-01 | Automated tests | 100% pass | The build fails        |
| QG-02 | Coverage by lines and branches, per package | ≥ 90% / ≥ 80% | The build fails        |
| QG-03 | Mutation score | ≥ 90% | The check fails        |
| QG-04 | Static analysis | No violations at the error level | The check fails        |
| QG-05 | A High requirement without a test and without a manual verification record | None | The matrix check fails |
| QG-06 | A test points to a requirement that does not exist, or a link of a wrong format | None | The matrix check fails |

### 5.8 Unstable Tests

An unstable test is a defect of the test suite. It is investigated and fixed as soon as it is found. A repeated run is a means of diagnosis, not of fixing: it must not hide the instability. The usual causes are real time, shared state, the order of tests and a virtual display; each has a remedy from section 2 (TSP-03).

### 5.9 Traceability and Reporting

- The link between a requirement and a test is the `@TmsLink` annotation; Allure writes it into the result of the test.
- The matrix is generated automatically on every CI run in Markdown and Excel form; it is not edited by hand.
- Requirements that are verified without an automated test are listed with an explanation in the file [docs/test-docs/manual-verification](/docs/test-docs/manual-verification.json)
- Acceptance criteria that need a manual or exploratory check are listed as REQ/AC → TC ID in [docs/test-docs/manual-criteria](/docs/test-docs/manual-criteria.md) The matrix shows every criterion as passed, failed, skipped, manual or not covered.
- Tests without a requirement link are reviewed from time to time: a technical check is acceptable, a test that actually checks a requirement gets a link.

### 5.10 Maintaining the Tests

- When the SRS changes, the tests and the links are updated in the same change.
- Surviving mutants are reviewed: a mutant that survives means a missing or weak check.
- A defect found by any means gets a regression test (TSP-07).

## 6. Manual Testing Strategy

### 6.1 When a Manual Test Is Justified

A manual test is written only if at least one condition holds:

- the result is judged by a person (appearance, convenience);
- a real environment is needed: a physical display, the operating system, a real mouse, the sleep mode;
- the cost of automation is higher than its benefit, for example a one-time review of the design.

Otherwise, the check is automated (TSP-08).

### 6.2 Areas of Manual Checks

| ID | Area | Requirements | Content                                                                                                                      |
|-------|--------------|--------------|------------------------------------------------------------------------------------------------------------------------------|
| MC-01 | Release check on a physical computer | REQ-003, REQ-005, REQ-027 – REQ-028, REQ-030 – REQ-033, REQ-048 | Start of the built application, a game on one level, pause and resume, win and loss screens, statistics kept after a restart |
| MC-02 | Appearance and layout | REQ-056, REQ-057, REQ-064 | Colours of numbers, flags and mines; scaling 100%, 125%, 150%; the 24×24 board fits the screen; the window is not resizable  |
| MC-03 | Real input | REQ-014, REQ-016 – REQ-018 | Secondary button, chord, rapid and double clicks (TR-06)                                                                     |
| MC-04 | Time and operating system | REQ-023 – REQ-029 | Timer when the window is minimized, in sleep mode, when the system clock changes                                             |
| MC-05 | Usability | REQ-058 | A walkthrough "start a game" with 3–5 people, counting the actions                                                           |
| MC-06 | Statistics file in a real system | REQ-048 – REQ-053 | The place of the file in the user profile, a read-only folder, a manually edited file                                        |
| MC-07 | Requirements verified without tests | REQ-059 – REQ-063, REQ-065 | See section 6.3                                                                                                              |

### 6.3 Requirements Verified Without Automated Tests

| Requirement | Feature | Method | When                         |
|-------------|---------------|------------------------------------|------------------------------|
| REQ-059 | Stability | A long session with repeated restarts on a physical computer; the absence of unhandled exceptions in the E2E tests | Before a release             |
| REQ-060 | Response time | Measuring the opening of a large area on the 24×24 board and the start of the application; the threshold from assumption A-03 | Before a release             |
| REQ-061 | Game logic independent of the UI | Review of dependencies: the logic packages do not use the UI classes | On changes in these packages |
| REQ-062 | Replaceable time source | Code review; the tests with a controllable time source confirm it indirectly | On changes of the time logic |
| REQ-063 | Replaceable storage | Code review; the tests with in-memory storage confirm it indirectly | On changes of the storage    |
| REQ-065 | Extensibility | Review when adding a difficulty level | When adding a level          |

### 6.4 Execution and Records

- The manual checks are executed before a release and after changes in the user interface, the timer or the storage; not on every code change.
- The environment is a physical computer with Windows or macOS; the system version is recorded. Manual checks on physical devices are not mandatory for the project (BRD, assumption BA-01), but they are the only way to confirm the areas MC-01 – MC-06.
- Each area is a checklist in the repository (proposed place: docs/qa/manual); every item refers to a requirement.
- A result of a run (passed, failed, not run) goes into the test report; a failure produces a defect record.

## 7. Exploratory Testing Strategy

### 7.1 Purpose and Form

Exploratory testing looks for defects and gaps that no requirement and no automated test anticipated. It is carried out in sessions (session-based testing): the time is limited, the mission is set in a charter, the tester takes notes and writes a short report after the session.

- A session lasts 45 – 60 minutes.
- The number of sessions per release is at least two, chosen from the charter backlog by risk.
- A charter has: the mission («explore … with … to find …»), the related requirements, the tested build and environment, the planned time.

### 7.2 Exploratory Testing Report (ETR)

An ETR is written after every session, on one page, in the repository (proposed place: [docs/test-docs/exploratory](/docs/test-docs/exploratory), file ETR-nnn.md).

| Section | Content                                                            |
|------------|--------------------------------------------------------------------|
| Header | Number, date, tester, charter, build, environment, actual duration |
| Areas covered | What was explored and what was left out                            |
| Notes | The course of the session: what was tried and observed             |
| Defects | Records BUG-nnn with severity                                      |
| Questions and risks | Behaviour that the requirements do not describe, doubts            |
| Follow-up | New automated tests, changes to the SRS, next charters             |

### 7.3 Charter Backlog

| ID | Mission | Requirements | Risk |
|--------|---------------------------------|--------------|--------------|
| EXP-01 | Explore the timer with minimizing, sleep mode and a change of the system clock to find drift and a lost pause | REQ-023 – REQ-029, REQ-062 | Wrong time, a wrong time-out |
| EXP-02 | Explore flags and chord at the borders and with wrong flags to find wrong opening | REQ-014, REQ-016 – REQ-020 | A wrong loss or a wrong number of flags |
| EXP-03 | Explore rapid input: click series, restart during the delay before the result screen, a double click on "Play Again" | REQ-005, REQ-033 – REQ-037 | A double result, a lost state |
| EXP-04 | Explore the statistics file under abnormal conditions: damaged and edited file, a folder without write access, a file removed during the game | REQ-048 – REQ-053 | Loss or corruption of data |
| EXP-05 | Explore the statistics screen and reset in combination with the game and the menu | REQ-044 – REQ-047, REQ-054 | A wrong record, a reset by mistake |
| EXP-06 | Explore the largest level (24×24, 150 mines) for response and fit to the screen | REQ-057, REQ-060 | Slow response, a cut-off board |
| EXP-07 | Explore transitions between screens: menu, game, statistics, return, change of the level after a game | REQ-002 – REQ-006, REQ-054 | A wrong state after a transition |
| EXP-08 | Learn what happens when two copies of the application use one statistics file (outside the assumptions, A-02) | REQ-048 | Information about the limit of the product |

The backlog is extended after every session. EXP-08 is an exploration of the boundary of assumption A-02: its findings are recorded as information or an improvement, not as a violation of a requirement.

### 7.4 Using the Results

| Finding | Action                                                            |
|-----------------------|-------------------------------------------------------------------|
| A defect | A defect record, then a regression test with an `@Issue` link     |
| Behaviour that can be checked automatically | A new automated test with an `@TmsLink` link                      |
| Behaviour that the SRS does not describe | A proposal to change the SRS; the question is recorded in the ETR |
| A risk without a defect | The next charter in the backlog                                   |

Metrics of exploratory testing are informative and have no thresholds: the number of sessions per release, the defects found per session, the share of findings that became automated tests.

## 8. Regression Strategy

- The automated suite is fast enough to run completely on every change; no selection of tests is needed.
- The Regression tag marks the tests of fixed defects; they stay in the suite permanently.
- Before a release the manual checklist (MC-01 – MC-04, MC-06) is added to the full automated run.
- After a change in the timer, the storage or the user interface, the related exploratory charters (EXP-01, EXP-04, EXP-07) are repeated.

## 9. Environments

| Environment | Purpose                                                 |
|-----------------------|---------------------------------------------------------|
| CI Windows and macOS | Verification of the application build for the platforms |
| Local | Development and debugging of the tests                  |
| Physical computer with Windows or macOS | Manual and exploratory testing                          |

The details of the configuration are in the Test Plan (section 8).

## 10. Roles

| Role | Responsibility                                                                                    |
|------------|---------------------------------------------------------------------------------------------------|
| QA Engineer | The strategy, test design and automation, manual and exploratory testing, defect records, reports |
| Developer | Fixing defects, support of testability                                                            |
| Reviewer | Assessment of the strategy, the reports and the quality indicators                                |

The project is carried out individually; roles may be combined.

## 11. Risks of the Approach

| ID | Risk | Mitigation                                                                            |
|-------|-----------------------|---------------------------------------------------------------------------------------|
| TS-R1 | High coverage gives false confidence | Mutation testing (QG-03), exploratory sessions                                        |
| TS-R2 | The links between tests and requirements become outdated | The check of the matrix in CI (QG-05, QG-06), periodic review of tests without a link |
| TS-R3 | Manual checks are skipped because they are not mandatory (BA-01) | The checklist is part of the release process; the result is in the test report        |
| TS-R4 | Exploratory sessions depend on one person | A fixed charter and report format; the backlog is shared                              |
| TS-R5 | Virtual display tests are unstable | Isolation of the UI tests, the rule of section 5.8, manual checks of real behaviour   |

## 12. Maintaining the Strategy

The strategy is reviewed when the tools, the quality gates or the platforms change, and at least before every release. A change is recorded in the version of the document. The thresholds of the gates are set by the BRD (section 5) and the build configuration; if they differ from this document, the BRD and the build configuration prevail.

## Appendix A. Choosing the Kind of Check

| Question | Kind of check   |
|--------------------------------------------------|-----------------|
| Is it a rule of the game or a calculation? | Unit, Property  |
| Is it the interaction of the logic, the timer and the storage? | Integration     |
| Is it a screen, a text or the state of a button? | UI              |
| Does the built application start and run the main flow? | Smoke           |
| Does the whole game work from the choice of a level to the statistics? | E2E             |
| Was a defect fixed? | Regression      |
| Does a person need to judge appearance or convenience? | Manual          |
| Is it needed to find what nobody described? | Exploratory     |
| Is it a property of the design? | Review          |

## Appendix B. Document Map

| Document | Place in the chain                                  |
|------------------|-----------------------------------------------------|
| BRD | Business goals and quality objectives               |
| URD | What users need                                     |
| SRS | What the software must do, AC for every requirement |
| Test Strategy | How we approach testing in general                  |
| Test Plan | What is tested in this project and with what depth  |
| Automated tests, checklists, ETR | The checks themselves                               |
| Traceability matrix | The link requirement ↔ check, generated by CI       |
| Test report | The result of a run                                 |
