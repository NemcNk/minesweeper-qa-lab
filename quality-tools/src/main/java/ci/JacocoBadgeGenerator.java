package ci;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Generates JaCoCo line coverage badges for all project packages
 * and an overall project coverage badge.
 *
 * <p>The generator reads one JaCoCo XML report and creates
 * six package badges in {@code badges/jacoco} and one
 * overall badge in {@code badges/coverage.svg}.</p>
 */
public final class JacocoBadgeGenerator {

    /** Percentage multiplier used in coverage calculations. */
    private static final double PERCENTAGE_MULTIPLIER = 100.0;

    /** Minimum required line coverage for the core package. */
    private static final int CORE_THRESHOLD = 90;

    /** Minimum required line coverage for the logging package. */
    private static final int LOGGING_THRESHOLD = 80;

    /** Minimum required line coverage for the session package. */
    private static final int SESSION_THRESHOLD = 90;

    /** Minimum required line coverage for the model package. */
    private static final int MODEL_THRESHOLD = 90;

    /** Minimum required line coverage for the stats package. */
    private static final int STATS_THRESHOLD = 90;

    /** Minimum required line coverage for the UI package. */
    private static final int UI_THRESHOLD = 90;

    /** Minimum overall coverage percentage for a green badge. */
    private static final int OVERALL_GREEN_THRESHOLD = 90;

    /** Minimum overall coverage percentage for a yellow badge. */
    private static final int OVERALL_YELLOW_THRESHOLD = 70;

    /** Difference between package threshold and warning threshold. */
    private static final int WARNING_THRESHOLD_OFFSET = 20;

    /** Path to the JaCoCo XML coverage report. */
    private static final Path REPORT =
            Path.of("minesweeper-app/target/site/jacoco/jacoco.xml");

    /** Directory where package coverage badges are generated. */
    private static final Path OUTPUT_DIRECTORY =
            Path.of("badges/jacoco");

    /** Path to the SVG badge representing overall project coverage. */
    private static final Path PROJECT_BADGE =
            Path.of("badges/coverage.svg");

    /** Minimum required line coverage percentage for each package. */
    private static final Map<String, Integer> THRESHOLDS =
            createThresholds();

    /**
     * Prevents instantiation of this utility class.
     */
    private JacocoBadgeGenerator() {
        throw new IllegalStateException(
                "Utility class must not be instantiated"
        );
    }

    /**
     * Creates the package coverage threshold configuration.
     *
     * @return ordered package threshold configuration
     */
    private static Map<String, Integer> createThresholds() {
        Map<String, Integer> thresholds = new LinkedHashMap<>();

        thresholds.put("core", CORE_THRESHOLD);
        thresholds.put("logging", LOGGING_THRESHOLD);
        thresholds.put("session", SESSION_THRESHOLD);
        thresholds.put("model", MODEL_THRESHOLD);
        thresholds.put("stats", STATS_THRESHOLD);
        thresholds.put("ui", UI_THRESHOLD);

        return thresholds;
    }

    /**
     * Generates package and overall coverage badges.
     *
     * @param args command-line arguments
     * @throws IOException if a file operation fails
     * @throws ParserConfigurationException if XML parser configuration fails
     * @throws SAXException if XML parsing fails
     */
    public static void main(final String[] args)
            throws IOException, ParserConfigurationException, SAXException {

        final Document document = loadReport();

        Files.createDirectories(OUTPUT_DIRECTORY);

        generateOverallBadge(document);

        boolean thresholdFailed = false;

        for (Map.Entry<String, Integer> entry
                : THRESHOLDS.entrySet()) {

            final String packageName = entry.getKey();
            final int threshold = entry.getValue();

            final Element packageElement =
                    findPackage(document, packageName);

            final int[] counters = getLineCounter(packageElement);

            final int covered = counters[0];
            final int missed = counters[1];
            final int total = covered + missed;

            final int percentage =
                    calculatePercentage(covered, total);

            generateBadge(packageName, percentage, threshold);

            final boolean passed = percentage >= threshold;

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

    /**
     * Generates the overall project coverage badge.
     *
     * @param document parsed JaCoCo XML document
     * @throws IOException if badge generation fails
     */
    private static void generateOverallBadge(
            final Document document
    ) throws IOException {

        int covered = 0;
        int missed = 0;

        for (String packageName : THRESHOLDS.keySet()) {
            final Element packageElement =
                    findPackage(document, packageName);

            final int[] counters = getLineCounter(packageElement);

            covered += counters[0];
            missed += counters[1];
        }

        final int total = covered + missed;
        final int percentage = calculatePercentage(covered, total);

        final String color = BadgePalette.colorFor(
                percentage,
                OVERALL_GREEN_THRESHOLD,
                OVERALL_YELLOW_THRESHOLD
        );

        BadgeSvgWriter.write(
                "coverage",
                percentage + "%",
                color,
                PROJECT_BADGE
        );

        System.out.printf(
                "Overall project coverage: %d%% (%d/%d)%n",
                percentage,
                covered,
                total
        );
    }

    /**
     * Calculates the percentage of covered lines.
     *
     * @param covered number of covered lines
     * @param total total number of lines
     * @return coverage percentage rounded to the nearest integer
     * @throws IllegalStateException if total is zero or negative
     */
    private static int calculatePercentage(
            final int covered,
            final int total
    ) {
        if (total <= 0) {
            throw new IllegalStateException(
                    "Coverage counter contains no lines"
            );
        }

        return (int) Math.round(
                covered * PERCENTAGE_MULTIPLIER / total
        );
    }

    /**
     * Loads the JaCoCo XML report with external entity processing disabled.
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

        final DocumentBuilderFactory factory =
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
                "http://apache.org/xml/features/nonvalidating/"
                        + "load-external-dtd",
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

    /**
     * Finds a package element in the JaCoCo XML document.
     *
     * @param document parsed JaCoCo XML document
     * @param packageName package name to locate
     * @return matching package element
     * @throws IllegalStateException if the package is not found
     */
    private static Element findPackage(
            final Document document,
            final String packageName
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

    /**
     * Extracts covered and missed line counters from a package element.
     *
     * @param packageElement JaCoCo package element
     * @return array containing covered and missed line counts
     * @throws IllegalStateException if the LINE counter is missing or invalid
     */
    private static int[] getLineCounter(
            final Element packageElement
    ) {
        Node node = packageElement.getFirstChild();

        while (node != null) {

            if (node instanceof Element counter
                    && "counter".equals(counter.getTagName())
                    && "LINE".equals(counter.getAttribute("type"))) {

                final int covered = Integer.parseInt(
                        counter.getAttribute("covered")
                );

                final int missed = Integer.parseInt(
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

    /**
     * Generates an SVG coverage badge for a package.
     *
     * @param packageName package name
     * @param percentage calculated coverage percentage
     * @param threshold required coverage threshold
     * @throws IOException if badge generation fails
     */
    private static void generateBadge(
            final String packageName,
            final int percentage,
            final int threshold
    ) throws IOException {

        final String color = BadgePalette.colorFor(
                percentage,
                threshold,
                Math.max(0, threshold - WARNING_THRESHOLD_OFFSET)
        );

        final String label = "jacoco " + packageName;

        BadgeSvgWriter.write(
                label,
                percentage + "%",
                color,
                OUTPUT_DIRECTORY.resolve(packageName + ".svg")
        );
    }
}



