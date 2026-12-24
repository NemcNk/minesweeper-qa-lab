# Test Cases: Appearance, layout and usability

Area of manual checks: MC-02, MC-05 (Test Strategy, section 6.2). Results are recorded in `../test-runs/`.

## TC-UI-001

| Field       | Value                                                                                                                                  |
|-------------|----------------------------------------------------------------------------------------------------------------------------------------|
| ID          | TC-UI-001                                                                                                                              |
| Priority    | Medium                                                                                                                                 |
| Type        | Manual, UI, Compatibility                                                                                                              |
| Requirement | REQ-057 AC-2                                                                                                                           |
| Description | Verify that all board cells, counters and buttons are <br/>fully visible on all five game levels at supported display scaling settings |

**Preconditions**

* Application is installed and launched on a physical computer
* Screen resolution is recorded
* Display scaling can be changed
* All five game levels are available
* Application is running with default window settings

**Test Data**

* Display scaling: 100%, 125%, 150% 
* Game levels: Beginner, Easy, Medium, Hard, God

**Steps to reproduce**

1. Set display scaling to 100%
2. Restart the application
3. Start a new game on Beginner level
4. Check that all board cells, counters and buttons are fully visible
5. Repeat steps 3–4 for Easy, Medium, Hard and God levels
6. Set display scaling to 125%
7. Restart the application
8. Repeat the checks for all five levels
9. Set display scaling to 150%
10. Restart the application
11. Repeat the checks for all five levels

**Expected result**

* All board cells are fully visible on each of the five game levels
* All counters are fully visible
* All buttons are fully visible and accessible
* No interface elements are clipped, hidden or located outside the visible application window
* No scrolling is required to access any board cells, counters or buttons
* All elements remain visible at each tested display scaling setting

## TC-UI-002

| Field       | Value                                                            |
|-------------|------------------------------------------------------------------|
| ID          | TC-UI-002                                                        |
| Priority    | Medium                                                           |
| Type        | Manual, UI                                                       |
| Requirement | REQ-057 AC-1                                                     |
| Description | Verify that the application window cannot be resized by the user |

**Preconditions**

* Application is installed and launched on a physical computer
* Application is displayed in windowed mode
* Main Menu, Game Screen and Statistics Screen are accessible
* Initial window width and height are recorded

**Steps to reproduce**

1. Move the cursor to the top border of the application window and try to resize it
2. Repeat for the bottom, left and right borders
3. Try to resize the window by dragging each of its four corners
4. Open the Game Screen and repeat steps 1–3
5. Open the Statistics Screen and repeat steps 1–3
6. Try to maximize the application window using the title bar button
7. Compare the window dimensions with the initially recorded dimensions

**Expected result**

* The application window cannot be enlarged or reduced by dragging any border or corner
* The window width and height remain unchanged on all three screens
* The application window cannot be maximized
* No interface elements become distorted as a result of resizing attempts

## TC-UI-003

| Field       | Value                                                                                                                               |
|-------------|-------------------------------------------------------------------------------------------------------------------------------------|
| ID          | TC-UI-003                                                                                                                           |
| Priority    | High                                                                                                                                |
| Type        | Manual, Visual                                                                                                                      |
| Requirement | REQ-056 AC-1, AC-2, AC-3                                                                                                            |
| Description | Verify that all cell types and numbers are<br/> visually distinguishable and that hidden mines are not visible before the game ends |

**Preconditions**

* Application is installed and launched on a physical computer
* A new game is started in Easy mode
* The game is active
* A prepared test board is available containing all required cell types and numbers 1–8
* The test board allows verification of revealed mine, exploded mine and wrong flag states

**Steps to reproduce**

1. Examine closed cells, opened empty cells, numbered cells and flagged cells
2. Compare their visual appearance
3. Check that each of the seven cell types has a visually distinct appearance
4. Examine all numbered cells containing values from 1 to 8
5. Verify that each number is visually distinguishable from the other seven numbers
6. While the game is active, examine all closed cells containing hidden mines
7. Verify that mine images or symbols are not visible in closed cells
8. Finish the game by triggering a mine
9. Examine the revealed mine, exploded mine and wrong flag
10. Compare their visual appearance with the other cell types 

**Expected result**

* All seven cell types are visually distinguishable from one another
* Numbers 1–8 are visually distinguishable from one another
* No mine content is visible inside closed cells before the game ends
* After the game ends, revealed mine, exploded mine and wrong flag are displayed using visually distinct representations

## TC-UI-004

| Field       | Value                                                                                  |
|-------------|----------------------------------------------------------------------------------------|
| ID          | TC-UI-004                                                                              |
| Priority    | Medium                                                                                 |
| Type        | Manual, Usability                                                                      |
| Requirement | REQ-058 AC-1                                                                           |
| Description | Verify that a new user can start a game from the Main Menu in no more than two clicks  |

**Preconditions**

* Application is installed and launched on a physical computer
* Application is displayed on the Main Menu.
* No game is currently running.
* 3–5 participants are available.
* Participants have no prior experience with the application.
* Participants receive no instructions about how to navigate the menu.

**Test Data**
* Number of participants: 3–5.
* Selected difficulty: Medium.

**Steps to reproduce**

1. Ask each participant to start a Medium game from the Main Menu
2. Start counting clicks when the participant begins the task
3. Observe and record each participant's actions without providing hints
4. Record the number of clicks required to start the game
5. Record any hesitation, confusion or comments

**Expected result**

* Each participant starts the game with no more than two clicks 
* The first click selects the Medium difficulty level 
* The second click presses «Play Game» 
* The game starts successfully after the second click 
* No additional clicks or assistance are required 
* Hesitations and participant comments are documented

## TC-UI-005

| Field       | Value                                                                                 |
|-------------|---------------------------------------------------------------------------------------|
| ID          | TC-UI-005                                                                             |
| Priority    | High                                                                                  |
| Type        | Manual, UI                                                                            |
| Requirement | REQ-054 AC-2                                                                          |
| Description | Verify that the selected difficulty level is visually distinct from the other levels  |

**Preconditions**

* Application is installed and launched on a physical computer
* Application is displayed on the Main Menu
* All five difficulty level buttons are visible

**Steps to reproduce**

1. Select the first difficulty level
2. Observe the appearance of the selected button and the other four buttons
3. Repeat steps 1–2 for each of the remaining four difficulty levels

**Expected result**

* The selected difficulty level is visually distinct from the other four levels
* The selected level can be identified immediately at a normal viewing distance
* Only one difficulty level appears selected at a time
* The visual selection state updates correctly when another difficulty level is selected
