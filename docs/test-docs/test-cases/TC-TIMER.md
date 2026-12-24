# Test Cases: Time and operating system

Area of manual checks: MC-04 (Test Strategy, section 6.2). Results are recorded in `../test-runs/`.

## TC-TIMER-001

| Field       | Value                                 |
|-------------|---------------------------------------|
| ID          | TC-TIMER-001                          |
| Priority    | High                                  |
| Type        | Manual, Functional                    |
| Requirement | REQ-024 AC-1                          |
| Description | Countdown accuracy on a real computer |

**Preconditions**

* A physical computer is available.
* An Easy game is started
* The first cell is opened
* The game is active (not paused or finished)
* Countdown has started
* At least 60 seconds remain on the timer
* A stopwatch is available

**Steps to reproduce**

1. Note the initial time value and start the stopwatch simultaneously.
2. Keep the game active without pausing or finishing it.
3. After exactly 60 seconds on the stopwatch, note the time value again.

**Expected result**

* Time decreases by 1:00 (±1 second) over 60 seconds of active gameplay.
* The game remains active throughout the measurement.

## TC-TIMER-002

| Field       | Value                                             |
|-------------|---------------------------------------------------|
| ID          | TC-TIMER-002                                      |
| Priority    | High                                              |
| Type        | Manual, Compatibility                             |
| Requirement | REQ-024                                           |
| Description | Countdown continues while the window is minimized |

**Preconditions**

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

**Steps to reproduce**

1. Note the current Time value
2. Start the stopwatch
3. Minimize the game window
4. Keep the window minimized for 120 seconds
5. Restore the game window
6. Note the current time value
7. Compare the initial and final time values

**Expected result**

* Countdown continues while the game window is minimized
* After 120 seconds of elapsed active play, time decreases by 2:00 (±1 s)
* The game remains in Active state after restoring the window
* No pause or reset of Countdown occurs during minimization

## TC-TIMER-003

| Field       | Value                           |
|-------------|---------------------------------|
| ID          | TC-TIMER-003                    |
| Priority    | Medium                          |
| Type        | Manual, Compatibility           |
| Requirement | REQ-027 AC-1, REQ-028 AC-2      |
| Description | Pause is kept during sleep mode |

**Preconditions**

* A new game is started in Easy mode
* The first cell is opened
* Game state is Active
* Countdown is running
* The Pause button is enabled
* A stopwatch is available

**Test Data**

* Initial time: 03:00 or greater
* Minimized duration: 120 seconds

**Steps to reproduce**

1. Press «Pause»
2. Note the current time value
3. Put the computer to sleep for 2 minutes
4. Wake the computer
5. Observe time for at least 10 seconds while the game remains paused
6. Verify that time has not changed
7. Press «Resume»
8. Start the stopwatch
9. Wait 10 seconds
10. Note the current time value and compare it with the value recorded before pausing

**Expected result**

* Time remains unchanged during the entire pause, including the system sleep period
* After pressing «Resume», time continues decreasing from the value recorded when Pause was pressed
* After 10 seconds of active gameplay, Time decreases by 10 seconds (tolerance ±1 s)

## TC-TIMER-004

| Field       | Value                                                |
|-------------|------------------------------------------------------|
| ID          | TC-TIMER-004                                         |
| Priority    | High                                                 |
| Type        | Manual, Negative                                     |
| Requirement | REQ-024                                              |
| Description | Change of the system clock does not affect the timer |

**Preconditions**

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

**Steps to reproduce**

1. Note the current time value
2. Start a stopwatch
3. Move the system clock 1 hour forward
4. Wait 10 seconds
5. Note the current time value
6. Move the system clock 2 hours backward
7. Wait 10 seconds
8. Note the current time value
9. Restore automatic system time
10. Wait 10 seconds
11. Note the current time value and compare it with the initial value

**Expected result**

* Changing the system clock does not cause the Countdown to stop, reset, accelerate or jump
* Time continues decreasing at a rate of approximately 1 second per second during all observation periods
* After each 10-second observation period, time decreases by 10 seconds (tolerance ±1 s)
* Restoring automatic system time does not affect Countdown
* The game remains active throughout the test
