# Test Runs: Time and operating system

## TR-TIMER-001

| Field            | Value                                        |
|------------------|----------------------------------------------|
| TR-TIMER ID      | TR-TIMER-001                                 |
| Test case        | Verify countdown accuracy on a real computer |
| Execution Date   | 2026-12-25                                   |
| Tester           | `NemcNk`                                     |
| Requirements     | REQ-024 AC-1                                 |
| Build            | 1.2.0                                        |
| Environment      | Local                                        |
| Operating system | macOS, 15.3                                  |

**Preconditions**
 
* Application is installed and launched on a physical computer
* An Easy game is started and the first cell is opened
* The game is active (not paused or finished)
* At least 60 seconds remain on the timer
* A stopwatch is available

**Execution Results**

| Steps to reproduce                                                   | Expected Result                                              | Actual Result                                                                     | Status |
|----------------------------------------------------------------------|--------------------------------------------------------------|-----------------------------------------------------------------------------------|--------|
| Note the initial Time value and start the stopwatch simultaneously   | The initial Time value is recorded, and the stopwatch starts | The initial Time value was recorded, and the stopwatch was started simultaneously | Passed |
| Keep the game active without pausing or finishing it                 | The game remains active throughout the measurement           | The game remained active without being paused or finished during the measurement  | Passed |
| After exactly 60 seconds on the stopwatch, note the Time value again | Time decreases by 1:00 (±1 second)                           | Time decreased by 1:00 (within the allowed tolerance of ±1 second)                | Passed |

***Overall Actual Result*** <br>
The countdown timer worked correctly during active gameplay on a physical computer. <br>
The game remained active throughout the 60-second measurement, and the Time value decreased by 1:00 within the specified tolerance of ±1 second. <br>
The countdown accuracy was verified, and all test steps passed successfully.

**Evidence**: [TR-TIMER-001](/docs/test-docs/test-runs/evidence/TR-TIMER/TR-TIMER-001.png) <br>
**Defect ID**: N/A

## TR-TIMER-002

| Field            | Value                                                    |
|------------------|----------------------------------------------------------|
| TR-TIMER ID      | TR-TIMER-002                                             |
| Test case        | Verify countdown continues while the window is minimized |
| Execution Date   | 2026-12-25                                               |
| Tester           | `NemcNk`                                                 |
| Requirements     | REQ-024                                                  |
| Build            | 1.2.0                                                    |
| Environment      | Local                                                    |
| Operating system | macOS, 15.3                                              |

**Preconditions**

* Application is installed and launched on a physical computer
* Game is launched in Easy mode
* A new game is started
* The first cell is opened
* Game state is Active (not paused, not finished)
* Countdown has started
* Initial Time is at least 03:00
* A stopwatch is available

**Test Data**

* Initial Time: 03:00 or greater
* Minimized duration: 120 seconds

**Execution Results**

| Steps to reproduce                        | Expected Result                                                         | Actual Result                                          | Status |
|-------------------------------------------|-------------------------------------------------------------------------|--------------------------------------------------------|--------|
| Note the current Time value               | Initial Time value is displayed and recorded                            | Initial Time value was recorded                        | Passed |
| Start the stopwatch                       | Stopwatch starts successfully                                           | Stopwatch started successfully                         | Passed |
| Minimize the game window                  | Game window is minimized without pausing or stopping the game           | Game window was minimized successfully                 | Passed |
| Keep the window minimized for 120 seconds | Countdown continues while the game window is minimized                  | Game remained running during minimization              | Passed |
| Restore the game window                   | Game window is restored and the current game state is preserved         | Game window was restored successfully                  | Passed |
| Note the current Time value               | Updated Time value is displayed                                         | Updated Time value was recorded                        | Passed |
| Compare the initial and final Time values | Time decreased by 2:00 (±1 s). Countdown continued without interruption | Time decreased by 2:00 (within the accepted tolerance) | Passed |

***Overall Actual Result*** <br>
The Countdown continued decreasing while the game window was minimized. <br>
After 120 seconds, the Time value decreased by 2:00 (within the accepted tolerance of ±1 second). The game remained active after restoring the window. <br>
No pause, reset, or interruption of the Countdown was observed. 

**Evidence**: [TR-TIMER-002](/docs/test-docs/test-runs/evidence/TR-TIMER/TR-TIMER-002.png) <br>
**Defect ID**: N/A

## TR-TIMER-003

| Field            | Value                                  |
|------------------|----------------------------------------|
| TR-TIMER ID      | TR-TIMER-003                           |
| Test case        | Verify pause is kept during sleep mode |
| Execution Date   | 2026-12-25                             |
| Tester           | `NemcNk`                               |
| Requirements     | REQ-027 AC-1, REQ-028 AC-2             |
| Build            | 1.2.0                                  |
| Environment      | Local                                  |
| Operating system | macOS, 15.3                            |

**Preconditions**

* Application is installed and launched on a physical computer
* A new game is started in Easy mode
* The first cell is opened
* Game state is Active
* Countdown is running
* The Pause button is enabled
* A stopwatch is available

**Test Data**

* Initial Time: 03:00 or greater
* Minimized duration: 120 seconds

**Execution Results**

| Steps to reproduce                                                                | Expected Result                                                    | Actual Result                                                              | Status |
|-----------------------------------------------------------------------------------|--------------------------------------------------------------------|----------------------------------------------------------------------------|--------|
| Press «Pause»                                                                     | Game timer stops decreasing                                        | Countdown stopped after pressing «Pause»                                   | Passed |
| Note the current Time value                                                       | Current Time value is recorded                                     | Time value was recorded successfully                                       | Passed |
| Put the computer to sleep for 2 minutes                                           | Time remains unchanged during system sleep                         | Computer entered sleep mode successfully                                   | Passed |
| Wake the computer                                                                 | Game resumes in paused state without changing TIME                 | Computer woke up and the game remained paused                              | Passed |
| Observe Time for at least 10 seconds while the game remains paused                | Time does not change during the observation period                 | Time remained unchanged during the observation period                      | Passed |
| Verify that Time has not changed                                                  | Time value matches the value recorded before sleep (no difference) | Time value matched the initially recorded value                            | Passed |
| Press «Resume»                                                                    | Countdown resumes                                                  | Countdown resumed successfully                                             | Passed |
| Start the stopwatch                                                               | Stopwatch starts                                                   | Stopwatch started successfully                                             | Passed |
| Wait 10 seconds                                                                   | Countdown decreases during active gameplay                         | 10 seconds of active gameplay elapsed                                      | Passed |
| Note the current Time value and compare it with the value recorded before pausing | Time decreases by 10 seconds (tolerance ±1 s)                      | Time decreased by 10 seconds (within the accepted tolerance of ±1 second)  | Passed |

***Overall Actual Result*** <br>
Time remained unchanged while the game was paused, including during the 2-minute system sleep period. <br>
After waking the computer and pressing «Resume», the Countdown continued from the value recorded before pausing.  <br>
After 10 seconds of active gameplay, Time decreased by 10 seconds (tolerance ±1 second).

**Evidence**: [TR-TIMER-003](/docs/test-docs/test-runs/evidence/TR-TIMER/TR-TIMER-003.png) <br>
**Defect ID**: N/A

## TR-TIMER-004

| Field            | Value                                                       |
|------------------|-------------------------------------------------------------|
| TR-TIMER ID      | TR-TIMER-004                                                |
| Test case        | Verify change of the system clock does not affect the timer |
| Execution Date   | 2026-12-25                                                  |
| Tester           | `NemcNk`                                                    |
| Requirements     | REQ-024                                                     |
| Build            | 1.2.0                                                       |
| Environment      | Local                                                       |
| Operating system | macOS, 15.3                                                 |

**Preconditions**

* Application is installed and launched on a physical computer
* Game is launched in Easy mode
* A new game is started
* The first cell is opened
* Game state is Active (not paused, not finished)
* Countdown is running
* Initial Time is at least 03:00
* User has permission to change the system clock

**Test Data**

* Initial system time: current system time
* First modification: +1 hour
* Second modification: −2 hours
* Observation period after each modification: 10 seconds

**Execution Results**

| Steps to reproduce                                                | Expected Result                                                                                 | Actual Result                                                  | Status |
|-------------------------------------------------------------------|-------------------------------------------------------------------------------------------------|----------------------------------------------------------------|--------|
| Note the current time value                                       | Initial time value is recorded                                                                  | Initial time value was recorded successfully                   | Passed |
| Start a stopwatch                                                 | Stopwatch starts                                                                                | Stopwatch started successfully                                 | Passed |
| Move the system clock 1 hour forward                              | System clock changes without affecting the game timer                                           | System clock was moved 1 hour forward successfully             | Passed |
| Wait 10 seconds                                                   | Time decreases by approximately 10 seconds (±1 s)                                               | Time decreased by 10 seconds (within tolerance)                | Passed |
| Note the current time value                                       | Updated time value is recorded                                                                  | Updated time value was recorded successfully                   | Passed |
| Move the system clock 2 hours backward                            | System clock changes without affecting the game timer                                           | System clock was moved 2 hours backward successfully           | Passed |
| Wait 10 seconds                                                   | Time decreases by approximately 10 seconds (±1 s)                                               | Time decreased by 10 seconds (within tolerance)                | Passed |
| Note the current time value                                       | Updated time value is recorded                                                                  | Updated time value was recorded successfully                   | Passed |
| Restore automatic system time                                     | Automatic system time is restored without affecting Countdown                                   | Automatic system time was restored successfully                | Passed |
| Wait 10 seconds                                                   | Time continues decreasing by approximately 10 seconds (±1 s)                                    | Time decreased by 10 seconds (within tolerance)                | Passed |
| Note the current time value and compare it with the initial value | Total Time decrease corresponds to the elapsed active time. No unexpected jumps or resets occur | Time decreased continuously without unexpected jumps or resets | Passed |

***Overall Actual Result*** <br>
Changing the system clock 1 hour forward and 2 hours backward did not affect the Countdown timer. <br>
Restoring automatic system time also had no impact on timer behavior. <br>
Time continued decreasing at approximately 1 second per second throughout the test, without unexpected jumps, acceleration, or resets. <br>
The game remained active.

**Evidence**: N/A <br>
**Defect ID**: N/A
