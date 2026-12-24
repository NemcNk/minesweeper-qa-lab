# Test Cases: Statistics file in a real system

Area of manual checks: MC-06 (Test Strategy, section 6.2). Results are recorded in `../test-runs/`.

**Before the run:** copy the folder `.minesweeper-qa-lab` from the user profile to a safe place and restore it later.

## TC-STATS-001

| Field       | Value                                                 |
|-------------|-------------------------------------------------------|
| ID          | TC-STATS-001                                          |
| Priority    | Medium                                                |
| Type        | Manual, Functional                                    |
| Requirement | REQ-049 AC-1, AC-2                                    |
| Description | First launch creates the file only on the first write |

**Preconditions**

Folder `.minesweeper-qa-lab` in the user profile is removed

**Steps to reproduce**

1. Start the application and open «View Statistics».
2. Check the user profile folder.
3. Finish one game and check the folder again.

**Expected result**

- All levels show 0, 0 and «—».
- Before the game there is no statistics.json.
- After the game `.minesweeper-qa-lab/statistics.json` exists.

## TC-STATS-002

| Field       | Value                                             |
|-------------|---------------------------------------------------|
| ID          | TC-STATS-002                                      |
| Priority    | Medium                                            |
| Type        | Manual, Negative                                  |
| Requirement | REQ-053 AC-1, AC-2                                |
| Description | Read-only data folder does not interrupt the game |

**Preconditions**

* Write access to the folder is removed (macOS: `chmod 500`; 
* Windows: deny «Write» in the folder security settings; 
* Application is started from a terminal

**Steps to reproduce**

1. Start the application.
2. Lose one Easy game.
3. Check the terminal output.
4. Restore write access.

**Expected result**

- The result screen is shown as usual.
- A save error is written to the log.
- The application does not crash.

## TC-STATS-003

| Field       | Value                                         |
|-------------|-----------------------------------------------|
| ID          | TC-STATS-003                                  |
| Priority    | Medium                                        |
| Type        | Manual, Negative                              |
| Requirement | REQ-050 AC-1, AC-2, AC-3                      |
| Description | Damaged file is kept and a new one is written |

**Preconditions**

Application is closed; statistics.json contains the text `abc`

**Steps to reproduce**

1. Start the application and open «View Statistics».
2. Check the data folder.
3. Finish one game and check the folder again.

**Expected result**

- All levels show zero statistics.
- The damaged content is kept in `statistics.json.corrupt.<timestamp>`.
- A new valid statistics.json is written.

## TC-STATS-004

| Field       | Value                                      |
|-------------|--------------------------------------------|
| ID          | TC-STATS-004                               |
| Priority    | Low                                        |
| Type        | Manual, Negative                           |
| Requirement | REQ-051 AC-1, AC-2, REQ-048                |
| Description | Valid levels survive a partly invalid file |

**Preconditions**

* Application is closed.
* `statistics.json` contains valid statistics for Easy, Medium, Expert and God.
* The Hard level contains an invalid value, for example `"wins": "abc"`.

**Steps to reproduce**

1. Start the application and open «View Statistics».
2. Close the application without playing.
3. Start it again and open «View Statistics».

**Expected result**

* Easy, Medium, Expert and God display their original statistics unchanged after first and second application runs.
* Hard displays zero statistics because its data is invalid.
* The application starts and operates normally without crashing.

## TC-STATS-005

| Field       | Value                                         |
|-------------|-----------------------------------------------|
| ID          | TC-STATS-005                                  |
| Priority    | Low                                           |
| Type        | Manual, Negative                              |
| Requirement | REQ-052 AC-1, AC-2                            |
| Description | Unsupported format version is not overwritten |

**Preconditions**

* Application is closed.
* `statistics.json` contains `"version": 2` (an unsupported format version).
* A copy of the original statistics.json file is kept for comparison.

**Steps to reproduce**

1. Start the application and open «View Statistics».
2. Finish one game and close the application.
3. Compare the contents of `statistics.json` with the original copy.

**Expected result**

* The application starts without crashing and displays zero statistics. 
* The game finishes normally. 
* The content of `statistics.json` remains unchanged after the game ends and the application is closed.

## TC-STATS-006

| Field       | Value                                        |
|-------------|----------------------------------------------|
| ID          | TC-STATS-006                                 |
| Priority    | High                                         |
| Type        | Manual, Functional                           |
| Requirement | REQ-048 AC-3                                 |
| Description | Statistics work without a network connection |

**Preconditions**

All network connections of the computer are switched off

**Steps to reproduce**

1. Start the application and open «View Statistics».
2. Finish one Easy game.
3. Close the application, start it again and open «View Statistics».
4. Press «Reset Statistics» and confirm.

**Expected result**

- No network error or delay appears.
- The finished game is shown after the restart.
- After the reset all levels show 0, 0 and «—».
