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
 * Generates individual PIT mutation coverage badges.
 *
 * <p>Processes PIT XML reports, calculates mutation scores
 * and generates package-specific and overall SVG badges.</p>
 *
 * <p>Non-viable mutations are excluded from score calculations,
 * but their packages are still registered.</p>
 */
public final class PitBadgeGenerator {
    /** Number of elements in a mutation counter array. */
    private static final int COUNTER_SIZE = 2;

    /** Index of killed mutations in the counter array. */
    private static final int KILLED_INDEX = 0;

    /** Index of total viable mutations in the counter array. */
    private static final int TOTAL_INDEX = 1;

    /** Divisor used to calculate mutation percentage. */
    private static final double PERCENTAGE_DIVISOR = 100.0;

    /** Difference between package green and yellow thresholds. */
    private static final int PACKAGE_YELLOW_OFFSET = 10;

    /** Path to the PIT XML mutation report. */
    private static final Path REPORT =
            Path.of("minesweeper-app/target/pit-reports/mutations.xml");

    /** Directory for package mutation badges. */
    private static final Path OUTPUT_DIRECTORY =
            Path.of("badges/pit");

    /** Path to the overall mutation badge. */
    private static final Path OVERALL_BADGE =
            Path.of("badges/mutation.svg");

    /** Feature for disabling external DTD loading. */
    private static final String EXTERNAL_DTD_FEATURE =
            "http://apache.org/xml/features/nonvalidating/load-external-dtd";

    /** Minimum score for an overall green badge. */
    private static final int OVERALL_GREEN_THRESHOLD = 90;

    /** Minimum score for an overall yellow badge. */
    private static final int OVERALL_YELLOW_THRESHOLD = 80;

    /**
     * Required mutation score percentages for individual packages.
     */
    private static final Map<String, Integer> THRESHOLDS =
            createThresholds();

    /** Prevents instantiation of this utility class. */
    private PitBadgeGenerator() {
        throw new IllegalStateException(
                "Utility class must not be instantiated"
        );
    }

    /**
     * Generates package-specific and overall mutation badges.
     *
     * @param args command-line arguments
     * @throws IOException if a file operation fails
     * @throws ParserConfigurationException if XML parser configuration fails
     * @throws SAXException if XML parsing fails
     */
    public static void main(final String[] args)
            throws IOException,
            ParserConfigurationException,
            SAXException {

        final Document document = loadReport();

        final Map<String, int[]> counters =
                new LinkedHashMap<>();

        collectMutations(document, counters);

        validatePackages(counters);
        validateViableMutations(counters);

        Files.createDirectories(OUTPUT_DIRECTORY);

        final Path overallBadgeParent =
                OVERALL_BADGE.getParent();

        if (overallBadgeParent != null) {
            Files.createDirectories(overallBadgeParent);
        }

        generateOverallBadge(counters);

        boolean thresholdFailed = false;

        for (Map.Entry<String, Integer> entry
                : THRESHOLDS.entrySet()) {

            final String packageName = entry.getKey();
            final int threshold = entry.getValue();

            final int[] packageCounters =
                    counters.get(packageName);

            final int killed = packageCounters[KILLED_INDEX];
            final int total = packageCounters[TOTAL_INDEX];

            final int percentage =
                    calculatePercentage(killed, total);

            generateBadge(packageName, percentage, threshold);

            final boolean passed = percentage >= threshold;

            System.out.printf(
                    "%s: %d%% (%d/%d), required: %d%% [%s]%n",
                    packageName,
                    percentage,
                    killed,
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
                    "PIT package mutation threshold not met"
            );
        }
    }

    private static void validatePackages(
            final Map<String, int[]> counters
    ) {
        for (String packageName : THRESHOLDS.keySet()) {

            if (!counters.containsKey(packageName)) {
                throw new IllegalStateException(
                        "Package not found in PIT report: "
                                + packageName
                );
            }
        }
    }

    private static void validateViableMutations(
            final Map<String, int[]> counters
    ) {
        for (String packageName : THRESHOLDS.keySet()) {

            final int[] packageCounters =
                    counters.get(packageName);

            if (packageCounters[TOTAL_INDEX] == 0) {
                throw new IllegalStateException(
                        "No viable mutations found for package: "
                                + packageName
                );
            }
        }
    }

    /**
     * Generates the overall mutation badge.
     *
     * @param counters collected package mutation counters
     * @throws IOException if the badge cannot be written
     */
    private static void generateOverallBadge(
            final Map<String, int[]> counters
    ) throws IOException {

        int killed = 0;
        int total = 0;

        for (int[] packageCounters : counters.values()) {
            killed += packageCounters[KILLED_INDEX];
            total += packageCounters[TOTAL_INDEX];
        }

        final int percentage =
                calculatePercentage(killed, total);

        final String color = BadgePalette.colorFor(
                percentage,
                OVERALL_GREEN_THRESHOLD,
                OVERALL_YELLOW_THRESHOLD
        );

        BadgeSvgWriter.write(
                "mutation",
                percentage + "%",
                color,
                OVERALL_BADGE
        );

        System.out.printf(
                "Overall mutation score: %d%% (%d/%d)%n",
                percentage,
                killed,
                total
        );
    }

    /**
     * Calculates mutation percentage.
     *
     * @param numerator number of killed mutations
     * @param denominator total number of viable mutations
     * @return rounded mutation percentage
     */
    private static int calculatePercentage(
            final int numerator,
            final int denominator
    ) {
        if (denominator <= 0) {
            throw new IllegalStateException(
                    "Mutation counter contains no viable mutations"
            );
        }

        return (int) Math.round(
                numerator * PERCENTAGE_DIVISOR / denominator
        );
    }

    /**
     * Creates package-specific mutation thresholds.
     *
     * @return configured package thresholds
     */
    private static Map<String, Integer> createThresholds() {
        Map<String, Integer> thresholds = new LinkedHashMap<>();

        thresholds.put("core", OVERALL_YELLOW_THRESHOLD);
        thresholds.put("logging", OVERALL_YELLOW_THRESHOLD);
        thresholds.put("session", OVERALL_YELLOW_THRESHOLD);
        thresholds.put("model", OVERALL_YELLOW_THRESHOLD);
        thresholds.put("stats", OVERALL_YELLOW_THRESHOLD);

        return thresholds;
    }

    /**
     * Loads and securely parses the PIT XML report.
     *
     * @return parsed XML document
     * @throws IOException if the report cannot be accessed
     * @throws ParserConfigurationException if parser configuration fails
     * @throws SAXException if the XML document is invalid
     */
    private static Document loadReport()
            throws IOException,
            ParserConfigurationException,
            SAXException {

        if (!Files.isRegularFile(REPORT)) {
            throw new IllegalStateException(
                    "PIT report not found: " + REPORT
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
                EXTERNAL_DTD_FEATURE,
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
     * Collects mutations from the PIT XML document.
     *
     * @param document parsed PIT XML document
     * @param counters destination for package mutation counters
     */
    private static void collectMutations(
            final Document document,
            final Map<String, int[]> counters
    ) {
        Node node = document.getDocumentElement().getFirstChild();

        while (node != null) {

            if (node instanceof Element mutation
                    && "mutation".equals(mutation.getTagName())) {

                processMutation(mutation, counters);
            }

            node = node.getNextSibling();
        }
    }

    /**
     * Processes one mutation and updates package counters.
     *
     * @param mutation PIT mutation XML element
     * @param counters destination for package mutation counters
     */
    private static void processMutation(
            final Element mutation,
            final Map<String, int[]> counters
    ) {
        final String status = mutation.getAttribute("status");

        if (status.isBlank()) {
            throw new IllegalStateException(
                    "Mutation status not found"
            );
        }

        if (!"KILLED".equals(status)
                && !"NON_VIABLE".equals(status)
                && !isViableUnkilledStatus(status)) {

            throw new IllegalStateException(
                    "Unknown PIT mutation status: " + status
            );
        }

        final Element mutatedClass = getMutatedClass(mutation);

        final String className =
                mutatedClass.getTextContent().trim();

        final String packageName = getPackageName(className);

        if (!THRESHOLDS.containsKey(packageName)) {
            throw new IllegalStateException(
                    "Mutation counters not found for package: "
                            + packageName
            );
        }

        final int[] packageCounters = counters.computeIfAbsent(
                packageName,
                key -> new int[COUNTER_SIZE]
        );

        if ("NON_VIABLE".equals(status)) {
            return;
        }

        if ("KILLED".equals(status)) {
            packageCounters[KILLED_INDEX]++;
        }

        packageCounters[TOTAL_INDEX]++;
    }

    /**
     * Finds the mutatedClass element in a mutation.
     *
     * @param mutation PIT mutation XML element
     * @return mutatedClass XML element
     */
    private static Element getMutatedClass(
            final Element mutation
    ) {
        Node node = mutation.getFirstChild();

        while (node != null) {

            if (node instanceof Element element
                    && "mutatedClass".equals(element.getTagName())) {
                return element;
            }

            node = node.getNextSibling();
        }

        throw new IllegalStateException(
                "mutatedClass element not found"
        );
    }

    /**
     * Extracts the package name from a fully qualified class name.
     *
     * @param className fully qualified mutated class name
     * @return package name
     */
    private static String getPackageName(
            final String className
    ) {
        final int separator =
                className.lastIndexOf('.');

        final int classNameLength = className.length();

        if (separator <= 0
                || separator == classNameLength - 1) {
            throw new IllegalArgumentException(
                    "Invalid mutated class name: "
                            + className
            );
        }

        return className.substring(0, separator);
    }

    /**
     * Checks whether a mutation status represents a viable
     * mutation that was not killed.
     *
     * @param status PIT mutation status
     * @return true if the status represents a viable
     * unkilled mutation
     */
    private static boolean isViableUnkilledStatus(
            final String status
    ) {
        return switch (status) {
            case "SURVIVED",
                    "NO_COVERAGE",
                    "TIMED_OUT",
                    "MEMORY_ERROR",
                    "RUN_ERROR",
                    "STARTED",
                    "NOT_STARTED" -> true;
            default -> false;
        };
    }

    /**
     * Generates an individual package mutation badge.
     *
     * @param packageName package name
     * @param percentage calculated mutation percentage
     * @param threshold required mutation threshold
     * @throws IOException if the badge cannot be written
     */
    private static void generateBadge(
            final String packageName,
            final int percentage,
            final int threshold
    ) throws IOException {

        final String color = BadgePalette.colorFor(
                percentage,
                threshold,
                Math.max(
                        0,
                        threshold - PACKAGE_YELLOW_OFFSET
                )
        );

        BadgeSvgWriter.write(
                "mutation " + packageName,
                percentage + "%",
                color,
                OUTPUT_DIRECTORY.resolve(
                        packageName + ".svg"
                )
        );
    }
}

