package ci.traceability;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Tests the parsing, mapping, validation and reporting of acceptance criteria
 * in the traceability matrix.
 *
 * <p>Verifies that acceptance criteria are correctly extracted from the SRS,
 * associated with automated and manual tests, and included in generated
 * Markdown and Excel reports.</p>
 */
@Epic("QA Infrastructure")
@Feature("Traceability Matrix")
@Story("Acceptance criteria")
@Severity(SeverityLevel.CRITICAL)
@Tag("Unit")
class AcceptanceCriteriaTest {

    /**
     * Sample Software Requirements Specification containing two requirements,
     * their acceptance criteria and an additional section that must be ignored.
     */
    private static final String SRS = """
            #### REQ-001 · Levels
            **Priority:** High
            - AC-1: first
            - AC-2: second

            #### REQ-002 · Pause
            **Priority:** Low
            - AC-1: third

            ## Appendix
            - AC-9: not a criterion of REQ-002
            """;

    /**
     * Temporary directory used to store test input files and generated reports.
     */
    @TempDir
    Path directory;

    /**
     * Buffer capturing standard output produced by the generator.
     */
    private final ByteArrayOutputStream stdout = new ByteArrayOutputStream();

    /**
     * Buffer capturing standard error produced by the generator.
     */
    private final ByteArrayOutputStream stderr = new ByteArrayOutputStream();

    /**
     * Executes the traceability matrix generator with the specified arguments.
     *
     * @param args command-line arguments passed to the generator
     * @return exit code returned by the generator
     */
    private int run(final String... args) {
        return TraceabilityMatrixGenerator.run(args,
                new PrintStream(stdout, true, StandardCharsets.UTF_8),
                new PrintStream(stderr, true, StandardCharsets.UTF_8));
    }

    /**
     * Creates a test result fixture associated with the specified requirements.
     *
     * @param name test display name
     * @param status test execution status
     * @param requirements identifiers of requirements covered by the test
     * @return configured test result
     */
    private static TestResult result(
            final String name,
            final String status,
            final String... requirements
    ) {
        return TraceabilityFixtures.test(
                name, status, List.of("Unit"), requirements);
    }

    /**
     * Creates a manual acceptance criterion check fixture.
     *
     * @param requirement requirement identifier
     * @param number acceptance criterion number
     * @param id identifier of the manual check
     * @return configured manual criterion
     */
    private static ManualCriterion check(
            final String requirement,
            final int number,
            final String id
    ) {
        return new ManualCriterion(
                requirement, number, id, "Only manual", "why");
    }

    @Test
    @DisplayName("Should read criteria and stop at the next section")
    @Story("Acceptance criteria parsing")
    @Description("""
            Verifies that the SRS parser extracts acceptance criterion numbers
            from individual requirement sections and does not include criteria
            belonging to subsequent sections such as the appendix.
            """)
    void parsesCriteria() {
        assertThat(SrsParser.parse(SRS))
                .extracting(Requirement::criteria)
                .containsExactly(List.of(1, 2), List.of(1));
    }

    @Test
    @DisplayName("Should read criteria labels from display names")
    @Story("Acceptance criteria label parsing")
    @Description("""
            Verifies that criterion labels are correctly extracted from test
            display names, including labels associated with explicit requirement
            identifiers. Also checks that ambiguous labels and text without
            valid criterion identifiers are handled correctly.
            """)
    void parsesLabels() {
        final List<String> one = List.of("REQ-001");
        final List<String> two = List.of("REQ-001", "REQ-002");

        assertThat(CriterionLabels.parse("AC-1, AC-2: x [EASY]", one))
                .containsExactly("REQ-001/AC-1", "REQ-001/AC-2");
        assertThat(CriterionLabels.parse(
                "REQ-001 AC-1, AC-2, REQ-002 AC-1: x", two))
                .containsExactly("REQ-001/AC-1", "REQ-001/AC-2",
                        "REQ-002/AC-1");
        assertThat(CriterionLabels.parse("AC-1: x", two))
                .containsExactly("AC-1");
        assertThat(CriterionLabels.parse("Checks AC-1: x", one)).isEmpty();
        assertThat(CriterionLabels.parse("no label", one)).isEmpty();
    }

    @Test
    @DisplayName("Should set the status of every criterion")
    @Story("Acceptance criteria coverage calculation")
    @Description("""
            Verifies that the traceability builder assigns the correct coverage
            status to each acceptance criterion based on associated test results.
            Failed automated tests take precedence over skipped tests, while
            criteria covered exclusively by manual checks receive MANUAL status.
            Also verifies that no label validation problems are reported.
            """)
    void setsStatuses() {
        final TraceabilityReport report = TraceabilityBuilder.build(
                SrsParser.parse(SRS),
                List.of(result("AC-1: ok", "passed", "REQ-001"),
                        result("AC-1: red", "broken", "REQ-001"),
                        result("AC-2: skipped", "skipped", "REQ-001")),
                Map.of(),
                List.of(check("REQ-002", 1, "TC-X-001")));

        assertThat(report.criteria()).extracting(CriterionCoverage::status)
                .containsExactly(CoverageStatus.FAILED,
                        CoverageStatus.SKIPPED, CoverageStatus.MANUAL);
        assertThat(report.labelProblems()).isEmpty();
    }

    @Test
    @DisplayName("Should not count an exploratory session as verification")
    @Story("Acceptance criteria coverage calculation")
    @Description("""
            Verifies that registering an exploratory testing session alone
            does not establish acceptance criterion coverage. Criteria without
            associated automated tests or qualifying manual checks must retain
            the NO_TESTS coverage status.
            """)
    void sessionAloneIsNotVerification() {
        final TraceabilityReport report = TraceabilityBuilder.build(
                SrsParser.parse(SRS), List.of(), Map.of(),
                List.of(check("REQ-002", 1, "ETR-001")));

        assertThat(report.countCriteria(CoverageStatus.NO_TESTS)).isEqualTo(3);
    }

    @Test
    @DisplayName("Should report wrong labels and unknown manual rows")
    @Story("Acceptance criteria validation")
    @Description("""
            Verifies that the traceability builder detects invalid criterion
            numbers, requirement identifiers that conflict with the associated
            test requirements, ambiguous labels and manual checks referencing
            unknown acceptance criteria.
            """)
    void reportsProblems() {
        final TraceabilityReport report = TraceabilityBuilder.build(
                SrsParser.parse(SRS),
                List.of(result("AC-7: x", "passed", "REQ-001"),
                        result("REQ-002 AC-1: y", "passed", "REQ-001"),
                        result("AC-1: z", "passed", "REQ-001", "REQ-002")),
                Map.of(),
                List.of(check("REQ-002", 5, "TC-X-001")));

        assertThat(report.labelProblems()).hasSize(4);
    }

    @Test
    @DisplayName("Should load rows of the manual list and reject broken rows")
    @Story("Manual acceptance criteria management")
    @Description("""
            Verifies that valid manual acceptance criterion entries are loaded
            from a Markdown table and expanded into individual criterion records.
            Also checks that a null file produces an empty result and malformed
            table rows cause an IOException.
            """)
    void loadsManualList() throws IOException {
        final Path file = Files.writeString(directory.resolve("list.md"), """
                # title
                | REQ | AC | Check ID | Kind | Reason |
                |---|---|---|---|---|
                | REQ-001 | AC-1, AC-2 | TC-UI-001 | Supplement | screen |
                """);

        assertThat(ManualCriteria.load(file))
                .extracting(ManualCriterion::key)
                .containsExactly("REQ-001/AC-1", "REQ-001/AC-2");
        assertThat(ManualCriteria.load(null)).isEmpty();

        Files.writeString(file, "| REQ-001 | AC-1 | none |\n");
        assertThatThrownBy(() -> ManualCriteria.load(file))
                .isInstanceOf(IOException.class)
                .hasMessageContaining("Wrong row");
    }

    @Test
    @DisplayName("Should fail on uncovered criteria and write them to both files")
    @Story("Acceptance criteria report generation")
    @Description("""
            Verifies end-to-end generation of Markdown and Excel traceability
            reports containing acceptance criteria and manual checks.
            Configures a failure threshold for low-priority requirements and
            checks that uncovered criteria cause the expected exit code.
            Also verifies that the uncovered criterion is reported to standard
            error and that both output files contain the expected information.
            """)
    void generatesAndChecks() throws IOException {
        final Path srs = Files.writeString(directory.resolve("srs.md"), SRS);
        final Path results = directory.resolve("results");
        TraceabilityFixtures.result(results, "a", "AC-1: a", "passed", 1L,
                List.of("Unit"), List.of("REQ-001"));
        TraceabilityFixtures.result(results, "b", "b", "passed", 1L,
                List.of("Unit"), List.of("REQ-002"));
        final Path list = Files.writeString(directory.resolve("list.md"),
                "| REQ-002 | AC-1 | TC-X-001 | Only manual | screen |\n");
        final Path out = directory.resolve("out");

        final int code = run("--srs", srs.toString(),
                "--results", results.toString(), "--out", out.toString(),
                "--manual-ac", list.toString(), "--fail-on-ac", "Low");

        assertThat(code).isEqualTo(TraceabilityMatrixGenerator.CHECK_FAILED);
        assertThat(stderr.toString(StandardCharsets.UTF_8))
                .contains("REQ-001 AC-2");
        assertThat(Files.readString(out.resolve("traceability-matrix.md")))
                .contains("## Acceptance criteria",
                        "| REQ-002 AC-1 | TC-X-001 | Only manual | screen |");
        try (InputStream in = Files.newInputStream(
                out.resolve("traceability-matrix.xlsx"));
             XSSFWorkbook book = new XSSFWorkbook(in)) {
            assertThat(book.getSheet("Acceptance criteria").getLastRowNum())
                    .isEqualTo(3);
            assertThat(book.getSheet("Manual checks").getLastRowNum())
                    .isEqualTo(1);
        }
    }

    @Test
    @DisplayName("Should not fail on criteria by default and warn without a list")
    @Story("Acceptance criteria validation configuration")
    @Description("""
            Verifies that the generator completes successfully when acceptance
            criteria validation is not explicitly configured as a failure
            condition. Also checks that a missing manual acceptance criteria
            file generates an appropriate warning without affecting the
            successful exit code.
            """)
    void criteriaCheckIsOptional() throws IOException {
        final Path srs = Files.writeString(directory.resolve("srs.md"), SRS);
        final Path results = directory.resolve("results");
        TraceabilityFixtures.result(results, "a", "a", "passed", 1L,
                List.of("Unit"), List.of("REQ-001", "REQ-002"));

        final int code = run("--srs", srs.toString(),
                "--results", results.toString(),
                "--out", directory.resolve("out").toString(),
                "--manual-ac", directory.resolve("absent.md").toString(),
                "--no-xlsx");

        assertThat(code).isEqualTo(TraceabilityMatrixGenerator.OK);
        assertThat(stderr.toString(StandardCharsets.UTF_8))
                .contains("list of manual checks not found");
    }
}
