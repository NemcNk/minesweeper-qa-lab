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

/** Generates individual PIT mutation coverage badges for project
 * packages and an overall mutation badge.
 *
 * <p>The generator reads one PIT XML report, groups mutations
 * by their mutated class package and creates five package badges
 * in {@code badges/pit} and one overall badge in
 * {@code badges/mutation.svg}.</p>
 *
 * <p>Non-viable mutations are excluded from the calculation.</p>
 */
public final class PitBadgeGenerator {

    /** Path to the PIT mutation XML report. */
    private static final Path REPORT =
            Path.of("target/pit-reports/mutations.xml");

    /** Directory where package mutation badges are generated. */
    private static final Path OUTPUT_DIRECTORY =
            Path.of("badges/pit");

    /** Path to the overall mutation badge. */
    private static final Path OVERALL_BADGE =
            Path.of("badges/mutation.svg");

    /** Minimum mutation percentage for the green overall badge. */
    private static final int OVERALL_GREEN_THRESHOLD = 90;

    /** Minimum mutation percentage for the yellow overall badge. */
    private static final int OVERALL_YELLOW_THRESHOLD = 80;

    /** Minimum required mutation percentage for each package. */
    private static final Map<String, Integer> THRESHOLDS =
            createThresholds();

    private PitBadgeGenerator() {
        throw new IllegalStateException(
                "Utility class must not be instantiated"
        );
    }

    public static void main(String[] args)
            throws IOException, ParserConfigurationException, SAXException {

        Document document = loadReport();

        Map<String, int[]> counters = createCounters();

        collectMutations(document, counters);

        Files.createDirectories(OUTPUT_DIRECTORY);

        Path overallBadgeParent = OVERALL_BADGE.getParent();

        if (overallBadgeParent != null) {
            Files.createDirectories(overallBadgeParent);
        }

        generateOverallBadge(counters);

        boolean thresholdFailed = false;

        for (Map.Entry<String, Integer> entry
                : THRESHOLDS.entrySet()) {

            String packageName = entry.getKey();
            int threshold = entry.getValue();

            int[] packageCounters = counters.get(packageName);

            if (packageCounters == null) {
                throw new IllegalStateException(
                        "Mutation counters not found for package: "
                                + packageName
                );
            }

            int killed = packageCounters[0];
            int total = packageCounters[1];

            if (total == 0) {
                throw new IllegalStateException(
                        "No viable mutations found for package: "
                                + packageName
                );
            }

            int percentage = calculatePercentage(killed, total);

            generateBadge(packageName, percentage, threshold);

            boolean passed = percentage >= threshold;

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

    private static void generateOverallBadge(
            Map<String, int[]> counters
    ) throws IOException {

        int killed = 0;
        int total = 0;

        for (int[] packageCounters : counters.values()) {
            killed += packageCounters[0];
            total += packageCounters[1];
        }

        int percentage = calculatePercentage(killed, total);

        String color = BadgePalette.colorFor(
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

    private static int calculatePercentage(
            int numerator,
            int denominator
    ) {
        if (denominator <= 0) {
            throw new IllegalStateException(
                    "Mutation counter contains no viable mutations"
            );
        }

        return (int) Math.round(
                numerator * 100.0 / denominator
        );
    }

    private static Map<String, Integer> createThresholds() {
        Map<String, Integer> thresholds = new LinkedHashMap<>();

        thresholds.put("core", 80);
        thresholds.put("logging", 80);
        thresholds.put("session", 80);
        thresholds.put("model", 80);
        thresholds.put("stats", 80);

        return thresholds;
    }

    private static Map<String, int[]> createCounters() {
        Map<String, int[]> counters = new LinkedHashMap<>();

        for (String packageName : THRESHOLDS.keySet()) {
            counters.put(packageName, new int[2]);
        }

        return counters;
    }

    private static Document loadReport()
            throws IOException, ParserConfigurationException, SAXException {

        if (!Files.isRegularFile(REPORT)) {
            throw new IllegalStateException(
                    "PIT report not found: " + REPORT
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


    private static void collectMutations(
            Document document,
            Map<String, int[]> counters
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

    private static void processMutation(
            Element mutation,
            Map<String, int[]> counters
    ) {
        String status = mutation.getAttribute("status");

        if (status.isBlank()) {
            throw new IllegalStateException(
                    "Mutation status not found"
            );
        }

        if ("NON_VIABLE".equals(status)) {
            return;
        }

        if (!"KILLED".equals(status)
                && !isViableUnkilledStatus(status)) {

            throw new IllegalStateException(
                    "Unknown PIT mutation status: " + status
            );
        }

        Element mutatedClass = getMutatedClass(mutation);

        String className =
                mutatedClass.getTextContent().trim();

        String packageName = getPackageName(className);

        int[] packageCounters = counters.get(packageName);

        if (packageCounters == null) {
            throw new IllegalStateException(
                    "Mutation counters not found for package: "
                            + packageName
            );
        }

        if ("KILLED".equals(status)) {
            packageCounters[0]++;
        }

        packageCounters[1]++;
    }



    private static Element getMutatedClass(Element mutation) {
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

    private static String getPackageName(String className) {
        int separator = className.lastIndexOf('.');

        if (separator <= 0 || separator == className.length() - 1) {
            throw new IllegalArgumentException(
                    "Invalid mutated class name: " + className
            );
        }

        return className.substring(0, separator);
    }

    private static boolean isViableUnkilledStatus(String status) {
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

    private static void generateBadge(
            String packageName,
            int percentage,
            int threshold
    ) throws IOException {

        String color = BadgePalette.colorFor(
                percentage,
                threshold,
                Math.max(0, threshold - 10)
        );

        BadgeSvgWriter.write(
                "mutation " + packageName,
                percentage + "%",
                color,
                OUTPUT_DIRECTORY.resolve(packageName + ".svg")
        );
    }
}


