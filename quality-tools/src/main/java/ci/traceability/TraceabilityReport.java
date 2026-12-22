package ci.traceability;

import java.util.List;
import java.util.Map;

/**
 * Result of matching the requirements with the tests.
 *
 * @param rows state of every requirement, in the order of the SRS
 * @param unknown tests that point to requirements missing from the SRS,
 *                grouped by requirement ID
 * @param untraced tests without any requirement link
 * @param tests all tests of the run
 * @param criteria state of every acceptance criterion
 * @param labelProblems wrong criteria labels and manual list rows
 */
public record TraceabilityReport(
        List<RequirementCoverage> rows,
        Map<String, List<String>> unknown,
        List<TestResult> untraced,
        List<TestResult> tests,
        List<CriterionCoverage> criteria,
        List<String> labelProblems
) {

    /**
     * Creates a report with immutable copies of all collections.
     *
     * @param rows state of every requirement
     * @param unknown tests pointing to unknown requirements
     * @param untraced tests without a requirement link
     * @param tests all tests of the run
     */
    public TraceabilityReport {
        rows = List.copyOf(rows);
        unknown = Map.copyOf(unknown);
        untraced = List.copyOf(untraced);
        tests = List.copyOf(tests);
        criteria = List.copyOf(criteria);
        labelProblems = List.copyOf(labelProblems);
    }

    /** Creates a report without acceptance criteria.
     *
     * @param rows state of every requirement
     * @param unknown tests pointing to unknown requirements
     * @param untraced tests without a requirement link
     * @param tests all tests of the run
     */
    public TraceabilityReport(
            final List<RequirementCoverage> rows,
            final Map<String, List<String>> unknown,
            final List<TestResult> untraced,
            final List<TestResult> tests
    ) {
        this(rows, unknown, untraced, tests, List.of(), List.of());
    }

    /** Counts the acceptance criteria with a given status.
     *
     * @param status status to count
     * @return number of criteria
     */
    public long countCriteria(final CoverageStatus status) {
        return criteria.stream().filter(c -> c.status() == status).count();
    }

    /**
     * Counts the requirements with a given status.
     *
     * @param status status to count
     * @return number of requirements
     */
    public long count(final CoverageStatus status) {
        return rows.stream().filter(r -> r.status() == status).count();
    }

    /**
     * Returns the requirements that have no automated test.
     *
     * @return requirements with status No tests or Manual
     */
    public List<RequirementCoverage> withoutAutomatedTests() {
        return rows.stream()
                .filter(r -> r.status() == CoverageStatus.NO_TESTS
                        || r.status() == CoverageStatus.MANUAL)
                .toList();
    }
}
