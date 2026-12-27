# Test Summary Report

**Minesweeper QA Lab**

| Field          | Value                                                                                                          |
|----------------|----------------------------------------------------------------------------------------------------------------|
| Version        | 2.0                                                                                                            |
| Date           | 2026-12-27                                                                                                     |
| Status         | Approved                                                                                                       |
| Basis          | Test Plan 2.0, Test Strategy, SRS 2.0, BRD 2.0                                                                 |
| Test item      | Minesweeper (desktop application)                                                                              |
| Build          | 1.2.0; [GitHub Actions run 52112151280](https://github.com/NemcNk/minesweeper-qa-lab/actions/runs/52112151280) |
| Testing period | 2026-11-18 – 2026-12-27                                                                                        |
| Author         | NemcNk                                                                                                         |

## 1. Executive Summary

**Assessment: ready for release.** All 9 exit criteria are met. The final CI run is successful, all 586 automated tests passed, there are no open defects, all three registered defects are closed and all 24 manual test cases are recorded as passed. By decision of the project owner, four observations (OBS-01 – OBS-04) remain open.

**Data sources.** Repository documents and records; screenshots of the successful CI run and of Allure report #152 of 2026-12-27; the traceability matrix (2026-12-27); Surefire, JaCoCo, Checkstyle, SpotBugs, PMD and CPD reports (2026-12-27).

## 2. Test Item and Scope

Game logic, game session management, the user interface and statistics storage were tested: 66 SRS 2.0 requirements in seven epics (High — 35, Medium — 26, Low — 5).

Out of scope (Test Plan, section 4): visual effects, operating system versions, minimum screen resolution, running several copies, security, accessibility, localization.

## 3. Test Environment

| Environment              | Configuration                             | Use                                                      |
|--------------------------|-------------------------------------------|----------------------------------------------------------|
| CI (GitHub Actions)      | Ubuntu, JDK 25 (Temurin), Maven, Xvfb     | Automated tests, metrics, static analysis                |
| Local, physical computer | macOS 15.3, JDK 25.0.1, Minesweeper 1.2.0 | Manual and exploratory testing, local build with reports |

## 4. Test Results

### 4.1 Automated Tests

The CI run executed 586 tests of the minesweeper-app module: 586 passed, 0 failed, 0 skipped. A local run on macOS gave the same result for the 582 tests other than Smoke (Surefire: 0 failures or errors, 0 skipped). Tests of the quality-tools infrastructure module are not part of these 586; they run in the Build and Test stage, which succeeded.

| Test package | Tests   | Passed  |
|--------------|---------|---------|
| ui           | 181     | 181     |
| core         | 141     | 141     |
| stats        | 90      | 90      |
| session      | 72      | 72      |
| model        | 68      | 68      |
| flow         | 20      | 20      |
| smoke        | 4       | 4       |
| e2e          | 4       | 4       |
| logging      | 4       | 4       |
| app          | 2       | 2       |
| **Total**    | **586** | **586** |

CI stages: Build/Test/JaCoCo/Allure, Mutation Testing, Static Analysis, Smoke, E2E, Allure Report, Traceability Matrix and publishing — all successful.

### 4.2 Manual Testing

| Area                    | Test cases         | Date      | Executed | Passed |
|-------------------------|--------------------|-----------|----------|--------|
| Mouse input             | TC-INPUT-001 – 003 | Dec 23    | 3        | 3      |
| Release and reliability | TC-REL-001 – 006   | Dec 24–25 | 6        | 6      |
| Statistics file         | TC-STATS-001 – 006 | Dec 25    | 6        | 6      |
| Time and OS             | TC-TIMER-001 – 004 | Dec 25    | 4        | 4      |
| UI and usability        | TC-UI-001 – 005    | Dec 25    | 5        | 5      |
| **Total**               |                    |           | **24**   | **24** |

### 4.3 Exploratory Testing

| Session                                           | Charter                 | Date   | Ideas | Outcome                                        |
|---------------------------------------------------|-------------------------|--------|-------|------------------------------------------------|
| [ETR-001](/docs/test-docs/exploratory/ETR-001.md) | EXP-01: timer and OS    | Dec 23 | 8 / 8 | No deviations                                  |
| [ETR-002](/docs/test-docs/exploratory/ETR-002.md) | EXP-04: statistics file | Dec 27 | 8 / 8 | No failures; value validation questions        |
| [ETR-003](/docs/test-docs/exploratory/ETR-003.md) | EXP-03: rapid input     | Dec 27 | 5 / 5 | No failures; question on pressing both buttons |

The scenario "select a level → play → result → statistics" was completed on all five levels: the statistics screen shows one loss each for Easy, Medium, Hard, Expert and God ([TR-REL-004_2](/docs/test-docs/test-runs/evidence/TR-REL/TR-REL-004_2.png)).

## 5. Requirement Coverage

| Priority  | AC total | Automated | Manual only | No check |
|-----------|----------|-----------|-------------|----------|
| High      | 94       | 90        | 4           | 0        |
| Medium    | 61       | 60        | 1           | 0        |
| Low       | 9        | 8         | 1           | 0        |
| **Total** | **164**  | **158**   | **6**       | **0**    |

Automated tests exist for 64 of 66 requirements. REQ-060 (response time) and REQ-065 (extensibility) are checked manually only. Manual-only criteria: REQ-024 AC-1, REQ-048 AC-3, REQ-054 AC-2, REQ-056 AC-1, REQ-060 AC-1, REQ-065 AC-1.

CI traceability matrix: all 64 requirements with automated tests are Passed, no criteria are uncovered. 158 of the 586 tests have no requirement link.

## 6. Quality Metrics

| Metric                               | Target                            | Actual                                                                                |
|--------------------------------------|-----------------------------------|---------------------------------------------------------------------------------------|
| Share of passing automated tests     | 100 %                             | 100 % (586 / 586)                                                                     |
| Line coverage                        | ≥ 90 % per package                | Total 99.6 %; app, core, logging, model, session, stats — 100 %; ui — 99.4 %          |
| Branch coverage                      | ≥ 80 % per package                | Total 96.9 %; core 98.5; logging 100; model 100; session 95.8; stats 98.3; ui 94.9    |
| Mutation score                       | ≥ 90 %                            | Total 97 %; core 99, logging 100, model 91, session 93, stats 100 (ui is not mutated) |
| Requirements with at least one check | 100 %                             | 100 % (66 / 66)                                                                       |
| Static analysis (local reports)      | 0 errors                          | Checkstyle: 52 files, 0 findings; PMD and CPD: no problems; SpotBugs: see section 9   |
| AC with a check                      | 100 % High; ≥ 90 % Medium and Low | 100 % (164 / 164)                                                                     |
| Open Blocker and Critical defects    | 0                                 | 0                                                                                     |

## 7. Defects

| ID                                      | Summary                                                       | Severity | Priority | Found / closed  | Status |
|-----------------------------------------|---------------------------------------------------------------|----------|----------|-----------------|--------|
| [BUG-001](/docs/issues/bugs/BUG-001.md) | MINES counter grows by the number of wrong flags after a loss | Minor    | Low      | Nov 18 / Nov 18 | Closed |
| [BUG-002](/docs/issues/bugs/BUG-002.md) | Ctrl-click on macOS opens the cell instead of flagging it     | Major    | High     | Dec 23 / Dec 23 | Closed |
| [BUG-003](/docs/issues/bugs/BUG-003.md) | Valid statistics lost when one level entry is invalid         | Critical | High     | Dec 25 / Dec 25 | Closed |

Regression tests were added for each defect, with run evidence before and after the fix. Technical debt item TD-001 (infrastructure code inside the product) was closed on 2026-12-11.

### 7.1 Open Observations (not registered as defects)

Project owner decision: OBS-01 – OBS-04 remain open observations and do not block the release.

| ID     | Observation                                                   | Source  | Open question                                     |
|--------|---------------------------------------------------------------|---------|---------------------------------------------------|
| OBS-01 | A very large win count (999999999) is accepted and kept       | ETR-002 | Decide whether an upper limit is needed (REQ-039) |
| OBS-02 | A best time of 3600 s is accepted for Easy with a 600 s limit | ETR-002 | Clarify the SRS or register a defect              |
| OBS-03 | Pressing both mouse buttons opens the cell                    | ETR-003 | Define the expected behaviour                     |
| OBS-04 | An empty statistics file is overwritten without a backup      | ETR-002 | Check against REQ-050 AC-2                        |

## 8. Exit Criteria

| ID    | Criterion                                          | Status | Evidence                                                             |
|-------|----------------------------------------------------|--------|----------------------------------------------------------------------|
| EX-01 | All AC of High requirements are met                | Met    | 94 of 94 have checks; automated tests passed                         |
| EX-02 | Medium and Low AC are met or registered as defects | Met    | 70 of 70 have checks, none unmet                                     |
| EX-03 | No open Blocker or Critical defects                | Met    | BUG-003 (Critical) is closed                                         |
| EX-04 | Full scenario on each of the five levels           | Met    | TR-REL-004_2: a result on all five levels is shown in the statistics |
| EX-05 | Every AC has a check                               | Met    | 164 / 164                                                            |
| EX-06 | 100 % of automated tests pass in CI                | Met    | 586 / 586                                                            |
| EX-07 | Coverage ≥ 90 % lines and ≥ 80 % branches          | Met    | Every package: lines ≥ 99.4 %, branches ≥ 94.9 %                     |
| EX-08 | Mutation score ≥ 90 %                              | Met    | CI stage passed (90 % threshold); badge 97 %                         |
| EX-09 | Static analysis without errors                     | Met    | CI Static Analysis stage passed                                      |

## 9. Deviations and Limitations

- Recorded manual results are for macOS 15.3. Some checks were also run on Windows 11 23H2 but are not included, as not all manual checks were tried on that OS.

## 10. Residual Risks

| ID    | Risk                                                          | Mitigation                                             |
|-------|---------------------------------------------------------------|--------------------------------------------------------|
| RR-01 | Defects on Windows: manual checks on this OS are not complete | Run the full manual set on Windows                     |
| RR-02 | Invalid values in an edited file distort statistics           | Watch OBS-01 and OBS-02                                |
| RR-03 | Accidental cell opening when both buttons are pressed         | Watch OBS-03; automated test once behaviour is defined |
| RR-04 | Prolonged sleep and very long games not fully explored        | Additional session as ETR-001 recommends               |

## 11. Recommendations

Release of version 1.2.1 is recommended. Further improvements:

- Revisit OBS-01 – OBS-04 for the next version.
