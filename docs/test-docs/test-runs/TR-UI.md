# Test Runs: Appearance, layout and usability

## TR-UI-001

| Field            | Value                                                                                                                                  |
|------------------|----------------------------------------------------------------------------------------------------------------------------------------|
| TR-UI ID         | TR-UI-001                                                                                                                              |
| Test case        | Verify that all board cells, counters and buttons are<br/> fully visible on all five game levels at supported display scaling settings |
| Execution Date   | 2026-12-25                                                                                                                             |
| Tester           | `NemcNk`                                                                                                                               |
| Requirements     | REQ-057 AC-2                                                                                                                           |
| Build            | 1.2.0                                                                                                                                  |
| Environment      | Local                                                                                                                                  |
| Operating system | macOS, 15.3                                                                                                                            |

**Preconditions**

* Application is installed on a physical computer
* Screen resolution is recorded
* Display scaling can be changed
* All five game levels are available
* Application is running with default window settings

**Test Data**

* Display modes: macOS (default, one step towards «Larger Text», «Larger Text»), Windows (100%, 125%, 150%)
* Game levels: Easy, Medium, Hard, Expert, God

**Execution Results**

| Steps to reproduce                                                                   | Expected Result                                                                                     | Actual Result                                                                                         | Status |
|--------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------|--------|
| Set the first display mode and write down the resolution                             | The application launches with the selected display mode and the corresponding resolution is applied | The application launched successfully with the selected display mode and resolution                   | Passed |
| Restart the application                                                              | The application restarts successfully and retains the selected display mode                         | The application restarted successfully, and the display settings were retained                        | Passed |
| Check that all elements of the main menu and the statistics screen are fully visible | All UI elements are fully visible, correctly positioned and do not overlap or get cut off           | All elements of the main menu and statistics screen were fully visible and correctly positioned       | Passed |
| Start a game on each level and check the cells, counters and buttons                 | All game elements are fully visible, readable and functional at every difficulty level              | Cells, counters and buttons were displayed correctly and remained accessible on all difficulty levels | Passed |
| Repeat steps 1–4 for the other display modes                                         | The application UI remains correctly displayed and functional across all tested display modes       | No UI clipping, overlapping or display issues were observed in the tested display modes               | Passed |

***Overall Actual Result*** <br>
The application interface was displayed correctly across all tested display modes and resolutions. <br>
All elements of the main menu, statistics screen and gameplay interface remained fully visible, readable and functional across all difficulty levels. <br>
The selected display settings were preserved after restarting the application. <br>
No visual defects or UI layout issues were observed.

**Evidence**: N/A <br>
**Defect ID**: N/A

## TR-UI-002

| Field            | Value                                                            |
|------------------|------------------------------------------------------------------|
| TR-UI ID         | TR-UI-002                                                        |
| Test case        | Verify that the application window cannot be resized by the user |
| Execution Date   | 2026-12-25                                                       |
| Tester           | `NemcNk`                                                         |
| Requirements     | REQ-057 AC-2                                                     |
| Build            | 1.2.0                                                            |
| Environment      | Local                                                            |
| Operating system | macOS, 15.3                                                      |

**Preconditions**

* Application is installed and launched
* Application is displayed in windowed mode
* Main Menu, Game Screen and Statistics Screen are accessible
* Initial window width and height are recorded

**Execution Results**

| Steps to reproduce                                                               | Expected Result                                                 | Actual Result                                                          | Status |
|----------------------------------------------------------------------------------|-----------------------------------------------------------------|------------------------------------------------------------------------|--------|
| Move the cursor to the top border of the application window and try to resize it | The window cannot be resized using the top border               | The window size remained unchanged                                     | Passed |
| Repeat for the bottom, left and right borders                                    | The window cannot be resized using any of the remaining borders | The window size remained unchanged for all borders                     | Passed |
| Try to resize the window by dragging each of its four corners                    | The window cannot be enlarged or reduced using any corner       | The window size remained unchanged for all four corners                | Passed |
| Open the Game Screen and repeat steps 1–3                                        | The window cannot be resized on the Game Screen                 | The window size remained unchanged on the Game Screen                  | Passed |
| Open the Statistics Screen and repeat steps 1–3                                  | The window cannot be resized on the Statistics Screen           | The window size remained unchanged on the Statistics Screen            | Passed |
| Try to maximize the application window using the title bar button                | The application window cannot be maximized                      | The application window remained at its original size                   | Passed |
| Compare the window dimensions with the initially recorded dimensions             | The window width and height remain unchanged                    | The final window dimensions matched the initially recorded dimensions  | Passed |

***Overall Actual Result*** <br>
The application window could not be resized by dragging any of its borders or corners on the Main Menu, Game Screen or Statistics Screen. The window could not be maximized. <br>
Its width and height remained unchanged throughout the test.

**Evidence**: N/A <br>
**Defect ID**: N/A

## TR-UI-003

| Field            | Value                                                |
|------------------|------------------------------------------------------|
| TR-UI ID         | TR-UI-003                                            |
| Test case        | Verify cell kinds and numbers are easy to tell apart |
| Execution Date   | 2026-12-25                                           |
| Tester           | `NemcNk`                                             |
| Requirements     | REQ-056 AC-1, AC-2, AC-3                             |
| Build            | 1.2.0                                                |
| Environment      | Local                                                |
| Operating system | macOS, 15.3                                          |

**Preconditions**

* Application is installed and launched on a physical computer
* A new game is started in Easy mode
* The game is active
* A prepared test board is available containing all required cell types and numbers 1–8
* The test board allows verification of revealed mine, exploded mine and wrong flag states

**Execution Results**

| Steps to reproduce                                                               | Expected Result                                                                                     | Actual Result                                                                                               | Status |
|----------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------|--------|
| Examine closed cells, opened empty cells, numbered cells and flagged cells       | All cell types have visually distinguishable appearances                                            | Closed, opened empty, numbered and flagged cells were displayed correctly and were visually distinguishable | Passed |
| Compare their visual appearance                                                  | Each cell type has a distinct visual representation                                                 | Visual differences between the examined cell types were confirmed                                           | Passed |
| Check that each of the seven cell types has a visually distinct appearance       | All seven cell types are visually distinguishable from one another                                  | All seven cell types were visually distinguishable                                                          | Passed |
| Examine all numbered cells containing values from 1 to 8                         | All numbers from 1 to 8 are displayed correctly                                                     | All numbers from 1 to 8 were displayed correctly                                                            | Passed |
| Verify that each number is visually distinguishable from the other seven numbers | Each number has a visually distinct appearance                                                      | All eight numbers were visually distinguishable from one another                                            | Passed |
| While the game is active, examine all closed cells containing hidden mines       | Hidden mines are not visible in closed cells                                                        | No hidden mines were visible in closed cells                                                                | Passed |
| Verify that mine images or symbols are not visible in closed cells               | No mine images or symbols are displayed before the game ends                                        | No mine images or symbols were visible before the game ended                                                | Passed |
| Finish the game by triggering a mine                                             | The game ends and mine-related cell states are revealed                                             | The game ended and mine-related cell states were displayed                                                  | Passed |
| Examine the revealed mine, exploded mine and wrong flag                          | All three cell types are displayed correctly                                                        | Revealed mine, exploded mine and wrong flag were displayed correctly                                        | Passed |
| Compare their visual appearance with the other cell types                        | Revealed mine, exploded mine and wrong flag are visually distinguishable from all other cell types  | All examined cell types had visually distinct appearances                                                   | Passed |

***Overall Actual Result*** <br>
All seven cell types (closed cell, opened empty cell, opened numbered cell, flagged cell, revealed mine, exploded mine and wrong flag) were visually distinguishable from one another. <br>
All numbers from 1 to 8 were displayed correctly and were visually distinguishable from each other. <br>
Before the game ended, no mine images or symbols were visible in closed cells. After triggering a mine, the revealed mine, exploded mine and wrong flag were displayed with distinct visual representations. <br>

**Evidence**: N/A <br>
**Defect ID**: N/A

## TR-UI-004

| Field            | Value                                                                                 |
|------------------|---------------------------------------------------------------------------------------|
| TR-UI ID         | TR-UI-004                                                                             |
| Test case        | Verify that a new user can start a game from the Main Menu in no more than two clicks |
| Execution Date   | 2026-12-25                                                                            |
| Tester           | `NemcNk`                                                                              |
| Requirements     | REQ-058 AC-1                                                                          |
| Build            | 1.2.0                                                                                 |
| Environment      | Local                                                                                 |
| Operating system | macOS, 15.3                                                                           |

**Preconditions**

* Application is installed and launched on a physical computer
* Application is displayed on the Main Menu.
* No game is currently running.
* 3–5 participants are available.
* Participants have no prior experience with the application.
* Participants receive no instructions about how to navigate the menu.

**Test Data**
* Number of participants: 3.
* Selected difficulty: Medium.

**Execution Results**

| Steps to reproduce                                                    | Expected Result                                                                        | Actual Result                                                                     | Status  |
|-----------------------------------------------------------------------|----------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------|---------|
| Ask each participant to start a Medium game from the Main Menu        | Each participant can start the game with no more than two clicks                       | Participants were able to start the game from the Main Menu                       | Passed  |
| Start counting clicks when the participant begins the task            | The first click selects the Medium difficulty level                                    | Click counting was started when each participant began the task                   | Passed  |
| Observe and record each participant's actions without providing hints | The second click presses «Play Game». No hints or assistance are required              | Participants completed the task without receiving hints or assistance             | Passed  |
| Record the number of clicks required to start the game                | The game starts successfully after the second click, with no additional clicks require | The number of clicks required to start the game was recorded for each participant | Passed  |
| Record any hesitation, confusion or comments                          | Any hesitation, confusion or participant comments are documented                       | Participants' hesitations, confusion and comments were observed and documented    | Passed  |

***Overall Actual Result*** <br>
All 3 participants successfully started a Medium game from the Main Menu within the expected two-click limit. <br>
The first click selected the Medium difficulty level, and the second click pressed «Play Game». The game started successfully without additional clicks or assistance. <br>
Participant actions, hesitations, confusion and comments were observed and documented

**Evidence**: N/A <br>
**Defect ID**: N/A

## TR-UI-005

| Field            | Value                                                                                 |
|------------------|---------------------------------------------------------------------------------------|
| TR-UI ID         | TR-UI-005                                                                             |
| Test case        | Verify that the selected difficulty level is visually distinct from the other levels. |
| Execution Date   | 2026-12-25                                                                            |
| Tester           | `NemcNk`                                                                              |
| Requirements     | REQ-054 AC-2                                                                          |
| Build            | 1.2.0                                                                                 |
| Environment      | Local                                                                                 |
| Operating system | macOS, 15.3                                                                           |

**Preconditions**

* Application is installed and launched on a physical computer
* Application is displayed on the Main Menu
* All five difficulty level buttons are visible

**Execution Results**

| Steps to reproduce                                                       | Expected Result                                                                                                                    | Actual Result                                                                                                                                                       | Status |
|--------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------|--------|
| Select the first difficulty level                                        | The selected difficulty level is visually distinct from the other four levels                                                      | The selected difficulty level was visually distinct from the other four levels                                                                                      | Passed |
| Observe the appearance of the selected button and the other four buttons | The selected level can be identified immediately at a normal viewing distance                                                      | The selected level was easily identifiable at a normal viewing distance                                                                                             | Passed |
| Repeat steps 1–2 for each of the remaining four difficulty levels        | Only one difficulty level appears selected at a time. The visual selection state updates correctly when another level is selected  | Each selected level was visually highlighted, while the other four levels appeared unselected. The selection state updated correctly when switching between levels  | Passed |

***Overall Actual Result*** <br>
All five difficulty levels were successfully tested. Each selected level was visually distinct from the other four levels and could be identified immediately at a normal viewing distance. <br>
Only one level appeared selected at a time, and the visual selection state updated correctly when switching between levels.

**Evidence**: N/A <br>
**Defect ID**: N/A
