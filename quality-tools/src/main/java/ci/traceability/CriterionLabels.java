package ci.traceability;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads acceptance criteria labels from test display names.
 *
 * <p>A label is the part of the name before the first colon, for example
 * {@code AC-1, AC-2: ...} or {@code REQ-005 AC-4, REQ-010 AC-1: ...}.
 * A criterion without a requirement ID belongs to the previous ID of the
 * label, or to the only requirement linked to the test.
 */
public final class CriterionLabels {

    /**
     * Regular expression representing a single criterion item.
     * An optional requirement identifier may precede the criterion identifier.
     */
    private static final String ITEM = "(?:REQ-\\d{3}\\s+)?AC-\\d+";

    /**
     * Pattern for matching a label prefix containing one or more
     * comma-separated criterion items followed by a colon.
     */
    private static final Pattern LABEL = Pattern.compile(
            "^\\s*(" + ITEM + "(?:\\s*,\\s*" + ITEM + ")*)\\s*:");

    /**
     * Pattern for extracting an optional requirement identifier
     * and a criterion identifier from a label item.
     */
    private static final Pattern PART = Pattern.compile(
            "(?:(REQ-\\d{3})\\s+)?(AC-\\d+)");

    /**
     * Prevents instantiation of this utility class.
     *
     * @throws IllegalStateException if instantiation is attempted
     */
    private CriterionLabels() {
        throw new IllegalStateException(
                "Utility class must not be instantiated"
        );
    }

    /** Parses the label of a test.
     *
     * @param name display name of the test
     * @param requirements requirement IDs linked to the test
     * @return keys such as {@code REQ-005/AC-4}; a key without a slash
     *         is a criterion whose requirement cannot be determined
     */
    public static List<String> parse(
            final String name,
            final List<String> requirements
    ) {
        final Matcher label = LABEL.matcher(name);
        if (!label.find()) {
            return List.of();
        }
        final List<String> keys = new ArrayList<>();
        String current = requirements.size() == 1 ? requirements.get(0) : "";
        final Matcher part = PART.matcher(label.group(1));
        while (part.find()) {
            if (part.group(1) != null) {
                current = part.group(1);
            }
            keys.add(current.isEmpty()
                    ? part.group(2) : current + "/" + part.group(2));
        }
        return keys.stream().distinct().toList();
    }
}
