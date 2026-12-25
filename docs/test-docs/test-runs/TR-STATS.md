# Test Runs: Statistics file in a real system

## TR-STATS-001

| Field            | Value                                                        |
|------------------|--------------------------------------------------------------|
| TR-STATS ID      | TR-STATS-001                                                 |
| Test case        | Verify first launch creates the file only on the first write |
| Execution Date   | 2026-12-25                                                   |
| Tester           | `NemcNk`                                                     |
| Requirements     | REQ-049 AC-1, AC-2                                           |
| Build            | 1.2.0                                                        |
| Environment      | Local                                                        |
| Operating system | macOS, 15.3                                                  |

**Preconditions**

* Application is installed on a physical computer
* Application is closed
* Folder `.minesweeper-qa-lab` in the user profile is removed

**Execution Results**

| Steps to reproduce                               | Expected Result                                              | Actual Result                                                                                     | Status |
|--------------------------------------------------|--------------------------------------------------------------|---------------------------------------------------------------------------------------------------|--------|
| Start the application and open «View Statistics» | All levels show 0, 0 and «—»                                 | All levels displayed 0, 0 and «—» as expected                                                     | Passed |
| Check the user profile folder                    | Before the game there is no statistics.json                  | The statistics.json file was not present in the user profile folder before starting a game        | Passed |
| Finish one game and check the folder again       | After the game `.minesweeper-qa-lab/statistics.json` exists  | The statistics.json file was successfully created in .minesweeper-qa-lab/ after finishing a game  | Passed |

***Overall Actual Result*** <br>
The application correctly displayed empty statistics when launched for the first time. The statistics.json file did not exist before playing a game and was successfully created after the game was completed. <br>
All expected results were achieved.

**Evidence**: [TR-STATS-001](/docs/test-docs/test-runs/evidence/TR-STATS/TR-STATS-001.gif)  <br>
**Defect ID**: N/A

## TR-STATS-002

| Field            | Value                                                    |
|------------------|----------------------------------------------------------|
| TR-STATS ID      | TR-STATS-002                                             |
| Test case        | Verify read-only data folder does not interrupt the game |
| Execution Date   | 2026-12-25                                               |
| Tester           | `NemcNk`                                                 |
| Requirements     | REQ-053 AC-1, AC-2                                       |
| Build            | 1.2.0                                                    |
| Environment      | Local                                                    |
| Operating system | macOS, 15.3                                              |

**Preconditions**

* Application is installed on a physical computer
* Application is closed
* Write access to the folder is removed (macOS: `chmod 500`; Windows: deny «Write» in the folder security settings)
* Application is started from a terminal


**Execution Results**

| Steps to reproduce                        | Expected Result                                                            | Actual Result                                                                                                      | Status |
|-------------------------------------------|----------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------|--------|
| Launch the application from the terminal  | The application starts successfully despite the read-only data folder.     | The application started successfully without errors or interruptions                                               | Passed |
| Lose one Easy game                        | The result screen is displayed as usual                                    | The Easy game ended normally, and the result screen was displayed correctly                                        | Passed |
| Check the terminal output                 | A save error is written to the log. The application does not crash         | The terminal output contained a save error caused by insufficient write permissions. No application crash occurred | Passed |
| Restore write access                      | Write permissions can be restored without affecting application stability  | Write access was successfully restored, and the application remained stable                                        | Passed |

***Overall Actual Result*** <br>
The application handled the read-only data folder correctly. After losing an Easy game, the result screen was displayed as expected. 
A save error was recorded in the terminal because the application could not write statistics to the folder. <br>
However, the application continued running without crashing or interrupting the gameplay flow. Write permissions were successfully restored afterward. <br>
All expected results were achieved.

**Evidence**: [TR-STATS-002](/docs/test-docs/test-runs/evidence/TR-STATS/TR-STATS-002.log)  <br>
**Defect ID**: N/A

## TR-STATS-003

| Field            | Value                                                |
|------------------|------------------------------------------------------|
| TR-STATS ID      | TR-STATS-003                                         |
| Test case        | Verify damaged file is kept and a new one is written |
| Execution Date   | 2026-12-25                                           |
| Tester           | `NemcNk`                                             |
| Requirements     | REQ-050 AC-1, AC-2, AC-3                             |
| Build            | 1.2.0                                                |
| Environment      | Local                                                |
| Operating system | macOS, 15.3                                          |

**Preconditions**

* Application is installed on a physical computer
* Application is closed
* `statistics.json` contains the text `abc`

**Execution Results**

| Steps to reproduce                               | Expected Result                                                       | Actual Result                                                                                                                  | Status |
|--------------------------------------------------|-----------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------|--------|
| Start the application and open «View Statistics» | All levels show zero statistics                                       | The application successfully started and displayed zero statistics for all levels despite the corrupted statistics.json file   | Passed |
| Check the data folder                            | The damaged content is kept in `statistics.json.corrupt.<timestamp>`  | The corrupted file was successfully renamed and preserved as `statistics.json.corrupt.<timestamp>`                             | Passed |
| Finish one game and check the folder again       | A new valid `statistics.json` is written                              | After finishing a game, a new valid `statistics.json` file was successfully created in the data folder                         | Passed |

***Overall Actual Result*** <br>
The application correctly handled the corrupted statistics.json file. Upon startup, it displayed zero statistics for all levels and preserved the corrupted file by renaming it to `statistics.json.corrupt.<timestamp>`. <br>
After completing a game, the application successfully created a new valid `statistics.json file`. <br>
The application recovered from corrupted statistics data without crashing or interrupting normal functionality. <br>
All expected results were achieved, and all test steps passed successfully.

**Evidence**: [TR-STATS-003](/docs/test-docs/test-runs/evidence/TR-STATS/TR-STATS-003.gif)  <br>
**Defect ID**: N/A

## TR-STATS-004

| Field            | Value                                             |
|------------------|---------------------------------------------------|
| TR-STATS ID      | TR-STATS-004                                      |
| Test case        | Verify valid levels survive a partly invalid file |
| Execution Date   | 2026-12-25                                        |
| Tester           | `NemcNk`                                          |
| Requirements     | REQ-048, REQ-051 AC-1, AC-2                       |
| Build            | 1.2.0                                             |
| Environment      | Local                                             |
| Operating system | macOS, 15.3                                       |

**Preconditions**

* Application is installed on a physical computer
* Application is closed.
* `statistics.json` contains valid statistics for Easy, Medium, Expert and God.
* The Hard level contains an invalid value, for example `"wins": "abc"`.

**Execution Results**

| Steps to reproduce                               | Expected Result                                                                                       | Actual Result                                                                                                                                                                                            | Status |
|--------------------------------------------------|-------------------------------------------------------------------------------------------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|--------|
| Start the application and open «View Statistics» | Easy, Medium, Expert and God display their original statistics. Hard displays zero statistics         | Easy, Medium, Expert and God displayed their original statistics correctly. Hard displayed zero statistics due to invalid data                                                                           | Passed |
| Close the application without playing            | The application closes normally without modifying the existing valid statistics                       | The application closed successfully without playing, and the existing statistics remained unchanged                                                                                                      | Passed |
| Start it again and open «View Statistics»        | Easy, Medium, Expert and God retain their original values. Hard continues to display zero statistics  | Easy, Medium, Expert and God retained their original statistics after restarting the application. Hard continued to display zero statistics,<br/> and the existing valid statistics remained unchanged   | Passed |

***Overall Actual Result*** <br>
The application behaved as expected. Easy, Medium, Expert and God statistics remained intact throughout the testing process. <br> 
Hard continued to display zero statistics due to invalid data. <br>
Closing and restarting the application did not modify or corrupt the existing valid statistics. <br>
All test cases passed.
The previously reported defect (BUG-003) has been fixed and successfully verified during regression testing.

**Evidence**: [TR-STATS-004](/docs/test-docs/test-runs/evidence/TR-STATS/TR-STATS-004.gif)  <br>
**Defect ID**: [BUG-003](/docs/issues/bugs/BUG-003.md) (Fixed 2026-12-25, `CI #145 Pull request #64`)

## TR-STATS-005

| Field            | Value                                                |
|------------------|------------------------------------------------------|
| TR-STATS ID      | TR-STATS-005                                         |
| Test case        | Verify unsupported format version is not overwritten |
| Execution Date   | 2026-12-25                                           |
| Tester           | `NemcNk`                                             |
| Requirements     | REQ-052 AC-1, AC-2                                   |
| Build            | 1.2.0                                                |
| Environment      | Local                                                |
| Operating system | macOS, 15.3                                          |

**Preconditions**

* Application is installed on a physical computer
* Application is closed.
* `statistics.json` contains `"version": 2` (an unsupported format version).
* A copy of the original statistics.json file is kept for comparison.

**Execution Results**

| Steps to reproduce                                               | Expected Result                                                       | Actual Result                                                                                         | Status |
|------------------------------------------------------------------|-----------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------|--------|
| Start the application and open «View Statistics»                 | The application starts without crashing and displays zero statistics  | The application started successfully without crashing and displayed zero statistics for all levels    | Passed |
| Finish one game and close the application                        | The game finishes normally, and the application closes without errors | The game was completed successfully, and the application closed normally                              | Passed |
| Compare the contents of `statistics.json` with the original copy | The content of `statistics.json` remains unchanged                    | The contents of `statistics.json` matched the original copy. No changes or overwriting were detected  | Passed |

***Overall Actual Result*** <br>
The application correctly handled the unsupported statistics file format version. It started without crashing and displayed zero statistics for all levels. <br>
After completing a game and closing the application, the contents of statistics.json remained unchanged and matched the original backup. <br>
All test steps passed successfully.

**Evidence**: [TR-STATS-005](/docs/test-docs/test-runs/evidence/TR-STATS/TR-STATS-005.gif)  <br>
**Defect ID**: N/A

## TR-STATS-006

| Field            | Value                                               |
|------------------|-----------------------------------------------------|
| TR-STATS ID      | TR-STATS-006                                        |
| Test case        | Verify statistics work without a network connection |
| Execution Date   | 2026-12-25                                          |
| Tester           | `NemcNk`                                            |
| Requirements     | REQ-048 AC-3                                        |
| Build            | 1.2.0                                               |
| Environment      | Local                                               |
| Operating system | macOS, 15.3                                         |

**Preconditions**

* Application is installed on a physical computer
* Application is closed
* All network connections of the computer are switched off

**Execution Results**

| Steps to reproduce                                               | Expected Result                              | Actual Result                                                                                          | Status |
|------------------------------------------------------------------|----------------------------------------------|--------------------------------------------------------------------------------------------------------|--------|
| Start the application and open «View Statistics»                 | All levels show 0, 0 and «—»                 | The application started successfully without an internet connection. All levels displayed 0, 0 and «—» | Passed |
| Finish one Easy game                                             | The Easy game ended                          | The Easy game was completed successfully, and the result screen was displayed                          | Passed |
| Close the application, start it again and open «View Statistics» | The finished game is shown after the restart | After restarting the application, the completed Easy game was correctly reflected in the statistics    | Passed |
| Press «Reset Statistics» and confirm                             | After the reset all levels show 0, 0 and «—» | The statistics were successfully reset. All levels displayed 0, 0 and «—»                              | Passed |

***Overall Actual Result*** <br>
The application correctly handled statistics storage and reset operations without an internet connection on a physical macOS computer. <br>
Initially, all levels displayed zero statistics. After completing an Easy game, the result was successfully saved and remained available after restarting the application. <br>
The «Reset Statistics» function also worked correctly, clearing all statistics and restoring the initial values. <br>
All expected results were achieved. Statistics were saved, preserved after application restart, and successfully reset without requiring an internet connection. <br>
All test steps passed successfully.

**Evidence**: N/A <br>
**Defect ID**: N/A