package ci.traceability;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Builds the traceability matrix between the SRS and the automated tests.
 *
 * <p>Requirements are read from the SRS in Markdown format, tests from
 * Allure result files. A test belongs to a requirement when it carries
 * {@code @TmsLink("REQ-xxx")}. The matrix is written to a Markdown file
 * and to an Excel workbook.</p>
 *
 * <p>Usage:</p>
 * <pre>
 * java -cp "quality-tools/target/classes:quality-tools/target/lib/*" \
 *     ci.traceability.TraceabilityMatrixGenerator \
 *     --srs docs/requirements/Minesweeper_SRS_EN.md \
 *     --results minesweeper-app/target/allure-results \
 *     --manual docs/requirements/manual-verification.json \
 *     --out target/traceability --fail-on High
 * </pre>
 *
 * <p>Options: {@code --srs} (required), {@code --results} (required, one
 * or more folders), {@code --out} (default {@code target/traceability}),
 * {@code --manual} (JSON with manually verified requirements),
 * {@code --fail-on} ({@code none}, {@code High}, {@code Medium} or
 * {@code Low}; default {@code High}) and {@code --no-xlsx}.</p>
 *
 * <p>The process fails when a requirement of the chosen priority or higher
 * has no test and no manual verification, or when a test points to a
 * requirement that does not exist.</p>
 */
public final class TraceabilityMatrixGenerator {

    /** Exit code of a successful run. */
    static final int OK = 0;

    /** Exit code when the traceability checks failed. */
    static final int CHECK_FAILED = 1;

    /** Exit code when the input is missing or the options are wrong. */
    static final int BAD_INPUT = 2;

    /** Default output folder. */
    private static final String DEFAULT_OUTPUT = "target/traceability";

    /** Name of the Markdown file. */
    private static final String MARKDOWN_FILE = "traceability-matrix.md";

    /** Name of the Excel file. */
    private static final String XLSX_FILE = "traceability-matrix.xlsx";

    /** Format of the generation time. */
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /**
     * Command-line options.
     *
     * @param srs SRS file
     * @param results folders with Allure results
     * @param out output folder
     * @param manual file with manually verified requirements, may be empty
     * @param failOn lowest priority for which a missing test is an error,
     *               empty to disable the check
     * @param xlsx whether to write the Excel file
     */
    record Options(
            Path srs,
            List<Path> results,
            Path out,
            Optional<Path> manual,
            Optional<String> failOn,
            boolean xlsx
    ) {
    }

    /**
     * Prevents instantiation of this utility class.
     */
    private TraceabilityMatrixGenerator() {
        throw new IllegalStateException(
                "Utility class must not be instantiated"
        );
    }

    /**
     * Builds the matrix and fails the process if the checks do not pass.
     *
     * @param args command-line arguments
     */
    public static void main(final String[] args) {
        final int code = run(args, System.out, System.err);
        if (code != OK) {
            throw new IllegalStateException(
                    "Traceability check failed (exit code " + code + ")"
            );
        }
    }

    /**
     * Runs the generator.
     *
     * @param args command-line arguments
     * @param out stream for the normal output
     * @param err stream for errors and warnings
     * @return {@link #OK}, {@link #CHECK_FAILED} or {@link #BAD_INPUT}
     */
    static int run(
            final String[] args,
            final PrintStream out,
            final PrintStream err
    ) {
        final Options options;
        try {
            options = parseOptions(args);
        } catch (IllegalArgumentException e) {
            err.println("ERROR: " + e.getMessage());
            return BAD_INPUT;
        }

        try {
            return generate(options, out, err);
        } catch (IOException e) {
            err.println("ERROR: " + e.getMessage());
            return BAD_INPUT;
        }
    }

    /**
     * Parses the command-line arguments.
     *
     * @param args command-line arguments
     * @return the options
     * @throws IllegalArgumentException if an option is unknown or invalid
     */
    static Options parseOptions(final String[] args) {
        Path srs = null;
        final List<Path> results = new ArrayList<>();
        Path out = Path.of(DEFAULT_OUTPUT);
        Path manual = null;
        String failOn = "High";
        boolean xlsx = true;

        int i = 0;
        while (i < args.length) {
            final String arg = args[i++];
            switch (arg) {
                case "--srs" -> srs = Path.of(value(args, i++, arg));
                case "--out" -> out = Path.of(value(args, i++, arg));
                case "--manual" -> manual = Path.of(value(args, i++, arg));
                case "--fail-on" -> failOn = value(args, i++, arg);
                case "--no-xlsx" -> xlsx = false;
                case "--results" -> {
                    results.add(Path.of(value(args, i++, arg)));
                    while (i < args.length && !args[i].startsWith("--")) {
                        results.add(Path.of(args[i++]));
                    }
                }
                default -> throw new IllegalArgumentException(
                        "Unknown option: " + arg);
            }
        }

        if (srs == null) {
            throw new IllegalArgumentException("--srs is required");
        }
        if (results.isEmpty()) {
            throw new IllegalArgumentException("--results is required");
        }
        final Optional<String> level = failLevel(failOn);
        return new Options(srs, results, out, Optional.ofNullable(manual),
                level, xlsx);
    }

    /**
     * Returns the value that follows an option.
     *
     * @param args command-line arguments
     * @param index index of the expected value
     * @param option name of the option, for the error message
     * @return the value
     * @throws IllegalArgumentException if the value is missing
     */
    private static String value(
            final String[] args,
            final int index,
            final String option
    ) {
        if (index >= args.length) {
            throw new IllegalArgumentException(option + " needs a value");
        }
        return args[index];
    }

    /**
     * Validates the value of {@code --fail-on}.
     *
     * @param failOn value given by the user
     * @return the priority, or empty for {@code none}
     * @throws IllegalArgumentException if the value is not recognised
     */
    private static Optional<String> failLevel(final String failOn) {
        if ("none".equalsIgnoreCase(failOn)) {
            return Optional.empty();
        }
        for (final String priority : List.of("High", "Medium", "Low")) {
            if (priority.equalsIgnoreCase(failOn)) {
                return Optional.of(priority);
            }
        }
        throw new IllegalArgumentException(
                "--fail-on must be none, High, Medium or Low: " + failOn);
    }

    /**
     * Reads the inputs, writes the matrix and checks it.
     *
     * @param options command-line options
     * @param out stream for the normal output
     * @param err stream for errors and warnings
     * @return exit code
     * @throws IOException if a file cannot be read or written
     */
    private static int generate(
            final Options options,
            final PrintStream out,
            final PrintStream err
    ) throws IOException {
        if (!Files.isRegularFile(options.srs())) {
            err.println("ERROR: SRS not found: " + options.srs());
            return BAD_INPUT;
        }
        final List<Requirement> requirements =
                SrsParser.parse(options.srs());
        if (requirements.isEmpty()) {
            err.println("ERROR: no '#### REQ-nnn · title' headings in "
                    + options.srs());
            return BAD_INPUT;
        }

        final AllureResultsReader.Outcome outcome =
                AllureResultsReader.read(options.results());
        outcome.warnings().forEach(w -> err.println("WARN: " + w));
        if (outcome.files() == 0) {
            err.println("ERROR: no *-result.json files in "
                    + options.results() + " (were the tests run?)");
            return BAD_INPUT;
        }

        if (options.manual().isPresent()
                && !Files.isRegularFile(options.manual().get())) {
            err.println("WARN: manual verification file not found: "
                    + options.manual().get());
        }
        final Map<String, String> manual =
                ManualVerification.load(options.manual().orElse(null));

        final TraceabilityReport report = TraceabilityBuilder.build(
                requirements, outcome.tests(), manual);

        Files.createDirectories(options.out());
        MarkdownWriter.write(
                options.out().resolve(MARKDOWN_FILE),
                report,
                Objects.toString(options.srs().getFileName(), ""),
                LocalDateTime.now().format(TIME_FORMAT)
        );
        if (options.xlsx()) {
            XlsxWriter.write(options.out().resolve(XLSX_FILE), report);
        }

        return check(options, report, out, err);
    }

    /**
     * Prints the summary and checks the matrix.
     *
     * @param options command-line options
     * @param report the report
     * @param out stream for the normal output
     * @param err stream for errors
     * @return {@link #OK} or {@link #CHECK_FAILED}
     */
    private static int check(
            final Options options,
            final TraceabilityReport report,
            final PrintStream out,
            final PrintStream err
    ) {
        out.printf("Requirements: %d; tests: %d (without a link: %d)%n",
                report.rows().size(), report.tests().size(),
                report.untraced().size());
        for (final CoverageStatus status : CoverageStatus.values()) {
            out.printf("  %s: %d%n", status.label(), report.count(status));
        }
        out.println("Output: " + options.out());

        final List<String> problems = new ArrayList<>();

        options.failOn().ifPresent(level -> {
            final int limit = new Requirement("", "", "", "", level, "")
                    .priorityRank();
            final List<String> missing = report.rows().stream()
                    .filter(r -> r.status() == CoverageStatus.NO_TESTS)
                    .filter(r -> r.requirement().priorityRank() <= limit)
                    .map(r -> r.requirement().id())
                    .toList();
            if (!missing.isEmpty()) {
                problems.add("no tests for requirements of priority "
                        + level + " or higher: "
                        + String.join(", ", missing)
                        + " (add @TmsLink or list them in the manual "
                        + "verification file)");
            }
        });

        report.unknown().keySet().stream().sorted().forEach(id ->
                problems.add("a test points to an unknown requirement "
                        + id));

        final String invalid = report.tests().stream()
                .flatMap(t -> t.invalidLinks().stream())
                .distinct().sorted()
                .collect(Collectors.joining(", "));
        if (!invalid.isEmpty()) {
            problems.add("@TmsLink with a wrong requirement ID: " + invalid);
        }

        problems.forEach(p -> err.println("ERROR: " + p));

        final String red = report.rows().stream()
                .filter(r -> r.status() == CoverageStatus.FAILED)
                .map(r -> r.requirement().id())
                .collect(Collectors.joining(", "));
        if (!red.isEmpty()) {
            out.println("NOTE: failing tests for requirements: " + red);
        }
        return problems.isEmpty() ? OK : CHECK_FAILED;
    }
}
