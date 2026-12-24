# Test Cases: Release check and reliability

Area of manual checks: MC-01, MC-07 (Test Strategy, section 6.2). Results are recorded in `../test-runs/`.

## TC-REL-001

| Field       | Value                                              |
|-------------|----------------------------------------------------|
| ID          | TC-REL-001                                         |
| Priority    | High                                               |
| Type        | Manual, Smoke                                      |
| Requirement | REQ-054 AC-3, REQ-003                              |
| Description | Built application starts and a game can be started |

**Preconditions**

Physical computer; the built application (not an IDE run)

**Steps to reproduce**

1. Start the built application.
2. Select Easy.
3. Press «Play Game».
4. Open any cell.

**Expected result**

- The main menu opens without errors.
- The board opens with all cells closed.
- After the first click the cell opens and TIME starts to decrease.

## TC-REL-002

| Field       | Value                                                        |
|-------------|--------------------------------------------------------------|
| ID          | TC-REL-002                                                   |
| Priority    | High                                                         |
| Type        | Manual, Emd-to-end                                           |
| Requirement | REQ-035, REQ-036, REQ-048 AC-1                               |
| Description | Win screen and statistics after a restart of the application |

**Preconditions**

Application is started; current values of Easy statistics are written down

**Steps to reproduce**

1. Play Easy until all safe cells are opened.
2. Note TIME at the moment of the win and wait for the result screen.
3. Press «Main Menu», open «View Statistics» and note the values.
4. Close the application, start it again and open «View Statistics».

**Expected result**

- The result screen shows «YOU WON!», «Congratulations!» and «Your time» equal to 10:00 minus the noted TIME.
- Easy Wins is increased by exactly 1.
- After the restart all values are the same as before closing.

## TC-REL-003

| Field       | Value                                     |
|-------------|-------------------------------------------|
| ID          | TC-REL-003                                |
| Priority    | High                                      |
| Type        | Manual, Functional                        |
| Requirement | REQ-031, REQ-035, REQ-037, REQ-005        |
| Description | Loss by a mine and the «Try Again» button |

**Preconditions**

Easy game is started and the first cell is opened; the game is active

**Steps to reproduce**

1. Open cells until a mine is opened.
2. Wait for the result screen.
3. Press «Try Again».

**Expected result**

- The result screen shows «GAME OVER» and «You hit a mine!» about 1 s after the loss.
- A new Easy game starts: all cells closed, TIME 10:00, «Pause» disabled.

## TC-REL-004

| Field       | Value                                             |
|-------------|---------------------------------------------------|
| ID          | TC-REL-004                                        |
| Priority    | High                                              |
| Type        | Manual, Stability                                 |
| Requirement | REQ-059 AC-1                                      |
| Description | Long session with repeated restarts on all levels |

**Preconditions**

Application is started from a terminal so that log output is visible

**Steps to reproduce**

1. On each of the five levels: start a game, pause and resume it, restart it, lose it.
2. Win at least one Easy game.
3. Reset the statistics.
4. Continue restarting and switching levels for 15 minutes in total.

**Expected result**

- The application does not crash or freeze.
- No unhandled exceptions appear in the terminal.
- Time-out is not covered here: it is checked by automated tests with a controllable time source.

## TC-REL-005

| Field       | Value                                                 |
|-------------|-------------------------------------------------------|
| ID          | TC-REL-005                                            |
| Priority    | Medium                                                |
| Type        | Manual, Performance                                   |
| Requirement | REQ-060 AC-1                                          |
| Description | Response time of the largest opening on the God level |

**Preconditions**

Physical computer; screen recording tool is available

**Steps to reproduce**

1. Start screen recording.
2. Start a God game and open a cell that opens a large empty area.
3. Repeat 5 times with restarts.
4. Measure the time between the click and the updated board in the recording.

**Expected result**

- Each measured time is 1 s or less.
- The measured values are written into the test run.

## TC-REL-006

| Field       | Value                                                 |
|-------------|-------------------------------------------------------|
| ID          | TC-REL-006                                            |
| Priority    | Low                                                   |
| Type        | Manual, Maintainability                               |
| Requirement | REQ-065 AC-1                                          |
| Description | A new level appears in the menu and in the statistics |

**Preconditions**

A temporary local branch of the project; JDK and Maven are installed

**Steps to reproduce**

1. Add one value to `Difficulty` with a board size, a number of mines and a time limit.
2. Build and start the application.
3. Select the new level, win or lose one game.
4. Open «View Statistics».
5. Delete the temporary branch.

**Expected result**

- The level is in the main menu.
- The game starts and ends without errors.
- The statistics table has a row for the level with the result.
- No other code had to be changed; if it had, the files are written into the test run.
