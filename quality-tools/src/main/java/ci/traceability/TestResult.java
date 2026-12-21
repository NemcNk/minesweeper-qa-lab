package ci.traceability;

import java.util.List;

/**
 * One test taken from an Allure result file.
 *
 * @param name display name of the test
 * @param fullName class and method of the test
 * @param status Allure status (passed, failed, broken, skipped, unknown)
 * @param suite suite label, usually the test class
 * @param levels test levels taken from the tags, in a fixed order
 * @param requirements requirement IDs from the {@code tms} links
 * @param invalidLinks {@code tms} links that are not requirement IDs
 * @param stop stop time of the run in milliseconds
 */
public record TestResult(
        String name,
        String fullName,
        String status,
        String suite,
        List<String> levels,
        List<String> requirements,
        List<String> invalidLinks,
        long stop
) {

    /** Test levels recognised from the tags, in the display order. */
    public static final List<String> LEVELS = List.of(
            "Unit", "Integration", "Property", "UI",
            "Smoke", "E2E", "Regression"
    );

    /**
     * Creates a test result with immutable copies of all lists.
     *
     * @param name display name of the test
     * @param fullName class and method of the test
     * @param status Allure status
     * @param suite suite label
     * @param levels test levels
     * @param requirements requirement IDs
     * @param invalidLinks {@code tms} links that are not requirement IDs
     * @param stop stop time of the run in milliseconds
     */
    public TestResult {
        levels = List.copyOf(levels);
        requirements = List.copyOf(requirements);
        invalidLinks = List.copyOf(invalidLinks);
    }

    /**
     * Tells whether the test is red.
     *
     * @return {@code true} for failed and broken tests
     */
    public boolean isRed() {
        return "failed".equals(status) || "broken".equals(status);
    }

    /**
     * Tells whether the test is green.
     *
     * @return {@code true} for passed tests
     */
    public boolean isGreen() {
        return "passed".equals(status);
    }
}
