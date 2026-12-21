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

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Unit tests for {@link TraceabilityBuilder}.
 *
 * <p>Verifies the statuses of requirements and the handling of tests
 * that point to unknown requirements or have no link.
 */
@Epic("QA Infrastructure")
@Feature("Traceability Matrix")
@Severity(SeverityLevel.CRITICAL)
@Tag("Unit")
class TraceabilityBuilderTest {

    /** Requirements of the SRS used by the tests. */
    private static final List<Requirement> REQUIREMENTS =
            SrsParser.parse(TraceabilityFixtures.SRS);

    /** Verifies that green tests give the Passed status.*/
    @Test
    @Story("Statuses")
    @DisplayName("Should mark a requirement with green tests as Passed")
    @Description(
            "Verifies the Passed status and the counters of "
                    + "a requirement with two green tests."
    )
    void shouldMarkPassed() {
        final TraceabilityReport report = TraceabilityBuilder.build(
                REQUIREMENTS,
                List.of(
                        TraceabilityFixtures.test("a", "passed",
                                List.of("Unit"), "REQ-001"),
                        TraceabilityFixtures.test("b", "passed",
                                List.of("UI"), "REQ-001")),
                Map.of()
        );

        final RequirementCoverage row = report.rows().get(0);
        assertThat(row.status()).isEqualTo(CoverageStatus.PASSED);
        assertThat(row.total()).isEqualTo(2);
        assertThat(row.passed()).isEqualTo(2);
        assertThat(row.levels()).containsExactly("Unit", "UI");
    }

    /** Verifies that one red test makes the requirement Failed.*/
    @Test
    @Story("Statuses")
    @DisplayName("Should mark a requirement with a red test as Failed")
    @Description(
            "Verifies that failed and broken tests give the Failed "
                    + "status even if other tests passed."
    )
    void shouldMarkFailed() {
        final TraceabilityReport report = TraceabilityBuilder.build(
                REQUIREMENTS,
                List.of(
                        TraceabilityFixtures.test("a", "passed",
                                List.of(), "REQ-001"),
                        TraceabilityFixtures.test("b", "broken",
                                List.of(), "REQ-001")),
                Map.of()
        );

        final RequirementCoverage row = report.rows().get(0);
        assertThat(row.status()).isEqualTo(CoverageStatus.FAILED);
        assertThat(row.failed()).isEqualTo(1);
        assertThat(row.passed()).isEqualTo(1);
    }

    /** Verifies that only skipped tests give the Skipped status.*/
    @Test
    @Story("Statuses")
    @DisplayName("Should mark a requirement with only skipped tests")
    @Description(
            "Verifies the Skipped status and the skipped counter."
    )
    void shouldMarkSkipped() {
        final TraceabilityReport report = TraceabilityBuilder.build(
                REQUIREMENTS,
                List.of(TraceabilityFixtures.test("a", "skipped",
                        List.of(), "REQ-001")),
                Map.of()
        );

        final RequirementCoverage row = report.rows().get(0);
        assertThat(row.status()).isEqualTo(CoverageStatus.SKIPPED);
        assertThat(row.skipped()).isEqualTo(1);
    }

    /** Verifies the statuses of requirements without tests.*/
    @Test
    @Story("Statuses")
    @DisplayName("Should distinguish manual verification from no tests")
    @Description(
            "Verifies that a requirement without tests is Manual "
                    + "when it is listed and No tests otherwise."
    )
    void shouldDistinguishManualFromNoTests() {
        final TraceabilityReport report = TraceabilityBuilder.build(
                REQUIREMENTS,
                List.of(),
                Map.of("REQ-002", "Checked by review")
        );

        assertThat(report.rows().get(0).status())
                .isEqualTo(CoverageStatus.NO_TESTS);
        assertThat(report.rows().get(1).status())
                .isEqualTo(CoverageStatus.MANUAL);
        assertThat(report.rows().get(1).manualNote())
                .isEqualTo("Checked by review");
        assertThat(report.count(CoverageStatus.NO_TESTS)).isEqualTo(2L);
        assertThat(report.withoutAutomatedTests()).hasSize(3);
    }

    /** Verifies that automated tests win over a manual note.*/
    @Test
    @Story("Statuses")
    @DisplayName("Should prefer automated tests over a manual note")
    @Description(
            "Verifies that a requirement that has tests is not Manual "
                    + "even if it is listed as verified manually."
    )
    void shouldPreferAutomatedTests() {
        final TraceabilityReport report = TraceabilityBuilder.build(
                REQUIREMENTS,
                List.of(TraceabilityFixtures.test("a", "passed",
                        List.of(), "REQ-001")),
                Map.of("REQ-001", "also checked by hand")
        );

        assertThat(report.rows().get(0).status())
                .isEqualTo(CoverageStatus.PASSED);
    }

    /** Verifies that a test with several links counts for each.*/
    @Test
    @Story("Linking")
    @DisplayName("Should count a test for every requirement it links")
    @Description(
            "Verifies that one test linked to two requirements "
                    + "appears in both."
    )
    void shouldCountTestForEveryRequirement() {
        final TraceabilityReport report = TraceabilityBuilder.build(
                REQUIREMENTS,
                List.of(TraceabilityFixtures.test("a", "passed",
                        List.of(), "REQ-001", "REQ-002")),
                Map.of()
        );

        assertThat(report.rows().get(0).total()).isEqualTo(1);
        assertThat(report.rows().get(1).total()).isEqualTo(1);
    }

    /** Verifies that unknown requirements and unlinked tests are found.*/
    @Test
    @Story("Linking")
    @DisplayName("Should find unknown requirements and unlinked tests")
    @Description(
            "Verifies that a link to a requirement missing from the SRS "
                    + "and a test without any link are reported."
    )
    void shouldFindUnknownAndUntraced() {
        final TraceabilityReport report = TraceabilityBuilder.build(
                REQUIREMENTS,
                List.of(
                        TraceabilityFixtures.test("a", "passed",
                                List.of(), "REQ-999"),
                        TraceabilityFixtures.test("b", "passed",
                                List.of())),
                Map.of()
        );

        assertThat(report.unknown())
                .containsKey("REQ-999");
        assertThat(report.unknown().get("REQ-999"))
                .containsExactly("core.SampleTest.a");
        assertThat(report.untraced()).hasSize(1);
        assertThat(report.untraced().get(0).name()).isEqualTo("b");
        assertThat(report.tests()).hasSize(2);
    }
}
