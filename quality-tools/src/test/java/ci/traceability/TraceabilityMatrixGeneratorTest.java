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
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit tests for {@link TraceabilityMatrixGenerator}.
 *
 * <p>Verifies command-line parsing, exit codes and the files
 * written by a run.
 */
@Epic("QA Infrastructure")
@Feature("Traceability Matrix")
@Severity(SeverityLevel.CRITICAL)
@Tag("Unit")
class TraceabilityMatrixGeneratorTest {

    /** Folder for the files created by a test. */
    @TempDir
    Path directory;

    /** Captured normal output of a run. */
    private final ByteArrayOutputStream stdout = new ByteArrayOutputStream();

    /** Captured error output of a run. */
    private final ByteArrayOutputStream stderr = new ByteArrayOutputStream();

    /**
     * Writes the sample SRS to the test folder.
     *
     * @return the SRS file
     * @throws IOException if the file cannot be written
     */
    private Path srs() throws IOException {
        return Files.writeString(directory.resolve("srs.md"),
                TraceabilityFixtures.SRS, StandardCharsets.UTF_8);
    }

    /**
     * Writes results that cover REQ-001 and REQ-002 only.
     *
     * @return the folder with the results
     * @throws IOException if a file cannot be written
     */
    private Path results() throws IOException {
        final Path results = directory.resolve("results");
        TraceabilityFixtures.result(results, "a", "a", "passed", 1L,
                List.of("Unit"), List.of("REQ-001"));
        TraceabilityFixtures.result(results, "b", "b", "passed", 1L,
                List.of("UI"), List.of("REQ-002"));
        return results;
    }

    /**
     * Runs the generator with the captured streams.
     *
     * @param args command-line arguments
     * @return exit code
     */
    private int run(final String... args) {
        return TraceabilityMatrixGenerator.run(
                args,
                new PrintStream(stdout, true, StandardCharsets.UTF_8),
                new PrintStream(stderr, true, StandardCharsets.UTF_8)
        );
    }

    /** Verifies the default options and a list of result folders.*/
    @Test
    @Story("Options")
    @DisplayName("Should apply the defaults and read several folders")
    @Description(
            "Verifies the default output folder, the default priority "
                    + "and the folders that follow --results."
    )
    void shouldApplyDefaults() {
        final TraceabilityMatrixGenerator.Options options =
                TraceabilityMatrixGenerator.parseOptions(new String[] {
                        "--srs", "srs.md", "--results", "r1", "r2"});

        assertThat(options.srs()).isEqualTo(Path.of("srs.md"));
        assertThat(options.results())
                .containsExactly(Path.of("r1"), Path.of("r2"));
        assertThat(options.out()).isEqualTo(Path.of("target/traceability"));
        assertThat(options.failOn()).isEqualTo(Optional.of("High"));
        assertThat(options.manual()).isEqualTo(Optional.empty());
        assertThat(options.xlsx()).isTrue();
    }

    /** Verifies that all options are read.*/
    @Test
    @Story("Options")
    @DisplayName("Should read all options")
    @Description(
            "Verifies --out, --manual, --fail-on and --no-xlsx."
    )
    void shouldReadAllOptions() {
        final TraceabilityMatrixGenerator.Options options =
                TraceabilityMatrixGenerator.parseOptions(new String[] {
                        "--srs", "s.md", "--results", "r", "--out", "o",
                        "--manual", "m.json", "--fail-on", "medium",
                        "--no-xlsx"});

        assertThat(options.out()).isEqualTo(Path.of("o"));
        assertThat(options.manual()).isEqualTo(Optional.of(Path.of("m.json")));
        assertThat(options.failOn()).isEqualTo(Optional.of("Medium"));
        assertThat(options.xlsx()).isFalse();
    }

    /** Verifies that --fail-on none disables the check.*/
    @Test
    @Story("Options")
    @DisplayName("Should disable the check with --fail-on none")
    @Description(
            "Verifies that none gives no priority to check."
    )
    void shouldDisableCheck() {
        final TraceabilityMatrixGenerator.Options options =
                TraceabilityMatrixGenerator.parseOptions(new String[] {
                        "--srs", "s.md", "--results", "r",
                        "--fail-on", "none"});

        assertThat(options.failOn()).isEqualTo(Optional.empty());
    }

    /** Verifies that wrong options are rejected.*/
    @Test
    @Story("Options")
    @DisplayName("Should reject wrong options")
    @Description(
            "Verifies the errors for a missing required option, "
                    + "an unknown option, a missing value and a wrong priority."
    )
    void shouldRejectWrongOptions() {
        assertThatThrownBy(() -> TraceabilityMatrixGenerator.parseOptions(
                new String[] {"--results", "r"}))
                .hasMessageContaining("--srs is required");
        assertThatThrownBy(() -> TraceabilityMatrixGenerator.parseOptions(
                new String[] {"--srs", "s.md"}))
                .hasMessageContaining("--results is required");
        assertThatThrownBy(() -> TraceabilityMatrixGenerator.parseOptions(
                new String[] {"--wat"}))
                .hasMessageContaining("Unknown option: --wat");
        assertThatThrownBy(() -> TraceabilityMatrixGenerator.parseOptions(
                new String[] {"--srs"}))
                .hasMessageContaining("--srs needs a value");
        assertThatThrownBy(() -> TraceabilityMatrixGenerator.parseOptions(
                new String[] {"--srs", "s", "--results", "r",
                        "--fail-on", "urgent"}))
                .hasMessageContaining("--fail-on must be");
    }

    /** Verifies a successful run.
     *
     * @throws IOException if a file cannot be written or read
     */
    @Test
    @Story("Run")
    @DisplayName("Should write both files and succeed")
    @Description(
            "Verifies the exit code and the Markdown and Excel files "
                    + "when every High requirement has tests."
    )
    void shouldWriteBothFiles() throws IOException {
        final int code = run("--srs", srs().toString(),
                "--results", results().toString(),
                "--out", directory.resolve("out").toString());

        assertThat(code).isEqualTo(0);
        assertThat(Files.isRegularFile(
                directory.resolve("out/traceability-matrix.md"))).isTrue();
        assertThat(Files.isRegularFile(
                directory.resolve("out/traceability-matrix.xlsx"))).isTrue();
        assertThat(stdout.toString(StandardCharsets.UTF_8))
                .contains("Requirements: 3; tests: 2");
        assertThat(stderr.toString(StandardCharsets.UTF_8)).isEmpty();
    }

    /** Verifies that --no-xlsx skips the Excel file.
     *
     * @throws IOException if a file cannot be written
     */
    @Test
    @Story("Run")
    @DisplayName("Should skip the Excel file with --no-xlsx")
    @Description(
            "Verifies that only the Markdown file is written."
    )
    void shouldSkipExcelFile() throws IOException {
        run("--srs", srs().toString(), "--results", results().toString(),
                "--out", directory.resolve("out").toString(), "--no-xlsx");

        assertThat(Files.isRegularFile(
                directory.resolve("out/traceability-matrix.md"))).isTrue();
        assertThat(Files.exists(
                directory.resolve("out/traceability-matrix.xlsx"))).isFalse();
    }

    /** Verifies that a missing High requirement fails the run.
     *
     * @throws IOException if a file cannot be written
     */
    @Test
    @Story("Checks")
    @DisplayName("Should fail when a High requirement has no tests")
    @Description(
            "Verifies exit code 1 and the message when REQ-001 "
                    + "has no tests."
    )
    void shouldFailWhenHighRequirementHasNoTests() throws IOException {
        final Path results = directory.resolve("results");
        TraceabilityFixtures.result(results, "b", "b", "passed", 1L,
                List.of(), List.of("REQ-002"));

        final int code = run("--srs", srs().toString(),
                "--results", results.toString(),
                "--out", directory.resolve("out").toString(), "--no-xlsx");

        assertThat(code).isEqualTo(1);
        assertThat(stderr.toString(StandardCharsets.UTF_8))
                .contains("priority High or higher: REQ-001");
    }

    /** Verifies that a lower priority is not checked by default.
     *
     * @throws IOException if a file cannot be written
     */
    @Test
    @Story("Checks")
    @DisplayName("Should not require tests for lower priorities")
    @Description(
            "Verifies that REQ-003 (Low) without tests does not fail "
                    + "the default run, but fails with --fail-on Low."
    )
    void shouldNotRequireTestsForLowerPriorities() throws IOException {
        final String srs = srs().toString();
        final String results = results().toString();
        final String out = directory.resolve("out").toString();

        assertThat(run("--srs", srs, "--results", results, "--out", out,
                "--no-xlsx")).isEqualTo(0);
        assertThat(run("--srs", srs, "--results", results, "--out", out,
                "--no-xlsx", "--fail-on", "Low")).isEqualTo(1);
    }

    /** Verifies that manual verification satisfies the check.
     *
     * @throws IOException if a file cannot be written
     */
    @Test
    @Story("Checks")
    @DisplayName("Should accept requirements verified manually")
    @Description(
            "Verifies that a requirement listed in the manual "
                    + "verification file does not fail the run."
    )
    void shouldAcceptManualVerification() throws IOException {
        final Path results = directory.resolve("results");
        TraceabilityFixtures.result(results, "b", "b", "passed", 1L,
                List.of(), List.of("REQ-002"));
        final Path manual = Files.writeString(
                directory.resolve("manual.json"),
                "{\"REQ-001\": \"Checked by review\"}",
                StandardCharsets.UTF_8);

        final int code = run("--srs", srs().toString(),
                "--results", results.toString(),
                "--manual", manual.toString(),
                "--out", directory.resolve("out").toString(), "--no-xlsx");

        assertThat(code).isEqualTo(0);
    }

    /** Verifies that --fail-on none never fails on gaps.
     *
     * @throws IOException if a file cannot be written
     */
    @Test
    @Story("Checks")
    @DisplayName("Should ignore gaps with --fail-on none")
    @Description(
            "Verifies exit code 0 when requirements have no tests "
                    + "and the check is disabled."
    )
    void shouldIgnoreGapsWhenCheckIsDisabled() throws IOException {
        final Path results = directory.resolve("results");
        TraceabilityFixtures.result(results, "x", "x", "passed", 1L,
                List.of(), List.of());

        final int code = run("--srs", srs().toString(),
                "--results", results.toString(), "--fail-on", "none",
                "--out", directory.resolve("out").toString(), "--no-xlsx");

        assertThat(code).isEqualTo(0);
    }

    /** Verifies that a link to an unknown requirement fails the run.
     *
     * @throws IOException if a file cannot be written
     */
    @Test
    @Story("Checks")
    @DisplayName("Should fail on a link to an unknown requirement")
    @Description(
            "Verifies exit code 1 and the message for REQ-999."
    )
    void shouldFailOnUnknownRequirement() throws IOException {
        final Path results = results();
        TraceabilityFixtures.result(results, "z", "z", "passed", 1L,
                List.of(), List.of("REQ-999"));

        final int code = run("--srs", srs().toString(),
                "--results", results.toString(),
                "--out", directory.resolve("out").toString(), "--no-xlsx");

        assertThat(code).isEqualTo(1);
        assertThat(stderr.toString(StandardCharsets.UTF_8))
                .contains("unknown requirement REQ-999");
    }

    /** Verifies that a wrong ID format fails the run.
     *
     * @throws IOException if a file cannot be written
     */
    @Test
    @Story("Checks")
    @DisplayName("Should fail on a requirement ID of a wrong format")
    @Description(
            "Verifies exit code 1 and the message for REQ-1."
    )
    void shouldFailOnWrongIdFormat() throws IOException {
        final Path results = results();
        TraceabilityFixtures.result(results, "z", "z", "passed", 1L,
                List.of(), List.of("REQ-1"));

        final int code = run("--srs", srs().toString(),
                "--results", results.toString(),
                "--out", directory.resolve("out").toString(), "--no-xlsx");

        assertThat(code).isEqualTo(1);
        assertThat(stderr.toString(StandardCharsets.UTF_8))
                .contains("wrong requirement ID: REQ-1");
    }

    /** Verifies that red tests are reported but do not fail the run.
     *
     * @throws IOException if a file cannot be written
     */
    @Test
    @Story("Checks")
    @DisplayName("Should report red tests without failing")
    @Description(
            "Verifies that a failing test is shown in the output "
                    + "and the exit code stays 0."
    )
    void shouldReportRedTestsWithoutFailing() throws IOException {
        final Path results = directory.resolve("results");
        TraceabilityFixtures.result(results, "a", "a", "failed", 1L,
                List.of(), List.of("REQ-001"));

        final int code = run("--srs", srs().toString(),
                "--results", results.toString(),
                "--out", directory.resolve("out").toString(), "--no-xlsx");

        assertThat(code).isEqualTo(0);
        assertThat(stdout.toString(StandardCharsets.UTF_8))
                .contains("failing tests for requirements: REQ-001");
    }

    /** Verifies the exit code for missing input.
     *
     * @throws IOException if a file cannot be written
     */
    @Test
    @Story("Input")
    @DisplayName("Should return exit code 2 for missing input")
    @Description(
            "Verifies the exit code for a missing SRS, an SRS without "
                    + "requirements, no result files and wrong options."
    )
    void shouldReturnBadInputCode() throws IOException {
        final String out = directory.resolve("out").toString();

        assertThat(run("--srs", directory.resolve("none.md").toString(),
                "--results", results().toString(), "--out", out))
                .isEqualTo(2);

        final Path empty = Files.writeString(directory.resolve("e.md"),
                "# Nothing here\n", StandardCharsets.UTF_8);
        assertThat(run("--srs", empty.toString(),
                "--results", results().toString(), "--out", out))
                .isEqualTo(2);

        assertThat(run("--srs", srs().toString(),
                "--results", directory.resolve("no-results").toString(),
                "--out", out))
                .isEqualTo(2);

        assertThat(run("--bogus")).isEqualTo(2);
        assertThat(stderr.toString(StandardCharsets.UTF_8))
                .contains("SRS not found");
    }

    /** Verifies that main throws when the checks fail.
     *
     * @throws IOException if a file cannot be written
     */
    @Test
    @Story("Run")
    @DisplayName("Should throw from main when the checks fail")
    @Description(
            "Verifies that main reports a failure as an exception "
                    + "so that the process exits with a non-zero code."
    )
    void shouldThrowFromMainOnFailure() throws IOException {
        final Path results = directory.resolve("results");
        TraceabilityFixtures.result(results, "x", "x", "passed", 1L,
                List.of(), List.of());

        assertThatThrownBy(() -> TraceabilityMatrixGenerator.main(
                new String[] {"--srs", srs().toString(),
                        "--results", results.toString(),
                        "--out", directory.resolve("out").toString(),
                        "--no-xlsx"}))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("exit code 1");
    }
}
