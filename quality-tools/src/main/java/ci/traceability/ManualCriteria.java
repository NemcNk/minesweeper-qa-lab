package ci.traceability;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Utility class for loading manual and exploratory test criteria
 * from a Markdown table.
 *
 * <p>Processes rows matching the following format:
 * {@code | REQ-nnn | AC-1, AC-2 | TC-ID | Kind | Reason |}.
 *
 * <p>Only rows matching the expected format are processed.
 * All other lines are ignored.
 */
public final class ManualCriteria {

    /**
     * Pattern for matching Markdown table rows containing
     * a requirement identifier, criterion identifiers, test case ID,
     * check type, and reason.
     *
     * <p>Supported check types are {@code Only manual} and
     * {@code Supplement}.
     */
    private static final Pattern ROW = Pattern.compile(
            "^\\|\\s*(REQ-\\d{3})\\s*"
                    + "\\|\\s*(AC-\\d+(?:\\s*,\\s*AC-\\d+)*)\\s*"
                    + "\\|\\s*((?:TC|ETR)-[A-Z0-9-]+)\\s*"
                    + "\\|\\s*(Only manual|Supplement)\\s*"
                    + "\\|\\s*(.*?)\\s*\\|\\s*$");

    /**
     * Pattern for matching one or more consecutive digits.
     */
    private static final Pattern NUMBER = Pattern.compile("\\d+");

    /**
     * Prevents instantiation of this utility class.
     *
     * @throws IllegalStateException if instantiation is attempted
     */
    private ManualCriteria() {
        throw new IllegalStateException(
                "Utility class must not be instantiated"
        );
    }

    /** Reads the list.
     *
     * @param file Markdown file, may be {@code null} or absent
     * @return one entry per criterion and check
     * @throws IOException if the file cannot be read, or a row that starts
     *         with a requirement ID does not have the expected columns
     */
    public static List<ManualCriterion> load(final Path file)
            throws IOException {
        if (file == null || !Files.isRegularFile(file)) {
            return List.of();
        }
        final List<ManualCriterion> result = new ArrayList<>();
        for (final String line
                : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (!line.matches("^\\|\\s*REQ-.*")) {
                continue;
            }
            final var row = ROW.matcher(line);
            if (!row.matches()) {
                throw new IOException(
                        "Wrong row in " + file + ": " + line);
            }
            NUMBER.matcher(row.group(2)).results().forEach(n ->
                    result.add(new ManualCriterion(
                            row.group(1),
                            Integer.parseInt(n.group()),
                            row.group(3),
                            row.group(4),
                            row.group(5))));
        }
        return List.copyOf(result);
    }
}
