package ci;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Utility class for generating SVG coverage badges. */
public final class BadgeSvgWriter {

    /** Prevents instantiation of this utility class. */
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
     * @throws Exception if the SVG cannot be written
     */
    public static void write(
            String label,
            String value,
            String color,
            Path output
    ) throws Exception {

        int labelWidth = label.length() * 7 + 10;
        int valueWidth = 40;
        int width = labelWidth + valueWidth;

        String svg = """
                <svg xmlns="http://www.w3.org/2000/svg"
                     width="%d" height="20"
                     role="img"
                     aria-label="%s: %s">
                  <rect width="%d" height="20"
                        rx="3" fill="#555"/>
                  <rect x="%d" width="%d"
                        height="20" fill="%s"/>
                  <g fill="#fff"
                     text-anchor="middle"
                     font-family="Verdana,sans-serif"
                     font-size="11">
                    <text x="%d" y="14">%s</text>
                    <text x="%d" y="14">%s</text>
                  </g>
                </svg>
                """.formatted(
                width,
                label,
                value,
                width,
                labelWidth,
                valueWidth,
                color,
                labelWidth / 2,
                label,
                labelWidth + valueWidth / 2,
                value
        );

        Files.writeString(
                output,
                svg,
                StandardCharsets.UTF_8
        );
    }
}
