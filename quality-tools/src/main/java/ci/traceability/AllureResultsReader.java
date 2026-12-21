package ci.traceability;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Reads {@code *-result.json} files written by Allure.
 *
 * <p>Repeated runs of the same test (retries, the same test executed by
 * several jobs) are merged by {@code historyId}: only the run with the
 * latest stop time is kept.</p>
 */
public final class AllureResultsReader {

    /** Suffix of Allure result files. */
    private static final String RESULT_SUFFIX = "-result.json";

    /** Name of the folder with Allure history, never read as results. */
    private static final String HISTORY_DIRECTORY = "history";

    /** Format of a requirement ID. */
    private static final Pattern REQUIREMENT_ID =
            Pattern.compile("REQ-\\d{3}");

    /** Shared JSON reader. */
    private static final ObjectMapper MAPPER = new ObjectMapper();

    /**
     * Tests read from the results folders.
     *
     * @param tests tests, one entry per {@code historyId}
     * @param files number of result files that were read successfully
     * @param warnings files that could not be read
     */
    public record Outcome(
            List<TestResult> tests,
            int files,
            List<String> warnings
    ) {

        /**
         * Creates an outcome with immutable copies of all lists.
         *
         * @param tests tests, one entry per {@code historyId}
         * @param files number of result files read successfully
         * @param warnings files that could not be read
         */
        public Outcome {
            tests = List.copyOf(tests);
            warnings = List.copyOf(warnings);
        }
    }

    /**
     * Prevents instantiation of this utility class.
     */
    private AllureResultsReader() {
        throw new IllegalStateException(
                "Utility class must not be instantiated"
        );
    }

    /**
     * Reads all result files below the given folders.
     *
     * @param directories folders with Allure results, searched recursively;
     *                    missing folders are skipped
     * @return tests, number of files and warnings
     * @throws IOException if a folder cannot be traversed
     */
    public static Outcome read(final List<Path> directories)
            throws IOException {

        final Map<String, TestResult> latest = new LinkedHashMap<>();
        final List<String> warnings = new ArrayList<>();
        int files = 0;

        for (final Path directory : directories) {
            if (!Files.isDirectory(directory)) {
                continue;
            }
            for (final Path file : resultFiles(directory)) {
                try {
                    final JsonNode json = MAPPER.readTree(file.toFile());
                    final String key = keyOf(json, file);
                    final TestResult test = toTestResult(json);
                    files++;
                    final TestResult known = latest.get(key);
                    if (known == null || test.stop() >= known.stop()) {
                        latest.put(key, test);
                    }
                } catch (IOException e) {
                    warnings.add(file + ": " + e.getMessage());
                }
            }
        }
        return new Outcome(new ArrayList<>(latest.values()), files, warnings);
    }

    /**
     * Lists the result files of a folder in a stable order.
     *
     * @param directory folder to search
     * @return result files outside of the history folder
     * @throws IOException if the folder cannot be traversed
     */
    private static List<Path> resultFiles(final Path directory)
            throws IOException {
        try (Stream<Path> walk = Files.walk(directory)) {
            return walk
                    .filter(Files::isRegularFile)
                    .filter(p -> fileName(p).endsWith(RESULT_SUFFIX))
                    .filter(p -> !containsHistory(directory.relativize(p)))
                    .sorted(Comparator.comparing(Path::toString))
                    .toList();
        }
    }

    /**
     * Tells whether a relative path passes through the history folder.
     *
     * @param relative path relative to the results folder
     * @return {@code true} if one of its parts is the history folder
     */
    private static boolean containsHistory(final Path relative) {
        for (final Path part : relative) {
            if (HISTORY_DIRECTORY.equals(part.toString())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Builds the key that identifies one test across repeated runs.
     *
     * @param json parsed result file
     * @param file the result file
     * @return {@code historyId}, else the full name, else the file name
     */
    private static String keyOf(final JsonNode json, final Path file) {
        final String historyId = text(json, "historyId");
        if (!historyId.isEmpty()) {
            return historyId;
        }
        final String fullName = text(json, "fullName");
        return fullName.isEmpty() ? fileName(file) : fullName;
    }

    /**
     * Returns the name of a file; an empty string for a path
     * without a name, such as the root.
     *
     * @param path file path
     * @return name of the file
     */
    private static String fileName(final Path path) {
        return Objects.toString(path.getFileName(), "");
    }

    /**
     * Converts a parsed result file to a test result.
     *
     * @param json parsed result file
     * @return the test result
     */
    private static TestResult toTestResult(final JsonNode json) {
        final List<String> tags = new ArrayList<>();
        String suite = "";
        for (final JsonNode label : json.path("labels")) {
            final String name = text(label, "name");
            if ("tag".equals(name)) {
                tags.add(text(label, "value"));
            } else if ("suite".equals(name) && suite.isEmpty()) {
                suite = text(label, "value");
            }
        }

        final List<String> requirements = new ArrayList<>();
        final List<String> invalid = new ArrayList<>();
        for (final JsonNode link : json.path("links")) {
            if (!"tms".equals(text(link, "type"))) {
                continue;
            }
            final String name = text(link, "name");
            final List<String> target =
                    REQUIREMENT_ID.matcher(name).matches()
                            ? requirements : invalid;
            if (!target.contains(name)) {
                target.add(name);
            }
        }
        requirements.sort(Comparator.naturalOrder());
        invalid.sort(Comparator.naturalOrder());

        final List<String> levels = TestResult.LEVELS.stream()
                .filter(tags::contains)
                .toList();

        return new TestResult(
                text(json, "name"),
                text(json, "fullName"),
                json.path("status").asText("unknown"),
                suite,
                levels,
                requirements,
                invalid,
                json.path("stop").asLong(0L)
        );
    }

    /**
     * Reads a text field.
     *
     * @param node JSON object
     * @param field field name
     * @return field value or an empty string if absent
     */
    private static String text(final JsonNode node, final String field) {
        return node.path(field).asText("");
    }
}
