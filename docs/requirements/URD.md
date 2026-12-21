# User Requirements Document (URD)

**Minesweeper QA Lab**

| Field | Value               |
|-------------------------------|---------------------|
| Version | 2.0                 |
| Date | 2026-11-10          |
| Status | Approved            |
| Project type | QA Pet Project      |
| Application type | Desktop Application |
| Target platforms | Windows, macOS      |
| Upstream document | BRD                 |
| Downstream document | SRS                 |

## 1. Purpose

This document describes the needs of the users of the Minesweeper application and of the project participants: what each group needs to be able to do. User requirements are the basis for software requirements (SRS), test scenarios and assessment of how well the product meets user expectations.

The document distinguishes two kinds of requirements:

- player requirements (UG-01) are implemented by the application itself and elaborated in the SRS;
- requirements of project participants (UG-02 – UG-04: QA Engineer, Developer, Reviewer) concern the quality infrastructure and documentation of the project. They are implemented in accordance with the BRD (BR-01 – BR-11) and are not elaborated in the SRS as product requirements.

## 2. User Groups

| ID | Group | Main needs |
|------|----------|--------------------------------------------|
| UG-01 | Player (End User) | Play, manage the game session, see results and statistics |
| UG-02 | QA Engineer | Verify functionality, analyze test results and coverage |
| UG-03 | Developer | Verify changes, analyze errors and code quality |
| UG-04 | Reviewer | Assess QA processes, automation and engineering practices of the project |

## 3. User Requirements

Fields: **Source** — the BRD requirement from which the requirement derives; **Priority** — High / Medium / Low; **Realization** — where the requirement is elaborated; **Acceptance criteria** — how the user makes sure the need is satisfied.

### 3.1. Player (UG-01)

**UR-01. Difficulty selection**

- Requirement: the player shall be able to select one of five difficulty levels (Easy, Medium, Hard, Expert, God), seeing the board size and the time limit of each.
- Source: BR-02. Priority: High. Realization: SRS, EPIC-01, EPIC-06.
- Acceptance criteria: five levels are available in the main menu; each shows its board size and time; any of them can be selected.

**UR-02. Starting a new game**

- Requirement: the player shall be able to start a new game on the selected level with the «Play Game» button, using no more than two actions.
- Source: BR-02. Priority: High. Realization: SRS, EPIC-01, EPIC-06.
- Acceptance criteria: after selecting a level and pressing «Play Game», the board of the selected level opens; with no level selected, the game does not start.

**UR-03. Safe first move**

- Requirement: the player shall be certain that the first move cannot lead to a loss.
- Source: BR-02. Priority: High. Realization: SRS, EPIC-02.
- Acceptance criteria: the first opening of a cell never ends in a loss.

**UR-04. Opening cells and hints**

- Requirement: the player shall be able to open closed cells, see the number of mines in neighbouring cells, get automatic opening of empty areas and open the neighbouring cells around a number when the number of flags matches.
- Source: BR-02. Priority: High. Realization: SRS, EPIC-02, EPIC-06.
- Acceptance criteria: an opened cell shows the number of neighbouring mines or stays empty; an empty area is revealed entirely together with its numbered border.

**UR-05. Flag management**

- Requirement: the player shall be able to place and remove flags on closed cells; the number of flags cannot exceed the number of mines.
- Source: BR-02. Priority: High. Realization: SRS, EPIC-02.
- Acceptance criteria: a flag is placed and removed on a closed cell; no flag is placed beyond the number of mines.

**UR-06. Game state monitoring**

- Requirement: during the game the player shall see the number of remaining mines (mines minus flags) and the remaining time.
- Source: BR-02. Priority: High. Realization: SRS, EPIC-03, EPIC-06.
- Acceptance criteria: the mine counter changes when flags are placed and removed; the time counts down from the first move.

**UR-07. Pause and resume**

- Requirement: the player shall be able to pause a running game and resume it.
- Source: BR-02. Priority: Medium. Realization: SRS, EPIC-03.
- Acceptance criteria: during pause the time does not run, the board is hidden and input is not accepted; after resuming, the time continues from the previous value.

**UR-08. Getting the result**

- Requirement: the player shall receive information about a win or a loss (by mine or by running out of time) and the elapsed time.
- Source: BR-02. Priority: High. Realization: SRS, EPIC-04.
- Acceptance criteria: after the game ends, the result is shown with the reason for a loss and the elapsed time.

**UR-09. New game and return to the menu**

- Requirement: the player shall be able at any moment to start a new game on the same level or return to the main menu.
- Source: BR-02. Priority: High. Realization: SRS, EPIC-01, EPIC-04.
- Acceptance criteria: restart and return to the menu are available during the game and after it ends.

**UR-10. Viewing statistics**

- Requirement: the player shall be able to view, for each level, the number of wins, the number of losses and the best time.
- Source: BR-02. Priority: Medium. Realization: SRS, EPIC-05.
- Acceptance criteria: the statistics screen shows data for all five levels.

**UR-11. Saving statistics**

- Requirement: the player's statistics shall be kept between application launches, including when the data file is damaged.
- Source: BR-02. Priority: High. Realization: SRS, EPIC-05.
- Acceptance criteria: after restarting the application the statistics are unchanged; with a damaged file the application starts.

**UR-12. Resetting statistics**

- Requirement: the player shall be able to reset the statistics after confirming the action.
- Source: BR-02. Priority: Medium. Realization: SRS, EPIC-05.
- Acceptance criteria: confirmation is requested before the reset; cancelling deletes nothing.

**UR-13. Stable operation and response**

- Requirement: the player expects the application not to crash and the interface to respond to actions without noticeable delay.
- Source: BR-02. Priority: High. Realization: SRS, EPIC-06, EPIC-07.
- Acceptance criteria: full game scenarios on all levels complete without failures.

### 3.2. QA Engineer (UG-02)

**UR-14. Verifying game rules and functions**

- Requirement: the QA Engineer shall be able to verify the game rules and functions of the application against the SRS requirements, including without launching the graphical interface.
- Source: BR-01, BR-03. Priority: High. Realization: SRS (EPIC-07), BRD.
- Acceptance criteria: checks exist for the SRS requirements; the game rules are verified automatically without the interface.

**UR-15. Verifying boundary and negative scenarios**

- Requirement: the QA Engineer shall be able to verify boundary values, non-standard states and invalid data (for example, a damaged statistics file).
- Source: BR-03. Priority: High. Realization: BRD, SRS (acceptance criteria).
- Acceptance criteria: boundary and negative cases are present in the acceptance criteria and in the automated tests.

**UR-16. Verifying end-to-end scenarios**

- Requirement: the QA Engineer shall be able to verify complete scenarios: starting a game, gameplay, completion, saving and viewing results.
- Source: BR-03. Priority: High. Realization: BRD.
- Acceptance criteria: end-to-end tests play a complete game and check the statistics.

**UR-17. Analyzing test results**

- Requirement: the QA Engineer shall receive a report on the success and failure of the automated tests.
- Source: BR-03, BR-08. Priority: Medium. Realization: BRD.
- Acceptance criteria: after every run a report with the result of each test is available.

**UR-18. Analyzing code coverage**

- Requirement: the QA Engineer shall be able to assess the source code coverage by automated tests.
- Source: BR-04. Priority: Medium. Realization: BRD.
- Acceptance criteria: a report and per-package coverage values are available.

**UR-19. Assessing test effectiveness**

- Requirement: the QA Engineer shall be able to analyze the results of mutation testing.
- Source: BR-05. Priority: Medium. Realization: BRD.
- Acceptance criteria: a report and the mutation score value are available.

**UR-20. Defect registration**

- Requirement: the QA Engineer shall be able to document defects with reproduction steps, actual and expected results.
- Source: BR-07. Priority: Medium. Realization: BRD.
- Acceptance criteria: a defect record contains all the listed fields.

### 3.3. Developer (UG-03)

**UR-21. Running automated tests**

- Requirement: the Developer shall be able to run the automated tests locally.
- Source: BR-03. Priority: High. Realization: BRD.
- Acceptance criteria: the tests run with a single build command.

**UR-22. Code quality analysis**

- Requirement: the Developer shall receive the results of static analysis and of coding standard checks.
- Source: BR-06. Priority: Medium. Realization: BRD.
- Acceptance criteria: the analysis results are available locally and in CI.

**UR-23. Change control**

- Requirement: the Developer shall receive the results of automatic checks after every code change.
- Source: BR-08. Priority: High. Realization: BRD.
- Acceptance criteria: after every change the checks run automatically and their result is published.

**UR-24. Analysis of errors and technical debt**

- Requirement: the Developer shall be able to review registered defects and technical debt and analyze application behaviour from the event log.
- Source: BR-07, BR-11. Priority: Medium. Realization: BRD, SRS (EPIC-07).
- Acceptance criteria: defect and debt records are available; the log reflects the start and end of a game and flag actions.

### 3.4. Reviewer (UG-04)

**UR-25. Studying QA documentation**

- Requirement: the Reviewer shall be able to study the requirements, test documentation and defect descriptions.
- Source: BR-10. Priority: Medium. Realization: BRD.
- Acceptance criteria: the BRD, URD, SRS and defect records are available in the repository.

**UR-26. Assessing automation**

- Requirement: the Reviewer shall be able to study the structure of the automated tests and the quality control tools used.
- Source: BR-03, BR-08. Priority: Medium. Realization: BRD.
- Acceptance criteria: the test structure and a description of the tools are available in the repository.

**UR-27. Assessing quality indicators**

- Requirement: the Reviewer shall be able to see code coverage, mutation testing results and CI check statuses.
- Source: BR-04, BR-05, BR-08. Priority: Medium. Realization: BRD.
- Acceptance criteria: the indicators are available in the reports and on the badges of the repository.

**UR-28. Assessing maintainability**

- Requirement: the Reviewer shall be able to study the project structure, the quality tool configurations, the build process and the documentation, and to assess how easy it is to add a new difficulty level.
- Source: BR-01, BR-09. Priority: Low. Realization: BRD, SRS (EPIC-07).
- Acceptance criteria: the structure and configurations are described in the documentation; the build for Windows and macOS runs automatically.

## 4. User Expectations

| ID | Expectation | Related to |
|------|-----------------------------------------------|-------|
| UE-01 | The game interface is predictable: the same mouse action gives the same result on all difficulty levels | UR-04, UR-05 |
| UE-02 | Core game operations work correctly | UR-03 – UR-09 |
| UE-03 | Game results are not lost after a restart | UR-11 |
| UE-04 | Automated tests verify key functions and their results are available | UR-14 – UR-19 |
| UE-05 | Change verification is automated as much as possible | UR-23 |
| UE-06 | Documentation is structured and up to date | UR-25 |

## 5. User Constraints

| ID | Constraint |
|------|------------------------------------------------------|
| UC-01 | The player uses the application in single-player mode. |
| UC-02 | Game data is stored locally; no network interaction is required. |
| UC-03 | The QA Engineer and the Developer work with the tools defined by the project (see BRD, BC-04). |
| UC-04 | The Reviewer gets access to the documentation and check results through the project repository. |

## 6. Criteria for Satisfying User Requirements

User requirements are considered satisfied when the following conditions are met.

| ID | Criterion | Requirements |
|-----|----------------------------------------------|---------|
| US-01 | The player completes the full scenario «select a level → play → result → statistics» on each of the five levels | UR-01 – UR-10 |
| US-02 | The player pauses the game, restarts it, returns to the menu, views and resets the statistics; the statistics are kept between launches | UR-07, UR-09 – UR-12 |
| US-03 | The QA Engineer verifies functional, boundary and end-to-end scenarios with automated tests | UR-14 – UR-16 |
| US-04 | The results of tests, coverage and mutation testing are available in reports | UR-17 – UR-19 |
| US-05 | The Developer runs tests and checks locally and receives check results after every change | UR-21 – UR-23 |
| US-06 | The Reviewer finds in the repository the requirements, reports, quality indicators and a description of the project structure | UR-25 – UR-28 |

## 7. Traceability

Every user requirement has a «Source» field (a BRD business requirement). The player requirements (UR-01 – UR-13) and the individual requirements UR-14, UR-24 and UR-28 are elaborated in SRS requirements whose «Source» field refers to the corresponding UR. The other requirements of project participants (UR-15 – UR-23, UR-25 – UR-27) are implemented by the processes and infrastructure of the project according to the BRD.
