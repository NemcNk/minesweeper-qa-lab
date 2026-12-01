package ci;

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
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/** Integration tests for {@link JacocoBadgeGenerator}.
 *
 * <p>Verifies JaCoCo XML processing, package coverage thresholds,
 * SVG badge generation and handling of invalid reports.
 *
 * <p>The generator is executed in a separate JVM process
 * to isolate its working directory and filesystem operations.
 */
@Epic("QA Infrastructure")
@Feature("JaCoCo Badge Generation")
@Severity(SeverityLevel.CRITICAL)
@Tag("Integration")
class JacocoBadgeGeneratorTest {

    /** Temporary working directory for generator execution. */
    @TempDir
    Path tempDirectory;

    /** Package-specific coverage thresholds.
     *
     * @return coverage counters for all configured packages
     */
    private Map<String, int[]> validCounters() {
        return Map.of(
                "core", new int[]{90, 10},
                "logging", new int[]{80, 20},
                "session", new int[]{90, 10},
                "model", new int[]{90, 10},
                "stats", new int[]{85, 15}
        );
    }

    /** Creates a JaCoCo XML report.
     *
     * @param directory report working directory
     * @param counters package coverage counters
     * @throws IOException if the report cannot be written
     */
    private void createReport(
            Path directory,
            Map<String, int[]> counters
    ) throws IOException {

        StringBuilder xml = new StringBuilder();

        xml.append("""
                <?xml version="1.0" encoding="UTF-8"?>
                <report name="test">
                """);

        counters.forEach((packageName, values) -> {
            xml.append("<package name=\"")
                    .append(packageName)
                    .append("\">");

            xml.append("<counter type=\"LINE\" missed=\"")
                    .append(values[1])
                    .append("\" covered=\"")
                    .append(values[0])
                    .append("\"/>");

            xml.append("</package>");
        });

        xml.append("</report>");

        Path report = directory.resolve(
                "target/site/jacoco/jacoco.xml"
        );

        Files.createDirectories(report.getParent());
        Files.writeString(report, xml.toString());
    }

    /** Creates a JaCoCo XML report without LINE counters.
     *
     * @param directory report working directory
     * @throws IOException if the report cannot be written
     */
    private void createReportWithoutLineCounter(
            Path directory
    ) throws IOException {

        Path report = directory.resolve(
                "target/site/jacoco/jacoco.xml"
        );

        Files.createDirectories(report.getParent());

        Files.writeString(
                report,
                """
                <?xml version="1.0" encoding="UTF-8"?>
                <report name="test">
                    <package name="core"/>
                </report>
                """
        );
    }

    /** Builds the classpath required by the generator process.
     *
     * <p>Includes the production classes directory and the
     * current test runtime classpath.
     *
     * @return complete process classpath
     */
    private String buildClasspath() {

        String productionClasses = Path.of(
                "target",
                "classes"
        ).toAbsolutePath().normalize().toString();

        String testClasspath = System.getProperty(
                "java.class.path"
        );

        return String.join(
                System.getProperty("path.separator"),
                productionClasses,
                testClasspath
        );
    }

    /** Executes the JaCoCo badge generator in a separate JVM.
     *
     * @param directory working directory
     * @return process result
     * @throws Exception if process execution fails
     */
    private ProcessResult runGenerator(
            Path directory
    ) throws Exception {

        String executable = Path.of(
                System.getProperty("java.home"),
                "bin",
                isWindows() ? "java.exe" : "java"
        ).toString();

        Process process = new ProcessBuilder(
                executable,
                "-cp",
                buildClasspath(),
                "ci.JacocoBadgeGenerator"
        )
                .directory(directory.toFile())
                .redirectErrorStream(true)
                .start();

        boolean completed = process.waitFor(
                30,
                TimeUnit.SECONDS
        );

        if (!completed) {
            process.destroyForcibly();
            process.waitFor();
        }

        String output = new String(
                process.getInputStream().readAllBytes(),
                StandardCharsets.UTF_8
        );

        return new ProcessResult(
                completed ? process.exitValue() : -1,
                output
        );
    }

    /** Checks whether the operating system is Windows.
     *
     * @return true if the operating system is Windows
     */
    private boolean isWindows() {
        return System.getProperty("os.name")
                .toLowerCase()
                .contains("win");
    }

    /** Reads a generated SVG badge.
     *
     * @param directory working directory
     * @param relativePath badge relative path
     * @return SVG content
     * @throws IOException if the file cannot be read
     */
    private String readBadge(
            Path directory,
            String relativePath
    ) throws IOException {

        return Files.readString(
                directory.resolve(relativePath)
        );
    }

    /** Verifies successful generation of all package badges.
     *
     * @throws Exception if generator execution fails
     */
    @Test
    @Story("Successful badge generation")
    @DisplayName("Should generate all JaCoCo badges")
    @Description(
            "Verifies that valid JaCoCo XML produces one overall "
                    + "coverage badge and five package badges."
    )
    void shouldGenerateAllPackageAndOverallBadges()
            throws Exception {

        createReport(tempDirectory, validCounters());

        ProcessResult result = runGenerator(tempDirectory);

        assertThat(result.exitCode()).isZero();

        assertThat(result.output())
                .contains("Overall core coverage: 90%")
                .contains("core: 90%")
                .contains("logging: 80%")
                .contains("session: 90%")
                .contains("model: 90%")
                .contains("stats: 85%");

        assertThat(tempDirectory.resolve(
                "badges/core-coverage.svg"
        )).exists();

        for (String packageName : validCounters().keySet()) {
            assertThat(tempDirectory.resolve(
                    "badges/jacoco/" + packageName + ".svg"
            )).exists();
        }
    }

    /** Verifies that one hundred percent coverage produces
     * a green badge.
     *
     * @throws Exception if generator execution fails
     */
    @Test
    @Story("Badge color generation")
    @DisplayName("Should generate green badge at one hundred percent")
    @Description(
            "Verifies that complete line coverage produces "
                    + "SVG badges containing the GREEN color."
    )
    void shouldGenerateGreenBadgeAtOneHundredPercent()
            throws Exception {

        Map<String, int[]> counters = Map.of(
                "core", new int[]{100, 0},
                "logging", new int[]{100, 0},
                "session", new int[]{100, 0},
                "model", new int[]{100, 0},
                "stats", new int[]{100, 0}
        );

        createReport(tempDirectory, counters);

        ProcessResult result = runGenerator(tempDirectory);

        assertThat(result.exitCode()).isZero();

        String coreBadge = readBadge(
                tempDirectory,
                "badges/core-coverage.svg"
        );

        assertThat(coreBadge)
                .contains(BadgePalette.GREEN)
                .contains("100%");
    }

    /** Verifies that coverage below its threshold causes failure.
     *
     * @throws Exception if generator execution fails
     */
    @Test
    @Story("Coverage threshold validation")
    @DisplayName("Should fail when package coverage is below threshold")
    @Description(
            "Verifies that coverage below the configured package "
                    + "threshold causes a non-zero process exit code."
    )
    void shouldFailWhenPackageCoverageIsBelowThreshold()
            throws Exception {

        Map<String, int[]> counters = Map.of(
                "core", new int[]{89, 11},
                "logging", new int[]{80, 20},
                "session", new int[]{90, 10},
                "model", new int[]{90, 10},
                "stats", new int[]{85, 15}
        );

        createReport(tempDirectory, counters);

        ProcessResult result = runGenerator(tempDirectory);

        assertThat(result.exitCode()).isNotZero();

        assertThat(result.output())
                .contains("core: 89%")
                .contains("FAIL")
                .contains("JaCoCo package coverage threshold not met");

        String coreBadge = readBadge(
                tempDirectory,
                "badges/jacoco/core.svg"
        );

        assertThat(coreBadge)
                .contains(BadgePalette.YELLOW)
                .contains("89%");
    }

    /** Verifies that a missing report causes failure.
     *
     * @throws Exception if generator execution fails
     */
    @Test
    @Story("Invalid report handling")
    @DisplayName("Should fail when JaCoCo report is missing")
    @Description(
            "Verifies that the generator rejects a missing "
                    + "JaCoCo XML report."
    )
    void shouldFailWhenReportIsMissing()
            throws Exception {

        ProcessResult result = runGenerator(tempDirectory);

        assertThat(result.exitCode()).isNotZero();

        assertThat(result.output())
                .contains("JaCoCo report not found");
    }

    /** Verifies that a missing package causes failure.
     *
     * @throws Exception if generator execution fails
     */
    @Test
    @Story("Invalid report handling")
    @DisplayName("Should fail when a package is missing")
    @Description(
            "Verifies that the generator rejects a report "
                    + "which does not contain all configured packages."
    )
    void shouldFailWhenPackageIsMissing()
            throws Exception {

        createReport(
                tempDirectory,
                Map.of("core", new int[]{90, 10})
        );

        ProcessResult result = runGenerator(tempDirectory);

        assertThat(result.exitCode()).isNotZero();

        assertThat(result.output())
                .contains("Package not found in JaCoCo report");
    }

    /** Verifies that a missing LINE counter causes failure.
     *
     * @throws Exception if generator execution fails
     */
    @Test
    @Story("Invalid report handling")
    @DisplayName("Should fail when LINE counter is missing")
    @Description(
            "Verifies that the generator rejects a package "
                    + "without a LINE coverage counter."
    )
    void shouldFailWhenLineCounterIsMissing()
            throws Exception {

        createReportWithoutLineCounter(tempDirectory);

        ProcessResult result = runGenerator(tempDirectory);

        assertThat(result.exitCode()).isNotZero();

        assertThat(result.output())
                .contains("LINE counter not found");
    }

    /** Verifies that zero total lines cause failure.
     *
     * @throws Exception if generator execution fails
     */
    @Test
    @Story("Invalid report handling")
    @DisplayName("Should fail when total line count is zero")
    @Description(
            "Verifies that a LINE counter with zero covered "
                    + "and missed lines is rejected."
    )
    void shouldFailWhenLineCounterContainsZeroLines()
            throws Exception {

        createReport(
                tempDirectory,
                Map.of("core", new int[]{0, 0})
        );

        ProcessResult result = runGenerator(tempDirectory);

        assertThat(result.exitCode()).isNotZero();

        assertThat(result.output())
                .contains("Invalid LINE counter");
    }

    /** Verifies the structure and content of generated SVG files.
     *
     * @throws Exception if generator execution fails
     */
    @Test
    @Story("SVG validation")
    @DisplayName("Should generate SVG files with expected content")
    @Description(
            "Verifies that generated badges contain SVG markup, "
                    + "accessible labels and package names."
    )
    void shouldGenerateSvgFilesWithExpectedContent()
            throws Exception {

        createReport(tempDirectory, validCounters());

        ProcessResult result = runGenerator(tempDirectory);

        assertThat(result.exitCode()).isZero();

        String badge = readBadge(
                tempDirectory,
                "badges/jacoco/core.svg"
        );

        assertThat(badge)
                .contains("<svg")
                .contains("</svg>")
                .contains("role=\"img\"")
                .contains("aria-label=")
                .contains("jacoco core")
                .contains("90%");
    }

    /** Result of an external generator process.
     *
     * @param exitCode process exit code
     * @param output combined standard output and error output
     */
    private record ProcessResult(
            int exitCode,
            String output
    ) {
    }
}
