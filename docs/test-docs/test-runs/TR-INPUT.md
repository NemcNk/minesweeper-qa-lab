# Test Runs: Real mouse input

## TR-INPUT-001

| Field            | Value                                                          |
|------------------|----------------------------------------------------------------|
| TR-INPUT ID      | TR-INPUT-001                                                   |
| Test case        | Verify the flag placing and removing with the secondary button |
| Execution Date   | 2026-12-23                                                     |
| Tester           | `NemcNk`                                                       |
| Requirements     | REQ-017, REQ-018, REQ-021                                      |
| Build            | 2.0                                                            |
| Environment      | Local                                                          |
| Operating system | macOS, 15.3                                                    |

**Execution Results**

| Steps to reproduce                                                                | Expected Result                                                                               | Actual Result                                                 | Status |
|-----------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------|---------------------------------------------------------------|--------|
| Right-click a closed cell                                                         | The first click places a flag and MINES decreases by 1                                        | The first click places a flag successfully                    | Passed |
| Right-click the same cell again                                                   | The second click removes it and MINES increases by 1                                          | The first click removes a flag successfully                   | Passed |
| Right-click a closed cell + Right-click the same cell again                       | Time does not start before the first opened cell                                              | As expected, time does not start before the first opened cell | Passed |
| Repeat with the alternative secondary click of the system (trackpad, Ctrl-click)  | The alternative secondary click (trackpad, Ctrl-click) places a flag and MINES decreases by 1 | The flag is successfully placed and MINES decreases by 1      | Passed |

***Overall Actual Result*** <br>
The alternative secondary click method (trackpad, Ctrl-click) now works as expected. The flag is successfully placed, and the MINES counter decreases by 1. The previously reported defect (BUG-002) has been fixed and successfully verified during regression testing.

**Evidence**: To see it, please check BUG-002 <br>
**Defect ID**: [BUG-002](/docs/issues/bugs/BUG-002.md) (Fixed 2026-12-23, `CI #138 Pull request #61`)

## TR-INPUT-002

| Field            | Value                                         |
|------------------|-----------------------------------------------|
| TR-INPUT ID      | TR-INPUT-002                                  |
| Test case        | Verify chord functionality using a real mouse |
| Execution Date   | 2026-12-23                                    |
| Tester           | `NemcNk`                                      |
| Requirements     | REQ-014 AC-1, AC-3                            |
| Build            | 2.0                                           |
| Environment      | Local                                         |
| Operating system | macOS, 15.3                                   |

**Preconditions**

* Easy game is started and the first cell is opened
* The game is active

**Execution Results**

| Steps to reproduce                                                               | Expected Result                                                                                          | Actual Result                                                                            | Status |
|----------------------------------------------------------------------------------|----------------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------|--------|
| Find an opened «1» with an obvious neighbouring mine                             | An opened «1» with an obvious neighbouring mine can be identified                                        | An opened «1» with an obvious neighbouring mine is successfully identified               | Passed |
| Left-click the number with no flags around it                                    | The board does not change because there are no flags around the opened number                            | The board remains unchanged. No neighbouring cells are opened                            | Passed |
| Flag the mine and left-click the number again                                    | All other closed neighbouring cells open when the number of adjacent flags matches the number displayed  | All other closed neighbouring cells open successfully after the correct mine is flagged  | Passed |

***Overall Actual Result*** <br>
The chord functionality works as expected when using a real mouse. Left-clicking an opened number without the required flags does not change the board. After placing the correct flag, left-clicking the number opens all remaining closed neighbouring cells. 

**Evidence**: [TR-INPUT-002](/docs/test-docs/test-runs/evidence/TR-INPUT/TR-INPUT-002.gif)  <br>
**Defect ID**: N/A

## TR-INPUT-003

| Field            | Value                                                     |
|------------------|-----------------------------------------------------------|
| TR-INPUT ID      | TR-INPUT-003                                              |
| Test case        | Verify that rapid and double clicks do not break the game |
| Execution Date   | 2026-12-23                                                |
| Tester           | `NemcNk`                                                  |
| Requirements     | REQ-011, REQ-019, REQ-033                                 |
| Build            | 2.0                                                       |
| Environment      | Local                                                     |
| Operating system | macOS, 15.3                                               |

**Preconditions**

* Easy game is started and the first cell is opened
* The game is active

**Execution Results**

| Steps to reproduce                                  | Expected Result                                                            | Actual Result                                                                       | Status |
|-----------------------------------------------------|----------------------------------------------------------------------------|-------------------------------------------------------------------------------------|--------|
| Double-click several closed cells quickly           | No errors or freezes occur. The game handles rapid double clicks correctly | The game handles rapid double clicks correctly. No errors or freezes occur          | Passed |
| Right-click one closed cell many times very quickly | Mines matches the number of flags on the board. No errors or freezes occur | Mines matches the number of flags on the board. No errors or freezes occur          | Passed |
| Lose the game and keep clicking on the board        | After the loss, the board does not change                                  | The board remains unchanged after the loss. Further clicks do not affect the board  | Passed |

***Overall Actual Result*** <br>
The game handles rapid and double mouse clicks correctly. No errors or freezes occur during rapid interactions. The MINES counter remains consistent with the number of flags placed on the board. After losing the game, further mouse clicks do not change the board.

**Evidence**: [TR-INPUT-003](/docs/test-docs/test-runs/evidence/TR-INPUT/TR-INPUT-003.gif)  <br>
**Defect ID**: N/A