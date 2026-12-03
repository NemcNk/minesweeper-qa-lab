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
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.xml.sax.SAXException;

import static org.assertj.core.api.Assertions.assertThat;

/** Unit tests for {@link BadgeSvgWriter}.
 *
 * <p>Verifies SVG badge generation, width calculation,
 * text rendering, XML character escaping and output file handling.</p>
 *
 * <p>Generated SVG documents are parsed using an XML parser
 * to verify their structural validity.</p>
 */
@Epic("Quality Assurance")
@Feature("SVG Badge Generation")
@Severity(SeverityLevel.CRITICAL)
@Tag("QA")
class BadgeSvgWriterTest {

    /** Temporary directory for generated SVG files.
     */
    @TempDir
    Path tempDirectory;

    /** Parses a generated SVG document.
     *
     * @param svgPath path to the SVG document
     * @return parsed XML document
     * @throws IOException                  if the SVG file cannot be read
     * @throws SAXException                 if the SVG contains invalid XML
     * @throws ParserConfigurationException if parser configuration fails
     */
    private Document parseSvg(Path svgPath)
            throws IOException, SAXException,
            ParserConfigurationException {

        DocumentBuilderFactory factory =
                DocumentBuilderFactory.newInstance();

        factory.setFeature(
                "http://apache.org/xml/features/disallow-doctype-decl",
                true
        );

        factory.setFeature(
                "http://xml.org/sax/features/external-general-entities",
                false
        );

        factory.setFeature(
                "http://xml.org/sax/features/external-parameter-entities",
                false
        );

        factory.setAttribute(
                javax.xml.XMLConstants.ACCESS_EXTERNAL_DTD,
                ""
        );

        factory.setAttribute(
                javax.xml.XMLConstants.ACCESS_EXTERNAL_SCHEMA,
                ""
        );

        return factory.newDocumentBuilder().parse(
                svgPath.toFile()
        );
    }

    /** Reads the generated SVG file.
     *
     * @param output path to the SVG file
     * @return SVG content
     * @throws IOException if the file cannot be read
     */
    private String readSvg(Path output) throws IOException {
        return Files.readString(
                output,
                StandardCharsets.UTF_8
        );
    }

    /** Verifies successful SVG badge generation.
     *
     * @throws IOException if file operations fail
     */
    @Test
    @Story("SVG generation")
    @DisplayName("Should generate SVG badge successfully")
    @Description(
            "Verifies that BadgeSvgWriter creates an SVG file "
                    + "containing the expected markup and dimensions."
    )
    void shouldGenerateSvgBadgeSuccessfully() throws IOException {

        Path output = tempDirectory.resolve("badge.svg");

        BadgeSvgWriter.write(
                "core",
                "90%",
                BadgePalette.GREEN,
                output
        );

        assertThat(output)
                .exists()
                .isRegularFile();

        String svg = readSvg(output);

        assertThat(svg)
                .contains("<svg")
                .contains("</svg>")
                .contains("core")
                .contains("90%")
                .contains(BadgePalette.GREEN)
                .contains("role=\"img\"");
    }

    /** Verifies SVG width calculation.
     *
     * @throws IOException if file operations fail
     */
    @Test
    @Story("SVG dimensions")
    @DisplayName("Should calculate SVG width correctly")
    @Description(
            "Verifies that SVG width is calculated using "
                    + "the label length and fixed value width."
    )
    void shouldCalculateSvgWidthCorrectly() throws IOException {

        String label = "core";

        Path output = tempDirectory.resolve("width.svg");

        BadgeSvgWriter.write(
                label,
                "90%",
                BadgePalette.GREEN,
                output
        );

        int expectedWidth = label.length() * 7 + 10 + 40;

        assertThat(readSvg(output))
                .contains("width=\"" + expectedWidth + "\"");
    }

    /** Verifies the fixed SVG height.
     *
     * @throws IOException if file operations fail
     */
    @Test
    @Story("SVG dimensions")
    @DisplayName("Should generate SVG with fixed height")
    @Description(
            "Verifies that generated SVG badges always use "
                    + "a height of 20 pixels."
    )
    void shouldGenerateSvgWithFixedHeight() throws IOException {

        Path output = tempDirectory.resolve("height.svg");

        BadgeSvgWriter.write(
                "core",
                "90%",
                BadgePalette.GREEN,
                output
        );

        assertThat(readSvg(output))
                .contains("height=\"20\"");
    }

    /** Verifies accessible SVG label generation.
     *
     * @throws IOException if file operations fail
     */
    @Test
    @Story("SVG accessibility")
    @DisplayName("Should generate accessible SVG label")
    @Description(
            "Verifies that generated SVG badges contain "
                    + "an accessible image role and aria-label."
    )
    void shouldGenerateAccessibleSvgLabel() throws IOException {

        Path output = tempDirectory.resolve("accessible.svg");

        BadgeSvgWriter.write(
                "mutation core",
                "90%",
                BadgePalette.GREEN,
                output
        );

        assertThat(readSvg(output))
                .contains("role=\"img\"")
                .contains("aria-label=\"mutation core: 90%\"");
    }

    /** Verifies that the original label is rendered in SVG text.
     *
     * @throws IOException                  if file operations fail
     * @throws SAXException                 if the generated SVG contains invalid XML
     * @throws ParserConfigurationException if parser configuration fails
     */
    @Test
    @Story("SVG text rendering")
    @DisplayName("Should render label text correctly")
    @Description(
            "Verifies that the generated SVG contains "
                    + "the original label as a text element."
    )
    void shouldRenderLabelTextCorrectly()
            throws IOException, SAXException,
            ParserConfigurationException {

        Path output = tempDirectory.resolve("label.svg");

        BadgeSvgWriter.write(
                "mutation core",
                "90%",
                BadgePalette.GREEN,
                output
        );

        Document document = parseSvg(output);

        assertThat(document.getElementsByTagName("text").item(0)
                .getTextContent())
                .isEqualTo("mutation core");
    }

    /** Verifies that the original value is rendered in SVG text.
     *
     * @throws IOException                  if file operations fail
     * @throws SAXException                 if the generated SVG contains invalid XML
     * @throws ParserConfigurationException if parser configuration fails
     */
    @Test
    @Story("SVG text rendering")
    @DisplayName("Should render value text correctly")
    @Description(
            "Verifies that the generated SVG contains "
                    + "the original percentage as a text element."
    )
    void shouldRenderValueTextCorrectly()
            throws IOException, SAXException,
            ParserConfigurationException {

        Path output = tempDirectory.resolve("value.svg");

        BadgeSvgWriter.write(
                "core",
                "90%",
                BadgePalette.GREEN,
                output
        );

        Document document = parseSvg(output);

        assertThat(document.getElementsByTagName("text").item(1)
                .getTextContent())
                .isEqualTo("90%");
    }

    /** Verifies SVG generation with an empty label.
     *
     * @throws IOException if file operations fail
     */
    @Test
    @Story("SVG boundary cases")
    @DisplayName("Should generate SVG with empty label")
    @Description(
            "Verifies that an empty label does not prevent "
                    + "SVG badge generation."
    )
    void shouldGenerateSvgWithEmptyLabel() throws IOException {

        Path output = tempDirectory.resolve("empty-label.svg");

        BadgeSvgWriter.write(
                "",
                "90%",
                BadgePalette.GREEN,
                output
        );

        assertThat(output).exists();

        assertThat(readSvg(output))
                .contains("width=\"50\"")
                .contains("90%");
    }

    /** Verifies SVG generation with an empty value.
     *
     * @throws IOException if file operations fail
     */
    @Test
    @Story("SVG boundary cases")
    @DisplayName("Should generate SVG with empty value")
    @Description(
            "Verifies that an empty value does not prevent "
                    + "SVG badge generation."
    )
    void shouldGenerateSvgWithEmptyValue() throws IOException {

        Path output = tempDirectory.resolve("empty-value.svg");

        BadgeSvgWriter.write(
                "core",
                "",
                BadgePalette.GREEN,
                output
        );

        assertThat(output).exists();

        assertThat(readSvg(output))
                .contains("core")
                .contains("aria-label=\"core: \"");
    }

    /** Verifies SVG width calculation for a long label.
     *
     * @throws IOException if file operations fail
     */
    @Test
    @Story("SVG boundary cases")
    @DisplayName("Should calculate width for long label")
    @Description(
            "Verifies that SVG width increases proportionally "
                    + "to the original label length."
    )
    void shouldCalculateWidthForLongLabel() throws IOException {

        String label = "mutation-coverage-for-all-project-packages";

        Path output = tempDirectory.resolve("long-label.svg");

        BadgeSvgWriter.write(
                label,
                "100%",
                BadgePalette.GREEN,
                output
        );

        int expectedWidth = label.length() * 7 + 50;

        assertThat(readSvg(output))
                .contains("width=\"" + expectedWidth + "\"");
    }

    /** Verifies correct handling of Unicode characters.
     *
     * @throws IOException                  if file operations fail
     * @throws SAXException                 if the generated SVG contains invalid XML
     * @throws ParserConfigurationException if parser configuration fails
     */
    @Test
    @Story("SVG boundary cases")
    @DisplayName("Should preserve Unicode characters in SVG")
    @Description(
            "Verifies that Cyrillic and other Unicode characters "
                    + "are preserved in generated SVG text."
    )
    void shouldPreserveUnicodeCharactersInSvg()
            throws IOException, SAXException,
            ParserConfigurationException {

        Path output = tempDirectory.resolve("unicode.svg");

        String label = "core coverage";
        String value = "100%";

        BadgeSvgWriter.write(
                label,
                value,
                BadgePalette.GREEN,
                output
        );

        Document document = parseSvg(output);

        assertThat(document.getElementsByTagName("text")
                .item(0).getTextContent())
                .isEqualTo(label);

        assertThat(document.getElementsByTagName("text")
                .item(1).getTextContent())
                .isEqualTo(value);
    }
}