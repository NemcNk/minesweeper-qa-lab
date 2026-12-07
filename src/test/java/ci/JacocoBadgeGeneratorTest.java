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
import java.lang.management.ManagementFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Integration tests for {@link JacocoBadgeGenerator}.
 *
 * <p>Verifies JaCoCo XML processing, package grouping,
 * coverage threshold validation, boundary conditions,
 * SVG badge generation and invalid report handling.</p>
 *
 * <p>The generator is executed in a separate JVM process
 * to isolate its working directory and filesystem operations.</p>
 */
@Epic("Quality Assurance")
@Feature("JaCoCo Badge Generation")
@Severity(SeverityLevel.CRITICAL)
@Tag("QA")
class JacocoBadgeGeneratorTest {

    /** Temporary working directory. */
    @TempDir
    Path tempDirectory;

    /** Configured package names. */
    private static final String[] PACKAGES = {
            "core", "logging", "session", "model", "stats", "ui"
    };

    /** Creates valid package coverage counters.
     *
     * @return coverage counters for all configured packages
     */
    private Map<String, int[]> validCounters() {
        return Map.of(
                "core", new int[]{90, 10},
                "logging", new int[]{90, 10},
                "session", new int[]{90, 10},
                "model", new int[]{90, 10},
                "stats", new int[]{90, 10},
                "ui", new int[]{90, 10}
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

        createRawReport(directory, xml.toString());
    }

    /** Creates a report without LINE counters.
     *
     * @param directory report working directory
     * @throws IOException if the report cannot be written
     */
    private void createReportWithoutLineCounter(
            Path directory
    ) throws IOException {

        createRawReport(
                directory,
                """
                <?xml version="1.0" encoding="UTF-8"?>
                <report name="test">
                    <package name="core"/>
                </report>
                """
        );
    }

    /** Creates a report with custom XML content.
     *
     * @param directory report working directory
     * @param content XML content
     * @throws IOException if the report cannot be written
     */
    private void createRawReport(
            Path directory,
            String content
    ) throws IOException {

        Path report = directory.resolve(
                "target/site/jacoco/jacoco.xml"
        );

        Files.createDirectories(report.getParent());

        Files.writeString(
                report,
                content,
                StandardCharsets.UTF_8
        );
    }

    /**
     * Builds the classpath required by the generator process.
     *
     * @return complete process classpath
     */
    private String buildClasspath() {

        String testClasspath = System.getProperty(
                "surefire.test.class.path",
                System.getProperty("java.class.path")
        );

        return String.join(
                System.getProperty("path.separator"),
                Path.of("target", "classes")
                        .toAbsolutePath()
                        .normalize()
                        .toString(),
                testClasspath
        );
    }

    /** Finds the JaCoCo Java agent argument used by the current JVM.
     *
     * @return JaCoCo agent argument
     */
    private String getJacocoAgentArgument() {

        return ManagementFactory.getRuntimeMXBean()
                .getInputArguments()
                .stream()
                .filter(argument ->
                        argument.startsWith("-javaagent:")
                                && argument.contains("jacoco"))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalStateException(
                                "JaCoCo Java agent is not configured"
                        )
                );
    }

    /** Executes the JaCoCo generator in a separate JVM.
     *
     * <p>The JaCoCo agent configuration is propagated to the
     * child process to ensure that its execution is included
     * in the coverage report.</p>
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

        String agentArgument = getJacocoAgentArgument();

        List<String> command = new ArrayList<>();

        command.add(executable);
        command.add(agentArgument);
        command.add("-cp");
        command.add(buildClasspath());
        command.add("ci.JacocoBadgeGenerator");

        Path outputFile = directory.resolve("generator-output.txt");

        Process process = new ProcessBuilder(command)
                .directory(directory.toFile())
                .redirectErrorStream(true)
                .redirectOutput(outputFile.toFile())
                .start();

        boolean completed = process.waitFor(
                30,
                TimeUnit.SECONDS
        );

        if (!completed) {
            process.destroyForcibly();
            process.waitFor();
        }

        String output = Files.exists(outputFile)
                ? Files.readString(
                outputFile,
                StandardCharsets.UTF_8
        )
                : "";

        return new ProcessResult(
                completed ? process.exitValue() : -1,
                output
        );
    }

    /** Checks whether the operating system is Windows.
     *
     * @return true if Windows
     */
    private boolean isWindows() {
        return System.getProperty("os.name")
                .toLowerCase()
                .contains("win");
    }

    /** Verifies that percentage calculation rejects zero total lines.
     *
     * @throws Exception if reflection fails
     */
    @Test
    @Story("Coverage boundary conditions")
    @DisplayName("Should reject zero total lines during percentage calculation")
    @Description(
            "Verifies that calculatePercentage throws "
                    + "IllegalStateException when total is zero."
    )
    void shouldRejectZeroTotalLines() throws Exception {

        var method = JacocoBadgeGenerator.class.getDeclaredMethod(
                "calculatePercentage",
                int.class,
                int.class
        );

        method.setAccessible(true);

        assertThatThrownBy(() -> method.invoke(null, 0, 0))
                .isInstanceOf(
                        java.lang.reflect.InvocationTargetException.class
                )
                .hasCauseInstanceOf(IllegalStateException.class)
                .cause()
                .hasMessage("Coverage counter contains no lines");
    }

    /** Verifies that percentage calculation rejects negative total lines.
     *
     * @throws Exception if reflection fails
     */
    @Test
    @Story("Coverage boundary conditions")
    @DisplayName("Should reject negative total lines")
    void shouldRejectNegativeTotalLines() throws Exception {

        var method = JacocoBadgeGenerator.class.getDeclaredMethod(
                "calculatePercentage",
                int.class,
                int.class
        );

        method.setAccessible(true);

        assertThatThrownBy(() -> method.invoke(null, 10, -1))
                .isInstanceOf(
                        java.lang.reflect.InvocationTargetException.class
                )
                .hasCauseInstanceOf(IllegalStateException.class);
    }

    /** Verifies package search skips unrelated XML nodes.
     *
     * @throws Exception if generator execution fails
     */
    @Test
    @Story("XML package parsing")
    @DisplayName("Should skip unrelated nodes when searching for package")
    void shouldSkipUnrelatedNodesWhenFindingPackage()
            throws Exception {

        createRawReport(
                tempDirectory,
                """
                <?xml version="1.0" encoding="UTF-8"?>
                <report name="test">
                    <!-- comment node -->
                    <session name="other"/>
                    <package name="other"/>
                    <package name="core">
                        <counter type="LINE"
                                 missed="10"
                                 covered="90"/>
                    </package>
                    <package name="logging">
                        <counter type="LINE"
                                 missed="10"
                                 covered="90"/>
                    </package>
                    <package name="model">
                        <counter type="LINE"
                                 missed="10"
                                 covered="90"/>
                    </package>
                    <package name="session">
                        <counter type="LINE"
                                 missed="10"
                                 covered="90"/>
                    </package>
                    <package name="stats">
                        <counter type="LINE"
                                 missed="10"
                                 covered="90"/>
                    </package>
                    <package name="ui">
                        <counter type="LINE"
                                 missed="10"
                                 covered="90"/>
                    </package>
                </report>
                """
        );

        ProcessResult result = runGenerator(tempDirectory);

        assertThat(result.exitCode()).isZero();

        assertThat(result.output())
                .contains("core: 90%")
                .contains("logging: 90%");
    }

    /** Verifies that unrelated XML elements and counters are skipped.
     *
     * @throws Exception if generator execution fails
     */
    @Test
    @Story("XML counter parsing")
    @DisplayName("Should skip unrelated elements and counters")
    void shouldSkipUnrelatedCounterElements()
            throws Exception {

        createRawReport(
                tempDirectory,
                """
                <?xml version="1.0" encoding="UTF-8"?>
                <report name="test">
                    <package name="core">
                        <!-- comment node -->
                        <sourcefile name="Example.java"/>
                        <counter type="INSTRUCTION"
                                 missed="5"
                                 covered="95"/>
                        <counter type="BRANCH"
                                 missed="2"
                                 covered="8"/>
                        <counter type="LINE"
                                 missed="10"
                                 covered="90"/>
                    </package>
                    <package name="logging">
                        <counter type="LINE"
                                 missed="10"
                                 covered="90"/>
                    </package>
                    <package name="session">
                        <counter type="LINE"
                                 missed="10"
                                 covered="90"/>
                    </package>
                    <package name="model">
                        <counter type="LINE"
                                 missed="10"
                                 covered="90"/>
                    </package>
                    <package name="stats">
                        <counter type="LINE"
                                 missed="10"
                                 covered="90"/>
                    </package>
                    <package name="ui">
                        <counter type="LINE"
                                 missed="10"
                                 covered="90"/>
                    </package>
                </report>
                """
        );

        ProcessResult result = runGenerator(tempDirectory);

        assertThat(result.exitCode()).isZero();

        assertThat(result.output())
                .contains("core: 90%");
    }

    /** Verifies that negative covered values are rejected.
     *
     * @throws Exception if generator execution fails
     */
    @Test
    @Story("XML counter validation")
    @DisplayName("Should reject negative covered lines")
    void shouldRejectNegativeCoveredLines()
            throws Exception {

        createRawReport(
                tempDirectory,
                """
                <?xml version="1.0" encoding="UTF-8"?>
                <report name="test">
                    <package name="core">
                        <counter type="LINE"
                                 missed="10"
                                 covered="-1"/>
                    </package>
                </report>
                """
        );

        ProcessResult result = runGenerator(tempDirectory);

        assertThat(result.exitCode()).isNotZero();

        assertThat(result.output())
                .contains("Invalid LINE counter");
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
                directory.resolve(relativePath),
                StandardCharsets.UTF_8
        );
    }

    /** Verifies that the utility class constructor cannot be used.
     *
     * @throws Exception if reflection fails
     */
    @Test
    @Story("Utility class validation")
    @DisplayName("Should prevent utility class instantiation")
    @Description(
            "Verifies that the private constructor throws "
                    + "IllegalStateException when invoked through reflection."
    )
    void shouldPreventInstantiation() throws Exception {

        var constructor =
                JacocoBadgeGenerator.class.getDeclaredConstructor();

        constructor.setAccessible(true);

        assertThatThrownBy(constructor::newInstance)
                .isInstanceOf(
                        java.lang.reflect.InvocationTargetException.class
                )
                .hasCauseInstanceOf(IllegalStateException.class)
                .cause()
                .hasMessage("Utility class must not be instantiated");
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
                .contains("Overall project coverage: 88% (530/600)")
                .contains("core: 90%")
                .contains("logging: 90%")
                .contains("session: 90%")
                .contains("model: 90%")
                .contains("stats: 90%")
                .contains("ui: 90%");

        assertThat(tempDirectory.resolve(
                "badges/coverage.svg"
        )).exists();

        for (String packageName : PACKAGES) {
            assertThat(tempDirectory.resolve(
                    "badges/jacoco/" + packageName + ".svg"
            )).exists();
        }
    }

    /** Verifies generation of a green badge at one hundred percent.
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
                "stats", new int[]{100, 0},
                "ui", new int[]{100, 0}
        );

        createReport(tempDirectory, counters);

        ProcessResult result = runGenerator(tempDirectory);

        assertThat(result.exitCode()).isZero();

        String badge = readBadge(
                tempDirectory,
                "badges/coverage.svg"
        );

        assertThat(badge)
                .contains(BadgePalette.GREEN)
                .contains("100%");
    }

    /** Verifies that coverage equal to the threshold passes.
     *
     * @throws Exception if generator execution fails
     */
    @Test
    @Story("Coverage threshold validation")
    @DisplayName("Should pass when package coverage equals threshold")
    @Description(
            "Verifies that package coverage exactly equal "
                    + "to the configured threshold is accepted."
    )
    void shouldPassWhenPackageCoverageEqualsThreshold()
            throws Exception {

        createReport(tempDirectory, validCounters());

        ProcessResult result = runGenerator(tempDirectory);

        assertThat(result.exitCode()).isZero();

        assertThat(result.output())
                .contains("core: 90%");
    }

    /** Verifies that coverage below the threshold causes failure.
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
                "logging", new int[]{90, 10},
                "session", new int[]{90, 10},
                "model", new int[]{90, 10},
                "stats", new int[]{90, 10},
                "ui", new int[]{90, 10}
        );

        createReport(tempDirectory, counters);

        ProcessResult result = runGenerator(tempDirectory);

        assertThat(result.exitCode()).isNotZero();

        assertThat(result.output())
                .contains("core: 89%")
                .contains("FAIL")
                .contains("JaCoCo package coverage threshold not met");

        String badge = readBadge(
                tempDirectory,
                "badges/jacoco/core.svg"
        );

        assertThat(badge)
                .contains(BadgePalette.YELLOW)
                .contains("89%");
    }

    /** Verifies handling of zero percent coverage.
     *
     * @throws Exception if generator execution fails
     */
    @Test
    @Story("Coverage boundary conditions")
    @DisplayName("Should handle zero percent coverage")
    @Description(
            "Verifies that a package with zero covered lines "
                    + "is processed and fails its coverage threshold."
    )
    void shouldHandleZeroPercentCoverage()
            throws Exception {

        Map<String, int[]> counters = Map.of(
                "core", new int[]{0, 100},
                "logging", new int[]{80, 10},
                "session", new int[]{90, 10},
                "model", new int[]{90, 10},
                "stats", new int[]{90, 10},
                "ui", new int[]{90, 10}
        );

        createReport(tempDirectory, counters);

        ProcessResult result = runGenerator(tempDirectory);

        assertThat(result.exitCode()).isNotZero();

        assertThat(result.output())
                .contains("core: 0%");
    }

    /** Verifies that a missing report causes failure.
     *
     * @throws Exception if process execution fails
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

    /** Verifies that an empty XML report causes failure.
     *
     * @throws Exception if process execution fails
     */
    @Test
    @Story("Invalid report handling")
    @DisplayName("Should fail when JaCoCo report is empty")
    @Description(
            "Verifies that the generator rejects an empty "
                    + "JaCoCo XML report."
    )
    void shouldFailWhenReportIsEmpty()
            throws Exception {

        createRawReport(tempDirectory, "");

        ProcessResult result = runGenerator(tempDirectory);

        assertThat(result.exitCode()).isNotZero();
    }

    /** Verifies that malformed XML causes failure.
     *
     * @throws Exception if process execution fails
     */
    @Test
    @Story("Invalid report handling")
    @DisplayName("Should fail when JaCoCo XML is malformed")
    @Description(
            "Verifies that incomplete XML markup is rejected "
                    + "by the JaCoCo report parser."
    )
    void shouldFailWhenXmlIsMalformed()
            throws Exception {

        createRawReport(
                tempDirectory,
                """
                <?xml version="1.0" encoding="UTF-8"?>
                <report name="test">
                    <package name="core">
                """
        );

        ProcessResult result = runGenerator(tempDirectory);

        assertThat(result.exitCode()).isNotZero();
    }

    /** Verifies that a missing package causes failure.
     *
     * @throws Exception if process execution fails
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
     * @throws Exception if process execution fails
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
     * @throws Exception if process execution fails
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

    /** Verifies that invalid numeric LINE attributes cause failure.
     *
     * @throws Exception if process execution fails
     */
    @Test
    @Story("Invalid report handling")
    @DisplayName("Should fail when LINE counter contains invalid numbers")
    @Description(
            "Verifies that non-numeric LINE counter attributes "
                    + "are rejected."
    )
    void shouldFailWhenLineCounterContainsInvalidNumbers()
            throws Exception {

        createRawReport(
                tempDirectory,
                """
                <?xml version="1.0" encoding="UTF-8"?>
                <report name="test">
                    <package name="core">
                        <counter type="LINE"
                                 missed="invalid"
                                 covered="90"/>
                    </package>
                </report>
                """
        );

        ProcessResult result = runGenerator(tempDirectory);

        assertThat(result.exitCode()).isNotZero();
    }

    /** Verifies that negative LINE values cause failure.
     *
     * @throws Exception if process execution fails
     */
    @Test
    @Story("Invalid report handling")
    @DisplayName("Should fail when LINE counter contains negative values")
    @Description(
            "Verifies that negative LINE counter values "
                    + "are rejected."
    )
    void shouldFailWhenLineCounterContainsNegativeValues()
            throws Exception {

        createRawReport(
                tempDirectory,
                """
                <?xml version="1.0" encoding="UTF-8"?>
                <report name="test">
                    <package name="core">
                        <counter type="LINE"
                                 missed="-1"
                                 covered="90"/>
                    </package>
                </report>
                """
        );

        ProcessResult result = runGenerator(tempDirectory);

        assertThat(result.exitCode()).isNotZero();
    }

    /** Verifies the structure and content of generated SVG files.
     *
     * @throws Exception if process execution fails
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