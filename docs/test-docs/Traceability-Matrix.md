# Traceability matrix: requirements ↔ tests

Generated: 2026-12-27 13:08. SRS: `SRS.md`. Generated automatically from Allure results; do not edit by hand.

## Summary

| Metric | Value |
|---|---|
| Requirements in SRS | 66 |
| With automated tests | 64 (96 %) |
| Passed (all linked tests green) | 64 |
| Failed (at least one linked test red) | 0 |
| Only skipped tests | 0 |
| Verified manually (no automated test) | 2 |
| **No tests** | **0** |
| Acceptance criteria in SRS | 164 |
| Criteria with passed automated tests | 158 |
| Criteria with failed tests | 0 |
| Criteria with only skipped tests | 0 |
| Criteria with a manual test case only | 6 |
| **Criteria not covered** | **0** |
| Tests in the run | 586 |
| Tests without a requirement link | 158 |

## Matrix

| REQ | Title | Epic | Type | Priority | Source | Tests | Passed | Failed | Levels | Status |
|---|---|---|---|---|---|---:|---:|---:|---|---|
| REQ-001 | Difficulty levels | EPIC-01 Game session | BR | High | UR-01 | 29 | 29 | 0 | Unit, UI | Passed |
| REQ-002 | Difficulty selection | EPIC-01 Game session | FR | High | UR-01 | 4 | 4 | 0 | UI | Passed |
| REQ-003 | Starting a new game | EPIC-01 Game session | FR | High | UR-02 | 10 | 10 | 0 | Unit, UI, Smoke | Passed |
| REQ-004 | No start without a selected level | EPIC-01 Game session | FR | Medium | UR-02 | 1 | 1 | 0 | UI | Passed |
| REQ-005 | Restarting the game | EPIC-01 Game session | FR | High | UR-09 | 24 | 24 | 0 | Unit, Integration, UI | Passed |
| REQ-006 | Return to the main menu | EPIC-01 Game session | FR | Medium | UR-09 | 10 | 10 | 0 | Unit, Integration, UI, Smoke | Passed |
| REQ-007 | Neighbouring cells | EPIC-02 Board and rules | BR | High | UR-04 | 5 | 5 | 0 | Unit, Property | Passed |
| REQ-008 | Cell states | EPIC-02 Board and rules | BR | High | UR-04 | 10 | 10 | 0 | Unit | Passed |
| REQ-009 | Number and placement of mines | EPIC-02 Board and rules | BR | High | UR-04 | 28 | 28 | 0 | Unit, Property | Passed |
| REQ-010 | Safe first move | EPIC-02 Board and rules | BR | High | UR-03 | 18 | 18 | 0 | Unit, Property | Passed |
| REQ-011 | Opening a cell | EPIC-02 Board and rules | FR | High | UR-04 | 9 | 9 | 0 | Unit, UI, Smoke | Passed |
| REQ-012 | Numeric hint | EPIC-02 Board and rules | BR | High | UR-04 | 8 | 8 | 0 | Unit, Property, UI | Passed |
| REQ-013 | Automatic opening of empty areas | EPIC-02 Board and rules | FR | High | UR-04 | 4 | 4 | 0 | Unit | Passed |
| REQ-014 | Opening neighbours around a number (chord) | EPIC-02 Board and rules | FR | Medium | UR-04 | 7 | 7 | 0 | Unit | Passed |
| REQ-015 | Pressing an opened empty cell | EPIC-02 Board and rules | FR | Medium | UR-04 | 2 | 2 | 0 | Unit, Integration | Passed |
| REQ-016 | A flagged cell cannot be opened | EPIC-02 Board and rules | FR | Medium | UR-05 | 5 | 5 | 0 | Unit | Passed |
| REQ-017 | Placing a flag | EPIC-02 Board and rules | FR | High | UR-05 | 5 | 5 | 0 | Unit, UI, Regression | Passed |
| REQ-018 | Removing a flag | EPIC-02 Board and rules | FR | High | UR-05 | 4 | 4 | 0 | Unit, UI, Regression | Passed |
| REQ-019 | Flag limit | EPIC-02 Board and rules | BR | High | UR-05 | 5 | 5 | 0 | Unit | Passed |
| REQ-020 | Flag on an opened cell | EPIC-02 Board and rules | FR | Medium | UR-05 | 1 | 1 | 0 | Unit | Passed |
| REQ-021 | MINES counter | EPIC-03 Gameplay: counter, time, pause | FR | Medium | UR-06 | 11 | 11 | 0 | Unit, Integration, UI, Regression | Passed |
| REQ-022 | Remaining time display | EPIC-03 Gameplay: counter, time, pause | FR | High | UR-06 | 8 | 8 | 0 | Unit, UI | Passed |
| REQ-023 | Timer start | EPIC-03 Gameplay: counter, time, pause | FR | High | UR-06 | 8 | 8 | 0 | Unit, Integration | Passed |
| REQ-024 | Countdown | EPIC-03 Gameplay: counter, time, pause | FR | High | UR-06 | 5 | 5 | 0 | Unit, UI, E2E | Passed |
| REQ-025 | Timer stop on completion | EPIC-03 Gameplay: counter, time, pause | FR | High | UR-06 | 5 | 5 | 0 | Unit, Integration, UI | Passed |
| REQ-026 | Pause availability | EPIC-03 Gameplay: counter, time, pause | FR | Medium | UR-07 | 7 | 7 | 0 | Unit, Integration, UI | Passed |
| REQ-027 | Pausing the game | EPIC-03 Gameplay: counter, time, pause | FR | Medium | UR-07 | 10 | 10 | 0 | Unit, Integration, UI | Passed |
| REQ-028 | Resuming the game | EPIC-03 Gameplay: counter, time, pause | FR | Medium | UR-07 | 6 | 6 | 0 | Unit, Integration, UI | Passed |
| REQ-029 | Elapsed time | EPIC-03 Gameplay: counter, time, pause | BR | High | UR-08 | 7 | 7 | 0 | Unit, Integration, E2E | Passed |
| REQ-030 | Win condition | EPIC-04 Game result | BR | High | UR-08 | 5 | 5 | 0 | Unit, Integration, UI | Passed |
| REQ-031 | Loss by opening a mine | EPIC-04 Game result | BR | High | UR-08 | 13 | 13 | 0 | Unit, Integration, UI | Passed |
| REQ-032 | Loss by time-out | EPIC-04 Game result | BR | High | UR-08 | 13 | 13 | 0 | Unit, Integration, UI | Passed |
| REQ-033 | Game completion | EPIC-04 Game result | BR | High | UR-08 | 5 | 5 | 0 | Unit, Integration, UI | Passed |
| REQ-034 | Single outcome | EPIC-04 Game result | BR | Medium | UR-08 | 3 | 3 | 0 | Unit | Passed |
| REQ-035 | Result message | EPIC-04 Game result | UI | High | UR-08 | 9 | 9 | 0 | Integration, UI | Passed |
| REQ-036 | Time on the result screen | EPIC-04 Game result | UI | High | UR-08 | 5 | 5 | 0 | Integration, UI | Passed |
| REQ-037 | Result screen buttons | EPIC-04 Game result | UI | High | UR-09 | 9 | 9 | 0 | Integration, UI | Passed |
| REQ-038 | Face button states | EPIC-04 Game result | UI | Low | UR-08 | 12 | 12 | 0 | UI | Passed |
| REQ-039 | Statistics data | EPIC-05 Statistics and data storage | DR | High | UR-10 | 15 | 15 | 0 | Unit, Integration, Property | Passed |
| REQ-040 | Recording a win | EPIC-05 Statistics and data storage | FR | High | UR-10 | 13 | 13 | 0 | Unit, Integration, E2E | Passed |
| REQ-041 | Recording a loss | EPIC-05 Statistics and data storage | FR | High | UR-10 | 9 | 9 | 0 | Unit, Integration, E2E | Passed |
| REQ-042 | Counted exactly once | EPIC-05 Statistics and data storage | FR | High | UR-10 | 9 | 9 | 0 | Unit, Integration | Passed |
| REQ-043 | Unfinished games excluded | EPIC-05 Statistics and data storage | FR | Medium | UR-10 | 4 | 4 | 0 | Unit, Integration | Passed |
| REQ-044 | Opening the statistics screen | EPIC-05 Statistics and data storage | FR | Medium | UR-10 | 8 | 8 | 0 | Integration, UI, Smoke | Passed |
| REQ-045 | Statistics table | EPIC-05 Statistics and data storage | UI | Medium | UR-10 | 9 | 9 | 0 | Integration, UI, E2E | Passed |
| REQ-046 | Reset confirmation request | EPIC-05 Statistics and data storage | FR | Medium | UR-12 | 5 | 5 | 0 | UI | Passed |
| REQ-047 | Performing the reset | EPIC-05 Statistics and data storage | FR | Medium | UR-12 | 14 | 14 | 0 | Unit, Integration, Property, UI | Passed |
| REQ-048 | Persistence between launches | EPIC-05 Statistics and data storage | DR | High | UR-11 | 14 | 14 | 0 | Unit, Integration, Property, E2E | Passed |
| REQ-049 | First launch without data | EPIC-05 Statistics and data storage | DR | Medium | UR-11 | 3 | 3 | 0 | Unit | Passed |
| REQ-050 | Damaged statistics data | EPIC-05 Statistics and data storage | DR | Medium | UR-11 | 24 | 24 | 0 | Unit | Passed |
| REQ-051 | Partially invalid data | EPIC-05 Statistics and data storage | DR | Low | UR-11 | 8 | 8 | 0 | Unit, Integration, Regression | Passed |
| REQ-052 | Unsupported data format version | EPIC-05 Statistics and data storage | DR | Low | UR-11 | 5 | 5 | 0 | Unit | Passed |
| REQ-053 | Statistics write failure | EPIC-05 Statistics and data storage | NFR | Medium | UR-13 | 7 | 7 | 0 | Unit | Passed |
| REQ-054 | Main menu | EPIC-06 User interface | UI | High | UR-01 | 7 | 7 | 0 | UI, Smoke | Passed |
| REQ-055 | Game screen | EPIC-06 User interface | UI | High | UR-06 | 6 | 6 | 0 | UI | Passed |
| REQ-056 | Cell visuals | EPIC-06 User interface | UI | High | UR-04 | 12 | 12 | 0 | UI | Passed |
| REQ-057 | Application window | EPIC-06 User interface | UI | Medium | UR-13 | 14 | 14 | 0 | Unit, UI, Smoke | Passed |
| REQ-058 | Ease of starting a game | EPIC-06 User interface | NFR | Medium | UR-02 | 1 | 1 | 0 | UI | Passed |
| REQ-059 | Stability | EPIC-07 Reliability and maintainability | NFR | High | UR-13 | 5 | 5 | 0 | Integration | Passed |
| REQ-060 | Response time | EPIC-07 Reliability and maintainability | NFR | Medium | UR-13 | 0 | 0 | 0 |  | Manual |
| REQ-061 | Logic independent of the UI | EPIC-07 Reliability and maintainability | NFR | Medium | UR-14 | 1 | 1 | 0 | Unit | Passed |
| REQ-062 | Replaceable time source | EPIC-07 Reliability and maintainability | NFR | Medium | UR-14 | 1 | 1 | 0 | Integration | Passed |
| REQ-063 | Replaceable statistics storage | EPIC-07 Reliability and maintainability | NFR | Medium | UR-14 | 1 | 1 | 0 | Unit | Passed |
| REQ-064 | Reproducible checks | EPIC-07 Reliability and maintainability | NFR | Medium | UR-14 | 2 | 2 | 0 | Unit | Passed |
| REQ-065 | Extensible levels | EPIC-07 Reliability and maintainability | NFR | Low | UR-28 | 0 | 0 | 0 |  | Manual |
| REQ-066 | Game event logging | EPIC-07 Reliability and maintainability | NFR | Low | UR-24 | 12 | 12 | 0 | Unit, Integration | Passed |

## Acceptance criteria

| REQ / AC | Priority | Tests | Status | Manual checks |
|---|---|---:|---|---|
| REQ-001 AC-1 | High | 5 | Passed |  |
| REQ-001 AC-2 | High | 5 | Passed |  |
| REQ-001 AC-3 | High | 1 | Passed |  |
| REQ-002 AC-1 | High | 1 | Passed |  |
| REQ-002 AC-2 | High | 1 | Passed |  |
| REQ-002 AC-3 | High | 1 | Passed |  |
| REQ-003 AC-1 | High | 5 | Passed |  |
| REQ-003 AC-2 | High | 5 | Passed |  |
| REQ-003 AC-3 | High | 5 | Passed |  |
| REQ-003 AC-4 | High | 5 | Passed |  |
| REQ-003 AC-5 | High | 5 | Passed |  |
| REQ-004 AC-1 | Medium | 1 | Passed |  |
| REQ-004 AC-2 | Medium | 1 | Passed |  |
| REQ-005 AC-1 | High | 1 | Passed |  |
| REQ-005 AC-2 | High | 1 | Passed | ETR-003 |
| REQ-005 AC-3 | High | 2 | Passed | ETR-003 |
| REQ-005 AC-4 | High | 1 | Passed |  |
| REQ-005 AC-5 | High | 1 | Passed |  |
| REQ-005 AC-6 | High | 1 | Passed |  |
| REQ-006 AC-1 | Medium | 2 | Passed |  |
| REQ-006 AC-2 | Medium | 1 | Passed |  |
| REQ-006 AC-3 | Medium | 2 | Passed |  |
| REQ-006 AC-4 | Medium | 1 | Passed |  |
| REQ-007 AC-1 | High | 1 | Passed |  |
| REQ-007 AC-2 | High | 1 | Passed |  |
| REQ-007 AC-3 | High | 1 | Passed |  |
| REQ-008 AC-1 | High | 1 | Passed |  |
| REQ-008 AC-2 | High | 3 | Passed |  |
| REQ-008 AC-3 | High | 2 | Passed |  |
| REQ-009 AC-1 | High | 1 | Passed |  |
| REQ-009 AC-2 | High | 1 | Passed |  |
| REQ-009 AC-3 | High | 5 | Passed |  |
| REQ-009 AC-4 | High | 5 | Passed |  |
| REQ-010 AC-1 | High | 5 | Passed |  |
| REQ-010 AC-2 | High | 5 | Passed |  |
| REQ-010 AC-3 | High | 5 | Passed |  |
| REQ-010 AC-4 | High | 1 | Passed |  |
| REQ-011 AC-1 | High | 1 | Passed |  |
| REQ-011 AC-2 | High | 1 | Passed |  |
| REQ-012 AC-1 | High | 1 | Passed |  |
| REQ-012 AC-2 | High | 1 | Passed |  |
| REQ-013 AC-1 | High | 1 | Passed |  |
| REQ-013 AC-2 | High | 1 | Passed |  |
| REQ-013 AC-3 | High | 1 | Passed |  |
| REQ-013 AC-4 | High | 1 | Passed |  |
| REQ-014 AC-1 | Medium | 1 | Passed |  |
| REQ-014 AC-2 | Medium | 1 | Passed |  |
| REQ-014 AC-3 | Medium | 2 | Passed |  |
| REQ-015 AC-1 | Medium | 1 | Passed |  |
| REQ-016 AC-1 | Medium | 1 | Passed |  |
| REQ-016 AC-2 | Medium | 2 | Passed |  |
| REQ-016 AC-3 | Medium | 1 | Passed |  |
| REQ-017 AC-1 | High | 2 | Passed |  |
| REQ-017 AC-2 | High | 2 | Passed |  |
| REQ-018 AC-1 | High | 2 | Passed |  |
| REQ-019 AC-1 | High | 1 | Passed |  |
| REQ-019 AC-2 | High | 1 | Passed |  |
| REQ-020 AC-1 | Medium | 1 | Passed |  |
| REQ-021 AC-1 | Medium | 5 | Passed |  |
| REQ-021 AC-2 | Medium | 1 | Passed |  |
| REQ-021 AC-3 | Medium | 1 | Passed |  |
| REQ-021 AC-4 | Medium | 1 | Passed |  |
| REQ-022 AC-1 | High | 2 | Passed |  |
| REQ-022 AC-2 | High | 1 | Passed |  |
| REQ-023 AC-1 | High | 1 | Passed | ETR-001 |
| REQ-023 AC-2 | High | 1 | Passed | ETR-001 |
| REQ-023 AC-3 | High | 1 | Passed | ETR-001 |
| REQ-024 AC-1 | High | 0 | Manual | TC-TIMER-001 |
| REQ-024 AC-2 | High | 1 | Passed |  |
| REQ-025 AC-1 | High | 2 | Passed |  |
| REQ-026 AC-1 | Medium | 1 | Passed |  |
| REQ-026 AC-2 | Medium | 1 | Passed |  |
| REQ-026 AC-3 | Medium | 1 | Passed |  |
| REQ-026 AC-4 | Medium | 2 | Passed |  |
| REQ-027 AC-1 | Medium | 1 | Passed | ETR-001 |
| REQ-027 AC-2 | Medium | 1 | Passed |  |
| REQ-027 AC-3 | Medium | 1 | Passed | ETR-001 |
| REQ-027 AC-4 | Medium | 1 | Passed |  |
| REQ-028 AC-1 | Medium | 1 | Passed |  |
| REQ-028 AC-2 | Medium | 1 | Passed |  |
| REQ-028 AC-3 | Medium | 1 | Passed |  |
| REQ-029 AC-1 | High | 1 | Passed |  |
| REQ-029 AC-2 | High | 1 | Passed |  |
| REQ-029 AC-3 | High | 1 | Passed |  |
| REQ-030 AC-1 | High | 1 | Passed |  |
| REQ-030 AC-2 | High | 1 | Passed |  |
| REQ-030 AC-3 | High | 1 | Passed |  |
| REQ-031 AC-1 | High | 1 | Passed |  |
| REQ-031 AC-2 | High | 1 | Passed |  |
| REQ-031 AC-3 | High | 1 | Passed |  |
| REQ-031 AC-4 | High | 1 | Passed |  |
| REQ-032 AC-1 | High | 1 | Passed |  |
| REQ-032 AC-2 | High | 1 | Passed |  |
| REQ-032 AC-3 | High | 1 | Passed |  |
| REQ-033 AC-1 | High | 1 | Passed | ETR-003 |
| REQ-033 AC-2 | High | 1 | Passed |  |
| REQ-033 AC-3 | High | 1 | Passed | ETR-003 |
| REQ-034 AC-1 | Medium | 1 | Passed |  |
| REQ-034 AC-2 | Medium | 3 | Passed |  |
| REQ-035 AC-1 | High | 1 | Passed |  |
| REQ-035 AC-2 | High | 2 | Passed |  |
| REQ-035 AC-3 | High | 1 | Passed |  |
| REQ-036 AC-1 | High | 1 | Passed |  |
| REQ-037 AC-1 | High | 2 | Passed |  |
| REQ-037 AC-2 | High | 1 | Passed |  |
| REQ-038 AC-1 | Low | 5 | Passed |  |
| REQ-038 AC-2 | Low | 2 | Passed |  |
| REQ-038 AC-3 | Low | 1 | Passed |  |
| REQ-039 AC-1 | High | 1 | Passed |  |
| REQ-039 AC-2 | High | 1 | Passed |  |
| REQ-039 AC-3 | High | 1 | Passed |  |
| REQ-040 AC-1 | High | 1 | Passed |  |
| REQ-040 AC-2 | High | 1 | Passed |  |
| REQ-040 AC-3 | High | 1 | Passed |  |
| REQ-041 AC-1 | High | 2 | Passed |  |
| REQ-042 AC-1 | High | 1 | Passed |  |
| REQ-042 AC-2 | High | 1 | Passed |  |
| REQ-043 AC-1 | Medium | 1 | Passed |  |
| REQ-043 AC-2 | Medium | 1 | Passed |  |
| REQ-043 AC-3 | Medium | 1 | Passed |  |
| REQ-044 AC-1 | Medium | 1 | Passed |  |
| REQ-044 AC-2 | Medium | 1 | Passed |  |
| REQ-045 AC-1 | Medium | 1 | Passed |  |
| REQ-045 AC-2 | Medium | 1 | Passed |  |
| REQ-045 AC-3 | Medium | 1 | Passed |  |
| REQ-045 AC-4 | Medium | 1 | Passed |  |
| REQ-046 AC-1 | Medium | 1 | Passed |  |
| REQ-046 AC-2 | Medium | 1 | Passed |  |
| REQ-046 AC-3 | Medium | 1 | Passed |  |
| REQ-047 AC-1 | Medium | 2 | Passed |  |
| REQ-047 AC-2 | Medium | 1 | Passed |  |
| REQ-047 AC-3 | Medium | 1 | Passed |  |
| REQ-048 AC-1 | High | 1 | Passed | ETR-002 |
| REQ-048 AC-2 | High | 2 | Passed | ETR-002 |
| REQ-048 AC-3 | High | 0 | Manual | TC-STATS-006 |
| REQ-049 AC-1 | Medium | 1 | Passed | TC-STATS-001 |
| REQ-049 AC-2 | Medium | 1 | Passed | TC-STATS-001 |
| REQ-050 AC-1 | Medium | 1 | Passed | ETR-002 |
| REQ-050 AC-2 | Medium | 2 | Passed | ETR-002 |
| REQ-050 AC-3 | Medium | 1 | Passed | ETR-002 |
| REQ-051 AC-1 | Low | 2 | Passed | ETR-002 |
| REQ-051 AC-2 | Low | 2 | Passed | ETR-002 |
| REQ-052 AC-1 | Low | 1 | Passed |  |
| REQ-052 AC-2 | Low | 1 | Passed |  |
| REQ-053 AC-1 | Medium | 1 | Passed | TC-STATS-002 |
| REQ-053 AC-2 | Medium | 1 | Passed | TC-STATS-002 |
| REQ-054 AC-1 | High | 1 | Passed |  |
| REQ-054 AC-2 | High | 0 | Manual | TC-UI-005 |
| REQ-054 AC-3 | High | 1 | Passed |  |
| REQ-055 AC-1 | High | 5 | Passed |  |
| REQ-056 AC-1 | High | 0 | Manual | TC-UI-003 |
| REQ-056 AC-2 | High | 1 | Passed |  |
| REQ-056 AC-3 | High | 1 | Passed |  |
| REQ-057 AC-1 | Medium | 1 | Passed | TC-UI-002 |
| REQ-057 AC-2 | Medium | 5 | Passed | TC-UI-001 |
| REQ-058 AC-1 | Medium | 1 | Passed | TC-UI-004 |
| REQ-059 AC-1 | High | 5 | Passed | TC-REL-004 |
| REQ-060 AC-1 | Medium | 0 | Manual | TC-REL-005 |
| REQ-061 AC-1 | Medium | 1 | Passed |  |
| REQ-062 AC-1 | Medium | 1 | Passed |  |
| REQ-063 AC-1 | Medium | 1 | Passed |  |
| REQ-064 AC-1 | Medium | 1 | Passed |  |
| REQ-065 AC-1 | Low | 0 | Manual | TC-REL-006 |
| REQ-066 AC-1 | Low | 1 | Passed |  |

## Manual and exploratory checks: REQ/AC → TC ID

A listed check exists; this matrix does not know whether it has been executed.

| REQ / AC | Check ID | Kind | Reason |
|---|---|---|---|
| REQ-005 AC-2 | ETR-003 | Supplement | EXP-03: rapid restart |
| REQ-005 AC-3 | ETR-003 | Supplement | EXP-03: rapid restart |
| REQ-023 AC-1 | ETR-001 | Supplement | EXP-01: timer start under unusual actions |
| REQ-023 AC-2 | ETR-001 | Supplement | EXP-01: timer start under unusual actions |
| REQ-023 AC-3 | ETR-001 | Supplement | EXP-01: timer start under unusual actions |
| REQ-024 AC-1 | TC-TIMER-001 | Only manual | Real-time accuracy needs a real clock |
| REQ-027 AC-1 | ETR-001 | Supplement | EXP-01: pause under unusual actions |
| REQ-027 AC-3 | ETR-001 | Supplement | EXP-01: pause under unusual actions |
| REQ-033 AC-1 | ETR-003 | Supplement | EXP-03: input after the end of a game |
| REQ-033 AC-3 | ETR-003 | Supplement | EXP-03: input after the end of a game |
| REQ-048 AC-1 | ETR-002 | Supplement | EXP-04: statistics file |
| REQ-048 AC-2 | ETR-002 | Supplement | EXP-04: statistics file |
| REQ-048 AC-3 | TC-STATS-006 | Only manual | The network has to be switched off on a physical computer |
| REQ-049 AC-1 | TC-STATS-001 | Supplement | Real file in the user profile |
| REQ-049 AC-2 | TC-STATS-001 | Supplement | Real file in the user profile |
| REQ-050 AC-1 | ETR-002 | Supplement | EXP-04: damaged statistics file |
| REQ-050 AC-2 | ETR-002 | Supplement | EXP-04: damaged statistics file |
| REQ-050 AC-3 | ETR-002 | Supplement | EXP-04: damaged statistics file |
| REQ-051 AC-1 | ETR-002 | Supplement | EXP-04: partly invalid statistics file |
| REQ-051 AC-2 | ETR-002 | Supplement | EXP-04: partly invalid statistics file |
| REQ-053 AC-1 | TC-STATS-002 | Supplement | Real read-only folder |
| REQ-053 AC-2 | TC-STATS-002 | Supplement | Real read-only folder |
| REQ-054 AC-2 | TC-UI-005 | Only manual | A person judges whether the selection is visually distinct |
| REQ-056 AC-1 | TC-UI-003 | Only manual | A person judges whether cell kinds look different |
| REQ-057 AC-1 | TC-UI-002 | Supplement | Resizing through the operating system |
| REQ-057 AC-2 | TC-UI-001 | Supplement | Physical display and system scaling |
| REQ-058 AC-1 | TC-UI-004 | Supplement | Usability with new players |
| REQ-059 AC-1 | TC-REL-004 | Supplement | Long session on a physical computer |
| REQ-060 AC-1 | TC-REL-005 | Only manual | Response time depends on real hardware |
| REQ-065 AC-1 | TC-REL-006 | Only manual | Needs a temporary change of the code |

## Requirements without automated tests

| REQ | Title | Priority | Status | Note |
|---|---|---|---|---|
| REQ-060 | Response time | Medium | Manual | Response time: manual measurement on target platforms before release. |
| REQ-065 | Extensible levels | Low | Manual | Extensibility: verified through code review when adding difficulty levels. |

## Requirements with a single test

REQ-004 (Medium), REQ-020 (Medium), REQ-058 (Medium), REQ-061 (Medium), REQ-062 (Medium), REQ-063 (Medium)

## Tests per requirement

### REQ-001 · Difficulty levels

| Test | Level | Status |
|---|---|---|
| Should create a playable game using the selected difficulty (`core.GameTest.publicConstructorCreatesPlayableGame`) | Unit | passed |
| AC-2: Should create a matching game configuration for every difficulty [HARD] (`model.DifficultyTest.everyDifficultyCreatesConfig`) | Unit | passed |
| AC-2: Should create a matching game configuration for every difficulty [EASY] (`model.DifficultyTest.everyDifficultyCreatesConfig`) | Unit | passed |
| AC-2: Should create a matching game configuration for every difficulty [GOD] (`model.DifficultyTest.everyDifficultyCreatesConfig`) | Unit | passed |
| AC-2: Should create a matching game configuration for every difficulty [EXPERT] (`model.DifficultyTest.everyDifficultyCreatesConfig`) | Unit | passed |
| AC-2: Should create a matching game configuration for every difficulty [MEDIUM] (`model.DifficultyTest.everyDifficultyCreatesConfig`) | Unit | passed |
| Should have the expected parameters for every difficulty [2] MEDIUM (`model.DifficultyTest.everyDifficultyHasExpectedParameters`) | Unit | passed |
| Should have the expected parameters for every difficulty [3] HARD (`model.DifficultyTest.everyDifficultyHasExpectedParameters`) | Unit | passed |
| Should have the expected parameters for every difficulty [5] GOD (`model.DifficultyTest.everyDifficultyHasExpectedParameters`) | Unit | passed |
| Should have the expected parameters for every difficulty [1] EASY (`model.DifficultyTest.everyDifficultyHasExpectedParameters`) | Unit | passed |
| Should have the expected parameters for every difficulty [4] EXPERT (`model.DifficultyTest.everyDifficultyHasExpectedParameters`) | Unit | passed |
| AC-1: Should have valid parameters for every difficulty [EXPERT] (`model.DifficultyTest.everyDifficultyHasValidParameters`) | Unit | passed |
| AC-1: Should have valid parameters for every difficulty [GOD] (`model.DifficultyTest.everyDifficultyHasValidParameters`) | Unit | passed |
| AC-1: Should have valid parameters for every difficulty [MEDIUM] (`model.DifficultyTest.everyDifficultyHasValidParameters`) | Unit | passed |
| AC-1: Should have valid parameters for every difficulty [HARD] (`model.DifficultyTest.everyDifficultyHasValidParameters`) | Unit | passed |
| AC-1: Should have valid parameters for every difficulty [EASY] (`model.DifficultyTest.everyDifficultyHasValidParameters`) | Unit | passed |
| AC-3: Should offer exactly five levels in the order of the SRS (`model.DifficultyTest.offersFiveLevelsInOrder`) | Unit | passed |
| Should return the expected title for every difficulty [2] MEDIUM (`model.DifficultyTest.returnsExpectedTitle`) | Unit | passed |
| Should return the expected title for every difficulty [4] EXPERT (`model.DifficultyTest.returnsExpectedTitle`) | Unit | passed |
| Should return the expected title for every difficulty [3] HARD (`model.DifficultyTest.returnsExpectedTitle`) | Unit | passed |
| Should return the expected title for every difficulty [1] EASY (`model.DifficultyTest.returnsExpectedTitle`) | Unit | passed |
| Should return the expected title for every difficulty [5] GOD (`model.DifficultyTest.returnsExpectedTitle`) | Unit | passed |
| Should create a valid configuration for every difficulty [5] GOD (`model.GameConfigTest.createsValidConfigForEveryDifficulty`) | Unit | passed |
| Should create a valid configuration for every difficulty [3] HARD (`model.GameConfigTest.createsValidConfigForEveryDifficulty`) | Unit | passed |
| Should create a valid configuration for every difficulty [4] EXPERT (`model.GameConfigTest.createsValidConfigForEveryDifficulty`) | Unit | passed |
| Should create a valid configuration for every difficulty [1] EASY (`model.GameConfigTest.createsValidConfigForEveryDifficulty`) | Unit | passed |
| Should create a valid configuration for every difficulty [2] MEDIUM (`model.GameConfigTest.createsValidConfigForEveryDifficulty`) | Unit | passed |
| Should use difficulty time limit by default (`session.GameSessionTest.usesDifficultyTimeLimitByDefault`) | Unit | passed |
| REQ-054 AC-1: Should display difficulty information (`ui.MainMenuViewTest.displaysDifficultyInformation`) | UI | passed |

### REQ-002 · Difficulty selection

| Test | Level | Status |
|---|---|---|
| Should create difficulty selection buttons (`ui.MainMenuViewTest.createsDifficultyButtons`) | UI | passed |
| AC-3: Should remove previous difficulty selection (`ui.MainMenuViewTest.removesPreviousDifficultySelection`) | UI | passed |
| AC-2: Should select game difficulty (`ui.MainMenuViewTest.selectsGameDifficulty`) | UI | passed |
| AC-1: no level is selected after the application starts (`ui.ScreenAcceptanceTest.noLevelSelectedAtStart`) | UI | passed |

### REQ-003 · Starting a new game

| Test | Level | Status |
|---|---|---|
| Should initialize a new game in PLAYING state (`core.GameTest.newGameIsPlayingAndNotStarted`) | Unit | passed |
| Should create a playable game using the selected difficulty (`core.GameTest.publicConstructorCreatesPlayableGame`) | Unit | passed |
| Should play the first move and navigate between screens (`smoke.CoreFlowSmokeTest.shouldNavigateThroughCoreFlow`) | Smoke | passed |
| REQ-058 AC-1: Should start game with selected difficulty (`ui.MainMenuViewTest.startsGameWithSelectedDifficulty`) | UI | passed |
| Should start game with selected difficulty (`ui.MinesweeperControllerTest.startsGameWithSelectedDifficulty`) | UI | passed |
| REQ-003 AC-1, AC-2, AC-3, AC-4, AC-5, REQ-038 AC-1: new game screen [EASY] (`ui.ScreenAcceptanceTest.newGameScreen`) | UI | passed |
| REQ-003 AC-1, AC-2, AC-3, AC-4, AC-5, REQ-038 AC-1: new game screen [EXPERT] (`ui.ScreenAcceptanceTest.newGameScreen`) | UI | passed |
| REQ-003 AC-1, AC-2, AC-3, AC-4, AC-5, REQ-038 AC-1: new game screen [MEDIUM] (`ui.ScreenAcceptanceTest.newGameScreen`) | UI | passed |
| REQ-003 AC-1, AC-2, AC-3, AC-4, AC-5, REQ-038 AC-1: new game screen [HARD] (`ui.ScreenAcceptanceTest.newGameScreen`) | UI | passed |
| REQ-003 AC-1, AC-2, AC-3, AC-4, AC-5, REQ-038 AC-1: new game screen [GOD] (`ui.ScreenAcceptanceTest.newGameScreen`) | UI | passed |

### REQ-004 · No start without a selected level

| Test | Level | Status |
|---|---|---|
| AC-1, AC-2: Should not start game without selected difficulty (`ui.MainMenuViewTest.doesNotStartGameWithoutDifficulty`) | UI | passed |

### REQ-005 · Restarting the game

| Test | Level | Status |
|---|---|---|
| AC-4: a new layout is generated at the first move after restart (`core.BoardRulesAcceptanceTest.restartGeneratesNewLayout`) | Unit | passed |
| AC-1: Should reset all cells and counters when restarted (`core.BoardStateTest.shouldResetEverythingWhenStartedAgain`) | Unit | passed |
| Should return to PLAYING state when restarting after timeout (`core.GameTest.restartAfterTimeoutReturnsToPlaying`) | Unit | passed |
| Should return to PLAYING state when restarting after winning (`core.GameTest.restartAfterWinningReturnsToPlaying`) | Unit | passed |
| Should reset the game when starting a new game (`core.GameTest.startBeginsNewGame`) | Unit | passed |
| Should allow playing again after defeat (`flow.GameResultFlowTest.shouldAllowPlayingAgainAfterDefeat`) | Integration | passed |
| REQ-037 AC-1, REQ-026 AC-4: Should restart game after defeat (`flow.GameResultFlowTest.shouldRestartGameAfterDefeat`) | Integration | passed |
| REQ-005 AC-3, REQ-026 AC-4, REQ-037 AC-1: Should restart game after victory (`flow.GameResultFlowTest.shouldRestartGameAfterVictory`) | Integration | passed |
| Should restore the initial time and notify the listener on reset (`session.CountdownTimerTest.resetRestoresInitialTimeAndNotifies`) | Unit | passed |
| Restarting a session stores every completed game (`session.GameSessionStatsIntegrationTest.restartInsideOneSessionStoresEveryFinishedGame`) | Integration | passed |
| Should allow recording the next result after restart (`session.GameSessionTest.restartAllowsRecordingNextResult`) | Unit | passed |
| Should clear pause state when restarting during pause (`session.GameSessionTest.restartDuringPauseClearsPause`) | Unit | passed |
| Should notify board change after restart (`session.GameSessionTest.restartNotifiesBoardChanged`) | Unit | passed |
| Should notify remaining bombs after restart (`session.GameSessionTest.restartNotifiesRemainingBombsChanged`) | Unit | passed |
| AC-2: Should reset timer, board and pause on restart (`session.GameSessionTest.restartResetsTimerBoardAndPause`) | Unit | passed |
| REQ-005 AC-6, REQ-043 AC-1: Should not record result when restarting unfinished game (`session.GameSessionTest.restartingUnfinishedGameDoesNotRecordResult`) | Unit | passed |
| Should allow repeated restart clicks (`ui.FaceButtonTest.allowsRepeatedRestartClicks`) | UI | passed |
| AC-5: Should ignore secondary mouse click (`ui.FaceButtonTest.ignoresSecondaryClick`) | UI | passed |
| Should invoke restart action on primary click (`ui.FaceButtonTest.invokesRestartActionOnPrimaryClick`) | UI | passed |
| Should not show result after restart (`ui.GameScreenTest.doesNotShowResultAfterRestart`) | UI | passed |
| Should hide result overlay after restart (`ui.GameScreenTest.hidesResultOverlayAfterRestart`) | UI | passed |
| Should show playing face after restart (`ui.GameScreenTest.restoresPlayingFaceAfterRestart`) | UI | passed |
| Should execute play again action (`ui.ResultOverlayTest.executesPlayAgainAction`) | UI | passed |
| AC-3: restart clears the pause, hides the overlays and shows the playing face (`ui.ScreenAcceptanceTest.restartClearsOverlays`) | UI | passed |

### REQ-006 · Return to the main menu

| Test | Level | Status |
|---|---|---|
| Should return to main menu from result screen (`flow.GameResultFlowTest.shouldReturnToMainMenuFromResultScreen`) | Integration | passed |
| Should stop result delay when returning to menu (`flow.GameResultFlowTest.shouldStopResultDelayWhenReturningToMenu`) | Integration | passed |
| REQ-006 AC-3, REQ-043 AC-2: Abandoned unfinished game is not stored (`session.GameSessionStatsIntegrationTest.abandonedGameWritesNothing`) | Integration | passed |
| Should allow disposing session more than once (`session.GameSessionTest.disposeCanBeCalledMultipleTimes`) | Unit | passed |
| AC-2: Should stop timer and ignore input after disposal (`session.GameSessionTest.disposeStopsTimerAndIgnoresInput`) | Unit | passed |
| Should play the first move and navigate between screens (`smoke.CoreFlowSmokeTest.shouldNavigateThroughCoreFlow`) | Smoke | passed |
| Should not show result after returning to menu (`ui.GameScreenTest.doesNotShowResultAfterReturningToMenu`) | UI | passed |
| Should execute main menu action (`ui.ResultOverlayTest.executesMainMenuAction`) | UI | passed |
| AC-1, AC-3, AC-4: «Back to menu» leaves the game unrecorded and another can start (`ui.ScreenAcceptanceTest.backToMenuAndStartAgain`) | UI | passed |
| REQ-006 AC-1, REQ-037 AC-2: «Main Menu» on the result screen opens the menu (`ui.ScreenAcceptanceTest.mainMenuFromResult`) | UI | passed |

### REQ-007 · Neighbouring cells

| Test | Level | Status |
|---|---|---|
| Should have symmetric neighboring relationships (`core.BoardGeometryPropertyTest.shouldHaveSymmetricNeighbors`) | Property | passed |
| Should return only valid neighboring coordinates (`core.BoardGeometryPropertyTest.shouldReturnOnlyValidNeighbors`) | Property | passed |
| AC-3: Should return eight neighbors without the center cell (`core.BoardGeometryTest.shouldReturnEightNeighborsForCenterWithoutItself`) | Unit | passed |
| AC-2: Should return five neighbors for an edge cell (`core.BoardGeometryTest.shouldReturnFiveNeighborsForEdge`) | Unit | passed |
| AC-1: Should return three neighbors for a corner cell (`core.BoardGeometryTest.shouldReturnThreeNeighborsForCorner`) | Unit | passed |

### REQ-008 · Cell states

| Test | Level | Status |
|---|---|---|
| REQ-008 AC-3, REQ-032 AC-2: time-out shows mines and wrong flags without an exploded mine (`core.BoardRulesAcceptanceTest.timeoutHasNoExplodedMine`) | Unit | passed |
| Should ignore cells without flags when marking wrong flags (`core.BoardStateTest.shouldIgnoreCellsWithoutFlagsWhenMarkingWrongFlags`) | Unit | passed |
| Should mark a cell as exploded regardless of its previous state (`core.BoardStateTest.shouldMarkCellAsExplodedRegardlessOfPreviousState`) | Unit | passed |
| Should mark an incorrect flag as a wrong flag (`core.BoardStateTest.shouldMarkIncorrectFlagAsWrongFlag`) | Unit | passed |
| REQ-008 AC-2, REQ-020 AC-1: Should not allow flagging an opened cell (`core.BoardStateTest.shouldNotFlagOpenedCell`) | Unit | passed |
| REQ-008 AC-2: Should not open a flagged cell (`core.BoardStateTest.shouldNotOpenFlaggedCell`) | Unit | passed |
| REQ-008 AC-2: Should place and remove a flag (`core.BoardStateTest.shouldPlaceAndRemoveFlag`) | Unit | passed |
| Should preserve a flag on an opened bomb (`core.BoardStateTest.shouldPreserveFlagOnOpenedBomb`) | Unit | passed |
| AC-1: Should start with all cells closed and zero counters (`core.BoardStateTest.shouldStartWithAllCellsClosedAndZeroCounters`) | Unit | passed |
| REQ-008 AC-3, REQ-031 AC-3: Should mark an incorrectly placed flag after losing (`core.GameTest.wrongFlagIsMarkedAfterLoss`) | Unit | passed |

### REQ-009 · Number and placement of mines

| Test | Level | Status |
|---|---|---|
| AC-4: 20 layouts are not all the same [GOD] (`core.BoardRulesAcceptanceTest.layoutsDiffer`) | Unit | passed |
| AC-4: 20 layouts are not all the same [EXPERT] (`core.BoardRulesAcceptanceTest.layoutsDiffer`) | Unit | passed |
| AC-4: 20 layouts are not all the same [MEDIUM] (`core.BoardRulesAcceptanceTest.layoutsDiffer`) | Unit | passed |
| AC-4: 20 layouts are not all the same [EASY] (`core.BoardRulesAcceptanceTest.layoutsDiffer`) | Unit | passed |
| AC-4: 20 layouts are not all the same [HARD] (`core.BoardRulesAcceptanceTest.layoutsDiffer`) | Unit | passed |
| AC-3: mines leave room for the safe area [MEDIUM] (`core.BoardRulesAcceptanceTest.minesLeaveRoomForSafeArea`) | Unit | passed |
| AC-3: mines leave room for the safe area [EASY] (`core.BoardRulesAcceptanceTest.minesLeaveRoomForSafeArea`) | Unit | passed |
| AC-3: mines leave room for the safe area [EXPERT] (`core.BoardRulesAcceptanceTest.minesLeaveRoomForSafeArea`) | Unit | passed |
| AC-3: mines leave room for the safe area [HARD] (`core.BoardRulesAcceptanceTest.minesLeaveRoomForSafeArea`) | Unit | passed |
| AC-3: mines leave room for the safe area [GOD] (`core.BoardRulesAcceptanceTest.minesLeaveRoomForSafeArea`) | Unit | passed |
| Should contain the correct number of bombs (`core.BombMapPropertyTest.shouldContainCorrectNumberOfBombs`) | Property | passed |
| Should reject an incorrect bomb count (`core.BombMapPropertyTest.shouldRejectIncorrectBombCount`) | Property | passed |
| Should reject an incorrect number of placed bombs (`core.BombMapTest.shouldRejectIncorrectNumberOfPlacedBombs`) | Unit | passed |
| Should keep the first click safe and generate the exact bomb count for every difficulty [4] EXPERT (`core.GameTest.firstClickIsAlwaysSafeAndBombCountIsExact`) | Unit | passed |
| Should keep the first click safe and generate the exact bomb count for every difficulty [2] MEDIUM (`core.GameTest.firstClickIsAlwaysSafeAndBombCountIsExact`) | Unit | passed |
| Should keep the first click safe and generate the exact bomb count for every difficulty [5] GOD (`core.GameTest.firstClickIsAlwaysSafeAndBombCountIsExact`) | Unit | passed |
| Should keep the first click safe and generate the exact bomb count for every difficulty [1] EASY (`core.GameTest.firstClickIsAlwaysSafeAndBombCountIsExact`) | Unit | passed |
| Should keep the first click safe and generate the exact bomb count for every difficulty [3] HARD (`core.GameTest.firstClickIsAlwaysSafeAndBombCountIsExact`) | Unit | passed |
| AC-1, AC-2: Should place the correct number of bombs (`core.RandomBombPlacementPropertyTest.shouldPlaceCorrectNumberOfBombs`) | Property | passed |
| Should reject excessive bomb count (`core.RandomBombPlacementPropertyTest.shouldRejectExcessiveBombCount`) | Property | passed |
| Should accept the maximum number of bombs outside the safe area (`core.RandomBombPlacementTest.acceptsExactlyAsManyBombsAsFitOutsideSafeArea`) | Unit | passed |
| Should reject a bomb count exceeding the available safe-area cells (`core.RandomBombPlacementTest.failsWhenBombsDoNotFitOutsideSafeArea`) | Unit | passed |
| Should distribute bombs randomly instead of selecting the first available cells (`core.RandomBombPlacementTest.layoutIsShuffledNotJustFirstFreeCells`) | Unit | passed |
| Should place exactly the requested number of bombs within the board (`core.RandomBombPlacementTest.placesExactlyRequestedNumberOfBombs`) | Unit | passed |
| Should accept the maximum allowed bomb count (`model.GameConfigTest.acceptsMaximumBombCountAllowedByConfig`) | Unit | passed |
| Should reject a bomb count equal to the cell count [3] "1", "1", "1" (`model.GameConfigTest.rejectsBombCountEqualToCellCount`) | Unit | passed |
| Should reject a bomb count equal to the cell count [2] "2", "2", "4" (`model.GameConfigTest.rejectsBombCountEqualToCellCount`) | Unit | passed |
| Should reject a bomb count equal to the cell count [1] "3", "3", "9" (`model.GameConfigTest.rejectsBombCountEqualToCellCount`) | Unit | passed |

### REQ-010 · Safe first move

| Test | Level | Status |
|---|---|---|
| Should include the center coordinate in the safe area (`core.BoardGeometryPropertyTest.shouldIncludeCenterInSafeArea`) | Property | passed |
| Should construct a safe area from a cell and its neighbors (`core.BoardGeometryTest.shouldConstructSafeAreaFromCellAndNeighbors`) | Unit | passed |
| AC-1, AC-2, AC-3: first move is safe and opens an empty cell [HARD] (`core.BoardRulesAcceptanceTest.firstMoveIsSafe`) | Unit | passed |
| AC-1, AC-2, AC-3: first move is safe and opens an empty cell [EXPERT] (`core.BoardRulesAcceptanceTest.firstMoveIsSafe`) | Unit | passed |
| AC-1, AC-2, AC-3: first move is safe and opens an empty cell [MEDIUM] (`core.BoardRulesAcceptanceTest.firstMoveIsSafe`) | Unit | passed |
| AC-1, AC-2, AC-3: first move is safe and opens an empty cell [EASY] (`core.BoardRulesAcceptanceTest.firstMoveIsSafe`) | Unit | passed |
| AC-1, AC-2, AC-3: first move is safe and opens an empty cell [GOD] (`core.BoardRulesAcceptanceTest.firstMoveIsSafe`) | Unit | passed |
| AC-4: flags placed before the first move do not break the layout (`core.BoardRulesAcceptanceTest.flagsBeforeFirstMove`) | Unit | passed |
| Should keep the safe area free of bombs (`core.BombMapPropertyTest.shouldKeepSafeAreaFreeOfBombs`) | Property | passed |
| Should keep cell content hidden before the first click (`core.GameTest.contentIsHiddenBeforeFirstClick`) | Unit | passed |
| Should keep the first click safe and generate the exact bomb count for every difficulty [4] EXPERT (`core.GameTest.firstClickIsAlwaysSafeAndBombCountIsExact`) | Unit | passed |
| Should keep the first click safe and generate the exact bomb count for every difficulty [2] MEDIUM (`core.GameTest.firstClickIsAlwaysSafeAndBombCountIsExact`) | Unit | passed |
| Should keep the first click safe and generate the exact bomb count for every difficulty [5] GOD (`core.GameTest.firstClickIsAlwaysSafeAndBombCountIsExact`) | Unit | passed |
| Should keep the first click safe and generate the exact bomb count for every difficulty [1] EASY (`core.GameTest.firstClickIsAlwaysSafeAndBombCountIsExact`) | Unit | passed |
| Should keep the first click safe and generate the exact bomb count for every difficulty [3] HARD (`core.GameTest.firstClickIsAlwaysSafeAndBombCountIsExact`) | Unit | passed |
| Should start the game and reveal content on the first click (`core.GameTest.firstClickStartsGameAndRevealsContent`) | Unit | passed |
| Should use the entire small board as the safe area (`core.GameTest.smallBoardUsesWholeBoardAsSafeArea`) | Unit | passed |
| Should keep the entire safe area free of bombs (`core.RandomBombPlacementTest.keepsSafeAreaFree`) | Unit | passed |

### REQ-011 · Opening a cell

| Test | Level | Status |
|---|---|---|
| Should count an opened cell only once (`core.BoardStateTest.shouldCountOpenedCellOnlyOnce`) | Unit | passed |
| Should open a bomb without counting it as a safe cell (`core.BoardStateTest.shouldOpenBombWithoutCountingItAsSafe`) | Unit | passed |
| Should open a closed cell and increment the safe cell counter (`core.BoardStateTest.shouldOpenClosedCellAndCountIt`) | Unit | passed |
| REQ-011 AC-1: Should open only the clicked numbered cell (`core.GameTest.clickOnNumberOpensOnlyThatCell`) | Unit | passed |
| REQ-011 AC-2, REQ-031 AC-1: Should lose the game and mark the exploded cell when opening a bomb (`core.GameTest.openingBombLosesAndMarksExplodedCell`) | Unit | passed |
| Should notify board change after left click (`session.GameSessionTest.leftClickNotifiesBoardChanged`) | Unit | passed |
| Should play the first move and navigate between screens (`smoke.CoreFlowSmokeTest.shouldNavigateThroughCoreFlow`) | Smoke | passed |
| Should forward cell click events to handler (`ui.BoardViewTest.forwardsClickEvents`) | UI | passed |
| Should handle primary and secondary mouse buttons (`ui.GameScreenTest.handlesSupportedMouseButtons`) | UI | passed |

### REQ-012 · Numeric hint

| Test | Level | Status |
|---|---|---|
| AC-1: numbers of a corner, an edge and an interior cell match the neighbours (`core.BoardRulesAcceptanceTest.numbersOnFixedLayout`) | Unit | passed |
| Should calculate correct neighboring bomb counts (`core.BombMapPropertyTest.shouldCalculateCorrectNeighborBombCounts`) | Property | passed |
| Should assign number one to every neighbor of a central bomb (`core.BombMapTest.shouldAssignNumberOneToEveryNeighborOfCentralBomb`) | Unit | passed |
| Should count all adjacent bombs correctly (`core.BombMapTest.shouldCountAllAdjacentBombsCorrectly`) | Unit | passed |
| Should preserve the total number of bomb-neighbor pairs (`core.BombMapTest.shouldPreserveTotalBombNeighborPairs`) | Unit | passed |
| REQ-011 AC-1: Should open only the clicked numbered cell (`core.GameTest.clickOnNumberOpensOnlyThatCell`) | Unit | passed |
| REQ-056 AC-2: Should display all numbered cell contents (`ui.CellViewTest.displaysAllNumberedContents`) | UI | passed |
| REQ-012 AC-2: Should display empty opened cell without children (`ui.CellViewTest.displaysEmptyOpenedCell`) | UI | passed |

### REQ-013 · Automatic opening of empty areas

| Test | Level | Status |
|---|---|---|
| AC-3: a flagged cell is not opened automatically and keeps the flag (`core.BoardRulesAcceptanceTest.floodFillKeepsFlags`) | Unit | passed |
| Should open all safe cells when clicking an empty area (`core.GameTest.clickOnEmptyAreaOpensEverythingExceptBombAndWins`) | Unit | passed |
| AC-1, AC-2, AC-4: Should flood fill a large 24x24 empty board (`core.GameTest.floodFillHandlesLarge24x24Board`) | Unit | passed |
| Should open a large board using flood fill without stack overflow (`core.GameTest.floodFillOpensLargeBoardWithoutStackOverflow`) | Unit | passed |

### REQ-014 · Opening neighbours around a number (chord)

| Test | Level | Status |
|---|---|---|
| Should count flagged neighbors without counting the cell itself (`core.BoardStateTest.shouldCountFlaggedNeighborsWithoutCountingCellItself`) | Unit | passed |
| Should count only existing neighbors of a corner cell (`core.BoardStateTest.shouldCountOnlyExistingNeighborsOfCornerCell`) | Unit | passed |
| Should not count opened or closed neighbors (`core.BoardStateTest.shouldNotCountOpenedOrClosedNeighbors`) | Unit | passed |
| AC-1: Should open neighbours when the chord has matching flags (`core.GameTest.chordWithMatchingFlagsOpensNeighbours`) | Unit | passed |
| AC-3: Should do nothing when the chord has too few flags (`core.GameTest.chordWithTooFewFlagsDoesNothing`) | Unit | passed |
| AC-3: Should do nothing when the chord has too many flags (`core.GameTest.chordWithTooManyFlagsDoesNothing`) | Unit | passed |
| REQ-014 AC-2: Should lose the game when a chord opens a bomb due to a wrong flag (`core.GameTest.chordWithWrongFlagOpensBombAndLoses`) | Unit | passed |

### REQ-015 · Pressing an opened empty cell

| Test | Level | Status |
|---|---|---|
| Should not open neighbours when clicking an already opened empty cell (`core.GameTest.clickingOpenedEmptyCellDoesNotOpenNeighbours`) | Unit | passed |
| AC-1: pressing an opened empty cell changes neither cells, MINES nor TIME (`session.GameSessionAcceptanceTest.openedEmptyCellPressChangesNothing`) | Integration | passed |

### REQ-016 · A flagged cell cannot be opened

| Test | Level | Status |
|---|---|---|
| REQ-008 AC-2: Should not open a flagged cell (`core.BoardStateTest.shouldNotOpenFlaggedCell`) | Unit | passed |
| AC-1: Should ignore left clicks on flagged cells after the game starts (`core.GameTest.leftClickOnFlagIsIgnoredAfterStart`) | Unit | passed |
| AC-2: Should ignore left clicks on flagged cells before the game starts (`core.GameTest.leftClickOnFlagIsIgnoredBeforeStart`) | Unit | passed |
| REQ-016 AC-2, REQ-023 AC-3: Should not start timer when clicking flagged cell (`session.GameSessionTest.clickingFlaggedCellDoesNotStartTimer`) | Unit | passed |
| REQ-016 AC-3: Should start timer after removing flag and clicking cell (`session.GameSessionTest.removingFlagAllowsFirstLeftClickToStartTimer`) | Unit | passed |

### REQ-017 · Placing a flag

| Test | Level | Status |
|---|---|---|
| REQ-008 AC-2: Should place and remove a flag (`core.BoardStateTest.shouldPlaceAndRemoveFlag`) | Unit | passed |
| REQ-018 AC-1, REQ-021 AC-2: Should toggle a flag and update the remaining bomb count (`core.GameTest.rightClickTogglesFlag`) | Unit | passed |
| REQ-017 AC-1, AC-2: Should place flag without starting timer (`session.GameSessionTest.rightClickPlacesFlagWithoutStartingTimer`) | Unit | passed |
| AC-1, AC-2: Ctrl-click on macOS flags a cell without starting the game (`ui.GameScreenTest.ctrlClickOnMacPlacesFlag`) | UI, Regression | passed |
| Should handle primary and secondary mouse buttons (`ui.GameScreenTest.handlesSupportedMouseButtons`) | UI | passed |

### REQ-018 · Removing a flag

| Test | Level | Status |
|---|---|---|
| REQ-019 AC-2: Should allow another flag after removing an existing flag (`core.BoardStateTest.shouldAllowAnotherFlagAfterRemovingExistingFlag`) | Unit | passed |
| REQ-008 AC-2: Should place and remove a flag (`core.BoardStateTest.shouldPlaceAndRemoveFlag`) | Unit | passed |
| REQ-018 AC-1, REQ-021 AC-2: Should toggle a flag and update the remaining bomb count (`core.GameTest.rightClickTogglesFlag`) | Unit | passed |
| AC-1: Ctrl-click on macOS removes a flag (`ui.GameScreenTest.ctrlClickOnMacRemovesFlag`) | UI, Regression | passed |

### REQ-019 · Flag limit

| Test | Level | Status |
|---|---|---|
| REQ-019 AC-2: Should allow another flag after removing an existing flag (`core.BoardStateTest.shouldAllowAnotherFlagAfterRemovingExistingFlag`) | Unit | passed |
| Should not allow flags when there are no bombs (`core.BoardStateTest.shouldNotAllowFlagsWhenThereAreNoBombs`) | Unit | passed |
| Should not allow more flags than the bomb count (`core.BoardStateTest.shouldNotExceedBombCountWhenPlacingFlags`) | Unit | passed |
| Should not report flag placement when the limit is reached (`core.GameEventsTest.shouldNotReportFlagOverTheLimit`) | Unit | passed |
| REQ-019 AC-1, REQ-021 AC-3: Should prevent placing more flags than the bomb count (`core.GameTest.flagsAreLimitedByBombCount`) | Unit | passed |

### REQ-020 · Flag on an opened cell

| Test | Level | Status |
|---|---|---|
| REQ-008 AC-2, REQ-020 AC-1: Should not allow flagging an opened cell (`core.BoardStateTest.shouldNotFlagOpenedCell`) | Unit | passed |

### REQ-021 · MINES counter

| Test | Level | Status |
|---|---|---|
| Should not change the flag counter when marking a wrong flag (`core.BoardStateTest.shouldNotChangeFlagCounterWhenMarkingWrongFlag`) | Unit, Regression | passed |
| REQ-019 AC-1, REQ-021 AC-3: Should prevent placing more flags than the bomb count (`core.GameTest.flagsAreLimitedByBombCount`) | Unit | passed |
| AC-4: Should preserve the remaining bomb count after losing (`core.GameTest.remainingBombsDoNotChangeAfterLoss`) | Unit, Regression | passed |
| REQ-018 AC-1, REQ-021 AC-2: Should toggle a flag and update the remaining bomb count (`core.GameTest.rightClickTogglesFlag`) | Unit | passed |
| AC-1: MINES starts with the number of mines of the level [GOD] (`session.GameSessionAcceptanceTest.minesStartAtLevelValue`) | Integration | passed |
| AC-1: MINES starts with the number of mines of the level [EXPERT] (`session.GameSessionAcceptanceTest.minesStartAtLevelValue`) | Integration | passed |
| AC-1: MINES starts with the number of mines of the level [EASY] (`session.GameSessionAcceptanceTest.minesStartAtLevelValue`) | Integration | passed |
| AC-1: MINES starts with the number of mines of the level [HARD] (`session.GameSessionAcceptanceTest.minesStartAtLevelValue`) | Integration | passed |
| AC-1: MINES starts with the number of mines of the level [MEDIUM] (`session.GameSessionAcceptanceTest.minesStartAtLevelValue`) | Integration | passed |
| Should notify remaining bombs after restart (`session.GameSessionTest.restartNotifiesRemainingBombsChanged`) | Unit | passed |
| Should clamp negative values to zero (`ui.SevenSegmentDisplayTest.clampsNegativeValues`) | UI | passed |

### REQ-022 · Remaining time display

| Test | Level | Status |
|---|---|---|
| Should restore the initial time and notify the listener on reset (`session.CountdownTimerTest.resetRestoresInitialTimeAndNotifies`) | Unit | passed |
| Should use difficulty time limit by default (`session.GameSessionTest.usesDifficultyTimeLimitByDefault`) | Unit | passed |
| AC-1, AC-2: TIME shows 10:00 on Easy and two-digit seconds (`ui.ScreenAcceptanceTest.timeFormat`) | UI | passed |
| AC-1: TIME shows 150:00 on God (`ui.ScreenAcceptanceTest.timeOnGod`) | UI | passed |
| Should display zero for negative time (`ui.SevenSegmentDisplayTest.clampsNegativeTime`) | UI | passed |
| Should expand display for longer time values (`ui.SevenSegmentDisplayTest.expandsDisplayForLongerTime`) | UI | passed |
| Should format time as minutes and seconds (`ui.SevenSegmentDisplayTest.formatsTimeAsMinutesAndSeconds`) | UI | passed |
| Should render time with colon separator (`ui.SevenSegmentDisplayTest.rendersTimeWithColon`) | UI | passed |

### REQ-023 · Timer start

| Test | Level | Status |
|---|---|---|
| Should ignore timeout before the first click (`core.GameTest.timeoutBeforeFirstClickIsIgnored`) | Unit | passed |
| AC-2: placing and removing flags does not start the timer (`session.GameSessionAcceptanceTest.flagsDoNotStartTimer`) | Integration | passed |
| REQ-016 AC-2, REQ-023 AC-3: Should not start timer when clicking flagged cell (`session.GameSessionTest.clickingFlaggedCellDoesNotStartTimer`) | Unit | passed |
| Should start timer and enable pause on first left click (`session.GameSessionTest.firstLeftClickStartsTimerAndEnablesPause`) | Unit | passed |
| REQ-016 AC-3: Should start timer after removing flag and clicking cell (`session.GameSessionTest.removingFlagAllowsFirstLeftClickToStartTimer`) | Unit | passed |
| REQ-017 AC-1, AC-2: Should place flag without starting timer (`session.GameSessionTest.rightClickPlacesFlagWithoutStartingTimer`) | Unit | passed |
| Should not restart timer on subsequent left click (`session.GameSessionTest.subsequentLeftClickDoesNotRestartTimer`) | Unit | passed |
| AC-1: Should not start timer before first left click (`session.GameSessionTest.timerDoesNotRunBeforeFirstLeftClick`) | Unit | passed |

### REQ-024 · Countdown

| Test | Level | Status |
|---|---|---|
| Should count real elapsed time (`e2e.FullGameE2ETest.shouldCountRealElapsedTime`) | E2E | passed |
| Should expire exactly once at zero and stop the ticker (`session.CountdownTimerTest.expiresOnceAtZeroAndStopsTicker`) | Unit | passed |
| Should report the remaining time after every tick (`session.CountdownTimerTest.reportsRemainingTimeAfterEveryTick`) | Unit | passed |
| AC-2: Should count down and report every second (`session.GameSessionTest.timerCountsDownAndReportsEverySecond`) | Unit | passed |
| Should execute tick action after starting (`ui.FxTickerTest.executesTickAfterStarting`) | UI | passed |

### REQ-025 · Timer stop on completion

| Test | Level | Status |
|---|---|---|
| Should prevent further countdown notifications after stopping (`session.CountdownTimerTest.stopPreventsFurtherTicks`) | Unit | passed |
| AC-1: TIME does not change after the game ends [LOST_BOMB] (`session.GameSessionAcceptanceTest.timeFrozenAfterEnd`) | Integration | passed |
| AC-1: TIME does not change after the game ends [WON] (`session.GameSessionAcceptanceTest.timeFrozenAfterEnd`) | Integration | passed |
| REQ-031 AC-4: Should record loss once and stop timer (`session.GameSessionTest.lossIsRecordedOnceAndStopsTimer`) | Unit | passed |
| Should stop timer (`ui.FxTickerTest.stopsTimer`) | UI | passed |

### REQ-026 · Pause availability

| Test | Level | Status |
|---|---|---|
| REQ-037 AC-1, REQ-026 AC-4: Should restart game after defeat (`flow.GameResultFlowTest.shouldRestartGameAfterDefeat`) | Integration | passed |
| REQ-005 AC-3, REQ-026 AC-4, REQ-037 AC-1: Should restart game after victory (`flow.GameResultFlowTest.shouldRestartGameAfterVictory`) | Integration | passed |
| Should notify pause unavailable after finishing (`session.GameSessionTest.finishingNotifiesPauseUnavailable`) | Unit | passed |
| Should start timer and enable pause on first left click (`session.GameSessionTest.firstLeftClickStartsTimerAndEnablesPause`) | Unit | passed |
| REQ-026 AC-3, REQ-033 AC-2: Should make pause unavailable after game ends (`session.GameSessionTest.pauseIsUnavailableAfterGameEnds`) | Unit | passed |
| Should notify that pause is unavailable after restart (`session.GameSessionTest.restartNotifiesPauseAvailabilityChanged`) | Unit | passed |
| AC-1, AC-2: Should update pause availability (`ui.GameScreenTest.updatesPauseAvailability`) | UI | passed |

### REQ-027 · Pausing the game

| Test | Level | Status |
|---|---|---|
| AC-4: Should pause game successfully (`flow.PauseResumeFlowTest.shouldPauseGameSuccessfully`) | Integration | passed |
| Should stop game timer while paused (`flow.PauseResumeFlowTest.shouldStopGameTimerWhilePaused`) | Integration | passed |
| Should pause countdown and resume from the remaining time (`session.CountdownTimerTest.pausedTimerDoesNotCount`) | Unit | passed |
| REQ-027 AC-1, AC-3, REQ-028 AC-2, AC-3: Should stop timer and block clicks while paused (`session.GameSessionTest.pauseStopsTimerAndBlocksClicksUntilResume`) | Unit | passed |
| Should clear pause state when restarting during pause (`session.GameSessionTest.restartDuringPauseClearsPause`) | Unit | passed |
| Should pause timer (`ui.FxTickerTest.pausesTimer`) | UI | passed |
| Should pause and resume game using pause button (`ui.GameScreenTest.togglesPauseUsingButton`) | UI | passed |
| Should consume mouse events (`ui.PauseOverlayTest.consumesMouseEvents`) | UI | passed |
| Should display paused label (`ui.PauseOverlayTest.displaysPausedLabel`) | UI | passed |
| AC-2: the pause overlay covers the whole board (`ui.ScreenAcceptanceTest.overlayCoversBoard`) | UI | passed |

### REQ-028 · Resuming the game

| Test | Level | Status |
|---|---|---|
| AC-1: Should resume game successfully (`flow.PauseResumeFlowTest.shouldResumeGameSuccessfully`) | Integration | passed |
| Should pause countdown and resume from the remaining time (`session.CountdownTimerTest.pausedTimerDoesNotCount`) | Unit | passed |
| REQ-027 AC-1, AC-3, REQ-028 AC-2, AC-3: Should stop timer and block clicks while paused (`session.GameSessionTest.pauseStopsTimerAndBlocksClicksUntilResume`) | Unit | passed |
| Should resume paused timer (`ui.FxTickerTest.resumesPausedTimer`) | UI | passed |
| Should pause and resume game using pause button (`ui.GameScreenTest.togglesPauseUsingButton`) | UI | passed |
| Should initialize hidden pause overlay (`ui.PauseOverlayTest.initializesHiddenOverlay`) | UI | passed |

### REQ-029 · Elapsed time

| Test | Level | Status |
|---|---|---|
| Should count real elapsed time (`e2e.FullGameE2ETest.shouldCountRealElapsedTime`) | E2E | passed |
| Should allow zero elapsed seconds (`session.GameResultTest.shouldAllowZeroElapsedSeconds`) | Unit | passed |
| Should reject negative elapsed time (`session.GameResultTest.shouldThrowExceptionWhenElapsedSecondsIsNegative`) | Unit | passed |
| AC-1, AC-2: a win at 8:20 on Easy takes 100 s, pauses not counted (`session.GameSessionAcceptanceTest.elapsedTimeExcludesPause`) | Integration | passed |
| REQ-029 AC-3, REQ-032 AC-1: Should record timeout as loss (`session.GameSessionTest.timeoutIsRecordedAsLoss`) | Unit | passed |
| Should record win with elapsed time (`session.GameSessionTest.winIsRecordedWithElapsedTime`) | Unit | passed |
| Should record win with zero seconds on first click (`session.GameSessionTest.winningOnFirstClickIsRecordedWithZeroSeconds`) | Unit | passed |

### REQ-030 · Win condition

| Test | Level | Status |
|---|---|---|
| AC-2: Should win without placing any flags (`core.GameTest.winsWithoutPlacingAnyFlags`) | Unit | passed |
| Should complete game successfully (`flow.GameResultFlowTest.shouldCompleteGameSuccessfully`) | Integration | passed |
| Should display victory result after delay (`flow.GameResultFlowTest.shouldDisplayVictoryResultAfterDelay`) | Integration | passed |
| AC-1, AC-3: the win occurs only when the last safe cell is opened (`session.GameSessionAcceptanceTest.winOnLastSafeCell`) | Integration | passed |
| REQ-035 AC-1: Should show won result after delay (`ui.GameScreenTest.showsWonResultAfterDelay`) | UI | passed |

### REQ-031 · Loss by opening a mine

| Test | Level | Status |
|---|---|---|
| AC-2: other mines are revealed and a correct flag stays (`core.BoardRulesAcceptanceTest.lossKeepsCorrectFlags`) | Unit | passed |
| Should ignore cells without flags when marking wrong flags (`core.BoardStateTest.shouldIgnoreCellsWithoutFlagsWhenMarkingWrongFlags`) | Unit | passed |
| Should mark a cell as exploded regardless of its previous state (`core.BoardStateTest.shouldMarkCellAsExplodedRegardlessOfPreviousState`) | Unit | passed |
| Should mark an incorrect flag as a wrong flag (`core.BoardStateTest.shouldMarkIncorrectFlagAsWrongFlag`) | Unit | passed |
| Should open a bomb without counting it as a safe cell (`core.BoardStateTest.shouldOpenBombWithoutCountingItAsSafe`) | Unit | passed |
| Should preserve a flag on an opened bomb (`core.BoardStateTest.shouldPreserveFlagOnOpenedBomb`) | Unit | passed |
| REQ-014 AC-2: Should lose the game when a chord opens a bomb due to a wrong flag (`core.GameTest.chordWithWrongFlagOpensBombAndLoses`) | Unit | passed |
| REQ-011 AC-2, REQ-031 AC-1: Should lose the game and mark the exploded cell when opening a bomb (`core.GameTest.openingBombLosesAndMarksExplodedCell`) | Unit | passed |
| Should reveal all remaining bombs after opening a bomb (`core.GameTest.openingBombRevealsAllRemainingBombs`) | Unit | passed |
| REQ-008 AC-3, REQ-031 AC-3: Should mark an incorrectly placed flag after losing (`core.GameTest.wrongFlagIsMarkedAfterLoss`) | Unit | passed |
| Should complete game with defeat (`flow.GameResultFlowTest.shouldCompleteGameWithDefeat`) | Integration | passed |
| REQ-031 AC-4: Should record loss once and stop timer (`session.GameSessionTest.lossIsRecordedOnceAndStopsTimer`) | Unit | passed |
| REQ-035 AC-2: Should show lost result after delay (`ui.GameScreenTest.showsLostResultAfterDelay`) | UI | passed |

### REQ-032 · Loss by time-out

| Test | Level | Status |
|---|---|---|
| REQ-008 AC-3, REQ-032 AC-2: time-out shows mines and wrong flags without an exploded mine (`core.BoardRulesAcceptanceTest.timeoutHasNoExplodedMine`) | Unit | passed |
| Should return to PLAYING state when restarting after timeout (`core.GameTest.restartAfterTimeoutReturnsToPlaying`) | Unit | passed |
| REQ-034 AC-2: Should preserve the LOST_BOMB state after timeout (`core.GameTest.timeoutAfterLosingDoesNotChangeState`) | Unit | passed |
| Should end the game and reveal bombs when timeout occurs (`core.GameTest.timeoutAfterStartEndsGameAndRevealsBombs`) | Unit | passed |
| REQ-034 AC-1, AC-2: Should preserve the WON state after timeout (`core.GameTest.timeoutAfterWinningDoesNotChangeState`) | Unit | passed |
| Should ignore timeout before the first click (`core.GameTest.timeoutBeforeFirstClickIsIgnored`) | Unit | passed |
| Should reveal all bombs when timeout occurs (`core.GameTest.timeoutRevealsAllBombs`) | Unit | passed |
| Should mark incorrectly placed flags after timeout (`core.GameTest.wrongFlagIsMarkedAfterTimeout`) | Unit | passed |
| Should expire exactly once at zero and stop the ticker (`session.CountdownTimerTest.expiresOnceAtZeroAndStopsTicker`) | Unit | passed |
| REQ-041 AC-1: Timeout is recorded as a game loss (`session.GameSessionStatsIntegrationTest.timeoutIsStoredAsLoss`) | Integration | passed |
| REQ-029 AC-3, REQ-032 AC-1: Should record timeout as loss (`session.GameSessionTest.timeoutIsRecordedAsLoss`) | Unit | passed |
| Should notify board change after timeout (`session.GameSessionTest.timeoutNotifiesBoardChanged`) | Unit | passed |
| REQ-032 AC-3, REQ-035 AC-2: Should show timeout result when time runs out (`ui.GameScreenTest.showsTimeoutResultWhenTimeRunsOut`) | UI | passed |

### REQ-033 · Game completion

| Test | Level | Status |
|---|---|---|
| REQ-034 AC-2: Should ignore clicks after the game is over (`core.GameTest.clicksAreIgnoredAfterGameOver`) | Unit | passed |
| AC-1: Should ignore all input after winning (`core.GameTest.inputIsIgnoredAfterWinning`) | Unit | passed |
| Actions after game completion do not change statistics (`session.GameSessionStatsIntegrationTest.clicksAfterTheGameEndedDoNotChangeStoredResult`) | Integration | passed |
| REQ-026 AC-3, REQ-033 AC-2: Should make pause unavailable after game ends (`session.GameSessionTest.pauseIsUnavailableAfterGameEnds`) | Unit | passed |
| REQ-033 AC-3, REQ-038 AC-2, AC-3: after a loss only restart and menu work (`ui.ScreenAcceptanceTest.afterLossOnlyRestartAndMenu`) | UI | passed |

### REQ-034 · Single outcome

| Test | Level | Status |
|---|---|---|
| REQ-034 AC-2: Should ignore clicks after the game is over (`core.GameTest.clicksAreIgnoredAfterGameOver`) | Unit | passed |
| REQ-034 AC-2: Should preserve the LOST_BOMB state after timeout (`core.GameTest.timeoutAfterLosingDoesNotChangeState`) | Unit | passed |
| REQ-034 AC-1, AC-2: Should preserve the WON state after timeout (`core.GameTest.timeoutAfterWinningDoesNotChangeState`) | Unit | passed |

### REQ-035 · Result message

| Test | Level | Status |
|---|---|---|
| Should display defeat result after delay (`flow.GameResultFlowTest.shouldDisplayDefeatResultAfterDelay`) | Integration | passed |
| Should display victory result after delay (`flow.GameResultFlowTest.shouldDisplayVictoryResultAfterDelay`) | Integration | passed |
| REQ-035 AC-2: Should show lost result after delay (`ui.GameScreenTest.showsLostResultAfterDelay`) | UI | passed |
| REQ-032 AC-3, REQ-035 AC-2: Should show timeout result when time runs out (`ui.GameScreenTest.showsTimeoutResultWhenTimeRunsOut`) | UI | passed |
| REQ-035 AC-1: Should show won result after delay (`ui.GameScreenTest.showsWonResultAfterDelay`) | UI | passed |
| Should display defeat result (`ui.ResultOverlayTest.displaysDefeatResult`) | UI | passed |
| Should display victory result (`ui.ResultOverlayTest.displaysVictoryResult`) | UI | passed |
| Should replace victory result with defeat result (`ui.ResultOverlayTest.replacesVictoryWithDefeat`) | UI | passed |
| REQ-035 AC-3, REQ-036 AC-1: the result appears after 1 s with the elapsed time (`ui.ScreenAcceptanceTest.resultDelayAndTime`) | UI | passed |

### REQ-036 · Time on the result screen

| Test | Level | Status |
|---|---|---|
| Should display defeat result time (`flow.GameResultFlowTest.shouldDisplayDefeatResultTime`) | Integration | passed |
| Should display victory result time (`flow.GameResultFlowTest.shouldDisplayVictoryResultTime`) | Integration | passed |
| Should format elapsed time with leading zeros (`ui.ResultOverlayTest.formatsElapsedTime`) | UI | passed |
| Should format zero elapsed time (`ui.ResultOverlayTest.formatsZeroElapsedTime`) | UI | passed |
| REQ-035 AC-3, REQ-036 AC-1: the result appears after 1 s with the elapsed time (`ui.ScreenAcceptanceTest.resultDelayAndTime`) | UI | passed |

### REQ-037 · Result screen buttons

| Test | Level | Status |
|---|---|---|
| Should allow playing again after defeat (`flow.GameResultFlowTest.shouldAllowPlayingAgainAfterDefeat`) | Integration | passed |
| REQ-037 AC-1, REQ-026 AC-4: Should restart game after defeat (`flow.GameResultFlowTest.shouldRestartGameAfterDefeat`) | Integration | passed |
| REQ-005 AC-3, REQ-026 AC-4, REQ-037 AC-1: Should restart game after victory (`flow.GameResultFlowTest.shouldRestartGameAfterVictory`) | Integration | passed |
| Should return to main menu from result screen (`flow.GameResultFlowTest.shouldReturnToMainMenuFromResultScreen`) | Integration | passed |
| Should display play again button after victory (`ui.ResultOverlayTest.displaysPlayAgainButton`) | UI | passed |
| Should display try again button after defeat (`ui.ResultOverlayTest.displaysTryAgainButton`) | UI | passed |
| Should execute main menu action (`ui.ResultOverlayTest.executesMainMenuAction`) | UI | passed |
| Should execute play again action (`ui.ResultOverlayTest.executesPlayAgainAction`) | UI | passed |
| REQ-006 AC-1, REQ-037 AC-2: «Main Menu» on the result screen opens the menu (`ui.ScreenAcceptanceTest.mainMenuFromResult`) | UI | passed |

### REQ-038 · Face button states

| Test | Level | Status |
|---|---|---|
| Should initialize with playing expression (`ui.FaceButtonTest.initializesPlayingFace`) | UI | passed |
| Should render different final expressions (`ui.FaceButtonTest.rendersDifferentFinalExpressions`) | UI | passed |
| Should render lost expression (`ui.FaceButtonTest.rendersLostFace`) | UI | passed |
| Should render won expression (`ui.FaceButtonTest.rendersWonFace`) | UI | passed |
| Should show playing face after restart (`ui.GameScreenTest.restoresPlayingFaceAfterRestart`) | UI | passed |
| REQ-033 AC-3, REQ-038 AC-2, AC-3: after a loss only restart and menu work (`ui.ScreenAcceptanceTest.afterLossOnlyRestartAndMenu`) | UI | passed |
| REQ-003 AC-1, AC-2, AC-3, AC-4, AC-5, REQ-038 AC-1: new game screen [EASY] (`ui.ScreenAcceptanceTest.newGameScreen`) | UI | passed |
| REQ-003 AC-1, AC-2, AC-3, AC-4, AC-5, REQ-038 AC-1: new game screen [EXPERT] (`ui.ScreenAcceptanceTest.newGameScreen`) | UI | passed |
| REQ-003 AC-1, AC-2, AC-3, AC-4, AC-5, REQ-038 AC-1: new game screen [MEDIUM] (`ui.ScreenAcceptanceTest.newGameScreen`) | UI | passed |
| REQ-003 AC-1, AC-2, AC-3, AC-4, AC-5, REQ-038 AC-1: new game screen [HARD] (`ui.ScreenAcceptanceTest.newGameScreen`) | UI | passed |
| REQ-003 AC-1, AC-2, AC-3, AC-4, AC-5, REQ-038 AC-1: new game screen [GOD] (`ui.ScreenAcceptanceTest.newGameScreen`) | UI | passed |
| AC-2: the won face is shown after a win (`ui.ScreenAcceptanceTest.wonFace`) | UI | passed |

### REQ-039 · Statistics data

| Test | Level | Status |
|---|---|---|
| Other difficulty statistics remain unchanged (`session.GameSessionStatsIntegrationTest.otherDifficultiesStayEmpty`) | Integration | passed |
| AC-2: Should reject best time when wins counter is zero (`stats.DifficultyStatsTest.constructorRejectsBestTimeWithoutWins`) | Unit | passed |
| AC-1: Should reject invalid constructor arguments (`stats.DifficultyStatsTest.constructorRejectsInvalidValues`) | Unit | passed |
| Should have no results when statistics are empty (`stats.DifficultyStatsTest.emptyHasNoResults`) | Unit | passed |
| Should reject negative completion time (`stats.DifficultyStatsTest.negativeSecondsAreRejected`) | Unit | passed |
| Should accept zero completion time (`stats.DifficultyStatsTest.zeroSecondsIsAccepted`) | Unit | passed |
| AC-3: Should maintain independent statistics for each difficulty (`stats.InMemoryStatsRepositoryTest.difficultiesAreIndependent`) | Unit | passed |
| Should return empty statistics for a new repository (`stats.InMemoryStatsRepositoryTest.emptyRepositoryReturnsEmptyStats`) | Unit | passed |
| Should leave best time empty when no wins are recorded (`stats.InMemoryStatsRepositoryTest.lossWithoutWinsLeavesBestTimeEmpty`) | Unit | passed |
| Should reject negative completion time (`stats.InMemoryStatsRepositoryTest.negativeSecondsAreRejected`) | Unit | passed |
| Should accept zero completion time (`stats.InMemoryStatsRepositoryTest.zeroSecondsIsAccepted`) | Unit | passed |
| Should keep difficulty statistics independent (`stats.JsonStatsRepositoryPropertyTest.shouldKeepDifficultyStatisticsIndependent`) | Property | passed |
| Should interpret missing best time as no best time (`stats.JsonStatsRepositoryTest.missingBestTimeMeansNoBestTime`) | Unit | passed |
| Should interpret null best time as no best time (`stats.JsonStatsRepositoryTest.nullBestTimeMeansNoBestTime`) | Unit | passed |
| Should reject invalid win without writing to file (`stats.JsonStatsRepositoryTest.rejectedWinWritesNothing`) | Unit | passed |

### REQ-040 · Recording a win

| Test | Level | Status |
|---|---|---|
| Should accumulate results across application sessions (`e2e.FullGameE2ETest.shouldAccumulateResultsAcrossSessions`) | E2E | passed |
| Should save a played game and show it in statistics (`e2e.FullGameE2ETest.shouldSavePlayedGameAndShowItInStatistics`) | E2E | passed |
| Should record victory only once (`flow.GameResultFlowTest.shouldRecordVictoryOnlyOnce`) | Integration | passed |
| REQ-044 AC-1, REQ-045 AC-4: Should display statistics from completed games (`flow.StatisticsResetFlowTest.displaysStatisticsFromCompletedGames`) | Integration | passed |
| Best completion time changes only when a faster victory occurs (`session.GameSessionStatsIntegrationTest.bestTimeImprovesOnlyWhenTheNewTimeIsBetter`) | Integration | passed |
| Won game is stored with its completion time (`session.GameSessionStatsIntegrationTest.wonGameIsStoredWithItsTime`) | Integration | passed |
| Should record win with elapsed time (`session.GameSessionTest.winIsRecordedWithElapsedTime`) | Unit | passed |
| Should record win with zero seconds on first click (`session.GameSessionTest.winningOnFirstClickIsRecordedWithZeroSeconds`) | Unit | passed |
| Should keep the fastest completion time (`stats.DifficultyStatsTest.withWinKeepsFasterTime`) | Unit | passed |
| AC-2: Should update best time only when improved (`stats.InMemoryStatsRepositoryTest.bestTimeUpdatesOnlyWhenImproved`) | Unit | passed |
| AC-3: Should preserve best time when completion times are equal (`stats.InMemoryStatsRepositoryTest.equalTimeKeepsBestTime`) | Unit | passed |
| AC-1: Should set best time when recording the first win (`stats.InMemoryStatsRepositoryTest.firstWinSetsBestTime`) | Unit | passed |
| Should calculate a new best time after reset (`stats.JsonStatsRepositoryResetTest.bestTimeStartsAgainAfterReset`) | Unit | passed |

### REQ-041 · Recording a loss

| Test | Level | Status |
|---|---|---|
| Should accumulate results across application sessions (`e2e.FullGameE2ETest.shouldAccumulateResultsAcrossSessions`) | E2E | passed |
| Should save a played game and show it in statistics (`e2e.FullGameE2ETest.shouldSavePlayedGameAndShowItInStatistics`) | E2E | passed |
| Should record defeat only once (`flow.GameResultFlowTest.shouldRecordDefeatOnlyOnce`) | Integration | passed |
| REQ-041 AC-1, REQ-048 AC-2: Lost game is stored and survives application restart (`session.GameSessionStatsIntegrationTest.lostGameIsStoredAndSurvivesRestart`) | Integration | passed |
| REQ-041 AC-1: Timeout is recorded as a game loss (`session.GameSessionStatsIntegrationTest.timeoutIsStoredAsLoss`) | Integration | passed |
| REQ-031 AC-4: Should record loss once and stop timer (`session.GameSessionTest.lossIsRecordedOnceAndStopsTimer`) | Unit | passed |
| REQ-029 AC-3, REQ-032 AC-1: Should record timeout as loss (`session.GameSessionTest.timeoutIsRecordedAsLoss`) | Unit | passed |
| Should change only losses when recording a loss (`stats.DifficultyStatsTest.withLossChangesOnlyLosses`) | Unit | passed |
| Should increment only losses when recording a loss (`stats.InMemoryStatsRepositoryTest.lossIncrementsLossesOnly`) | Unit | passed |

### REQ-042 · Counted exactly once

| Test | Level | Status |
|---|---|---|
| Should record defeat only once (`flow.GameResultFlowTest.shouldRecordDefeatOnlyOnce`) | Integration | passed |
| Should record victory only once (`flow.GameResultFlowTest.shouldRecordVictoryOnlyOnce`) | Integration | passed |
| AC-2: restart and leaving after the end do not duplicate the record (`session.GameSessionAcceptanceTest.finishedGameRecordedOnce`) | Integration | passed |
| Actions after game completion do not change statistics (`session.GameSessionStatsIntegrationTest.clicksAfterTheGameEndedDoNotChangeStoredResult`) | Integration | passed |
| AC-1: Random game result is stored exactly once (`session.GameSessionStatsIntegrationTest.randomGameIsStoredExactlyOnce`) | Integration | passed |
| Restarting a session stores every completed game (`session.GameSessionStatsIntegrationTest.restartInsideOneSessionStoresEveryFinishedGame`) | Integration | passed |
| REQ-031 AC-4: Should record loss once and stop timer (`session.GameSessionTest.lossIsRecordedOnceAndStopsTimer`) | Unit | passed |
| Should allow recording the next result after restart (`session.GameSessionTest.restartAllowsRecordingNextResult`) | Unit | passed |
| Should record result only once when ticker continues ticking (`session.GameSessionTest.resultIsRecordedOnlyOnceWhenTickerContinuesTicking`) | Unit | passed |

### REQ-043 · Unfinished games excluded

| Test | Level | Status |
|---|---|---|
| AC-3: closing the application during a game records nothing (`session.GameSessionAcceptanceTest.closingDuringGameRecordsNothing`) | Integration | passed |
| REQ-006 AC-3, REQ-043 AC-2: Abandoned unfinished game is not stored (`session.GameSessionStatsIntegrationTest.abandonedGameWritesNothing`) | Integration | passed |
| Restarting an unfinished game does not store a result (`session.GameSessionStatsIntegrationTest.restartOfAnUnfinishedGameWritesNothing`) | Integration | passed |
| REQ-005 AC-6, REQ-043 AC-1: Should not record result when restarting unfinished game (`session.GameSessionTest.restartingUnfinishedGameDoesNotRecordResult`) | Unit | passed |

### REQ-044 · Opening the statistics screen

| Test | Level | Status |
|---|---|---|
| REQ-044 AC-1, REQ-045 AC-4: Should display statistics from completed games (`flow.StatisticsResetFlowTest.displaysStatisticsFromCompletedGames`) | Integration | passed |
| Should return to main menu from statistics (`flow.StatisticsResetFlowTest.returnsToMainMenuFromStatistics`) | Integration | passed |
| Should play the first move and navigate between screens (`smoke.CoreFlowSmokeTest.shouldNavigateThroughCoreFlow`) | Smoke | passed |
| Should open statistics (`ui.MainMenuViewTest.opensStatistics`) | UI | passed |
| Should display statistics screen (`ui.MinesweeperControllerTest.displaysStatisticsScreen`) | UI | passed |
| AC-2: «Back to menu» on the statistics screen returns to the main menu (`ui.ScreenAcceptanceTest.statisticsBackToMenu`) | UI | passed |
| Should create navigation buttons (`ui.StatisticsViewTest.createsNavigationButtons`) | UI | passed |
| Should execute back action (`ui.StatisticsViewTest.executesBackAction`) | UI | passed |

### REQ-045 · Statistics table

| Test | Level | Status |
|---|---|---|
| Should save a played game and show it in statistics (`e2e.FullGameE2ETest.shouldSavePlayedGameAndShowItInStatistics`) | E2E | passed |
| REQ-044 AC-1, REQ-045 AC-4: Should display statistics from completed games (`flow.StatisticsResetFlowTest.displaysStatisticsFromCompletedGames`) | Integration | passed |
| Should refresh statistics table after reset (`flow.StatisticsResetFlowTest.refreshesStatisticsTableAfterReset`) | Integration | passed |
| AC-1: the table has five level rows without any games (`ui.ScreenAcceptanceTest.fiveRowsWithoutGames`) | UI | passed |
| Should create statistics table headers (`ui.StatisticsViewTest.createsStatisticsTableHeaders`) | UI | passed |
| AC-2: Should display formatted best time (`ui.StatisticsViewTest.displaysFormattedBestTime`) | UI | passed |
| Should display statistics for every difficulty (`ui.StatisticsViewTest.displaysStatisticsForEveryDifficulty`) | UI | passed |
| Should display statistics title (`ui.StatisticsViewTest.displaysStatisticsTitle`) | UI | passed |
| AC-3: Should display unavailable best time (`ui.StatisticsViewTest.displaysUnavailableBestTime`) | UI | passed |

### REQ-046 · Reset confirmation request

| Test | Level | Status |
|---|---|---|
| AC-1, AC-2, AC-3: the reset dialog asks first and Cancel is the default (`ui.ScreenAcceptanceTest.resetDialog`) | UI | passed |
| Should cancel reset in confirmation dialog (`ui.StatisticsViewTest.cancelsResetInConfirmationDialog`) | UI | passed |
| REQ-047 AC-3: Should cancel statistics reset (`ui.StatisticsViewTest.cancelsStatisticsReset`) | UI | passed |
| Should confirm reset in confirmation dialog (`ui.StatisticsViewTest.confirmsResetInConfirmationDialog`) | UI | passed |
| Should reset statistics after confirmation (`ui.StatisticsViewTest.resetsStatisticsAfterConfirmation`) | UI | passed |

### REQ-047 · Performing the reset

| Test | Level | Status |
|---|---|---|
| AC-1: Should clear statistics for all difficulties (`flow.StatisticsResetFlowTest.clearsStatisticsForAllDifficulties`) | Integration | passed |
| Should refresh statistics table after reset (`flow.StatisticsResetFlowTest.refreshesStatisticsTableAfterReset`) | Integration | passed |
| Reset removes previously stored game results (`session.GameSessionStatsIntegrationTest.resetRemovesStoredResultsFromTheFile`) | Integration | passed |
| Should allow recording statistics after reset (`stats.InMemoryStatsRepositoryResetTest.repositoryWorksAfterReset`) | Unit | passed |
| REQ-047 AC-1, REQ-063 AC-1: Should clear statistics for every difficulty (`stats.InMemoryStatsRepositoryResetTest.resetClearsEveryDifficulty`) | Unit | passed |
| Should not change an empty repository when reset (`stats.InMemoryStatsRepositoryResetTest.resetOfAnEmptyRepositoryChangesNothing`) | Unit | passed |
| Should restore empty statistics after reset (`stats.JsonStatsRepositoryPropertyTest.shouldRestoreEmptyStatisticsAfterReset`) | Property | passed |
| Should calculate a new best time after reset (`stats.JsonStatsRepositoryResetTest.bestTimeStartsAgainAfterReset`) | Unit | passed |
| Should clear statistics for every difficulty (`stats.JsonStatsRepositoryResetTest.resetClearsEveryDifficulty`) | Unit | passed |
| REQ-047 AC-2, REQ-048 AC-2: Should persist reset results in the statistics file (`stats.JsonStatsRepositoryResetTest.resetIsStoredInTheFile`) | Unit | passed |
| Should write a valid file when resetting an empty repository (`stats.JsonStatsRepositoryResetTest.resetWithoutAnyDataWritesAValidFile`) | Unit | passed |
| Should start recording results from zero after reset (`stats.JsonStatsRepositoryResetTest.resultsAfterResetStartFromZero`) | Unit | passed |
| REQ-047 AC-3: Should cancel statistics reset (`ui.StatisticsViewTest.cancelsStatisticsReset`) | UI | passed |
| Should reset statistics after confirmation (`ui.StatisticsViewTest.resetsStatisticsAfterConfirmation`) | UI | passed |

### REQ-048 · Persistence between launches

| Test | Level | Status |
|---|---|---|
| Should accumulate results across application sessions (`e2e.FullGameE2ETest.shouldAccumulateResultsAcrossSessions`) | E2E | passed |
| Should keep statistics after the application restarts (`e2e.FullGameE2ETest.shouldKeepStatisticsAfterRestart`) | E2E | passed |
| REQ-041 AC-1, REQ-048 AC-2: Lost game is stored and survives application restart (`session.GameSessionStatsIntegrationTest.lostGameIsStoredAndSurvivesRestart`) | Integration | passed |
| Game results accumulate across application restarts (`session.GameSessionStatsIntegrationTest.resultsAccumulateAcrossRestarts`) | Integration | passed |
| Should restore empty statistics after reset (`stats.JsonStatsRepositoryPropertyTest.shouldRestoreEmptyStatisticsAfterReset`) | Property | passed |
| Should restore recorded losses (`stats.JsonStatsRepositoryPropertyTest.shouldRestoreRecordedLosses`) | Property | passed |
| Should restore recorded wins (`stats.JsonStatsRepositoryPropertyTest.shouldRestoreRecordedWins`) | Property | passed |
| REQ-047 AC-2, REQ-048 AC-2: Should persist reset results in the statistics file (`stats.JsonStatsRepositoryResetTest.resetIsStoredInTheFile`) | Unit | passed |
| Should locate default statistics file inside user home (`stats.JsonStatsRepositoryRobustnessTest.defaultFileIsInsideUserHome`) | Unit | passed |
| Should preserve best time after restart (`stats.JsonStatsRepositoryTest.bestTimeStillImprovesOnlyAfterRestart`) | Unit | passed |
| Should create missing parent directories (`stats.JsonStatsRepositoryTest.createsMissingParentDirectories`) | Unit | passed |
| Should maintain a stable JSON file format (`stats.JsonStatsRepositoryTest.fileFormatIsStable`) | Unit | passed |
| Should leave no temporary files after saving (`stats.JsonStatsRepositoryTest.noTemporaryFilesAreLeftBehind`) | Unit | passed |
| AC-1: Should restore statistics after repository restart (`stats.JsonStatsRepositoryTest.resultsSurviveRestart`) | Unit | passed |

### REQ-049 · First launch without data

| Test | Level | Status |
|---|---|---|
| Should return empty statistics for a new repository (`stats.InMemoryStatsRepositoryTest.emptyRepositoryReturnsEmptyStats`) | Unit | passed |
| Should create missing parent directories (`stats.JsonStatsRepositoryTest.createsMissingParentDirectories`) | Unit | passed |
| AC-1, AC-2: Should start empty without a file and create it on the first write (`stats.JsonStatsRepositoryTest.missingFileGivesEmptyStatsAndCreatesNothing`) | Unit | passed |

### REQ-050 · Damaged statistics data

| Test | Level | Status |
|---|---|---|
| Should preserve backup of damaged file after reset (`stats.JsonStatsRepositoryResetTest.resetAfterDamagedFileKeepsTheBackup`) | Unit | passed |
| Should return empty statistics when all entries are corrupted (`stats.JsonStatsRepositoryRobustnessTest.allDamagedEntriesProduceEmptyStatistics`) | Unit | passed |
| Should report damaged statistics file as warning (`stats.JsonStatsRepositoryRobustnessTest.damagedFileIsReportedAsWarning`) | Unit | passed |
| Should log failure to move damaged file without throwing exception (`stats.JsonStatsRepositoryRobustnessTest.failureToMoveDamagedFileAsideIsLoggedAndDoesNotThrow`) | Unit | passed |
| Should reject best time without recorded wins (`stats.JsonStatsRepositoryTest.bestTimeWithoutWinsIsTreatedAsDamagedFile`) | Unit | passed |
| AC-1, AC-2, AC-3: Should recover from broken JSON and preserve backup (`stats.JsonStatsRepositoryTest.brokenJsonStartsEmptyAndKeepsBackup`) | Unit | passed |
| AC-2: Should preserve previous corrupted file backups (`stats.JsonStatsRepositoryTest.corruptBackupDoesNotOverwritePreviousBackup`) | Unit | passed |
| Should treat an empty file as empty statistics (`stats.JsonStatsRepositoryTest.emptyFileMeansNoDataAndIsLeftInPlace`) | Unit | passed |
| Should retry moving corrupted file when backup already exists (`stats.JsonStatsRepositoryTest.existingBackupNameCausesRetry`) | Unit | passed |
| Should log an error when corrupted file cannot be moved (`stats.JsonStatsRepositoryTest.failedCorruptFileMoveIsLogged`) | Unit | passed |
| Should use unsuffixed name for first backup (`stats.JsonStatsRepositoryTest.firstBackupUsesBaseName`) | Unit | passed |
| Should reject statistics entry with missing losses (`stats.JsonStatsRepositoryTest.missingLossesIsTreatedAsDamagedFile`) | Unit | passed |
| Should reject JSON without statistics object (`stats.JsonStatsRepositoryTest.missingStatsIsTreatedAsDamagedFile`) | Unit | passed |
| Should reject JSON without format version (`stats.JsonStatsRepositoryTest.missingVersionIsTreatedAsDamagedFile`) | Unit | passed |
| Should reject statistics entry with missing wins (`stats.JsonStatsRepositoryTest.missingWinsIsTreatedAsDamagedFile`) | Unit | passed |
| Should retry multiple existing backup names (`stats.JsonStatsRepositoryTest.multipleExistingBackupNamesCauseRetry`) | Unit | passed |
| Should reject negative best completion time (`stats.JsonStatsRepositoryTest.negativeBestTimeIsTreatedAsDamagedFile`) | Unit | passed |
| Should treat negative statistics values as corrupted data (`stats.JsonStatsRepositoryTest.negativeValuesAreTreatedAsDamagedFile`) | Unit | passed |
| Should reject non-object difficulty entry (`stats.JsonStatsRepositoryTest.nonObjectDifficultyEntryIsTreatedAsDamagedFile`) | Unit | passed |
| Should reject non-object statistics field (`stats.JsonStatsRepositoryTest.nonObjectStatsIsTreatedAsDamagedFile`) | Unit | passed |
| Should reject JSON root that is not an object (`stats.JsonStatsRepositoryTest.rootThatIsNotAnObjectIsTreatedAsDamagedFile`) | Unit | passed |
| Should reject best time with incorrect JSON type (`stats.JsonStatsRepositoryTest.wrongBestTimeTypeIsTreatedAsDamagedFile`) | Unit | passed |
| Should reject statistics fields with incorrect types (`stats.JsonStatsRepositoryTest.wrongFieldTypeIsTreatedAsDamagedFile`) | Unit | passed |
| Should reject non-integer format version (`stats.JsonStatsRepositoryTest.wrongVersionTypeIsTreatedAsDamagedFile`) | Unit | passed |

### REQ-051 · Partially invalid data

| Test | Level | Status |
|---|---|---|
| Should keep the original file when the backup cannot be made (`stats.JsonStatsPartialDataAcceptanceTest.failedBackupKeepsOriginalFile`) | Integration, Regression | passed |
| AC-1, AC-2: an invalid Hard entry leaves the other four levels unchanged (`stats.JsonStatsPartialDataAcceptanceTest.invalidHardEntry`) | Integration | passed |
| AC-1, AC-2: valid levels survive a restart without a finished game (`stats.JsonStatsPartialDataAcceptanceTest.validLevelsSurviveRestart`) | Integration, Regression | passed |
| Should return empty statistics when all entries are corrupted (`stats.JsonStatsRepositoryRobustnessTest.allDamagedEntriesProduceEmptyStatistics`) | Unit | passed |
| Should allow missing difficulty entries without recovery (`stats.JsonStatsRepositoryRobustnessTest.missingDifficultyEntryDoesNotTriggerRecovery`) | Unit | passed |
| Should restore valid entries when another entry is corrupted (`stats.JsonStatsRepositoryRobustnessTest.partiallyDamagedFileRestoresValidEntries`) | Unit | passed |
| Should preserve valid statistics for other difficulties (`stats.JsonStatsRepositoryRobustnessTest.validEntriesOfAnotherDifficultyAreKept`) | Unit | passed |
| Should accept missing difficulty entries (`stats.JsonStatsRepositoryTest.missingDifficultyEntriesMeanEmptyStatistics`) | Unit | passed |

### REQ-052 · Unsupported data format version

| Test | Level | Status |
|---|---|---|
| Should preserve unsupported future format versions (`stats.JsonStatsRepositoryTest.unknownFormatVersionIsPreserved`) | Unit | passed |
| AC-1: Should not overwrite unsupported future format (`stats.JsonStatsRepositoryTest.unsupportedVersionCannotBeOverwritten`) | Unit | passed |
| Should clear previously loaded statistics for unsupported version (`stats.JsonStatsRepositoryTest.unsupportedVersionClearsPreviouslyLoadedStats`) | Unit | passed |
| Should log warning for unsupported format version (`stats.JsonStatsRepositoryTest.unsupportedVersionIsLogged`) | Unit | passed |
| AC-2: Should log warning when saving unsupported format (`stats.JsonStatsRepositoryTest.unsupportedVersionSaveIsLogged`) | Unit | passed |

### REQ-053 · Statistics write failure

| Test | Level | Status |
|---|---|---|
| AC-1: Should handle statistics repository failure (`session.GameSessionTest.shouldHandleStatisticsRepositoryFailure`) | Unit | passed |
| Should clear memory and log error when reset save fails (`stats.JsonStatsRepositoryResetTest.failedSaveDuringResetIsLoggedAndMemoryIsStillCleared`) | Unit | passed |
| AC-2: Should log failed save without throwing exception (`stats.JsonStatsRepositoryRobustnessTest.failedSaveIsLoggedAndDoesNotThrow`) | Unit | passed |
| Should delete temporary file when move operation fails (`stats.JsonStatsRepositoryRobustnessTest.temporaryFileIsDeletedWhenMoveFails`) | Unit | passed |
| Should fall back to regular move when atomic move is unsupported (`stats.JsonStatsRepositoryRobustnessTest.unsupportedAtomicMoveFallsBackToRegularMove`) | Unit | passed |
| Should fall back to regular move when atomic move is unsupported (`stats.JsonStatsRepositoryTest.atomicMoveFallsBackToRegularMove`) | Unit | passed |
| Should log an error when statistics cannot be saved (`stats.JsonStatsRepositoryTest.failedMoveIsLoggedAndTemporaryFileIsDeleted`) | Unit | passed |

### REQ-054 · Main menu

| Test | Level | Status |
|---|---|---|
| AC-3: Should show the main menu on startup (`smoke.ApplicationStartupSmokeTest.shouldShowMainMenuOnStartup`) | Smoke | passed |
| Should create difficulty selection buttons (`ui.MainMenuViewTest.createsDifficultyButtons`) | UI | passed |
| Should create play button (`ui.MainMenuViewTest.createsPlayButton`) | UI | passed |
| Should create statistics button (`ui.MainMenuViewTest.createsStatisticsButton`) | UI | passed |
| Should display application title (`ui.MainMenuViewTest.displaysApplicationTitle`) | UI | passed |
| REQ-054 AC-1: Should display difficulty information (`ui.MainMenuViewTest.displaysDifficultyInformation`) | UI | passed |
| Should display main menu (`ui.MinesweeperControllerTest.displaysMainMenu`) | UI | passed |

### REQ-055 · Game screen

| Test | Level | Status |
|---|---|---|
| Should place cells at their corresponding coordinates (`ui.BoardViewTest.placesCellsAtCorrectCoordinates`) | UI | passed |
| REQ-055 AC-1, REQ-057 AC-2: all elements fit the window [EXPERT] (`ui.ScreenAcceptanceTest.allElementsFit`) | UI | passed |
| REQ-055 AC-1, REQ-057 AC-2: all elements fit the window [MEDIUM] (`ui.ScreenAcceptanceTest.allElementsFit`) | UI | passed |
| REQ-055 AC-1, REQ-057 AC-2: all elements fit the window [GOD] (`ui.ScreenAcceptanceTest.allElementsFit`) | UI | passed |
| REQ-055 AC-1, REQ-057 AC-2: all elements fit the window [EASY] (`ui.ScreenAcceptanceTest.allElementsFit`) | UI | passed |
| REQ-055 AC-1, REQ-057 AC-2: all elements fit the window [HARD] (`ui.ScreenAcceptanceTest.allElementsFit`) | UI | passed |

### REQ-056 · Cell visuals

| Test | Level | Status |
|---|---|---|
| Should detect changes in cell content (`ui.BoardViewTest.detectsContentChanges`) | UI | passed |
| Should detect changes in cell state (`ui.BoardViewTest.detectsStateChanges`) | UI | passed |
| Should initialize all cells with board snapshots (`ui.BoardViewTest.initializesCellsWithBoardSnapshots`) | UI | passed |
| REQ-056 AC-2: Should display all numbered cell contents (`ui.CellViewTest.displaysAllNumberedContents`) | UI | passed |
| Should display closed cell (`ui.CellViewTest.displaysClosedCell`) | UI | passed |
| REQ-012 AC-2: Should display empty opened cell without children (`ui.CellViewTest.displaysEmptyOpenedCell`) | UI | passed |
| Should display exploded mine (`ui.CellViewTest.displaysExplodedMine`) | UI | passed |
| Should display flagged cell (`ui.CellViewTest.displaysFlaggedCell`) | UI | passed |
| Should display opened mine (`ui.CellViewTest.displaysOpenedMine`) | UI | passed |
| Should display opened cell with number (`ui.CellViewTest.displaysOpenedNumber`) | UI | passed |
| Should display wrong flag (`ui.CellViewTest.displaysWrongFlag`) | UI | passed |
| AC-3: a closed cell does not show the mine inside (`ui.ScreenAcceptanceTest.closedMineIsHidden`) | UI | passed |

### REQ-057 · Application window

| Test | Level | Status |
|---|---|---|
| Should display application with correct configuration (`smoke.ApplicationStartupSmokeTest.shouldDisplayApplicationWithCorrectConfiguration`) | Smoke | passed |
| Should return cell size for easy difficulty (`ui.BoardLayoutTest.returnsCellSizeForEasyDifficulty`) | Unit | passed |
| Should return cell size for expert difficulty (`ui.BoardLayoutTest.returnsCellSizeForExpertDifficulty`) | Unit | passed |
| Should return cell size for god difficulty (`ui.BoardLayoutTest.returnsCellSizeForGodDifficulty`) | Unit | passed |
| Should return cell size for hard difficulty (`ui.BoardLayoutTest.returnsCellSizeForHardDifficulty`) | Unit | passed |
| Should return cell size for medium difficulty (`ui.BoardLayoutTest.returnsCellSizeForMediumDifficulty`) | Unit | passed |
| Should fit the window to the real screen by default (`ui.FxScreenAreaTest.defaultControllerFitsPrimaryScreen`) | UI | passed |
| AC-1: Should disable window resizing (`ui.MinesweeperAppTest.disablesWindowResizing`) | UI | passed |
| Should resize window after game screen rendering (`ui.MinesweeperControllerTest.resizesWindowAfterGameScreenRendering`) | UI | passed |
| REQ-055 AC-1, REQ-057 AC-2: all elements fit the window [EXPERT] (`ui.ScreenAcceptanceTest.allElementsFit`) | UI | passed |
| REQ-055 AC-1, REQ-057 AC-2: all elements fit the window [MEDIUM] (`ui.ScreenAcceptanceTest.allElementsFit`) | UI | passed |
| REQ-055 AC-1, REQ-057 AC-2: all elements fit the window [GOD] (`ui.ScreenAcceptanceTest.allElementsFit`) | UI | passed |
| REQ-055 AC-1, REQ-057 AC-2: all elements fit the window [EASY] (`ui.ScreenAcceptanceTest.allElementsFit`) | UI | passed |
| REQ-055 AC-1, REQ-057 AC-2: all elements fit the window [HARD] (`ui.ScreenAcceptanceTest.allElementsFit`) | UI | passed |

### REQ-058 · Ease of starting a game

| Test | Level | Status |
|---|---|---|
| REQ-058 AC-1: Should start game with selected difficulty (`ui.MainMenuViewTest.startsGameWithSelectedDifficulty`) | UI | passed |

### REQ-059 · Stability

| Test | Level | Status |
|---|---|---|
| AC-1: all scenarios run without exceptions [HARD] (`session.GameSessionAcceptanceTest.fullScenariosOnEveryLevel`) | Integration | passed |
| AC-1: all scenarios run without exceptions [MEDIUM] (`session.GameSessionAcceptanceTest.fullScenariosOnEveryLevel`) | Integration | passed |
| AC-1: all scenarios run without exceptions [EXPERT] (`session.GameSessionAcceptanceTest.fullScenariosOnEveryLevel`) | Integration | passed |
| AC-1: all scenarios run without exceptions [GOD] (`session.GameSessionAcceptanceTest.fullScenariosOnEveryLevel`) | Integration | passed |
| AC-1: all scenarios run without exceptions [EASY] (`session.GameSessionAcceptanceTest.fullScenariosOnEveryLevel`) | Integration | passed |

### REQ-061 · Logic independent of the UI

| Test | Level | Status |
|---|---|---|
| AC-1: logic packages and their tests use no graphics toolkit (`app.LogicIndependenceAcceptanceTest.logicDoesNotUseToolkit`) | Unit | passed |

### REQ-062 · Replaceable time source

| Test | Level | Status |
|---|---|---|
| AC-1: pause, resume and time expiry on Easy run far below the limit (`session.GameSessionAcceptanceTest.pauseResumeExpiryWithoutRealTime`) | Integration | passed |

### REQ-063 · Replaceable statistics storage

| Test | Level | Status |
|---|---|---|
| REQ-047 AC-1, REQ-063 AC-1: Should clear statistics for every difficulty (`stats.InMemoryStatsRepositoryResetTest.resetClearsEveryDifficulty`) | Unit | passed |

### REQ-064 · Reproducible checks

| Test | Level | Status |
|---|---|---|
| AC-1: a fixed layout gives the same result over 10 runs (`core.BoardRulesAcceptanceTest.fixedLayoutIsReproducible`) | Unit | passed |
| Should produce identical bomb layouts for the same random seed (`core.RandomBombPlacementTest.sameSeedGivesSameLayout`) | Unit | passed |

### REQ-066 · Game event logging

| Test | Level | Status |
|---|---|---|
| Should not report flag changes on an opened cell (`core.GameEventsTest.shouldNotReportFlagOnOpenedCell`) | Unit | passed |
| Should not report flag placement when the limit is reached (`core.GameEventsTest.shouldNotReportFlagOverTheLimit`) | Unit | passed |
| Should not report timeout before the first click (`core.GameEventsTest.shouldNotReportTimeoutBeforeFirstClick`) | Unit | passed |
| Should report flag placement and removal (`core.GameEventsTest.shouldReportFlagPlacementAndRemoval`) | Unit | passed |
| Should report game loss exactly once (`core.GameEventsTest.shouldReportLossOnlyOnce`) | Unit | passed |
| Should report game start only for the first click (`core.GameEventsTest.shouldReportStartOnlyForFirstClick`) | Unit | passed |
| Should report timeout exactly once (`core.GameEventsTest.shouldReportTimeoutOnlyOnce`) | Unit | passed |
| Should report victory after game start (`core.GameEventsTest.shouldReportWinAfterStart`) | Unit | passed |
| Should log game completion at INFO level (`logging.GameEventLoggerTest.finishIsLoggedAtInfo`) | Unit | passed |
| Should log flag placement and removal at DEBUG level (`logging.GameEventLoggerTest.flagsAreLoggedAtDebug`) | Unit | passed |
| Should log game start at INFO level (`logging.GameEventLoggerTest.startIsLoggedAtInfo`) | Unit | passed |
| AC-1: first move, flag placed, flag removed and completion give four entries (`logging.GameLogAcceptanceTest.fourEntries`) | Integration | passed |

## Tests without a requirement link

158 test(s). Technical checks (argument validation, equality, layout) that have no direct requirement are expected here; review the list from time to time.

- `app.MainTest`: 1
- `core.BoardGeometryPropertyTest`: 2
- `core.BoardGeometryTest`: 6
- `core.BoardStateTest`: 1
- `core.BombMapPropertyTest`: 4
- `core.BombMapTest`: 3
- `core.GameTest`: 2
- `core.MatrixPropertyTest`: 4
- `core.MatrixTest`: 8
- `model.CellContentTest`: 3
- `model.CellSnapshotTest`: 27
- `model.GameConfigTest`: 8
- `session.CountdownTimerTest`: 1
- `session.GameResultTest`: 3
- `session.GameSessionTest`: 2
- `smoke.ApplicationStartupSmokeTest`: 1
- `stats.DifficultyStatsTest`: 3
- `stats.InMemoryStatsRepositoryTest`: 2
- `stats.JsonStatsRepositoryPropertyTest`: 1
- `stats.JsonStatsRepositoryResetTest`: 1
- `stats.JsonStatsRepositoryRobustnessTest`: 2
- `stats.JsonStatsRepositoryTest`: 1
- `ui.BoardViewTest`: 4
- `ui.CellViewTest`: 8
- `ui.FaceButtonTest`: 5
- `ui.FireworksLayerTest`: 3
- `ui.FxScreenAreaTest`: 1
- `ui.FxTickerTest`: 2
- `ui.GameScreenTest`: 5
- `ui.MainMenuViewTest`: 4
- `ui.MineIconAnimationTest`: 3
- `ui.MineIconTest`: 2
- `ui.MinesweeperAppTest`: 12
- `ui.MinesweeperControllerTest`: 3
- `ui.ResultOverlayTest`: 5
- `ui.SevenSegmentDisplayTest`: 8
- `ui.StatisticsViewTest`: 1
- `ui.UiIdsTest`: 6

