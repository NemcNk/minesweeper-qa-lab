# Manual and exploratory checks of acceptance criteria: REQ/AC → TC ID

This file is read by the traceability matrix generator (`--manual-ac`).

- **Only manual** — the criterion has no automated test; the test case is its only check.
- **Supplement** — the criterion also has automated tests; the manual check covers what they cannot.
- An exploratory session (`ETR-…`) is never the only check of a criterion.
- A criterion listed here has a check designed. Whether it was executed is recorded in the test run, not here.

## Only manual

| REQ     | AC   | Check ID     | Kind        | Reason                                                     |
|---------|------|--------------|-------------|------------------------------------------------------------|
| REQ-024 | AC-1 | TC-TIMER-001 | Only manual | Real-time accuracy needs a real clock                      |
| REQ-048 | AC-3 | TC-STATS-006 | Only manual | The network has to be switched off on a physical computer  |
| REQ-054 | AC-2 | TC-UI-005    | Only manual | A person judges whether the selection is visually distinct |
| REQ-056 | AC-1 | TC-UI-003    | Only manual | A person judges whether cell kinds look different          |
| REQ-060 | AC-1 | TC-REL-005   | Only manual | Response time depends on real hardware                     |
| REQ-065 | AC-1 | TC-REL-006   | Only manual | Needs a temporary change of the code                       |

## Supplements to automated tests

| REQ     | AC         | Check ID     | Kind       | Reason                                |
|---------|------------|--------------|------------|---------------------------------------|
| REQ-049 | AC-1, AC-2 | TC-STATS-001 | Supplement | Real file in the user profile         |
| REQ-053 | AC-1, AC-2 | TC-STATS-002 | Supplement | Real read-only folder                 |
| REQ-057 | AC-1       | TC-UI-002    | Supplement | Resizing through the operating system |
| REQ-057 | AC-2       | TC-UI-001    | Supplement | Physical display and system scaling   |
| REQ-058 | AC-1       | TC-UI-004    | Supplement | Usability with new players            |
| REQ-059 | AC-1       | TC-REL-004   | Supplement | Long session on a physical computer   |

## Exploratory sessions

| REQ     | AC               | Check ID | Kind       | Reason                                    |
|---------|------------------|----------|------------|-------------------------------------------|
| REQ-023 | AC-1, AC-2, AC-3 | ETR-001  | Supplement | EXP-01: timer start under unusual actions |
| REQ-027 | AC-1, AC-3       | ETR-001  | Supplement | EXP-01: pause under unusual actions       |
| REQ-048 | AC-1, AC-2       | ETR-002  | Supplement | EXP-04: statistics file                   |
| REQ-050 | AC-1, AC-2, AC-3 | ETR-002  | Supplement | EXP-04: damaged statistics file           |
| REQ-051 | AC-1, AC-2       | ETR-002  | Supplement | EXP-04: partly invalid statistics file    |
| REQ-005 | AC-2, AC-3       | ETR-003  | Supplement | EXP-03: rapid restart                     |
| REQ-033 | AC-1, AC-3       | ETR-003  | Supplement | EXP-03: input after the end of a game     |
