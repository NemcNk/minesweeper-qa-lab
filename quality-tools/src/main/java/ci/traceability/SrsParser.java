package ci.traceability;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads the requirements from the SRS in Markdown format.
 *
 * <p>A requirement starts with a heading such as
 * {@code #### REQ-010 · Safe first move} and carries the fields
 * {@code **Epic:**}, {@code **Type:**}, {@code **Priority:**}
 * and {@code **Source:**}. Russian and English documents share the
 * same field names.</p>
 */
public final class SrsParser {

    /** Heading of a requirement: level 3 or 4, ID, separator, title. */
    private static final Pattern HEADING = Pattern.compile(
            "^#{3,4}\\s+(REQ-\\d{3})\\s*[·\\-–—:]\\s*(.+?)\\s*$",
            Pattern.MULTILINE
    );

    /** An acceptance criterion line: {@code - AC-1: ...}. */
    private static final Pattern CRITERION = Pattern.compile(
            "^\\s*[-*]\\s+AC-(\\d+)\\s*:", Pattern.MULTILINE);

    /** A heading that closes the block of a requirement. */
    private static final Pattern SECTION = Pattern.compile(
            "^#{1,3}\\s", Pattern.MULTILINE);

    /**
     * Prevents instantiation of this utility class.
     */
    private SrsParser() {
        throw new IllegalStateException(
                "Utility class must not be instantiated"
        );
    }

    /**
     * Reads the requirements from an SRS file.
     *
     * @param file SRS file in UTF-8
     * @return requirements in the order of the document
     * @throws IOException if the file cannot be read
     */
    public static List<Requirement> parse(final Path file)
            throws IOException {
        return parse(Files.readString(file, StandardCharsets.UTF_8));
    }

    /**
     * Reads the requirements from the text of an SRS.
     *
     * @param text Markdown text of the SRS
     * @return requirements in the order of the document
     */
    public static List<Requirement> parse(final String text) {
        final List<Requirement> requirements = new ArrayList<>();
        final Matcher heading = HEADING.matcher(text);

        final List<int[]> positions = new ArrayList<>();
        final List<String[]> titles = new ArrayList<>();
        while (heading.find()) {
            positions.add(new int[] {heading.start(), heading.end()});
            titles.add(new String[] {heading.group(1), heading.group(2)});
        }

        for (int i = 0; i < positions.size(); i++) {
            final int blockEnd = i + 1 < positions.size()
                    ? positions.get(i + 1)[0]
                    : text.length();
            final String block = text.substring(positions.get(i)[1], blockEnd);

            requirements.add(new Requirement(
                    titles.get(i)[0],
                    titles.get(i)[1],
                    field(block, "Epic"),
                    field(block, "Type"),
                    field(block, "Priority"),
                    field(block, "Source"),
                    criteria(block)
            ));
        }
        return requirements;
    }

    /**
     * Extracts acceptance criterion numbers from a requirement block.
     *
     * <p>Only the content preceding the next section is processed.
     * Duplicate criterion numbers are removed while preserving
     * their original order.
     *
     * @param block text of one requirement
     * @return distinct acceptance criterion numbers
     */
    private static List<Integer> criteria(final String block) {
        final Matcher end = SECTION.matcher(block);
        final String own = end.find() ? block.substring(0, end.start()) : block;
        return CRITERION.matcher(own).results()
                .map(m -> Integer.valueOf(m.group(1)))
                .distinct()
                .toList();
    }

    /**
     * Extracts the value of a named Markdown field in the format
     * {@code **Name:** value}.
     *
     * <p>Matches the field name exactly. If the field is absent,
     * an empty string is returned.
     *
     * @param block text of one requirement
     * @param name field name
     * @return trimmed field value or an empty string if the field is absent
     */
    private static String field(final String block, final String name) {
        final Matcher matcher = Pattern
                .compile("^\\*\\*" + Pattern.quote(name)
                        + ":\\*\\*\\s*(.+?)\\s*$", Pattern.MULTILINE)
                .matcher(block);
        return matcher.find() ? matcher.group(1).trim() : "";
    }
}
