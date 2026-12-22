# Test Cases: Time and operating system

Area of manual checks: MC-04 (Test Strategy, section 6.2). Results are recorded in `../test-runs/`.

## TC-TIMER-001

| Field | Value                                              |
|---|----------------------------------------------------|
| ID | TC-TIMER-001                                       |
| Priority | High                                             |
| Type | Manual, Functional                                 |
| Requirement | REQ-024 AC-1                             |
| Description | Countdown accuracy on a real computer |

**Preconditions**

Easy game is started and the first cell is opened; the game is active; a stopwatch

**Steps to reproduce**

1. Note TIME and start the stopwatch.
2. After 60 s note TIME again.

**Expected result**

- TIME decreased by 1:00 (±1 s).

## TC-TIMER-002

| Field | Value                            |
|---|----------------------------------|
| ID | TC-TIMER-002                     |
| Priority | High                             |
| Type | Manual, Compatibility               |
| Requirement | REQ-024                          |
| Description | Countdown continues while the window is minimized |

**Preconditions**

Easy game is started and the first cell is opened; the game is active; a stopwatch

**Steps to reproduce**

1. Note TIME, start the stopwatch and minimize the window.
2. Wait 2 minutes and restore the window.

**Expected result**

- TIME decreased by 2:00 (±2 s, tolerance chosen for this case).

## TC-TIMER-003

| Field | Value                                             |
|---|---------------------------------------------------|
| ID | TC-TIMER-003                                      |
| Priority | Medium                                            |
| Type | Manual, Compatibility                             |
| Requirement | REQ-027 AC-1, REQ-028 AC-2                                           |
| Description | Pause is kept during sleep mode |

**Preconditions**

Easy game is started and the first cell is opened; the game is active

**Steps to reproduce**

1. Press «Pause» and note TIME.
2. Put the computer to sleep for 2 minutes and wake it.
3. Press «Resume».

**Expected result**

- The game is still paused after waking.
- TIME continues from the noted value (±1 s).

## TC-TIMER-004

| Field | Value                           |
|---|---------------------------------|
| ID | TC-TIMER-004                    |
| Priority | High                            |
| Type | Manual, Negative                |
| Requirement | REQ-024      |
| Description | Change of the system clock does not affect the timer |

**Preconditions**

Easy game is started and the first cell is opened; the game is active; rights to change the system time

**Steps to reproduce**

1. Note TIME.
2. Move the system clock 1 hour forward, wait 10 s.
3. Move it 2 hours back, wait 10 s.
4. Restore automatic time.

**Expected result**

- TIME decreases by about 1 s per second the whole time, without jumps.
