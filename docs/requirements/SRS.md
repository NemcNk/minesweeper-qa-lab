# Software Requirements Specification (SRS)

**Minesweeper QA Lab**

| Field | Value                                    |
|--------------------|------------------------------------------|
| Version | 2.0                                      |
| Date | 2026-11-10                               |
| Status | Approved                                  |
| Product | Minesweeper QA Lab (classic Minesweeper) |
| Upstream documents | BRD, URD                                 |

## 1. Introduction

### 1.1 Purpose

This document defines the functional and non-functional requirements for the Minesweeper application — a desktop implementation of the classic Minesweeper game. It describes the expected behaviour of the product, the game rules and the acceptance criteria of every requirement, and serves as the basis for development, testing and assessing the product's conformance to the requirements.

The requirements are stated independently of the implementation: the text uses no class, method or algorithm names. The exceptions are requirements marked «architectural constraint» (section EPIC-07).

### 1.2 Scope

The document covers product requirements: game sessions, the board and rules, time and pause, the game result, statistics and their storage, the user interface, reliability and maintainability.

Outside the document are project and quality-process requirements: code coverage measurement, mutation testing, static analysis, CI, cross-platform build, defect management and documentation (BR-03 – BR-11 in the BRD). They are not duplicated in the SRS. Visual effects (animations) are not requirements.

### 1.3 Definitions and Abbreviations

| Term | Definition |
|---------|---------------------------------------------------|
| REQ | Software requirement |
| Epic | A large module or area of functionality |
| Feature | A distinct piece of functionality within an epic |
| Type | Requirement type: **FR** — functional; **NFR** — non-functional; **BR** — business rule (domain rule); **UI** — user interface requirement; **DR** — data requirement |
| Priority | **High** — without the requirement the game does not work or the result or statistics are wrong; **Medium** — important for completeness and convenience, a temporary workaround is possible; **Low** — auxiliary or cosmetic behaviour |
| Source | The user requirement (URD) from which the software requirement derives |
| Acceptance Criteria (AC) | Verifiable conditions that, when met, mean the requirement is implemented |
| Game (game session) | One pass of the game from board creation to completion, restart or leaving the game |
| First move | The first accepted left-click on a closed unflagged cell |
| Active game | A game in which the first move has been made, which is not paused and not finished |
| Finished game | A game that ended in a win or a loss |
| Closed / opened cell | A cell whose content is hidden from / shown to the player |
| Safe cell | A cell without a mine |
| Safe area | The first-move cell and all its neighbouring cells |
| Time limit | The time allotted for a game by the difficulty level |
| Remaining time (TIME) | The time limit minus the time of active play |
| Elapsed time | The time limit minus the remaining time at the moment of completion |
| Chord | Opening all closed neighbours of an opened numbered cell when the number of flags around it equals that number |
| LMB / RMB | The primary (left) / secondary (right) mouse button |
| MINES | The counter on the game screen: the number of mines minus the number of flags |
| TIME | The time field on the game screen |

### 1.4 References

- Business Requirements Document (BRD), version 2.0.
- User Requirements Document (URD), version 2.0.

### 1.5 Requirement Format

Each requirement has the fields: **ID**, **Epic**, **Feature**, **Type**, **Priority**, **Source** (the URD user requirement), **Requirement** (the statement), **Preconditions** (if needed), **Acceptance Criteria** (numbered AC-1, AC-2, … — tests refer to them).

Requirements are stated as «the system/application shall». Boundary and negative cases are written as separate acceptance criteria.

### 1.6 Requirement Quality Principles

| Principle | How it is ensured |
|-----------|-------------------------------------------------|
| Unambiguity | Exact wording; parameter values and interface texts are given explicitly; vague words («clear», «if possible») are not used |
| Verifiability | Every requirement has acceptance criteria with a measurable outcome |
| Implementation independence | No class, method or algorithm names; exceptions are marked as architectural constraints |
| Atomicity | One requirement describes one behaviour or one rule |
| Completeness | Normal, boundary and negative scenarios are covered: limits, pause, damaged data, no selection |
| Traceability | Every requirement has an ID, a Source field (upward to the URD) and AC-n criteria (downward to checks); the summary «requirement ↔ test ↔ defect» matrix is issued as a separate document |
| Consistency | Each rule is described in one place; cross-references are given by ID |
| Non-redundancy | Duplicate statements are merged (see appendix A) |

## 2. General Description

### 2.1 Application Description

Minesweeper is a desktop graphical application implementing the logic game Minesweeper. The player opens the cells of a board, some of which hide mines. The goal is to open all safe cells without opening a mine and within the time limit. The hints are numbers showing how many mines are in the neighbouring cells.

The system supports the full life cycle of a game: choosing a difficulty level, playing with pause, determining the result, displaying the outcome and saving per-level statistics.

### 2.2 Epics

| Epic | Name | Content | Requirements |
|-----|--------------|-------------------------------------|-----|
| EPIC-01 | Game session | Difficulty levels, starting, restarting and leaving a game session. | 6 |
| EPIC-02 | Board and rules | Cells, mines, numeric hints, opening cells, flags. | 14 |
| EPIC-03 | Gameplay: counter, time, pause | Mine counter, countdown timer, pause and resume. | 9 |
| EPIC-04 | Game result | Win and loss conditions, game completion, result display. | 9 |
| EPIC-05 | Statistics and data storage | Result tracking, statistics screen, reset, local storage. | 15 |
| EPIC-06 | User interface | Screens and controls, visual representation of cells, application window. | 5 |
| EPIC-07 | Reliability and maintainability | Stability, responsiveness, testability, extensibility, logging. | 8 |

Total requirements: 66. By type: FR — 28, NFR — 10, BR — 13, UI — 9, DR — 6. By priority: High — 35, Medium — 26, Low — 5.

### 2.3 Users

The product is intended for the player (UG-01 in the URD). The needs of the QA Engineer, Developer and Reviewer concern the project infrastructure and are implemented according to the BRD.

### 2.4 Operating Environment

The application is intended for personal computers running Windows and macOS. Specific supported versions are not established by this document.

### 2.5 Constraints and Assumptions

| ID | Constraint / assumption                                                                                                                                               |
|-----|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| C-01 | The application is used by one player at a time.                                                                                                                      |
| C-02 | The game and statistics work locally; network interaction and synchronization between devices are not provided.                                                       |
| C-03 | Functionality is limited to the capabilities described in this document.                                                                                              |
| A-01 | RMB is the secondary mouse button; on devices without a right button its role is played by the equivalent operating system action (for example, Ctrl-click on macOS). |
| A-02 | Running several copies of the application with shared statistics storage at the same time is not considered.                                                          |
| A-03 | The 1 s response time threshold (requirement REQ-060) is proposed by the author of the document and is subject to confirmation.                                       |
| A-04 | The application window is sized for an ordinary desktop monitor; the minimum screen resolution is not defined.                                                        |

## 3. Requirements

### 3.1 EPIC-01 Game session

Difficulty levels, starting, restarting and leaving a game session.

#### REQ-001 · Difficulty levels

**ID:** REQ-001  
**Epic:** EPIC-01 Game session  
**Feature:** Difficulty levels  
**Type:** BR  
**Priority:** High  
**Source:** UR-01

**Requirement:** The system shall support exactly five difficulty levels with the following parameters:

| Level | Board size | Mines | Time limit |
|----------|---------------------|----------|-------------------|
| Easy | 8×8 (64 cells) | 10 | 10 min (600 s) |
| Medium | 12×12 (144 cells) | 20 | 20 min (1200 s) |
| Hard | 16×16 (256 cells) | 40 | 40 min (2400 s) |
| Expert | 20×20 (400 cells) | 80 | 80 min (4800 s) |
| God | 24×24 (576 cells) | 150 | 150 min (9000 s) |

**Acceptance Criteria:**

- AC-1: When a new game starts, the board size, number of mines and time limit of each level match the table.
- AC-2: The board of every level is square.
- AC-3: Exactly the levels Easy, Medium, Hard, Expert, God are available, in this order.

#### REQ-002 · Difficulty selection

**ID:** REQ-002  
**Epic:** EPIC-01 Game session  
**Feature:** Difficulty selection  
**Type:** FR  
**Priority:** High  
**Source:** UR-01

**Requirement:** The system shall allow the user to select one difficulty level in the main menu before starting a game.

**Acceptance Criteria:**

- AC-1: After the application starts, no level is selected.
- AC-2: Pressing a level button makes that level selected.
- AC-3: Selecting another level deselects the previous one: at most one level is selected at a time.

#### REQ-003 · Starting a new game

**ID:** REQ-003  
**Epic:** EPIC-01 Game session  
**Feature:** Starting a new game  
**Type:** FR  
**Priority:** High  
**Source:** UR-02

**Requirement:** When «Play Game» is pressed with a level selected, the system shall start a new game session on that level.

**Preconditions:** A difficulty level is selected (REQ-002).

**Acceptance Criteria:**

- AC-1: The game screen opens with a board of the selected level's size.
- AC-2: All cells are closed.
- AC-3: MINES shows the number of mines of the selected level.
- AC-4: TIME shows the time limit of the selected level and does not change until the first move.
- AC-5: The face button is in the «playing» state (REQ-038).

#### REQ-004 · No start without a selected level

**ID:** REQ-004  
**Epic:** EPIC-01 Game session  
**Feature:** No start without a selected level  
**Type:** FR  
**Priority:** Medium  
**Source:** UR-02

**Requirement:** If no difficulty level is selected, pressing «Play Game» shall not start a game.

**Acceptance Criteria:**

- AC-1: After «Play Game» is pressed with no level selected, the main menu remains open.
- AC-2: No game session is created.

#### REQ-005 · Restarting the game

**ID:** REQ-005  
**Epic:** EPIC-01 Game session  
**Feature:** Restarting the game  
**Type:** FR  
**Priority:** High  
**Source:** UR-09

**Requirement:** The system shall allow starting a new game on the same difficulty level: by pressing the face button with the left mouse button at any moment (including pause and a finished game) or by pressing «Play Again» / «Try Again» on the result screen.

**Acceptance Criteria:**

- AC-1: After restart all cells are closed and no flags are set.
- AC-2: TIME equals the level's time limit and MINES equals the level's number of mines.
- AC-3: Pause is cleared, the pause and result overlays are hidden, the face button is in the «playing» state.
- AC-4: The mine layout is generated anew at the first move of the new game (REQ-010).
- AC-5: Pressing the face button with a mouse button other than the left one does not restart the game.
- AC-6: Restarting does not by itself change the statistics.

#### REQ-006 · Return to the main menu

**ID:** REQ-006  
**Epic:** EPIC-01 Game session  
**Feature:** Return to the main menu  
**Type:** FR  
**Priority:** Medium  
**Source:** UR-09

**Requirement:** The system shall allow returning to the main menu with the «Back to menu» button on the game screen (at any moment, including pause) and with the «Main Menu» button on the result screen.

**Acceptance Criteria:**

- AC-1: After pressing, the main menu opens.
- AC-2: The countdown stops.
- AC-3: An unfinished game is not counted in the statistics (REQ-043).
- AC-4: From the main menu any level can be selected and a new game started.

### 3.2 EPIC-02 Board and rules

Cells, mines, numeric hints, opening cells, flags.

#### REQ-007 · Neighbouring cells

**ID:** REQ-007  
**Epic:** EPIC-02 Board and rules  
**Feature:** Neighbouring cells  
**Type:** BR  
**Priority:** High  
**Source:** UR-04

**Requirement:** The neighbours of a cell are all directly adjacent cells horizontally, vertically and diagonally that lie within the board.

**Acceptance Criteria:**

- AC-1: A corner cell has 3 neighbours.
- AC-2: An edge cell (not a corner) has 5 neighbours.
- AC-3: All other cells have 8 neighbours.

#### REQ-008 · Cell states

**ID:** REQ-008  
**Epic:** EPIC-02 Board and rules  
**Feature:** Cell states  
**Type:** BR  
**Priority:** High  
**Source:** UR-04

**Requirement:** At any moment a cell is in exactly one of the states: «closed», «flagged», «opened». After a loss the states «exploded mine» and «wrong flag» are additionally possible.

**Acceptance Criteria:**

- AC-1: At the start of a game all cells are closed.
- AC-2: Until the game ends the allowed transitions are: closed → opened, closed ↔ flagged. An opened cell does not change state until a new game.
- AC-3: «Exploded mine» occurs only on a loss by mine; «wrong flag» occurs on any loss, on a mine-free cell that had a flag.

#### REQ-009 · Number and placement of mines

**ID:** REQ-009  
**Epic:** EPIC-02 Board and rules  
**Feature:** Number and placement of mines  
**Type:** BR  
**Priority:** High  
**Source:** UR-04

**Requirement:** The number of mines on the board equals the number defined for the selected level. Each mine occupies a separate cell; the mine positions are chosen randomly.

**Acceptance Criteria:**

- AC-1: After the layout is generated, the number of mined cells equals the level's number of mines (REQ-001).
- AC-2: No cell contains more than one mine.
- AC-3: For every level the number of mines does not exceed the number of cells minus 9 (the size of the first-move safe area).
- AC-4: Among 20 layouts generated on the same level there are at least two different ones.

#### REQ-010 · Safe first move

**ID:** REQ-010  
**Epic:** EPIC-02 Board and rules  
**Feature:** Safe first move  
**Type:** BR  
**Priority:** High  
**Source:** UR-03

**Requirement:** The mine layout shall be generated at the moment of the first move (the first accepted left-click on a closed unflagged cell), not when the game is created. The first opened cell and all of its neighbours shall contain no mines.

**Acceptance Criteria:**

- AC-1: The first move never causes a loss (check: at least 10 first moves on every level, 0 losses).
- AC-2: After the first move there are no mines in the opened cell and in all its neighbours (4 cells for a corner, 6 for an edge, 9 for an interior cell).
- AC-3: The first opened cell is empty (number 0), so automatic opening is performed (REQ-013).
- AC-4: If flags were placed before the first move, the layout is still generated respecting the safe area and the number of mines (REQ-009).

#### REQ-011 · Opening a cell

**ID:** REQ-011  
**Epic:** EPIC-02 Board and rules  
**Feature:** Opening a cell  
**Type:** FR  
**Priority:** High  
**Source:** UR-04

**Requirement:** When a closed unflagged cell is pressed with the left mouse button, the system shall open that cell.

**Preconditions:** The game is active (not finished and not paused).

**Acceptance Criteria:**

- AC-1: If the cell has no mine, it becomes «opened» and shows the number defined by REQ-012.
- AC-2: If the cell has a mine, a loss occurs (REQ-031).

#### REQ-012 · Numeric hint

**ID:** REQ-012  
**Epic:** EPIC-02 Board and rules  
**Feature:** Numeric hint  
**Type:** BR  
**Priority:** High  
**Source:** UR-04

**Requirement:** The number in an opened safe cell equals the number of mines among its neighbouring cells. If there are no neighbouring mines, the cell is displayed empty (no digit).

**Acceptance Criteria:**

- AC-1: The number is within 1–8 and equals the number of neighbouring mines (checked on a fixed layout for a corner, an edge and an interior cell).
- AC-2: No digit is shown for a cell with 0 neighbouring mines.

#### REQ-013 · Automatic opening of empty areas

**ID:** REQ-013  
**Epic:** EPIC-02 Board and rules  
**Feature:** Automatic opening of empty areas  
**Type:** FR  
**Priority:** High  
**Source:** UR-04

**Requirement:** When a cell with zero neighbouring mines is opened, the system shall automatically open all connected empty cells and the numbered cells bordering them.

**Acceptance Criteria:**

- AC-1: All cells of the connected empty area and its numbered border are opened automatically.
- AC-2: Cells with mines are never opened automatically.
- AC-3: Flagged cells are not opened automatically and keep their flag.
- AC-4: The operation completes without errors on a 24×24 board.

#### REQ-014 · Opening neighbours around a number (chord)

**ID:** REQ-014  
**Epic:** EPIC-02 Board and rules  
**Feature:** Opening neighbours around a number (chord)  
**Type:** FR  
**Priority:** Medium  
**Source:** UR-04

**Requirement:** When an opened numbered cell is pressed with the left button and the number of flags among its neighbours equals the number in the cell, the system shall open all closed unflagged neighbouring cells.

**Preconditions:** The game is active; the cell is opened and contains a number 1–8.

**Acceptance Criteria:**

- AC-1: Each opened cell is processed according to REQ-011 and REQ-013.
- AC-2: If flags are misplaced and one of the opened cells has a mine, a loss occurs (REQ-031).
- AC-3: If the number of flags among the neighbours differs from the number in the cell, the board state does not change.

#### REQ-015 · Pressing an opened empty cell

**ID:** REQ-015  
**Epic:** EPIC-02 Board and rules  
**Feature:** Pressing an opened empty cell  
**Type:** FR  
**Priority:** Medium  
**Source:** UR-04

**Requirement:** Pressing an opened cell without a number with the left button shall not change the board state.

**Acceptance Criteria:**

- AC-1: After the press the states of all cells, MINES and TIME remain unchanged.

#### REQ-016 · A flagged cell cannot be opened

**ID:** REQ-016  
**Epic:** EPIC-02 Board and rules  
**Feature:** A flagged cell cannot be opened  
**Type:** FR  
**Priority:** Medium  
**Source:** UR-05

**Requirement:** A flagged cell shall not be opened by the left mouse button until the flag is removed.

**Acceptance Criteria:**

- AC-1: Left-clicking a flagged cell leaves it closed with the flag.
- AC-2: If the click is made before the first move, the game does not start, the timer does not start and no layout is generated.
- AC-3: After the flag is removed the left button opens the cell (REQ-011).

#### REQ-017 · Placing a flag

**ID:** REQ-017  
**Epic:** EPIC-02 Board and rules  
**Feature:** Placing a flag  
**Type:** FR  
**Priority:** High  
**Source:** UR-05

**Requirement:** When a closed unflagged cell is pressed with the right mouse button, the system shall place a flag on it if the number of placed flags is less than the level's number of mines.

**Preconditions:** The game is not finished and not paused.

**Acceptance Criteria:**

- AC-1: The cell is displayed with a flag and MINES decreases by 1 (REQ-021).
- AC-2: A flag can be placed before the first move; the timer does not start (REQ-023).

#### REQ-018 · Removing a flag

**ID:** REQ-018  
**Epic:** EPIC-02 Board and rules  
**Feature:** Removing a flag  
**Type:** FR  
**Priority:** High  
**Source:** UR-05

**Requirement:** When a flagged cell is pressed with the right mouse button, the system shall remove the flag.

**Preconditions:** The game is not finished and not paused.

**Acceptance Criteria:**

- AC-1: The cell is closed again without a flag and MINES increases by 1 (REQ-021).

#### REQ-019 · Flag limit

**ID:** REQ-019  
**Epic:** EPIC-02 Board and rules  
**Feature:** Flag limit  
**Type:** BR  
**Priority:** High  
**Source:** UR-05

**Requirement:** The number of placed flags shall not exceed the number of mines of the selected level.

**Acceptance Criteria:**

- AC-1: When the number of flags equals the number of mines, a right-click on a closed unflagged cell does not place a flag; MINES stays 0.
- AC-2: After any flag is removed a new flag can be placed again.

#### REQ-020 · Flag on an opened cell

**ID:** REQ-020  
**Epic:** EPIC-02 Board and rules  
**Feature:** Flag on an opened cell  
**Type:** FR  
**Priority:** Medium  
**Source:** UR-05

**Requirement:** A right-click on an opened cell shall not change the board state.

**Acceptance Criteria:**

- AC-1: After the click the cell stays opened, no flag appears and MINES does not change.

### 3.3 EPIC-03 Gameplay: counter, time, pause

Mine counter, countdown timer, pause and resume.

#### REQ-021 · MINES counter

**ID:** REQ-021  
**Epic:** EPIC-03 Gameplay: counter, time, pause  
**Feature:** MINES counter  
**Type:** FR  
**Priority:** Medium  
**Source:** UR-06

**Requirement:** The MINES counter shall show the difference between the level's number of mines and the number of placed flags.

**Acceptance Criteria:**

- AC-1: At the start of the game MINES equals the level's number of mines.
- AC-2: Placing a flag decreases MINES by 1, removing a flag increases it by 1.
- AC-3: MINES is never less than 0 (REQ-019).
- AC-4: Revealing the board when the game ends does not change MINES (including wrong flags).

#### REQ-022 · Remaining time display

**ID:** REQ-022  
**Epic:** EPIC-03 Gameplay: counter, time, pause  
**Feature:** Remaining time display  
**Type:** FR  
**Priority:** High  
**Source:** UR-06

**Requirement:** The TIME field shall show the time remaining until the end of the game in the format «minutes:seconds». At the start of a game it equals the time limit of the selected level.

**Acceptance Criteria:**

- AC-1: On the Easy level 10:00 is shown at the start, on the God level 150:00.
- AC-2: Seconds are always displayed with two digits.

#### REQ-023 · Timer start

**ID:** REQ-023  
**Epic:** EPIC-03 Gameplay: counter, time, pause  
**Feature:** Timer start  
**Type:** FR  
**Priority:** High  
**Source:** UR-06

**Requirement:** The timer shall start at the first move (the first accepted left-click on a closed unflagged cell).

**Acceptance Criteria:**

- AC-1: Before the first move TIME does not change (check: at least 10 s of observation).
- AC-2: Placing and removing flags before the first move does not start the timer.
- AC-3: Clicking a flagged cell before the first move does not start the timer (REQ-016).

#### REQ-024 · Countdown

**ID:** REQ-024  
**Epic:** EPIC-03 Gameplay: counter, time, pause  
**Feature:** Countdown  
**Type:** FR  
**Priority:** High  
**Source:** UR-06

**Requirement:** While the game is active (started, not paused, not finished), the remaining time shall decrease by 1 second every second.

**Acceptance Criteria:**

- AC-1: Over 60 s of active play TIME decreases by 1:00 (tolerance ±1 s).
- AC-2: When a test time source delivers 5 ticks, TIME decreases by 5 s (REQ-062).

#### REQ-025 · Timer stop on completion

**ID:** REQ-025  
**Epic:** EPIC-03 Gameplay: counter, time, pause  
**Feature:** Timer stop on completion  
**Type:** FR  
**Priority:** High  
**Source:** UR-06

**Requirement:** When the game ends, the timer shall stop and the TIME value shall no longer change.

**Acceptance Criteria:**

- AC-1: After a win or loss the TIME value does not change (check: at least 10 s of observation).

#### REQ-026 · Pause availability

**ID:** REQ-026  
**Epic:** EPIC-03 Gameplay: counter, time, pause  
**Feature:** Pause availability  
**Type:** FR  
**Priority:** Medium  
**Source:** UR-07

**Requirement:** The «Pause» button shall be available only after the first move and until the game ends.

**Acceptance Criteria:**

- AC-1: In a new game before the first move the button is disabled.
- AC-2: After the first move the button is enabled.
- AC-3: After the game ends the button is disabled.
- AC-4: After restart the button is disabled until the first move (REQ-005).

#### REQ-027 · Pausing the game

**ID:** REQ-027  
**Epic:** EPIC-03 Gameplay: counter, time, pause  
**Feature:** Pausing the game  
**Type:** FR  
**Priority:** Medium  
**Source:** UR-07

**Requirement:** When «Pause» is pressed, the system shall pause the game.

**Preconditions:** The «Pause» button is enabled (REQ-026).

**Acceptance Criteria:**

- AC-1: TIME does not change (check: at least 10 s of observation).
- AC-2: The board is completely covered by an overlay with the text «PAUSED».
- AC-3: Left and right clicks on the board do not change the game state.
- AC-4: The button label changes to «Resume».

#### REQ-028 · Resuming the game

**ID:** REQ-028  
**Epic:** EPIC-03 Gameplay: counter, time, pause  
**Feature:** Resuming the game  
**Type:** FR  
**Priority:** Medium  
**Source:** UR-07

**Requirement:** When «Resume» is pressed, the system shall resume the paused game.

**Preconditions:** The game is paused (REQ-027).

**Acceptance Criteria:**

- AC-1: The «PAUSED» overlay disappears and the button label is «Pause» again.
- AC-2: TIME continues decreasing from the value at which the pause was set (tolerance ±1 s).
- AC-3: Clicks on the board are accepted again.

#### REQ-029 · Elapsed time

**ID:** REQ-029  
**Epic:** EPIC-03 Gameplay: counter, time, pause  
**Feature:** Elapsed time  
**Type:** BR  
**Priority:** High  
**Source:** UR-08

**Requirement:** The elapsed time of a game equals the level's time limit minus the remaining time at the moment of completion, in whole seconds. Time spent on pause is not counted.

**Acceptance Criteria:**

- AC-1: A win on Easy with TIME 8:20 gives an elapsed time of 1:40 (100 s).
- AC-2: A pause of any length does not affect the elapsed time.
- AC-3: On a loss by time-out the elapsed time equals the level's time limit.

### 3.4 EPIC-04 Game result

Win and loss conditions, game completion, result display.

#### REQ-030 · Win condition

**ID:** REQ-030  
**Epic:** EPIC-04 Game result  
**Feature:** Win condition  
**Type:** BR  
**Priority:** High  
**Source:** UR-08

**Requirement:** A win occurs when all cells without mines are opened.

**Acceptance Criteria:**

- AC-1: The game ends in a win at the moment the last safe cell is opened.
- AC-2: Presence or absence of flags on mined cells does not affect the win: a win is possible with 0 flags.
- AC-3: While at least one safe cell is closed (including one marked with a flag), the win does not occur.

#### REQ-031 · Loss by opening a mine

**ID:** REQ-031  
**Epic:** EPIC-04 Game result  
**Feature:** Loss by opening a mine  
**Type:** BR  
**Priority:** High  
**Source:** UR-08

**Requirement:** A loss occurs when a cell with a mine is opened.

**Acceptance Criteria:**

- AC-1: The opened mine is displayed as exploded.
- AC-2: All other mines are revealed; mines with a correct flag remain marked with the flag.
- AC-3: Flags on mine-free cells are displayed as wrong.
- AC-4: The game ends (REQ-033) with the result «loss».

#### REQ-032 · Loss by time-out

**ID:** REQ-032  
**Epic:** EPIC-04 Game result  
**Feature:** Loss by time-out  
**Type:** BR  
**Priority:** High  
**Source:** UR-08

**Requirement:** A loss occurs when the remaining time reaches 0 while the game is not finished.

**Acceptance Criteria:**

- AC-1: When TIME reaches 0:00 the game ends with the result «loss».
- AC-2: All mines are revealed, flags on mine-free cells are displayed as wrong; there is no exploded mine.
- AC-3: The result screen shows «Time's up!» (REQ-035).

#### REQ-033 · Game completion

**ID:** REQ-033  
**Epic:** EPIC-04 Game result  
**Feature:** Game completion  
**Type:** BR  
**Priority:** High  
**Source:** UR-08

**Requirement:** After a win or a loss the game is considered finished and input on the board shall no longer change its state.

**Acceptance Criteria:**

- AC-1: After completion left and right clicks on the board do not change cell states or MINES.
- AC-2: The «Pause» button is disabled (REQ-026).
- AC-3: Only restart (REQ-005) and return to the menu (REQ-006) are available.

#### REQ-034 · Single outcome

**ID:** REQ-034  
**Epic:** EPIC-04 Game result  
**Feature:** Single outcome  
**Type:** BR  
**Priority:** Medium  
**Source:** UR-08

**Requirement:** Each game ends with exactly one outcome: win, loss by mine or loss by time-out; the outcome is the event that occurs first.

**Acceptance Criteria:**

- AC-1: A game cannot have both the «win» and «loss» results at the same time.
- AC-2: Events after the outcome (timer ticks, clicks) do not change it.

#### REQ-035 · Result message

**ID:** REQ-035  
**Epic:** EPIC-04 Game result  
**Feature:** Result message  
**Type:** UI  
**Priority:** High  
**Source:** UR-08

**Requirement:** One second after the game ends, the system shall show the result screen with a title and a subtitle.

**Acceptance Criteria:**

- AC-1: On a win the title is «YOU WON!» and the subtitle is «Congratulations!».
- AC-2: On a loss the title is «GAME OVER»; the subtitle is «You hit a mine!» (mine) or «Time's up!» (time-out).
- AC-3: The result screen appears 1 s (tolerance ±0.5 s) after completion.

#### REQ-036 · Time on the result screen

**ID:** REQ-036  
**Epic:** EPIC-04 Game result  
**Feature:** Time on the result screen  
**Type:** UI  
**Priority:** High  
**Source:** UR-08

**Requirement:** The result screen shall show the elapsed time of the game with the caption «Your time».

**Acceptance Criteria:**

- AC-1: The displayed time equals the elapsed time (REQ-029).

#### REQ-037 · Result screen buttons

**ID:** REQ-037  
**Epic:** EPIC-04 Game result  
**Feature:** Result screen buttons  
**Type:** UI  
**Priority:** High  
**Source:** UR-09

**Requirement:** The result screen shall contain a new-game button («Play Again» after a win, «Try Again» after a loss) and a «Main Menu» button.

**Acceptance Criteria:**

- AC-1: The new-game button works as defined in REQ-005.
- AC-2: The «Main Menu» button works as defined in REQ-006.

#### REQ-038 · Face button states

**ID:** REQ-038  
**Epic:** EPIC-04 Game result  
**Feature:** Face button states  
**Type:** UI  
**Priority:** Low  
**Source:** UR-08

**Requirement:** The face button shall reflect the game state: «playing» (new or running game), «won», «lost».

**Acceptance Criteria:**

- AC-1: In a new and a running game the «playing» state is shown.
- AC-2: After a win — «won»; after a loss (by mine or by time-out) — «lost».
- AC-3: After restart «playing» is shown again (REQ-005).

### 3.5 EPIC-05 Statistics and data storage

Result tracking, statistics screen, reset, local storage.

#### REQ-039 · Statistics data

**ID:** REQ-039  
**Epic:** EPIC-05 Statistics and data storage  
**Feature:** Statistics data  
**Type:** DR  
**Priority:** High  
**Source:** UR-10

**Requirement:** For each difficulty level the system shall store: the number of wins, the number of losses, the best winning time in seconds.

**Acceptance Criteria:**

- AC-1: The numbers of wins and losses are integers not less than 0.
- AC-2: The best time is a whole number of seconds not less than 0; it is absent when there are no wins; it cannot exist without wins.
- AC-3: The data of each level is stored separately from the data of other levels.

#### REQ-040 · Recording a win

**ID:** REQ-040  
**Epic:** EPIC-05 Statistics and data storage  
**Feature:** Recording a win  
**Type:** FR  
**Priority:** High  
**Source:** UR-10

**Requirement:** On a win the system shall increase the wins of the selected level by 1 and update the best time if the elapsed time is less than the current best or there is no best time yet.

**Acceptance Criteria:**

- AC-1: The first win on a level sets the best time equal to the elapsed time.
- AC-2: A win with a longer time does not change the best time but increases the wins.
- AC-3: A win with an equal time does not change the best time.

#### REQ-041 · Recording a loss

**ID:** REQ-041  
**Epic:** EPIC-05 Statistics and data storage  
**Feature:** Recording a loss  
**Type:** FR  
**Priority:** High  
**Source:** UR-10

**Requirement:** On a loss (by mine or by time-out) the system shall increase the losses of the selected level by 1 without changing the wins and the best time.

**Acceptance Criteria:**

- AC-1: A loss by mine and a loss by time-out each increase the losses by 1.

#### REQ-042 · Counted exactly once

**ID:** REQ-042  
**Epic:** EPIC-05 Statistics and data storage  
**Feature:** Counted exactly once  
**Type:** FR  
**Priority:** High  
**Source:** UR-10

**Requirement:** Each finished game shall be counted in the statistics exactly once.

**Acceptance Criteria:**

- AC-1: After a game ends the sum of wins and losses of the selected level increases by exactly 1.
- AC-2: Restarting or returning to the menu after completion does not duplicate the record.

#### REQ-043 · Unfinished games excluded

**ID:** REQ-043  
**Epic:** EPIC-05 Statistics and data storage  
**Feature:** Unfinished games excluded  
**Type:** FR  
**Priority:** Medium  
**Source:** UR-10

**Requirement:** An unfinished game (restarted, abandoned by returning to the menu, or interrupted by closing the application) shall not be counted in the statistics.

**Acceptance Criteria:**

- AC-1: After restarting an unfinished game the statistics do not change.
- AC-2: After returning to the menu from an unfinished game the statistics do not change.
- AC-3: After closing the application during a game the statistics do not change.

#### REQ-044 · Opening the statistics screen

**ID:** REQ-044  
**Epic:** EPIC-05 Statistics and data storage  
**Feature:** Opening the statistics screen  
**Type:** FR  
**Priority:** Medium  
**Source:** UR-10

**Requirement:** When «View Statistics» is pressed in the main menu, the system shall open the statistics screen, and when «← Back to menu» is pressed, return to the main menu.

**Acceptance Criteria:**

- AC-1: The statistics screen opens and shows current data.
- AC-2: «← Back to menu» returns to the main menu.

#### REQ-045 · Statistics table

**ID:** REQ-045  
**Epic:** EPIC-05 Statistics and data storage  
**Feature:** Statistics table  
**Type:** UI  
**Priority:** Medium  
**Source:** UR-10

**Requirement:** The statistics screen shall show a table with the columns «Difficulty», «Wins», «Losses», «Best time» and rows for all five levels in the order Easy, Medium, Hard, Expert, God.

**Acceptance Criteria:**

- AC-1: The table contains 5 rows even if no games were played.
- AC-2: The best time is shown in the format «minutes:seconds» (for example, 1:40).
- AC-3: If a level has no wins, «—» is shown instead of the best time.
- AC-4: The table values match the stored data (REQ-039).

#### REQ-046 · Reset confirmation request

**ID:** REQ-046  
**Epic:** EPIC-05 Statistics and data storage  
**Feature:** Reset confirmation request  
**Type:** FR  
**Priority:** Medium  
**Source:** UR-12

**Requirement:** When «Reset statistics» is pressed, the system shall request confirmation in a dialog.

**Acceptance Criteria:**

- AC-1: The dialog has the header «Reset all statistics?» and the text «All wins, losses and best times will be deleted. This cannot be undone.».
- AC-2: The dialog contains the buttons «Reset» and «Cancel»; «Cancel» is the default (pressing Enter does not delete the statistics).
- AC-3: Until the user answers, the data does not change.

#### REQ-047 · Performing the reset

**ID:** REQ-047  
**Epic:** EPIC-05 Statistics and data storage  
**Feature:** Performing the reset  
**Type:** FR  
**Priority:** Medium  
**Source:** UR-12

**Requirement:** On confirmation («Reset») the system shall reset the statistics of all levels; on cancellation («Cancel») it shall leave them unchanged.

**Acceptance Criteria:**

- AC-1: After «Reset» for all levels: 0 wins, 0 losses, best time «—».
- AC-2: After «Reset» and restarting the application the statistics remain zero (REQ-048).
- AC-3: After «Cancel» the table values and the stored data are unchanged.

#### REQ-048 · Persistence between launches

**ID:** REQ-048  
**Epic:** EPIC-05 Statistics and data storage  
**Feature:** Persistence between launches  
**Type:** DR  
**Priority:** High  
**Source:** UR-11

**Requirement:** The statistics shall be stored locally in the user's profile and remain available after the application is closed and started again.

**Acceptance Criteria:**

- AC-1: After a game ends, and the application is closed and started again, the values equal those shown before closing.
- AC-2: The statistics are saved after every finished game and after a reset, not only on closing the application.
- AC-3: No network connection is needed to work with the statistics.

#### REQ-049 · First launch without data

**ID:** REQ-049  
**Epic:** EPIC-05 Statistics and data storage  
**Feature:** First launch without data  
**Type:** DR  
**Priority:** Medium  
**Source:** UR-11

**Requirement:** If no saved statistics exist, the application shall start with zero statistics.

**Acceptance Criteria:**

- AC-1: With no data file the application starts without errors and for all levels shows 0 wins, 0 losses, best time «—».
- AC-2: The data file is created on the first write of statistics.

#### REQ-050 · Damaged statistics data

**ID:** REQ-050  
**Epic:** EPIC-05 Statistics and data storage  
**Feature:** Damaged statistics data  
**Type:** DR  
**Priority:** Medium  
**Source:** UR-11

**Requirement:** If the statistics file is unreadable or has an invalid structure, the application shall start with zero statistics and keep the damaged file under another name without deleting it.

**Acceptance Criteria:**

- AC-1: The application starts without crashing.
- AC-2: The damaged file is kept next to the original under another name; existing backup copies are not overwritten.
- AC-3: New statistics are written to a file with the original name.

#### REQ-051 · Partially invalid data

**ID:** REQ-051  
**Epic:** EPIC-05 Statistics and data storage  
**Feature:** Partially invalid data  
**Type:** DR  
**Priority:** Low  
**Source:** UR-11

**Requirement:** If only some levels' data is invalid, the data of the other levels shall be preserved.

**Acceptance Criteria:**

- AC-1: With an invalid entry for the Hard level, the values of Easy, Medium, Expert and God are loaded unchanged.
- AC-2: Zero statistics are shown for the invalid level.

#### REQ-052 · Unsupported data format version

**ID:** REQ-052  
**Epic:** EPIC-05 Statistics and data storage  
**Feature:** Unsupported data format version  
**Type:** DR  
**Priority:** Low  
**Source:** UR-11

**Requirement:** If the statistics file has an unsupported format version, the application shall work with zero statistics without modifying or overwriting that file.

**Acceptance Criteria:**

- AC-1: The application starts without crashing.
- AC-2: After a game ends the file content remains unchanged.

#### REQ-053 · Statistics write failure

**ID:** REQ-053  
**Epic:** EPIC-05 Statistics and data storage  
**Feature:** Statistics write failure  
**Type:** NFR  
**Priority:** Medium  
**Source:** UR-13

**Requirement:** A statistics write failure shall not interrupt the game or crash the application.

**Acceptance Criteria:**

- AC-1: With a non-writable data directory the result screen is shown as usual.
- AC-2: The error is recorded in the log (REQ-066).

### 3.6 EPIC-06 User interface

Screens and controls, visual representation of cells, application window.

#### REQ-054 · Main menu

**ID:** REQ-054  
**Epic:** EPIC-06 User interface  
**Feature:** Main menu  
**Type:** UI  
**Priority:** High  
**Source:** UR-01

**Requirement:** The main menu shall contain: the title «Minesweeper», five difficulty level buttons, and the buttons «Play Game» and «View Statistics».

**Acceptance Criteria:**

- AC-1: Each level button shows the level name, the board size and the time limit (for example, «Easy — 8×8 · 10 min»).
- AC-2: The selected level is visually distinct from the others.
- AC-3: The main menu opens when the application starts.

#### REQ-055 · Game screen

**ID:** REQ-055  
**Epic:** EPIC-06 User interface  
**Feature:** Game screen  
**Type:** UI  
**Priority:** High  
**Source:** UR-06

**Requirement:** The game screen shall contain: the MINES counter, the face button, the TIME field, the board, and the buttons «Back to menu» and «Pause»/«Resume».

**Acceptance Criteria:**

- AC-1: All listed elements are visible at the same time on each of the five levels.

#### REQ-056 · Cell visuals

**ID:** REQ-056  
**Epic:** EPIC-06 User interface  
**Feature:** Cell visuals  
**Type:** UI  
**Priority:** High  
**Source:** UR-04

**Requirement:** The interface shall visually distinguish cells: closed, opened empty, opened with a number 1–8, flagged, revealed mine, exploded mine, wrong flag.

**Acceptance Criteria:**

- AC-1: Any two of the listed cell kinds look different.
- AC-2: The numbers 1–8 differ from each other.
- AC-3: The content of a closed cell (a mine) is not visible before the game ends.

#### REQ-057 · Application window

**ID:** REQ-057  
**Epic:** EPIC-06 User interface  
**Feature:** Application window  
**Type:** UI  
**Priority:** Medium  
**Source:** UR-13

**Requirement:** The application window shall have a fixed size that cannot be changed by the user and shall fit all elements of every screen without scrolling.

**Acceptance Criteria:**

- AC-1: The window size cannot be changed by dragging its border (neither enlarged nor reduced).
- AC-2: On each of the five levels all cells, counters and buttons are fully visible.

#### REQ-058 · Ease of starting a game

**ID:** REQ-058  
**Epic:** EPIC-06 User interface  
**Feature:** Ease of starting a game  
**Type:** NFR  
**Priority:** Medium  
**Source:** UR-02

**Requirement:** Starting a game from the main menu shall require no more than two user actions: selecting a level and pressing «Play Game».

**Acceptance Criteria:**

- AC-1: From the main menu to the start of a game no more than two clicks are made.

### 3.7 EPIC-07 Reliability and maintainability

Stability, responsiveness, testability, extensibility, logging.

#### REQ-059 · Stability

**ID:** REQ-059  
**Epic:** EPIC-07 Reliability and maintainability  
**Feature:** Stability  
**Type:** NFR  
**Priority:** High  
**Source:** UR-13

**Requirement:** The application shall not crash when performing the operations described in this document on any of the five levels.

**Acceptance Criteria:**

- AC-1: On each level the full scenarios — win, loss by mine, loss by time-out, pause and resume, restart, statistics reset — complete without crash or unhandled exceptions.

#### REQ-060 · Response time

**ID:** REQ-060  
**Epic:** EPIC-07 Reliability and maintainability  
**Feature:** Response time  
**Type:** NFR  
**Priority:** Medium  
**Source:** UR-13

**Requirement:** The result of a click on a cell shall be displayed in the interface within 1 second on any level. [Proposed, see assumption A-03]

**Acceptance Criteria:**

- AC-1: On the 24×24 board an opening that triggers automatic opening of the largest area is displayed within ≤ 1 s.

#### REQ-061 · Logic independent of the UI

**ID:** REQ-061  
**Epic:** EPIC-07 Reliability and maintainability  
**Feature:** Logic independent of the UI  
**Type:** NFR  
**Priority:** Medium  
**Source:** UR-14

**Requirement:** The game rules (EPIC-02, EPIC-04) and statistics tracking (EPIC-05) shall be executable and verifiable without launching the graphical interface.

**Acceptance Criteria:**

- AC-1: Automated tests of the game rules and statistics run in an environment with no display and no graphics toolkit.

#### REQ-062 · Replaceable time source

**ID:** REQ-062  
**Epic:** EPIC-07 Reliability and maintainability  
**Feature:** Replaceable time source  
**Type:** NFR  
**Priority:** Medium  
**Source:** UR-14

**Requirement:** The source of time ticks shall be replaceable by a test one so that the timer can be verified without real waiting. (Architectural constraint.)

**Acceptance Criteria:**

- AC-1: The scenario «pause, resume, time expiry» on Easy is verified by an automated test in time far below the limit (≤ 5 s).

#### REQ-063 · Replaceable statistics storage

**ID:** REQ-063  
**Epic:** EPIC-07 Reliability and maintainability  
**Feature:** Replaceable statistics storage  
**Type:** NFR  
**Priority:** Medium  
**Source:** UR-14

**Requirement:** The statistics storage shall be replaceable by a test (in-memory) one. (Architectural constraint.)

**Acceptance Criteria:**

- AC-1: The scenarios for recording results (REQ-040, REQ-041) and reset (REQ-047) run without touching the file system.

#### REQ-064 · Reproducible checks

**ID:** REQ-064  
**Epic:** EPIC-07 Reliability and maintainability  
**Feature:** Reproducible checks  
**Type:** NFR  
**Priority:** Medium  
**Source:** UR-14

**Requirement:** For verification it shall be possible to set a fixed mine layout; automated tests under identical conditions shall produce the same result. (Architectural constraint.)

**Acceptance Criteria:**

- AC-1: A scenario on a fixed layout gives the same result over 10 consecutive runs.

#### REQ-065 · Extensible levels

**ID:** REQ-065  
**Epic:** EPIC-07 Reliability and maintainability  
**Feature:** Extensible levels  
**Type:** NFR  
**Priority:** Low  
**Source:** UR-28

**Requirement:** Adding a new difficulty level shall not require changes to the game rules, session management or the statistics storage format.

**Acceptance Criteria:**

- AC-1: A new level added by defining board size, number of mines and time limit appears in the menu and in the statistics and is playable.

#### REQ-066 · Game event logging

**ID:** REQ-066  
**Epic:** EPIC-07 Reliability and maintainability  
**Feature:** Game event logging  
**Type:** NFR  
**Priority:** Low  
**Source:** UR-24

**Requirement:** The application shall record in a log the start of a game (with the difficulty level and the first-move cell), placing and removing flags, and the end of a game.

**Acceptance Criteria:**

- AC-1: With detailed logging enabled, after a game with a first move, one flag placed, one flag removed and a completion, the log contains the corresponding 4 entries.

## 4. Verification

### 4.1 Product Acceptance Criteria

The product is accepted when all the following conditions are met:

| ID | Condition |
|-----|-------------------------------------------------------|
| PA-01 | For all High priority requirements all acceptance criteria are met. |
| PA-02 | For Medium and Low priority requirements all acceptance criteria are met, or each unmet one is registered as a defect with a decision by the project owner. |
| PA-03 | There are no open defects of Blocker and Critical severity. |
| PA-04 | The full scenario «select a level → play → result → statistics» has been completed on each of the five levels. |
| PA-05 | For every acceptance criterion there is at least one check (automated or manual). |

The acceptance criteria of individual requirements are given in section 3 directly in each requirement.

### 4.2 Traceability

Upward: the Source field of every requirement names the URD user requirement; the URD refers to the BRD. Downward: the AC-n criteria of each requirement serve as anchor points for tests. The summary «requirement ↔ test ↔ defect» matrix is issued as a separate document and is not included in the SRS.

## Appendix A. Mapping of version 2.0 to the previous requirements

The previous edition of the SRS contained 82 requirements (REQ-001 – REQ-081, the identifier REQ-073 was used twice). After merging duplicates, aligning with the implementation and removing unconfirmed requirements, identifiers were assigned anew.

| New ID | Feature | Previous IDs       |
|---------|-----------------------------|--------------------|
| REQ-001 | Difficulty levels | 001–003, 040, 041  |
| REQ-002 | Difficulty selection | 002                |
| REQ-003 | Starting a new game | 001, 003           |
| REQ-004 | No start without a selected level | —                  |
| REQ-005 | Restarting the game | 004, 059           |
| REQ-006 | Return to the main menu | —                  |
| REQ-007 | Neighbouring cells | 043                |
| REQ-008 | Cell states | 044                |
| REQ-009 | Number and placement of mines | 042                |
| REQ-010 | Safe first move | 003, 046, 047      |
| REQ-011 | Opening a cell | 005, 045           |
| REQ-012 | Numeric hint | 048                |
| REQ-013 | Automatic opening of empty areas | 006, 049           |
| REQ-014 | Opening neighbours around a number (chord) | —                  |
| REQ-015 | Pressing an opened empty cell | 009, 050           |
| REQ-016 | A flagged cell cannot be opened | 009, 051           |
| REQ-017 | Placing a flag | 007, 052, 054      |
| REQ-018 | Removing a flag | 008, 054           |
| REQ-019 | Flag limit | 053                |
| REQ-020 | Flag on an opened cell | 054                |
| REQ-021 | MINES counter | 011                |
| REQ-022 | Remaining time display | 012, 025           |
| REQ-023 | Timer start | 061                |
| REQ-024 | Countdown | 012, 061           |
| REQ-025 | Timer stop on completion | 063                |
| REQ-026 | Pause availability | 013                |
| REQ-027 | Pausing the game | 013, 062           |
| REQ-028 | Resuming the game | 014, 064           |
| REQ-029 | Elapsed time | 068                |
| REQ-030 | Win condition | 016, 055           |
| REQ-031 | Loss by opening a mine | 015, 056           |
| REQ-032 | Loss by time-out | —                  |
| REQ-033 | Game completion | 057, 063           |
| REQ-034 | Single outcome | 058, 066           |
| REQ-035 | Result message | 015–017, 027       |
| REQ-036 | Time on the result screen | 017, 028           |
| REQ-037 | Result screen buttons | 004, 028           |
| REQ-038 | Face button states | 060                |
| REQ-039 | Statistics data | 018, 021, 033–035, 067 |
| REQ-040 | Recording a win | 018, 065           |
| REQ-041 | Recording a loss | 018, 065           |
| REQ-042 | Counted exactly once | 065                |
| REQ-043 | Unfinished games excluded | 019, 037, 059, 065 |
| REQ-044 | Opening the statistics screen | 020, 029           |
| REQ-045 | Statistics table | 020, 021, 029–031, 039 |
| REQ-046 | Reset confirmation request | 022, 032           |
| REQ-047 | Performing the reset | 022, 038           |
| REQ-048 | Persistence between launches | 036                |
| REQ-049 | First launch without data | —          |
| REQ-050 | Damaged statistics data | —          |
| REQ-051 | Partially invalid data | —         |
| REQ-052 | Unsupported data format version | —        |
| REQ-053 | Statistics write failure | —          |
| REQ-054 | Main menu | 023                |
| REQ-055 | Game screen | 010, 024, 025      |
| REQ-056 | Cell visuals | 010, 024, 026      |
| REQ-057 | Application window | 071                |
| REQ-058 | Ease of starting a game | 069, 070           |
| REQ-059 | Stability | 073b, 074          |
| REQ-060 | Response time | —              |
| REQ-061 | Logic independent of the UI | 072, 075           |
| REQ-062 | Replaceable time source | 077                |
| REQ-063 | Replaceable statistics storage | 077                |
| REQ-064 | Reproducible checks | 078                |
| REQ-065 | Extensible levels | 073a               |
| REQ-066 | Game event logging | —          |

### Removed and changed provisions of the previous edition

| Previous ID | Provision | Reason |
|------|-------------------|-----------------------------------|
| 076, 079, 080 | Coverage, mutation testing, static analysis | Project process requirements; moved to the BRD (BR-04, BR-05, BR-06). |
