package ci;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

import org.xml.sax.SAXException;

/** Generates JaCoCo line coverage badges for project packages
 * and an overall core coverage badge.
 *
 * <p>The generator reads one JaCoCo XML report and creates
 * five package badges in {@code badges/jacoco} and one
 * overall badge in {@code badges/core-coverage.svg}.</p>
 */
public final class JacocoBadgeGenerator {

    /** Path to the JaCoCo XML coverage report. */
    private static final Path REPORT =
            Path.of("target/site/jacoco/jacoco.xml");

    /** Directory where package coverage badges are generated. */
    private static final Path OUTPUT_DIRECTORY =
            Path.of("badges/jacoco");

    /** Path to the overall core coverage badge. */
    private static final Path CORE_BADGE =
            Path.of("badges/core-coverage.svg");

    /** Minimum required line coverage percentage for each package. */
    private static final Map<String, Integer> THRESHOLDS =
            createThresholds();

    private static Map<String, Integer> createThresholds() {
        Map<String, Integer> thresholds = new LinkedHashMap<>();

        thresholds.put("core", 90);
        thresholds.put("logging", 80);
        thresholds.put("session", 90);
        thresholds.put("model", 90);
        thresholds.put("stats", 90);

        return thresholds;
    }

    private JacocoBadgeGenerator() {
        throw new IllegalStateException(
                "Utility class must not be instantiated"
        );
    }

    /** Generates package and overall coverage badges.
     *
     * @param args command-line arguments
     * @throws IOException if a file operation fails
     * @throws ParserConfigurationException if XML parser configuration fails
     * @throws SAXException if XML parsing fails
     */
    public static void main(String[] args)
            throws IOException, ParserConfigurationException, SAXException {

        Document document = loadReport();

        Files.createDirectories(OUTPUT_DIRECTORY);

        Path coreBadgeParent = CORE_BADGE.getParent();

        if (coreBadgeParent != null) {
            Files.createDirectories(coreBadgeParent);
        }

        generateCoreBadge(document);

        boolean thresholdFailed = false;

        for (Map.Entry<String, Integer> entry
                : THRESHOLDS.entrySet()) {

            String packageName = entry.getKey();
            int threshold = entry.getValue();

            Element packageElement =
                    findPackage(document, packageName);

            int[] counters = getLineCounter(packageElement);

            int covered = counters[0];
            int missed = counters[1];
            int total = covered + missed;

            int percentage = calculatePercentage(covered, total);

            generateBadge(packageName, percentage, threshold);

            boolean passed = percentage >= threshold;

            System.out.printf(
                    "%s: %d%% (%d/%d), required: %d%% [%s]%n",
                    packageName,
                    percentage,
                    covered,
                    total,
                    threshold,
                    passed ? "PASS" : "FAIL"
            );

            if (!passed) {
                thresholdFailed = true;
            }
        }

        if (thresholdFailed) {
            throw new IllegalStateException(
                    "JaCoCo package coverage threshold not met"
            );
        }
    }

    private static void generateCoreBadge(
            Document document
    ) throws IOException {

        Element corePackage = findPackage(document, "core");

        int[] counters = getLineCounter(corePackage);

        int covered = counters[0];
        int missed = counters[1];
        int total = covered + missed;

        int percentage = calculatePercentage(covered, total);

        String color = BadgePalette.colorFor(
                percentage,
                90,
                70
        );

        BadgeSvgWriter.write(
                "core coverage",
                percentage + "%",
                color,
                CORE_BADGE
        );

        System.out.printf(
                "Overall core coverage: %d%% (%d/%d)%n",
                percentage,
                covered,
                total
        );
    }

    /** Calculates the percentage of covered lines.
     *
     * @param covered number of covered lines
     * @param total total number of lines
     * @return coverage percentage rounded to the nearest integer
     * @throws IllegalStateException if total is zero or negative
     */
    private static int calculatePercentage(
            int covered,
            int total
    ) {
        if (total <= 0) {
            throw new IllegalStateException(
                    "Coverage counter contains no lines"
            );
        }

        return (int) Math.round(
                covered * 100.0 / total
        );
    }

    /** Loads the JaCoCo XML report with external entity processing
     * disabled.
     *
     * @return parsed JaCoCo XML document
     * @throws IOException if the report cannot be read
     * @throws ParserConfigurationException if XML parser configuration fails
     * @throws SAXException if XML parsing fails
     */
    private static Document loadReport()
            throws IOException, ParserConfigurationException, SAXException {

        if (!Files.isRegularFile(REPORT)) {
            throw new IllegalStateException(
                    "JaCoCo report not found: " + REPORT
            );
        }

        DocumentBuilderFactory factory =
                DocumentBuilderFactory.newInstance();

        factory.setFeature(
                XMLConstants.FEATURE_SECURE_PROCESSING,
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

        factory.setFeature(
                "http://apache.org/xml/features/nonvalidating/load-external-dtd",
                false
        );

        factory.setAttribute(
                XMLConstants.ACCESS_EXTERNAL_DTD,
                ""
        );

        factory.setAttribute(
                XMLConstants.ACCESS_EXTERNAL_SCHEMA,
                ""
        );

        factory.setXIncludeAware(false);
        factory.setExpandEntityReferences(false);

        return factory.newDocumentBuilder()
                .parse(REPORT.toFile());
    }


    private static Element findPackage(
            Document document,
            String packageName
    ) {
        Node node = document.getDocumentElement().getFirstChild();

        while (node != null) {

            if (node instanceof Element element
                    && "package".equals(element.getTagName())
                    && packageName.equals(element.getAttribute("name"))) {
                return element;
            }

            node = node.getNextSibling();
        }

        throw new IllegalStateException(
                "Package not found in JaCoCo report: " + packageName
        );
    }

    private static int[] getLineCounter(Element packageElement) {
        Node node = packageElement.getFirstChild();

        while (node != null) {

            if (node instanceof Element counter
                    && "counter".equals(counter.getTagName())
                    && "LINE".equals(counter.getAttribute("type"))) {

                int covered = Integer.parseInt(
                        counter.getAttribute("covered")
                );

                int missed = Integer.parseInt(
                        counter.getAttribute("missed")
                );

                if (covered < 0 || missed < 0
                        || covered + missed == 0) {
                    throw new IllegalStateException(
                            "Invalid LINE counter"
                    );
                }

                return new int[]{covered, missed};
            }

            node = node.getNextSibling();
        }

        throw new IllegalStateException(
                "LINE counter not found"
        );
    }


    private static void generateBadge(
            String packageName,
            int percentage,
            int threshold
    ) throws IOException {

        String color = BadgePalette.colorFor(
                percentage,
                threshold,
                Math.max(0, threshold - 20)
        );

        String label = "jacoco " + packageName;

        BadgeSvgWriter.write(
                label,
                percentage + "%",
                color,
                OUTPUT_DIRECTORY.resolve(packageName + ".svg")
        );
    }
}


