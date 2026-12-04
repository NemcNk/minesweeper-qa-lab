package ci;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Utility class for generating SVG coverage badges. */
public final class BadgeSvgWriter {

    private BadgeSvgWriter() {
        throw new IllegalStateException(
                "Utility class must not be instantiated"
        );
    }

    /** Writes an SVG badge to the specified destination.
     *
     * @param label badge label
     * @param value displayed percentage
     * @param color badge value background color
     * @param output destination path
     * @throws IOException if the SVG cannot be written
     */
    public static void write(
            String label,
            String value,
            String color,
            Path output
    ) throws IOException {

        int labelWidth = label.length() * 7 + 10;
        int valueWidth = 40;
        int width = labelWidth + valueWidth;

        StringBuilder svg = new StringBuilder();

        svg.append("<svg xmlns=\"http://www.w3.org/2000/svg\"\n");
        svg.append("     width=\"").append(width)
                .append("\" height=\"20\"\n");
        svg.append("     role=\"img\"\n");
        svg.append("     aria-label=\"").append(label)
                .append(": ").append(value).append("\">\n");

        svg.append("  <rect width=\"").append(width)
                .append("\" height=\"20\" rx=\"3\" fill=\"#24292f\"/>\n");

        svg.append("  <rect x=\"").append(labelWidth)
                .append("\" width=\"").append(valueWidth)
                .append("\" height=\"20\" fill=\"")
                .append(color).append("\"/>\n");

        svg.append("  <g fill=\"#fff\" text-anchor=\"middle\"")
                .append(" font-family=\"Verdana,sans-serif\"")
                .append(" font-size=\"11\">\n");

        svg.append("    <text x=\"").append(labelWidth / 2)
                .append("\" y=\"14\">").append(label)
                .append("</text>\n");

        svg.append("    <text x=\"")
                .append(labelWidth + valueWidth / 2)
                .append("\" y=\"14\">").append(value)
                .append("</text>\n");

        svg.append("  </g>\n");
        svg.append("</svg>\n");

        Files.writeString(
                output,
                svg.toString(),
                StandardCharsets.UTF_8
        );
    }
}
