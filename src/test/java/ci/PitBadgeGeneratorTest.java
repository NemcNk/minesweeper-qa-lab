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
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/** Integration tests for {@link PitBadgeGenerator}.
 *
 * <p>Verifies mutation score calculations, package grouping,
 * mutation filtering, threshold validation, invalid report handling
 * and SVG badge generation using temporary PIT XML reports.</p>
 *
 * <p>The generator is executed in a separate JVM process
 * to isolate its working directory and filesystem operations.</p>
 */
@Epic("Quality Assurance")
@Feature("Mutation Testing Badges")
@Severity(SeverityLevel.CRITICAL)
@Tag("QA")
class PitBadgeGeneratorTest {

    /** Temporary working directory. */
    @TempDir
    Path tempDirectory;

    /** Configured package names. */
    private static final String[] PACKAGES = {
            "core",
            "logging",
            "session",
            "model",
            "stats"
    };

    /** Creates a valid PIT XML report.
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

    /** Creates a PIT mutation XML element.
     *
     * @param status mutation status
     * @param className fully qualified mutated class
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

    /** Creates a report containing mutations for every package.
     *
     * @return valid PIT XML report
     */
    private String createCompleteReport() {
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

        return createReport(report.toString());
    }

    /** Writes the PIT report into the temporary project directory.
     *
     * @param report XML report
     * @throws IOException if the report cannot be written
     */
    private void writeReport(String report) throws IOException {
        Path reportPath = tempDirectory.resolve(
                "target/pit-reports/mutations.xml"
        );

        Files.createDirectories(reportPath.getParent());

        Files.writeString(
                reportPath,
                report,
                StandardCharsets.UTF_8
        );
    }

    /** Executes the generator in an isolated JVM.
     *
     * @return process result
     * @throws IOException if the process cannot be started
     * @throws InterruptedException if execution is interrupted
     */
    private ProcessResult executeGenerator()
            throws IOException, InterruptedException {

        Path classesDirectory;

        try {
            classesDirectory = Path.of(
                    PitBadgeGenerator.class
                            .getProtectionDomain()
                            .getCodeSource()
                            .getLocation()
                            .toURI()
            );
        } catch (java.net.URISyntaxException exception) {
            throw new IllegalStateException(
                    "Cannot resolve PitBadgeGenerator location",
                    exception
            );
        }

        String javaExecutable = Path.of(
                System.getProperty("java.home"),
                "bin",
                System.getProperty("os.name")
                        .toLowerCase()
                        .contains("win") ? "java.exe" : "java"
        ).toString();

        Process process = new ProcessBuilder(
                javaExecutable,
                "-cp",
                classesDirectory.toString(),
                "ci.PitBadgeGenerator"
        )
                .directory(tempDirectory.toFile())
                .redirectErrorStream(true)
                .start();

        boolean completed = process.waitFor(
                30,
                TimeUnit.SECONDS
        );

        if (!completed) {
            process.destroyForcibly();
            process.waitFor();

            throw new IllegalStateException(
                    "PitBadgeGenerator execution timed out"
            );
        }

        String output = new String(
                process.getInputStream().readAllBytes(),
                StandardCharsets.UTF_8
        );

        return new ProcessResult(
                process.exitValue(),
                output
        );
    }

    /** Contains the generator exit code and console output.
     *
     * @param exitCode process exit code
     * @param output combined standard output and error output
     */
    private record ProcessResult(
            int exitCode,
            String output
    ) {
    }

    /** Verifies successful generation of all mutation badges.
     *
     * @throws Exception if generator execution fails
     */
    @Test
    @Story("Badge generation")
    @DisplayName(
            "Should generate all package and overall mutation badges"
    )
    @Description(
            "Verifies that a valid PIT report generates five package "
                    + "badges and one overall mutation badge."
    )
    void shouldGenerateAllMutationBadges() throws Exception {

        writeReport(createCompleteReport());

        ProcessResult result = executeGenerator();

        assertThat(result.exitCode())
                .as("Generator output: %s", result.output())
                .isZero();

        assertThat(tempDirectory.resolve("badges/mutation.svg"))
                .exists()
                .isRegularFile();

        for (String packageName : PACKAGES) {
            assertThat(
                    tempDirectory.resolve(
                            "badges/pit/" + packageName + ".svg"
                    )
            )
                    .exists()
                    .isRegularFile();
        }
    }

    /** Verifies correct mutation score calculation.
     *
     * @throws Exception if generator execution fails
     */
    @Test
    @Story("Mutation score calculation")
    @DisplayName("Should calculate mutation score correctly")
    @Description(
            "Verifies that two killed mutations and one survived "
                    + "mutation produce a mutation score of 67 percent."
    )
    void shouldCalculateMutationScoreCorrectly() throws Exception {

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

        writeReport(createReport(report.toString()));

        ProcessResult result = executeGenerator();

        assertThat(result.exitCode()).isNotZero();

        assertThat(result.output())
                .contains("core: 67% (2/3)")
                .contains("mutation threshold not met");

        String badge = Files.readString(
                tempDirectory.resolve("badges/pit/core.svg")
        );

        assertThat(badge)
                .contains(">67%</text>");
    }

    /** Verifies that non-viable mutations are excluded from scoring.
     *
     * @throws Exception if generator execution fails
     */
    @Test
    @Story("Mutation filtering")
    @DisplayName("Should exclude non-viable mutations from score")
    @Description(
            "Verifies that NON_VIABLE mutations do not contribute "
                    + "to either the killed count or total mutation count."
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

        assertThat(result.exitCode()).isZero();

        assertThat(result.output())
                .contains("core: 100% (1/1)");

        String badge = Files.readString(
                tempDirectory.resolve("badges/pit/core.svg")
        );

        assertThat(badge)
                .contains(">100%</text>");
    }

    /** Verifies that a missing PIT report causes failure.
     *
     * @throws Exception if generator execution fails
     */
    @Test
    @Story("Report validation")
    @DisplayName("Should fail when PIT report is missing")
    @Description(
            "Verifies that the generator fails when mutations.xml "
                    + "does not exist."
    )
    void shouldFailWhenReportIsMissing() throws Exception {

        ProcessResult result = executeGenerator();

        assertThat(result.exitCode()).isNotZero();

        assertThat(result.output())
                .contains("PIT report not found");
    }

    /** Verifies that mutations without mutatedClass are rejected.
     *
     * @throws Exception if generator execution fails
     */
    @Test
    @Story("Report validation")
    @DisplayName("Should fail when mutated class is missing")
    @Description(
            "Verifies that malformed PIT mutations without "
                    + "mutatedClass elements are rejected."
    )
    void shouldFailWhenMutatedClassIsMissing() throws Exception {

        StringBuilder report = new StringBuilder();

        for (String packageName : PACKAGES) {
            report.append(mutation(
                    "KILLED",
                    packageName + ".Example"
            ));
        }

        report.append("""
                <mutation status="KILLED">
                    <sourceFile>Example.java</sourceFile>
                </mutation>
                """);

        writeReport(createReport(report.toString()));

        ProcessResult result = executeGenerator();

        assertThat(result.exitCode()).isNotZero();

        assertThat(result.output())
                .contains("mutatedClass element not found");
    }

    /** Verifies that a missing configured package is rejected.
     *
     * @throws Exception if generator execution fails
     */
    @Test
    @Story("Report validation")
    @DisplayName("Should fail when package is missing")
    @Description(
            "Verifies that the generator rejects a PIT report "
                    + "which does not contain mutations for "
                    + "all configured packages."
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
                .contains(
                        "Package not found in PIT report: core"
                );
    }

    /** Verifies that unsupported mutation statuses are rejected.
     *
     * @throws Exception if generator execution fails
     */
    @Test
    @Story("Report validation")
    @DisplayName("Should reject unknown mutation statuses")
    @Description(
            "Verifies that the generator rejects mutation statuses "
                    + "that are not supported by its status mapping."
    )
    void shouldRejectUnknownMutationStatus() throws Exception {

        StringBuilder report = new StringBuilder();

        for (String packageName : PACKAGES) {
            report.append(mutation(
                    "KILLED",
                    packageName + ".Example"
            ));
        }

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

    /** Verifies that packages without viable mutations are rejected.
     *
     * @throws Exception if generator execution fails
     */
    @Test
    @Story("Mutation threshold validation")
    @DisplayName(
            "Should fail when a package has no viable mutations"
    )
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

    /** Verifies green badge color for a full mutation score.
     *
     * @throws Exception if generator execution fails
     */
    @Test
    @Story("SVG badge colors")
    @DisplayName(
            "Should use green color for 100 percent mutation score"
    )
    @Description(
            "Verifies that a mutation score of 100 percent "
                    + "uses the configured green badge color."
    )
    void shouldUseGreenColorForFullMutationScore()
            throws Exception {

        StringBuilder report = new StringBuilder();

        for (String packageName : PACKAGES) {
            report.append(mutation(
                    "KILLED",
                    packageName + ".Example"
            ));
        }

        writeReport(createReport(report.toString()));

        ProcessResult result = executeGenerator();

        assertThat(result.exitCode()).isZero();

        String badge = Files.readString(
                tempDirectory.resolve("badges/pit/core.svg")
        );

        assertThat(badge)
                .contains(BadgePalette.GREEN);
    }

    /** Verifies yellow badge color for an intermediate mutation score.
     *
     * @throws Exception if generator execution fails
     */
    @Test
    @Story("SVG badge colors")
    @DisplayName(
            "Should use yellow color for intermediate mutation score"
    )
    @Description(
            "Verifies that a mutation score of 75 percent "
                    + "uses the configured yellow badge color."
    )
    void shouldUseYellowColorForIntermediateScore()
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

        String badge = Files.readString(
                tempDirectory.resolve("badges/pit/core.svg")
        );

        assertThat(badge)
                .contains(BadgePalette.YELLOW);
    }

    /** Verifies red badge color for a low mutation score.
     *
     * @throws Exception if generator execution fails
     */
    @Test
    @Story("SVG badge colors")
    @DisplayName("Should use red color for low mutation score")
    @Description(
            "Verifies that a mutation score below 70 percent "
                    + "uses the configured red badge color."
    )
    void shouldUseRedColorForLowMutationScore()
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

        String badge = Files.readString(
                tempDirectory.resolve("badges/pit/core.svg")
        );

        assertThat(badge)
                .contains(BadgePalette.RED);
    }
}