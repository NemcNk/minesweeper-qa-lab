# Contributing

## Allure metadata standard

New test classes follow one metadata convention, so that the Allure report and the traceability
matrix stay consistent.

### JUnit tests

| Annotation | Purpose |
|---|---|
| `@Epic` | Application domain |
| `@Feature` | Functional area |
| `@Story` | Tested behaviour |
| `@Severity` | Scenario criticality |
| `@Tag` | Test type |
| `@DisplayName` | Readable test case name |
| `@Description` | Expected behaviour being verified |

Use `org.junit.jupiter.api.Tag`.

### jqwik property-based tests

- Use `@Property` without JUnit test annotations.
- Use `@Label` instead of `@DisplayName`.
- Use `net.jqwik.api.Tag` instead of the JUnit `Tag`.
- Put common metadata at class level where the Allure adapter supports it.
- Use method-level `@Story` and `@Description` only after checking that the configured adapter version supports them.

### Tags and severity

- **Tags:** `Unit`, `Integration`, `Property`, `UI`, `Smoke`, `E2E`, `Regression`.
- **Severity:** `BLOCKER`, `CRITICAL`, `NORMAL`, `MINOR`, `TRIVIAL`.

### Links to requirements and defects

- Link a test to a requirement with `@TmsLink("REQ-xxx")`. Repeat the annotation for several requirements.
- Link a regression test to its defect with `@Issue("BUG-xxx")`.
- Put the acceptance criterion number in the display name: `AC-2: ...`.
- Use `Allure.step` only in E2E and Smoke tests, where a readable scenario helps.

### Example

```java
@Epic("Game")
@Feature("Core Engine")
@Severity(SeverityLevel.CRITICAL)
@Tag("Unit")
class GameTest {

    @TmsLink("REQ-003")
    @Test
    @Story("Game initialization")
    @DisplayName("Should initialize a new game in PLAYING state")
    @Description("Verifies that a new game is in PLAYING state and has not started.")
    void newGameIsPlayingAndNotStarted() {
        // ...
    }
}
```
