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

import static org.assertj.core.api.Assertions.assertThat;

/** Unit tests for {@link AllureResultsReader}.
 *
 * <p>Verifies reading of Allure result files, requirement links
 * and merging of repeated runs.
 */
@Epic("QA Infrastructure")
@Feature("Traceability Matrix")
@Severity(SeverityLevel.CRITICAL)
@Tag("Unit")
class AllureResultsReaderTest {

    /** Folder for the files created by a test. */
    @TempDir
    Path directory;

    /** Verifies that the fields of a result are read.
     *
     * @throws IOException if a test file cannot be written
     */
    @Test
    @Story("Reading results")
    @DisplayName("Should read the fields of a result")
    @Description(
            "Verifies name, full name, status, suite, ordered levels "
                    + "and requirement IDs of one result."
    )
    void shouldReadFieldsOfResult() throws IOException {
        TraceabilityFixtures.result(directory, "h1", "pause", "passed", 10L,
                List.of("UI", "Unit", "Other"),
                List.of("REQ-027", "REQ-026"));

        final AllureResultsReader.Outcome outcome =
                AllureResultsReader.read(List.of(directory));

        final TestResult test = outcome.tests().get(0);
        assertThat(outcome.files()).isEqualTo(1);
        assertThat(test.name()).isEqualTo("pause");
        assertThat(test.fullName()).isEqualTo("core.SampleTest.pause");
        assertThat(test.status()).isEqualTo("passed");
        assertThat(test.suite()).isEqualTo("core.SampleTest");
        assertThat(test.levels()).containsExactly("Unit", "UI");
        assertThat(test.requirements())
                .containsExactly("REQ-026", "REQ-027");
        assertThat(test.stop()).isEqualTo(10L);
    }

    /** Verifies that links of other types are ignored.
     *
     * @throws IOException if a test file cannot be written
     */
    @Test
    @Story("Reading results")
    @DisplayName("Should ignore links that are not of the tms type")
    @Description(
            "Verifies that issue links do not become requirements."
    )
    void shouldIgnoreOtherLinkTypes() throws IOException {
        Files.writeString(
                directory.resolve("a-result.json"),
                "{\"name\":\"t\",\"status\":\"passed\",\"links\":["
                        + "{\"name\":\"BUG-1\",\"type\":\"issue\"},"
                        + "{\"name\":\"REQ-001\",\"type\":\"tms\"}]}",
                StandardCharsets.UTF_8
        );

        final TestResult test = AllureResultsReader
                .read(List.of(directory)).tests().get(0);

        assertThat(test.requirements()).containsExactly("REQ-001");
        assertThat(test.invalidLinks()).isEmpty();
    }

    /** Verifies that wrong requirement IDs are reported separately.
     *
     * @throws IOException if a test file cannot be written
     */
    @Test
    @Story("Reading results")
    @DisplayName("Should report tms links that are not requirement IDs")
    @Description(
            "Verifies that a tms link with a wrong format is kept "
                    + "in the invalid links."
    )
    void shouldReportInvalidLinks() throws IOException {
        TraceabilityFixtures.result(directory, "h1", "t", "passed", 1L,
                List.of(), List.of("REQ-1", "REQ-002"));

        final TestResult test = AllureResultsReader
                .read(List.of(directory)).tests().get(0);

        assertThat(test.requirements()).containsExactly("REQ-002");
        assertThat(test.invalidLinks()).containsExactly("REQ-1");
    }

    /** Verifies that the latest run of the same test is kept.
     *
     * @throws IOException if a test file cannot be written
     */
    @Test
    @Story("Repeated runs")
    @DisplayName("Should keep the latest run of the same test")
    @Description(
            "Verifies that results with the same history ID are merged "
                    + "and the run with the latest stop time wins."
    )
    void shouldKeepLatestRun() throws IOException {
        TraceabilityFixtures.result(directory, "same", "t", "failed", 1L,
                List.of(), List.of("REQ-001"));
        TraceabilityFixtures.result(directory, "same", "t", "passed", 5L,
                List.of(), List.of("REQ-001"));

        final AllureResultsReader.Outcome outcome =
                AllureResultsReader.read(List.of(directory));

        assertThat(outcome.files()).isEqualTo(2);
        assertThat(outcome.tests()).hasSize(1);
        assertThat(outcome.tests().get(0).status()).isEqualTo("passed");
    }

    /** Verifies that the order of reading does not matter.
     *
     * @throws IOException if a test file cannot be written
     */
    @Test
    @Story("Repeated runs")
    @DisplayName("Should keep the latest run regardless of file order")
    @Description(
            "Verifies that an older run found later does not replace "
                    + "a newer run."
    )
    void shouldKeepLatestRunRegardlessOfOrder() throws IOException {
        TraceabilityFixtures.result(directory, "same", "a", "passed", 9L,
                List.of(), List.of());
        TraceabilityFixtures.result(directory, "same", "b", "failed", 2L,
                List.of(), List.of());

        final AllureResultsReader.Outcome outcome =
                AllureResultsReader.read(List.of(directory));

        assertThat(outcome.tests()).hasSize(1);
        assertThat(outcome.tests().get(0).status()).isEqualTo("passed");
    }

    /** Verifies that the full name identifies a test without history ID.
     *
     * @throws IOException if a test file cannot be written
     */
    @Test
    @Story("Repeated runs")
    @DisplayName("Should use the full name when there is no history ID")
    @Description(
            "Verifies that two results of the same method are merged "
                    + "and different methods are kept apart."
    )
    void shouldUseFullNameWithoutHistoryId() throws IOException {
        TraceabilityFixtures.result(directory, "", "one", "passed", 1L,
                List.of(), List.of());
        TraceabilityFixtures.result(directory, "", "one", "failed", 2L,
                List.of(), List.of());
        TraceabilityFixtures.result(directory, "", "two", "passed", 3L,
                List.of(), List.of());

        assertThat(AllureResultsReader.read(List.of(directory)).tests())
                .hasSize(2);
    }

    /** Verifies that the history folder is not read.
     *
     * @throws IOException if a test file cannot be written
     */
    @Test
    @Story("Reading results")
    @DisplayName("Should skip the history folder")
    @Description(
            "Verifies that files below a folder named history "
                    + "are not treated as results."
    )
    void shouldSkipHistoryFolder() throws IOException {
        TraceabilityFixtures.result(directory.resolve("history"), "h",
                "old", "passed", 1L, List.of(), List.of());

        assertThat(AllureResultsReader.read(List.of(directory)).files())
                .isEqualTo(0);
    }

    /** Verifies that several folders are merged and a missing one skipped.
     *
     * @throws IOException if a test file cannot be written
     */
    @Test
    @Story("Reading results")
    @DisplayName("Should merge several folders and skip missing ones")
    @Description(
            "Verifies that results of all existing folders are read "
                    + "and a folder that does not exist is skipped."
    )
    void shouldMergeFoldersAndSkipMissing() throws IOException {
        final Path first = directory.resolve("first");
        final Path second = directory.resolve("second");
        TraceabilityFixtures.result(first, "a", "a", "passed", 1L,
                List.of(), List.of());
        TraceabilityFixtures.result(second, "b", "b", "passed", 1L,
                List.of(), List.of());

        final AllureResultsReader.Outcome outcome = AllureResultsReader
                .read(List.of(first, second, directory.resolve("none")));

        assertThat(outcome.tests()).hasSize(2);
        assertThat(outcome.warnings()).isEmpty();
    }

    /** Verifies that a damaged file produces a warning.
     *
     * @throws IOException if a test file cannot be written
     */
    @Test
    @Story("Reading results")
    @DisplayName("Should warn about a damaged result file")
    @Description(
            "Verifies that a file with invalid JSON is not counted "
                    + "and does not stop the reading of other files."
    )
    void shouldWarnAboutDamagedFile() throws IOException {
        Files.writeString(directory.resolve("bad-result.json"), "{oops",
                StandardCharsets.UTF_8);
        TraceabilityFixtures.result(directory, "ok", "ok", "passed", 1L,
                List.of(), List.of());

        final AllureResultsReader.Outcome outcome =
                AllureResultsReader.read(List.of(directory));

        assertThat(outcome.files()).isEqualTo(1);
        assertThat(outcome.tests()).hasSize(1);
        assertThat(outcome.warnings()).hasSize(1);
    }

    /** Verifies the defaults for missing fields.
     *
     * @throws IOException if a test file cannot be written
     */
    @Test
    @Story("Reading results")
    @DisplayName("Should use defaults for missing fields")
    @Description(
            "Verifies that an empty result has an unknown status "
                    + "and no requirements."
    )
    void shouldUseDefaultsForMissingFields() throws IOException {
        Files.writeString(directory.resolve("x-result.json"), "{}",
                StandardCharsets.UTF_8);

        final TestResult test = AllureResultsReader
                .read(List.of(directory)).tests().get(0);

        assertThat(test.status()).isEqualTo("unknown");
        assertThat(test.requirements()).isEmpty();
        assertThat(test.suite()).isEmpty();
    }
}
