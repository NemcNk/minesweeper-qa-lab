package ci.traceability;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Unit tests for {@link MarkdownWriter}.
 *
 * <p>Verifies the sections and rows of the Markdown matrix.
 */
@Epic("QA Infrastructure")
@Feature("Traceability Matrix")
@Severity(SeverityLevel.NORMAL)
@Tag("Unit")
class MarkdownWriterTest {

    /** Folder for the files created by a test. */
    @TempDir
    Path directory;

    /**
     * Builds a report for the sample SRS.
     *
     * @param tests tests of the run
     * @return the report
     */
    private static TraceabilityReport report(final List<TestResult> tests) {
        return TraceabilityBuilder.build(
                SrsParser.parse(TraceabilityFixtures.SRS),
                tests,
                Map.of("REQ-003", "Checked by review")
        );
    }

    /** Verifies the summary and the matrix row.*/
    @Test
    @Story("Markdown")
    @DisplayName("Should render the summary and the matrix rows")
    @Description(
            "Verifies the counters of the summary and the row "
                    + "of a covered requirement."
    )
    void shouldRenderSummaryAndRows() {
        final String text = MarkdownWriter.render(
                report(List.of(TraceabilityFixtures.test("a", "passed",
                        List.of("Unit"), "REQ-001"))),
                "SRS.md", "2026-12-21 10:00");

        assertThat(text).contains("Generated: 2026-12-21 10:00. SRS: "
                + "`SRS.md`");
        assertThat(text).contains("| Requirements in SRS | 3 |");
        assertThat(text).contains("| With automated tests | 1 (33 %) |");
        assertThat(text).contains("| **No tests** | **1** |");
        assertThat(text).contains("| REQ-001 | Difficulty levels "
                + "| EPIC-01 Game session | BR | High | UR-01 "
                + "| 1 | 1 | 0 | Unit | Passed |");
    }

    /** Verifies the list of requirements without automated tests.*/
    @Test
    @Story("Markdown")
    @DisplayName("Should list requirements without automated tests")
    @Description(
            "Verifies that requirements without tests are listed "
                    + "with their status and the manual note."
    )
    void shouldListRequirementsWithoutTests() {
        final String text = MarkdownWriter.render(
                report(List.of()), "SRS.md", "now");

        assertThat(text).contains(
                "| REQ-001 | Difficulty levels | High | No tests |  |");
        assertThat(text).contains(
                "| REQ-003 | Stability | Low | Manual | Checked by review |");
    }

    /** Verifies the section with a single test and the one with none.*/
    @Test
    @Story("Markdown")
    @DisplayName("Should list requirements with a single test")
    @Description(
            "Verifies the list of requirements covered by exactly one test."
    )
    void shouldListSingleTestRequirements() {
        final String text = MarkdownWriter.render(
                report(List.of(TraceabilityFixtures.test("a", "passed",
                        List.of(), "REQ-001"))),
                "SRS.md", "now");

        assertThat(text).contains(
                "## Requirements with a single test\n\nREQ-001 (High)");
    }

    /** Verifies that the section of unknown requirements is optional.*/
    @Test
    @Story("Markdown")
    @DisplayName("Should show unknown requirements only when present")
    @Description(
            "Verifies that the error section appears only if a test "
                    + "points to a requirement missing from the SRS."
    )
    void shouldShowUnknownRequirementsOnlyWhenPresent() {
        final String without = MarkdownWriter.render(
                report(List.of()), "SRS.md", "now");
        final String with = MarkdownWriter.render(
                report(List.of(TraceabilityFixtures.test("a", "passed",
                        List.of(), "REQ-999"))),
                "SRS.md", "now");

        assertThat(without).doesNotContain("unknown requirements (ERROR)");
        assertThat(with).contains("unknown requirements (ERROR)");
        assertThat(with).contains("- REQ-999: 1 test(s)");
    }

    /** Verifies the list of tests and the untraced tests.*/
    @Test
    @Story("Markdown")
    @DisplayName("Should list tests per requirement and untraced tests")
    @Description(
            "Verifies the test table of a requirement and the number "
                    + "of tests without a link per suite."
    )
    void shouldListTestsAndUntraced() {
        final String text = MarkdownWriter.render(
                report(List.of(
                        TraceabilityFixtures.test("a|b", "failed",
                                List.of("UI"), "REQ-001"),
                        TraceabilityFixtures.test("c", "passed",
                                List.of()))),
                "SRS.md", "now");

        assertThat(text).contains("### REQ-001 · Difficulty levels");
        assertThat(text).contains("| a\\|b (`core.SampleTest.a\\|b`) "
                + "| UI | failed |");
        assertThat(text).contains("1 test(s). Technical checks");
        assertThat(text).contains("- `core.SampleTest`: 1");
    }

    /** Verifies that the document is written to a file.
     *
     * @throws IOException if the file cannot be read
     */
    @Test
    @Story("Markdown")
    @DisplayName("Should write the document to a UTF-8 file")
    @Description(
            "Verifies that the written file equals the rendered text."
    )
    void shouldWriteFile() throws IOException {
        final TraceabilityReport report = report(List.of());
        final Path file = directory.resolve("matrix.md");

        MarkdownWriter.write(file, report, "SRS.md", "now");

        assertThat(Files.readString(file, StandardCharsets.UTF_8))
                .isEqualTo(MarkdownWriter.render(report, "SRS.md", "now"));
    }
}
