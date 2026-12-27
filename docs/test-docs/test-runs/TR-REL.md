# Test Runs: Release check and reliability

## TR-REL-001

| Field            | Value                                                         |
|------------------|---------------------------------------------------------------|
| TR-REL ID        | TR-REL-001                                                    |
| Test case        | Verify the built application starts and a game can be started |
| Execution Date   | 2026-12-25                                                    |
| Tester           | `NemcNk`                                                      |
| Requirements     | REQ-003, REQ-054 AC-3                                         |
| Build            | 1.2.0                                                         |
| Environment      | Local                                                         |
| Operating system | macOS, 15.3                                                   |

**Preconditions**

* Application is installed on a physical computer
* The built application (not an IDE run)

**Execution Results**

| Steps to reproduce          | Expected Result                                                  | Actual Result                                                                | Status |
|-----------------------------|------------------------------------------------------------------|------------------------------------------------------------------------------|--------|
| Start the built application | The main menu opens without errors                               | The main menu opens successfully                                             | Passed |
| Select Easy                 | The difficulty selection works without errors                    | The Easy difficulty is selected successfully                                 | Passed |
| Press «Play Game»           | The board opens with all cells closed                            | The game board opens successfully with all cells closed                      | Passed |
| Open any cell               | After the first click the cell opens and time starts to decrease | The first click the cell opened without errors and time started successfully | Passed |

***Overall Actual Result*** <br>
The application launches successfully, and the main menu, difficulty selection, and game board navigation work as expected.

**Evidence**: [TR-REL-001](/docs/test-docs/test-runs/evidence/TR-REL/TR-REL-001.gif) <br>
**Defect ID**: N/A

## TR-REL-002

| Field            | Value                                                               |
|------------------|---------------------------------------------------------------------|
| TR-REL ID        | TR-REL-002                                                          |
| Test case        | Verify win screen and statistics after a restart of the application |
| Execution Date   | 2026-12-24                                                          |
| Tester           | `NemcNk`                                                            |
| Requirements     | REQ-035, REQ-036, REQ-048 AC-1                                      |
| Build            | 1.2.0                                                               |
| Environment      | Local                                                               |
| Operating system | macOS, 15.3                                                         |

**Preconditions**

* Application is installed on a physical computer
* Application is started
* Current values of Easy statistics are written down

**Execution Results**

| Steps to reproduce                                                | Expected Result                                                                                            | Actual Result                                                                                                                                                                       | Status |
|-------------------------------------------------------------------|------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|--------|
| Play Easy until all safe cells are opened                         | The game with easy difficulty is going without errors                                                      | The game is completed successfully on Easy difficulty. All safe cells are opened, and no errors occur during gameplay                                                               | Passed |
| Note TIME at the moment of the win and wait for the result screen | The result screen shows «YOU WON!», «Congratulations!» and «Your time» equal to 10:00 minus the noted TIME | The result screen is displayed successfully with «YOU WON!» and «Congratulations!». The «Your time» value correctly reflects the elapsed game time (10:00 minus the remaining TIME) | Passed |
| Press «Main Menu», open «View Statistics» and note the values     | Easy Wins is increased by exactly 1                                                                        | The statistics screen opens successfully, and the Easy Wins counter increases by exactly 1 after winning the game                                                                   | Passed |
| Close the application, start it again and open «View Statistics»  | After the restart all values are the same as before closing                                                | After restarting the application, the statistics are successfully restored. All values remain unchanged compared to those recorded before closing the application                   | Passed |

***Overall Actual Result*** <br>
The game operates successfully on Easy difficulty. The player can complete the game without errors, and the victory screen displays the correct win message and elapsed time. <br>
The Easy Wins statistic is incremented by exactly 1 after a successful game. All statistics are saved correctly and remain unchanged after closing and restarting the application. <br>
All tested functionalities behave as expected.

**Evidence**: [TR-REL-002](/docs/test-docs/test-runs/evidence/TR-REL/TR-REL-002.gif) <br>
**Defect ID**: N/A

## TR-REL-003

| Field            | Value                                            |
|------------------|--------------------------------------------------|
| TR-REL ID        | TR-REL-003                                       |
| Test case        | Verify loss by a mine and the «Try Again» button |
| Execution Date   | 2026-12-24                                       |
| Tester           | `NemcNk`                                         |
| Requirements     | REQ-005, REQ-031, REQ-035, REQ-037               |
| Build            | 1.2.0                                            |
| Environment      | Local                                            |
| Operating system | macOS, 15.3                                      |

**Preconditions**

* Application is installed on a physical computer
* Easy game is started and the first cell is opened
* The game is active

**Execution Results**

| Steps to reproduce                | Expected Result                                                                    | Actual Result                                                                                                                      | Status |
|-----------------------------------|------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------|--------|
| Open cells until a mine is opened | Player finds a mine; after that game stops                                         | The mine is successfully revealed, and the game stops immediately. No further moves can be made after the loss                     | Passed |
| Wait for the result screen        | The result screen shows «GAME OVER» and «You hit a mine!» about 1 s after the loss | The result screen appears approximately 1 second after the loss and displays «GAME OVER» and «You hit a mine!» correctly           | Passed |
| Press «Try Again»                 | A new Easy game starts: all cells closed, TIME 10:00, «Pause» disabled             | A new Easy game starts successfully. All cells are closed, the TIME counter is reset to 10:00, and the «Pause» button is disabled  | Passed |

***Overall Actual Result*** <br>
The mine detection and loss functionality works as expected. <br>
When the player opens a cell containing a mine, the game stops, and the result screen appears approximately 1 second later with the correct loss messages. <br>
Pressing «Try Again» successfully starts a new Easy game with all cells closed, the timer reset to 10:00, and the «Pause» button disabled. <br>
All tested functionalities work without errors.

**Evidence**: [TR-REL-003](/docs/test-docs/test-runs/evidence/TR-REL/TR-REL-003.gif) <br>
**Defect ID**: N/A

## TR-REL-004

| Field            | Value                                                    |
|------------------|----------------------------------------------------------|
| TR-REL ID        | TR-REL-004                                               |
| Test case        | Verify long session with repeated restarts on all levels |
| Execution Date   | 2026-12-24                                               |
| Tester           | `NemcNk`                                                 |
| Requirements     | REQ-059 AC-1                                             |
| Build            | 1.2.0                                                    |
| Environment      | Local                                                    |
| Operating system | macOS, 15.3                                              |

**Preconditions**

* Application is started from a terminal so that log output is visible

**Execution Results**

| Steps to reproduce                                                                 | Expected Result                                                              | Actual Result                                                                                                                                                                        | Status |
|------------------------------------------------------------------------------------|------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|--------|
| On each of the five levels: start a game, pause and resume it, restart it, lose it | The application does not crash or freeze                                     | All five difficulty levels are tested successfully. Starting, pausing, resuming, restarting, and losing games work without application crashes or freezes                            | Passed |
| Win at least one Easy game                                                         | Player wins the game with easy difficulty; after that the game stops         | An Easy game is completed successfully. The victory screen is displayed, and the game stops as expected                                                                              | Passed |
| Reset the statistics                                                               | The statistics are being cleaned without any issues                          | The statistics are reset successfully. All previously recorded game results are cleared without errors                                                                               | Passed |
| Continue restarting and switching levels for 15 minutes in total                   | Once all games are complete, no unmanaged exceptions appear in the terminal  | The application runs continuously during the 15-minute test. Repeated game restarts and difficulty switching do not cause crashes, freezes, or unmanaged exceptions in the terminal  | Passed |

***Overall Actual Result*** <br>
The application demonstrates stable performance across all five difficulty levels. <br>
Starting, pausing, resuming, restarting, and losing games work correctly without crashes or freezes. Winning an Easy game and resetting statistics also function as expected. <br>
During the 15-minute stability test, repeated game restarts and difficulty switching do not cause any application failures or unmanaged exceptions in the terminal. <br>
All tested functionalities operate successfully, and no critical stability issues are observed.

**Evidence**: 
* [TR-REL-004_1](/docs/test-docs/test-runs/evidence/TR-REL/TR-REL-004_1.jpeg)
* [TR-REL-004_2](/docs/test-docs/test-runs/evidence/TR-REL/TR-REL-004_2.png) <br>

**Defect ID**: N/A

## TR-REL-005

| Field            | Value                                                         |
|------------------|---------------------------------------------------------------|
| TR-REL ID        | TR-REL-005                                                    |
| Test case        | Verify response time of the largest opening on the God level  |
| Execution Date   | 2026-12-24                                                    |
| Tester           | `NemcNk`                                                      |
| Requirements     | REQ-060 AC-1                                                  |
| Build            | 1.2.0                                                         |
| Environment      | Local                                                         |
| Operating system | macOS, 15.3                                                   |

**Preconditions**

* Application is installed and launched on a physical computer
* Screen recording tool is available

**Execution Results**

| Steps to reproduce                                                         | Expected Result                                                            | Actual Result                                                                                                                               | Status |
|----------------------------------------------------------------------------|----------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------|--------|
| Start screen recording                                                     | Screen recording started                                                   | Screen recording starts successfully, and the gameplay is captured without interruptions                                                    | Passed |
| Start a God game and open a cell that opens a large empty area             | The God game started, and the cell that opens a large empty area is opened | A new God game starts successfully. The selected cell opens a large empty area, and the board updates correctly                             | Passed |
| Repeat 5 times with restarts                                               | Restart function works without interruptions and issues                    | The test is repeated five times. The restart function works correctly on each attempt without interruptions, errors, or unexpected behavior | Passed |
| Measure the time between the click and the updated board in the recording  | The board updates immediately after the click, without noticeable delay    | The screen recording allows the time between the click and the board update to be measured. The board updates ≤ 1s after the click          | Passed |

***Overall Actual Result*** <br>
The God game starts and operates successfully. Opening a cell that reveals a large empty area works correctly, and the game board updates without noticeable delays. <br>
The restart function works consistently across all five test iterations without interruptions or errors. <br>
Screen recording successfully captures the gameplay and allows the response time between a player's click and the updated board to be evaluated. <br>
All tested functionalities operate as expected

**Evidence**: [TR-REL-005](/docs/test-docs/test-runs/evidence/TR-REL/TR-REL-005.gif) <br>
**Defect ID**: N/A

## TR-REL-006

| Field            | Value                                                        |
|------------------|--------------------------------------------------------------|
| TR-REL ID        | TR-REL-006                                                   |
| Test case        | Verify a new level appears in the menu and in the statistics |
| Execution Date   | 2026-12-24                                                   |
| Tester           | `NemcNk`                                                     |
| Requirements     | REQ-065 AC-1                                                 |
| Build            | 1.2.0                                                        |
| Environment      | Local                                                        |
| Operating system | macOS, 15.3                                                  |

**Preconditions**

* A temporary local branch of the project 
* JDK and Maven are installed

**Execution Results**

| Steps to reproduce                                                                  | Expected Result                                                               | Actual Result                                                                                                                                                                       | Status |
|-------------------------------------------------------------------------------------|-------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|--------|
| Add one value to `Difficulty` with a board size, a number of mines and a time limit | The new difficulty level appears in the main menu                             | A new difficulty level is successfully added to the Difficulty configuration with the specified board size, number of mines, and time limit. The new level appears in the main menu | Passed |
| Build and start the application                                                     | The application built and started without errors                              | The application builds successfully and starts without errors                                                                                                                       | Passed |
| Select the new level, win or lose one game                                          | The player can choose a new level and play the game session                   | The newly added difficulty level can be selected successfully. A game session starts, and both winning and losing scenarios work correctly                                          | Passed |
| Open «View Statistics»                                                              | The player can see the results of the new game session in the statistics menu | The statistics menu displays the results of the completed game session under the newly added difficulty level                                                                       | Passed |
| Delete the temporary branch                                                         | The temporary branch deleted                                                  | The temporary branch is successfully deleted after the tests are completed                                                                                                          | Passed |

***Overall Actual Result*** <br>
The process of adding and testing a new difficulty level works successfully. <br>
The new level is correctly configured with the specified board size, number of mines, and time limit, and appears in the main menu. <br>
The application builds and starts without errors, allowing the player to select the new level and complete a game session. <br>
The results are correctly displayed in the statistics menu. After testing is completed, the temporary branch is successfully deleted. <br>
All tested functionalities work as expected

**Evidence**: [TR-REL-006](/docs/test-docs/test-runs/evidence/TR-REL/TR-REL-006.gif) <br>
**Defect ID**: N/A