package ci;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Utility class for generating SVG coverage badges.
 */
public final class BadgeSvgWriter {

    /** Approximate width of one text character in pixels. */
    private static final int CHARACTER_WIDTH = 7;

    /** Horizontal padding around the label in pixels. */
    private static final int LABEL_PADDING = 10;

    /** Width of the value section in pixels. */
    private static final int VALUE_WIDTH = 40;

    /** Height of the badge in pixels. */
    private static final int BADGE_HEIGHT = 20;

    /** Corner radius of the badge in pixels. */
    private static final int CORNER_RADIUS = 3;

    /** Vertical position of the SVG text baseline. */
    private static final int TEXT_Y_POSITION = 14;

    /** Font size used for badge text. */
    private static final int FONT_SIZE = 11;

    /** Background color of the label section. */
    private static final String BACKGROUND_COLOR = "#24292f";

    /** Text color used in the badge. */
    private static final String TEXT_COLOR = "#fff";

    /** Font family used for badge text. */
    private static final String FONT_FAMILY =
            "Verdana,sans-serif";

    private BadgeSvgWriter() {
        throw new IllegalStateException(
                "Utility class must not be instantiated"
        );
    }

    /**
     * Writes an SVG badge to the specified destination.
     *
     * @param label badge label
     * @param value displayed percentage
     * @param color badge value background color
     * @param output destination path
     * @throws IOException if the SVG cannot be written
     */
    public static void write(
            final String label,
            final String value,
            final String color,
            final Path output
    ) throws IOException {

        if (label == null || value == null
                || color == null || output == null) {
            throw new IllegalArgumentException(
                    "Badge arguments must not be null"
            );
        }

        final int labelWidth =
                label.length() * CHARACTER_WIDTH + LABEL_PADDING;

        final int width = labelWidth + VALUE_WIDTH;

        final String escapedLabel = escapeXml(label);
        final String escapedValue = escapeXml(value);
        final String escapedColor = escapeXml(color);

        final StringBuilder svg = new StringBuilder();

        svg.append("<svg xmlns=\"http://www.w3.org/2000/svg\"\n");
        svg.append("     width=\"").append(width)
                .append("\" height=\"")
                .append(BADGE_HEIGHT).append("\"\n");
        svg.append("     role=\"img\"\n");
        svg.append("     aria-label=\"")
                .append(escapedLabel)
                .append(": ")
                .append(escapedValue)
                .append("\">\n");

        svg.append("  <rect width=\"").append(width)
                .append("\" height=\"")
                .append(BADGE_HEIGHT)
                .append("\" rx=\"")
                .append(CORNER_RADIUS)
                .append("\" fill=\"")
                .append(BACKGROUND_COLOR)
                .append("\"/>\n");

        svg.append("  <rect x=\"").append(labelWidth)
                .append("\" width=\"").append(VALUE_WIDTH)
                .append("\" height=\"").append(BADGE_HEIGHT)
                .append("\" fill=\"")
                .append(escapedColor)
                .append("\"/>\n");

        svg.append("  <g fill=\"").append(TEXT_COLOR)
                .append("\" text-anchor=\"middle\"")
                .append(" font-family=\"")
                .append(FONT_FAMILY)
                .append("\" font-size=\"")
                .append(FONT_SIZE)
                .append("\">\n");

        svg.append("    <text x=\"")
                .append(labelWidth / 2)
                .append("\" y=\"")
                .append(TEXT_Y_POSITION)
                .append("\">")
                .append(escapedLabel)
                .append("</text>\n");

        svg.append("    <text x=\"")
                .append(labelWidth + VALUE_WIDTH / 2)
                .append("\" y=\"")
                .append(TEXT_Y_POSITION)
                .append("\">")
                .append(escapedValue)
                .append("</text>\n");

        svg.append("  </g>\n");
        svg.append("</svg>\n");

        final Path parent = output.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        Files.writeString(
                output,
                svg.toString(),
                StandardCharsets.UTF_8
        );
    }

    /**
     * Escapes special XML characters.
     *
     * @param value input text
     * @return XML-safe text
     */
    private static String escapeXml(final String value) {
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}

