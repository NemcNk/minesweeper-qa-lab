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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for {@link PitBadgeGenerator}.
 *
 * <p>Verifies PIT XML processing, mutation score calculations,
 * package grouping, mutation status validation, threshold handling,
 * invalid report processing and SVG badge generation.</p>
 *
 * <p>The generator is executed in a separate JVM process
 * to isolate its working directory and filesystem operations.</p>
 */
@Epic("Quality Assurance")
@Feature("Mutation Testing Badges")
@Severity(SeverityLevel.CRITICAL)
@Tag("QA")
class PitBadgeGeneratorTest {

    /**
     * Temporary working directory used by the generator process.
     */
    @TempDir
    Path tempDirectory;

    /**
     * Configured package names used by the PIT generator.
     */
    private static final String[] PACKAGES = {
            "core",
            "logging",
            "session",
            "model",
            "stats"
    };

    /**
     * Creates a complete PIT XML document.
     *
     * @param mutations mutation XML elements
     * @return complete PIT XML document
     */
    private String createReport(String... mutations) {

        return """
                <?xml version="1.0" encoding="UTF-8"?>
                <mutations>
                    %s
                </mutations>
                """.formatted(String.join("\n", mutations));
    }

    /**
     * Creates a PIT mutation XML element.
     *
     * @param status    mutation status
     * @param className fully qualified mutated class name
     * @return mutation XML element
     */
    private String mutation(
            String status,
            String className
    ) {

        return """
                <mutation detected="true" status="%s">
                    <sourceFile>Example.java</sourceFile>
                    <mutatedClass>%s</mutatedClass>
                </mutation>
                """.formatted(status, className);
    }

    /**
     * Creates a mutation without a status attribute.
     *
     * @param className fully qualified mutated class name
     * @return mutation XML element without status
     */
    private String mutationWithoutStatus(String className) {

        return """
                <mutation detected="true">
                    <sourceFile>Example.java</sourceFile>
                    <mutatedClass>%s</mutatedClass>
                </mutation>
                """.formatted(className);
    }

    /**
     * Creates a mutation without a mutatedClass element.
     *
     * @return mutation XML element without mutatedClass
     */
    private String mutationWithoutClass() {

        return """
                <mutation detected="true" status="KILLED">
                    <sourceFile>Example.java</sourceFile>
                </mutation>
                """;
    }

    /**
     * Creates mutations containing four killed mutations
     * and one survived mutation for every configured package.
     *
     * <p>Each package therefore has an 80 percent mutation score.</p>
     *
     * @return mutation XML elements without the root element
     */
    private String createCompleteMutations() {

        StringBuilder report = new StringBuilder();

        for (String packageName : PACKAGES) {

            for (int i = 0; i < 4; i++) {
                report.append(mutation(
                        "KILLED",
                        packageName + ".Example"
                ));
            }

            report.append(mutation(
                    "SURVIVED",
                    packageName + ".Example"
            ));
        }

        return report.toString();
    }

    /**
     * Creates mutations containing one killed mutation
     * for every configured package.
     *
     * <p>Each package therefore has a 100 percent mutation score.</p>
     *
     * @return mutation XML elements without the root element
     */
    private String createPerfectMutations() {

        StringBuilder report = new StringBuilder();

        for (String packageName : PACKAGES) {

            report.append(mutation(
                    "KILLED",
                    packageName + ".Example"
            ));
        }

        return report.toString();
    }

    /**
     * Creates mutations containing two killed mutations
     * and one survived mutation for every package.
     *
     * <p>Each package therefore has a rounded score of 67 percent.</p>
     *
     * @return mutation XML elements without the root element
     */
    private String createIntermediateMutations() {

        StringBuilder report = new StringBuilder();

        for (String packageName : PACKAGES) {

            report.append(mutation(
                    "KILLED",
                    packageName + ".Example"
            ));

            report.append(mutation(
                    "KILLED",
                    packageName + ".Example"
            ));

            report.append(mutation(
                    "SURVIVED",
                    packageName + ".Example"
            ));
        }

        return report.toString();
    }

    /**
     * Writes the PIT report into the temporary project directory.
     *
     * @param report XML report content
     * @throws IOException if the report cannot be written
     */
    private void writeReport(String report) throws IOException {

        Path reportPath = tempDirectory.resolve(
                "minesweeper-app/target/pit-reports/mutations.xml"
        );

        Files.createDirectories(reportPath.getParent());

        Files.writeString(
                reportPath,
                report,
                StandardCharsets.UTF_8
        );
    }

    /**
     * Reads a generated SVG badge.
     *
     * @param relativePath badge path relative to the temporary directory
     * @return SVG file content
     * @throws IOException if the badge cannot be read
     */
    private String readBadge(String relativePath) throws IOException {

        return Files.readString(
                tempDirectory.resolve(relativePath),
                StandardCharsets.UTF_8
        );
    }

    /**
     * Checks whether the operating system is Windows.
     *
     * @return true if the current operating system is Windows
     */
    private boolean isWindows() {

        return System.getProperty("os.name")
                .toLowerCase(Locale.ROOT)
                .contains("win");
    }

    /**
     * Stores the result of an external generator process.
     *
     * @param exitCode process exit code
     * @param output   combined standard output and error output
     */
    private record ProcessResult(
            int exitCode,
            String output
    ) {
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

    /**
     * Retrieves the JaCoCo Java agent argument from the current JVM.
     *
     * @return JaCoCo Java agent argument
     * @throws IllegalStateException if JaCoCo agent is not configured
     */
    private String getJacocoAgentArgument() {

        List<String> arguments = ManagementFactory
                .getRuntimeMXBean()
                .getInputArguments();

        return arguments.stream()
                .filter(argument ->
                        argument.startsWith("-javaagent:")
                                && argument.toLowerCase(Locale.ROOT)
                                .contains("jacoco")
                )
                .findFirst()
                .orElseThrow(() ->
                        new IllegalStateException(
                                "JaCoCo Java agent is not configured. "
                                        + "JVM arguments: " + arguments
                        )
                );
    }

    /**
     * Executes the PIT badge generator in a separate JVM process.
     *
     * <p>The JaCoCo Java agent is propagated to the child process
     * to ensure that generator execution is included in coverage data.</p>
     *
     * @return generator process exit code and console output
     * @throws Exception if process execution or output reading fails
     */
    private ProcessResult executeGenerator() throws Exception {

        String executable = Path.of(
                System.getProperty("java.home"),
                "bin",
                isWindows() ? "java.exe" : "java"
        ).toString();

        List<String> command = new ArrayList<>();

        command.add(executable);
        command.add(getJacocoAgentArgument());
        command.add("-cp");
        command.add(buildClasspath());
        command.add("ci.PitBadgeGenerator");

        Path outputFile = tempDirectory.resolve(
                "generator-output.txt"
        );

        Process process = new ProcessBuilder(command)
                .directory(tempDirectory.toFile())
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


    /**
     * Verifies successful generation of all package and overall badges.
     *
     * @throws Exception if report creation or generator execution fails
     */
    @Test
    @Story("Badge generation")
    @DisplayName("Should generate all package and overall mutation badges")
    @Description(
            "Verifies that a valid PIT report generates "
                    + "five package badges and one overall badge."
    )
    void shouldGenerateAllMutationBadges() throws Exception {

        writeReport(createReport(createCompleteMutations()));

        ProcessResult result = executeGenerator();

        assertThat(result.exitCode())
                .as("Generator output: %s", result.output())
                .isZero();

        assertThat(tempDirectory.resolve("badges/mutation.svg"))
                .exists()
                .isRegularFile();

        for (String packageName : PACKAGES) {

            assertThat(tempDirectory.resolve(
                    "badges/pit/" + packageName + ".svg"
            ))
                    .exists()
                    .isRegularFile();
        }

        assertThat(result.output())
                .contains("Overall mutation score: 80%");
    }

    /**
     * Verifies correct calculation of mutation scores.
     *
     * <p>Two killed mutations and one survived mutation
     * produce a rounded mutation score of 67 percent.</p>
     *
     * @throws Exception if report creation or generator execution fails
     */
    @Test
    @Story("Mutation score calculation")
    @DisplayName("Should calculate mutation score correctly")
    @Description(
            "Verifies that two killed mutations and one survived "
                    + "mutation produce a mutation score of 67 percent."
    )
    void shouldCalculateMutationScoreCorrectly() throws Exception {

        writeReport(createReport(createIntermediateMutations()));

        ProcessResult result = executeGenerator();

        assertThat(result.exitCode()).isNotZero();

        assertThat(result.output())
                .contains("core: 67% (2/3)")
                .contains("PIT package mutation threshold not met");

        assertThat(readBadge("badges/pit/core.svg"))
                .contains(">67%</text>");
    }

    /**
     * Verifies that non-viable mutations are excluded from scoring.
     *
     * <p>NON_VIABLE mutations must not increase either
     * the killed mutation count or the total viable mutation count.</p>
     *
     * @throws Exception if report creation or generator execution fails
     */
    @Test
    @Story("Mutation filtering")
    @DisplayName("Should exclude non-viable mutations from score")
    @Description(
            "Verifies that NON_VIABLE mutations do not contribute "
                    + "to killed or total mutation counters."
    )
    void shouldExcludeNonViableMutations() throws Exception {

        StringBuilder report = new StringBuilder();

        for (String packageName : PACKAGES) {

            report.append(mutation(
                    "KILLED",
                    packageName + ".Example"
            ));

            report.append(mutation(
                    "NON_VIABLE",
                    packageName + ".Example"
            ));
        }

        writeReport(createReport(report.toString()));

        ProcessResult result = executeGenerator();

        assertThat(result.exitCode())
                .as("Generator output: %s", result.output())
                .isZero();

        assertThat(result.output())
                .contains("core: 100% (1/1)");

        assertThat(readBadge("badges/pit/core.svg"))
                .contains(">100%</text>");
    }

    /**
     * Verifies that every supported viable unkilled mutation status
     * is accepted and included in score calculations.
     *
     * @param status PIT mutation status
     * @throws Exception if report creation or generator execution fails
     */
    @ParameterizedTest
    @ValueSource(strings = {
            "SURVIVED",
            "NO_COVERAGE",
            "TIMED_OUT",
            "MEMORY_ERROR",
            "RUN_ERROR",
            "STARTED",
            "NOT_STARTED"
    })
    @Story("Mutation status validation")
    @DisplayName("Should accept supported viable mutation statuses")
    @Description(
            "Verifies that all supported viable unkilled statuses "
                    + "are included in mutation score calculations."
    )
    void shouldAcceptViableUnkilledStatuses(String status)
            throws Exception {

        StringBuilder report = new StringBuilder(
                createPerfectMutations()
        );

        report.append(mutation(
                status,
                "core.Example"
        ));

        writeReport(createReport(report.toString()));

        ProcessResult result = executeGenerator();

        assertThat(result.exitCode()).isNotZero();

        assertThat(result.output())
                .contains("core: 50% (1/2)")
                .contains("PIT package mutation threshold not met");

        assertThat(readBadge("badges/pit/core.svg"))
                .contains(">50%</text>");
    }

    /**
     * Verifies that a missing PIT report causes generator failure.
     *
     * @throws Exception if generator execution fails
     */
    @Test
    @Story("Report validation")
    @DisplayName("Should fail when PIT report is missing")
    @Description(
            "Verifies that the generator rejects a missing "
                    + "mutations.xml report."
    )
    void shouldFailWhenReportIsMissing() throws Exception {

        ProcessResult result = executeGenerator();

        assertThat(result.exitCode()).isNotZero();

        assertThat(result.output())
                .contains("PIT report not found");
    }

    /**
     * Verifies that an empty PIT report causes generator failure.
     *
     * @throws Exception if report creation or generator execution fails
     */
    @Test
    @Story("Report validation")
    @DisplayName("Should fail when PIT report is empty")
    @Description(
            "Verifies that the generator rejects an empty XML report."
    )
    void shouldFailWhenReportIsEmpty() throws Exception {

        writeReport("");

        ProcessResult result = executeGenerator();

        assertThat(result.exitCode()).isNotZero();
    }

    /**
     * Verifies that malformed PIT XML causes generator failure.
     *
     * @throws Exception if report creation or generator execution fails
     */
    @Test
    @Story("Report validation")
    @DisplayName("Should fail when PIT XML is malformed")
    @Description(
            "Verifies that incomplete XML markup is rejected "
                    + "by the XML parser."
    )
    void shouldFailWhenXmlIsMalformed() throws Exception {

        writeReport("""
                <?xml version="1.0" encoding="UTF-8"?>
                <mutations>
                    <mutation status="KILLED">
                """);

        ProcessResult result = executeGenerator();

        assertThat(result.exitCode()).isNotZero();
    }

    /**
     * Verifies that mutations without a status attribute are rejected.
     *
     * @throws Exception if report creation or generator execution fails
     */
    @Test
    @Story("Report validation")
    @DisplayName("Should fail when mutation status is missing")
    @Description(
            "Verifies that mutations without a status attribute "
                    + "are rejected with an appropriate error."
    )
    void shouldFailWhenMutationStatusIsMissing() throws Exception {

        StringBuilder report = new StringBuilder(
                createPerfectMutations()
        );

        report.append(mutationWithoutStatus("core.Example"));

        writeReport(createReport(report.toString()));

        ProcessResult result = executeGenerator();

        assertThat(result.exitCode()).isNotZero();

        assertThat(result.output())
                .contains("Mutation status not found");
    }

    /**
     * Verifies that unknown mutation statuses are rejected.
     *
     * @throws Exception if report creation or generator execution fails
     */
    @Test
    @Story("Report validation")
    @DisplayName("Should reject unknown mutation statuses")
    @Description(
            "Verifies that unsupported PIT mutation statuses "
                    + "are rejected."
    )
    void shouldRejectUnknownMutationStatus() throws Exception {

        StringBuilder report = new StringBuilder(
                createPerfectMutations()
        );

        report.append(mutation(
                "UNKNOWN",
                "core.Example"
        ));

        writeReport(createReport(report.toString()));

        ProcessResult result = executeGenerator();

        assertThat(result.exitCode()).isNotZero();

        assertThat(result.output())
                .contains("Unknown PIT mutation status: UNKNOWN");
    }

    /**
     * Verifies that mutations without a mutatedClass element are rejected.
     *
     * @throws Exception if report creation or generator execution fails
     */
    @Test
    @Story("Report validation")
    @DisplayName("Should fail when mutated class is missing")
    @Description(
            "Verifies that mutations without mutatedClass "
                    + "elements are rejected."
    )
    void shouldFailWhenMutatedClassIsMissing() throws Exception {

        StringBuilder report = new StringBuilder(
                createPerfectMutations()
        );

        report.append(mutationWithoutClass());

        writeReport(createReport(report.toString()));

        ProcessResult result = executeGenerator();

        assertThat(result.exitCode()).isNotZero();

        assertThat(result.output())
                .contains("mutatedClass element not found");
    }

    /**
     * Verifies that a missing configured package is rejected.
     *
     * @throws Exception if report creation or generator execution fails
     */
    @Test
    @Story("Report validation")
    @DisplayName("Should fail when package is missing")
    @Description(
            "Verifies that the generator rejects reports "
                    + "which do not contain all configured packages."
    )
    void shouldFailWhenPackageIsMissing() throws Exception {

        StringBuilder report = new StringBuilder();

        for (String packageName : PACKAGES) {

            if (!"core".equals(packageName)) {
                report.append(mutation(
                        "KILLED",
                        packageName + ".Example"
                ));
            }
        }

        writeReport(createReport(report.toString()));

        ProcessResult result = executeGenerator();

        assertThat(result.exitCode()).isNotZero();

        assertThat(result.output())
                .contains("Package not found in PIT report: core");
    }

    /**
     * Verifies that packages without viable mutations are rejected.
     *
     * <p>A package containing only NON_VIABLE mutations
     * must not be accepted for mutation score calculation.</p>
     *
     * @throws Exception if report creation or generator execution fails
     */
    @Test
    @Story("Mutation threshold validation")
    @DisplayName("Should fail when package has no viable mutations")
    @Description(
            "Verifies that a package containing only NON_VIABLE "
                    + "mutations is rejected."
    )
    void shouldFailWhenPackageHasNoViableMutations()
            throws Exception {

        StringBuilder report = new StringBuilder();

        for (String packageName : PACKAGES) {

            if (!"core".equals(packageName)) {
                report.append(mutation(
                        "KILLED",
                        packageName + ".Example"
                ));
            }
        }

        report.append(mutation(
                "NON_VIABLE",
                "core.Example"
        ));

        writeReport(createReport(report.toString()));

        ProcessResult result = executeGenerator();

        assertThat(result.exitCode()).isNotZero();

        assertThat(result.output())
                .contains(
                        "No viable mutations found for package: core"
                );
    }

    /**
     * Verifies that mutated class names without package separators
     * are rejected.
     *
     * @throws Exception if report creation or generator execution fails
     */
    @Test
    @Story("Report validation")
    @DisplayName("Should reject class name without package")
    @Description(
            "Verifies that mutated class names without a package "
                    + "separator are rejected."
    )
    void shouldRejectClassNameWithoutPackage() throws Exception {

        StringBuilder report = new StringBuilder(
                createPerfectMutations()
        );

        report.append(mutation(
                "KILLED",
                "Example"
        ));

        writeReport(createReport(report.toString()));

        ProcessResult result = executeGenerator();

        assertThat(result.exitCode()).isNotZero();

        assertThat(result.output())
                .contains("Invalid mutated class name: Example");
    }

    /**
     * Verifies that mutated class names ending with a dot are rejected.
     *
     * @throws Exception if report creation or generator execution fails
     */
    @Test
    @Story("Report validation")
    @DisplayName("Should reject class name ending with dot")
    @Description(
            "Verifies that mutated class names with an empty "
                    + "class name are rejected."
    )
    void shouldRejectClassNameEndingWithDot() throws Exception {

        StringBuilder report = new StringBuilder(
                createPerfectMutations()
        );

        report.append(mutation(
                "KILLED",
                "core."
        ));

        writeReport(createReport(report.toString()));

        ProcessResult result = executeGenerator();

        assertThat(result.exitCode()).isNotZero();

        assertThat(result.output())
                .contains("Invalid mutated class name: core.");
    }

    /**
     * Verifies that mutations belonging to unknown packages are rejected.
     *
     * @throws Exception if report creation or generator execution fails
     */
    @Test
    @Story("Report validation")
    @DisplayName("Should reject unknown packages")
    @Description(
            "Verifies that mutations belonging to packages "
                    + "outside the configured package list are rejected."
    )
    void shouldRejectUnknownPackage() throws Exception {

        StringBuilder report = new StringBuilder(
                createPerfectMutations()
        );

        report.append(mutation(
                "KILLED",
                "unknown.Example"
        ));

        writeReport(createReport(report.toString()));

        ProcessResult result = executeGenerator();

        assertThat(result.exitCode()).isNotZero();

        assertThat(result.output())
                .contains(
                        "Mutation counters not found for package: unknown"
                );
    }

    /**
     * Verifies that a perfect mutation score produces green badges.
     *
     * @throws Exception if report creation or generator execution fails
     */
    @Test
    @Story("SVG badge colors")
    @DisplayName("Should generate green badges for 100 percent score")
    @Description(
            "Verifies that a mutation score of 100 percent "
                    + "produces green package and overall badges."
    )
    void shouldGenerateGreenBadgesForFullMutationScore()
            throws Exception {

        writeReport(createReport(createPerfectMutations()));

        ProcessResult result = executeGenerator();

        assertThat(result.exitCode())
                .as("Generator output: %s", result.output())
                .isZero();

        assertThat(readBadge("badges/mutation.svg"))
                .contains(BadgePalette.GREEN)
                .contains("100%");

        assertThat(readBadge("badges/pit/core.svg"))
                .contains(BadgePalette.GREEN)
                .contains("100%");
    }

    /**
     * Verifies that an intermediate mutation score produces yellow badges.
     *
     * <p>Three killed mutations and one survived mutation
     * produce a score of 75 percent.</p>
     *
     * @throws Exception if report creation or generator execution fails
     */
    @Test
    @Story("SVG badge colors")
    @DisplayName("Should generate yellow badges for intermediate score")
    @Description(
            "Verifies that a mutation score of 75 percent "
                    + "produces yellow package badges."
    )
    void shouldGenerateYellowBadgesForIntermediateScore()
            throws Exception {

        StringBuilder report = new StringBuilder();

        for (String packageName : PACKAGES) {

            for (int i = 0; i < 3; i++) {
                report.append(mutation(
                        "KILLED",
                        packageName + ".Example"
                ));
            }

            report.append(mutation(
                    "SURVIVED",
                    packageName + ".Example"
            ));
        }

        writeReport(createReport(report.toString()));

        ProcessResult result = executeGenerator();

        assertThat(result.exitCode()).isNotZero();

        assertThat(readBadge("badges/pit/core.svg"))
                .contains(BadgePalette.YELLOW)
                .contains("75%");
    }

    /**
     * Verifies that a low mutation score produces red badges.
     *
     * <p>One killed mutation and three survived mutations
     * produce a mutation score of 25 percent.</p>
     *
     * @throws Exception if report creation or generator execution fails
     */
    @Test
    @Story("SVG badge colors")
    @DisplayName("Should generate red badges for low mutation score")
    @Description(
            "Verifies that a mutation score below the lower "
                    + "threshold produces red package and overall badges."
    )
    void shouldGenerateRedBadgesForLowMutationScore()
            throws Exception {

        StringBuilder report = new StringBuilder();

        for (String packageName : PACKAGES) {

            report.append(mutation(
                    "KILLED",
                    packageName + ".Example"
            ));

            for (int i = 0; i < 3; i++) {
                report.append(mutation(
                        "SURVIVED",
                        packageName + ".Example"
                ));
            }
        }

        writeReport(createReport(report.toString()));

        ProcessResult result = executeGenerator();

        assertThat(result.exitCode()).isNotZero();

        assertThat(readBadge("badges/pit/core.svg"))
                .contains(BadgePalette.RED)
                .contains("25%");

        assertThat(readBadge("badges/mutation.svg"))
                .contains(BadgePalette.RED);
    }

    /**
     * Verifies that a mutation score equal to the configured threshold
     * is accepted.
     *
     * @throws Exception if report creation or generator execution fails
     */
    @Test
    @Story("Mutation threshold validation")
    @DisplayName("Should pass when mutation score equals threshold")
    @Description(
            "Verifies that a mutation score exactly equal "
                    + "to the configured 80 percent threshold passes."
    )
    void shouldPassWhenMutationScoreEqualsThreshold()
            throws Exception {

        writeReport(createReport(createCompleteMutations()));

        ProcessResult result = executeGenerator();

        assertThat(result.exitCode())
                .as("Generator output: %s", result.output())
                .isZero();

        assertThat(result.output())
                .contains("core: 80% (4/5)")
                .contains("[PASS]");
    }

    /**
     * Verifies that the utility class constructor cannot be used.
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
    void shouldPreventUtilityClassInstantiation() throws Exception {

        var constructor =
                PitBadgeGenerator.class.getDeclaredConstructor();

        constructor.setAccessible(true);

        assertThat(
                org.assertj.core.api.Assertions.catchThrowable(
                        constructor::newInstance
                )
        )
                .isInstanceOf(InvocationTargetException.class)
                .hasCauseInstanceOf(IllegalStateException.class);
    }
}
