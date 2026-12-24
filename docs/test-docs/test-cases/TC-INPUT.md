# Test Cases: Real mouse input

Area of manual checks: MC-03 (Test Strategy, section 6.2). Results are recorded in `../test-runs/`.

## TC-INPUT-001

| Field       | Value                                               |
|-------------|-----------------------------------------------------|
| ID          | TC-INPUT-001                                        |
| Priority    | High                                                |
| Type        | Manual, Functional                                  |
| Requirement | REQ-017, REQ-018, REQ-021                           |
| Description | Flag placing and removing with the secondary button |

**Preconditions**

New Easy game is started.

**Steps to reproduce**

1. Right-click a closed cell.
2. Right-click the same cell again.
3. Repeat with the alternative secondary click of the system (trackpad, Ctrl-click).

**Expected result**

- The first click places a flag and MINES decreases by 1.
- The second click removes it and MINES increases by 1.
- TIME does not start before the first opened cell.

## TC-INPUT-002

| Field       | Value                   |
|-------------|-------------------------|
| ID          | TC-INPUT-002            |
| Priority    | Medium                  |
| Type        | Manual, Functional      |
| Requirement | REQ-014 AC-1, AC-3      |
| Description | Сhord with a real mouse |

**Preconditions**

Easy game is started and the first cell is opened; the game is active

**Steps to reproduce**

1. Find an opened «1» with an obvious neighbouring mine.
2. Left-click the number with no flags around it.
3. Flag the mine and left-click the number again.

**Expected result**

- Without the flag the board does not change.
- With the correct flag all other closed neighbours open.

## TC-INPUT-003

| Field       | Value                                         |
|-------------|-----------------------------------------------|
| ID          | TC-INPUT-003                                  |
| Priority    | Medium                                        |
| Type        | Manual, Negative                              |
| Requirement | REQ-011, REQ-019, REQ-033                     |
| Description | Rapid and double clicks do not break the game |

**Preconditions**

Easy game is started and the first cell is opened; the game is active

**Steps to reproduce**

1. Double-click several closed cells quickly.
2. Right-click one closed cell many times very quickly.
3. Lose the game and keep clicking on the board.

**Expected result**

- No errors or freezes.
- MINES matches the number of flags on the board.
- After the loss the board does not change.
