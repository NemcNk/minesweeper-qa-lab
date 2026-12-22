# Test Cases: Appearance, layout and usability

Area of manual checks: MC-02, MC-05 (Test Strategy, section 6.2). Results are recorded in `../test-runs/`.

## TC-UI-001

| Field | Value                                                |
|---|------------------------------------------------------|
| ID | TC-UI-001                                            |
| Priority | Medium                                               |
| Type | Manual, UI, Compatibility                                    |
| Requirement | REQ-057 AC-2                                              |
| Description | The largest board fits the screen at 100%, 125% and 150% scaling |

**Preconditions**

Physical computer; screen resolution is written down

**Steps to reproduce**

1. Set display scaling to 100% and start the application.
2. Start a God game.
3. Check the board, counters and buttons.
4. Repeat at 125% and 150% (restart the application after each change).

**Expected result**

- At each scaling all 24×24 cells, counters and buttons are fully visible.

## TC-UI-002

| Field | Value                                                          |
|---|----------------------------------------------------------------|
| ID | TC-UI-002                                                      |
| Priority | Medium                                                         |
| Type | Manual, UI                                  |
| Requirement | REQ-057 AC-2                                                   |
| Description | The window cannot be resized by the user |

**Preconditions**

Application is started

**Steps to reproduce**

1. Drag each border and corner of the window in the main menu.
2. Repeat on the game screen and the statistics screen.
3. Try to maximize the window.

**Expected result**

- The window size cannot be changed by dragging or maximizing.

## TC-UI-003

| Field | Value                                    |
|---|------------------------------------------|
| ID | TC-UI-003                                |
| Priority | High                                     |
| Type | Manual, Visual                           |
| Requirement | REQ-056 AC-1, AC-2, AC-3                             |
| Description | Cell kinds and numbers are easy to tell apart |

**Preconditions**

Easy game is started and the first cell is opened; the game is active

**Steps to reproduce**

1. Compare closed, opened empty, numbered and flagged cells.
2. Place one correct-looking and one random flag, then lose the game.
3. Compare revealed mine, exploded mine and wrong flag.

**Expected result**

- Any two cell kinds look different.
- The numbers shown on the board differ from each other; seen numbers are listed in the test run.
- Before the game ends no mine is visible.

## TC-UI-004

| Field | Value                                         |
|---|-----------------------------------------------|
| ID | TC-UI-004                                     |
| Priority | Medium                                        |
| Type | Manual, Usability                                |
| Requirement | REQ-058 AC-1                      |
| Description | A new player starts a game in two actions |

**Preconditions**

3–5 people who have not seen the application

**Steps to reproduce**

1. Ask each person to start a Medium game.
2. Count the clicks and note hesitations, without giving hints.

**Expected result**

- Each person starts the game with two clicks: level and «Play Game».
- Hesitations and comments are written into the test run.

## TC-UI-005

| Field | Value                                     |
|---|-------------------------------------------|
| ID | TC-UI-005                                 |
| Priority | High                                      |
| Type | Manual, UI                                |
| Requirement | REQ-054 AC-2                              |
| Description | The selected level is visually distinct |

**Preconditions**

The application is on the main menu 

**Steps to reproduce**

1. Select each level in turn.
2. Look at the selected button and the other four at the normal viewing distance.

**Expected result**

- The selected level is recognised at once for every level.
- Only one level looks selected.
