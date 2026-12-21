package ci.traceability;

import java.util.List;

/**
 * Verification state of one requirement.
 *
 * @param requirement the requirement
 * @param tests tests linked to the requirement
 * @param passed number of passed tests
 * @param failed number of failed and broken tests
 * @param skipped number of tests that neither passed nor failed
 * @param status verification status
 * @param levels test levels of the linked tests
 * @param manualNote explanation of the manual verification, may be empty
 */
public record RequirementCoverage(
        Requirement requirement,
        List<TestResult> tests,
        int passed,
        int failed,
        int skipped,
        CoverageStatus status,
        List<String> levels,
        String manualNote
) {

    /**
     * Creates a coverage entry with immutable copies of all lists.
     *
     * @param requirement the requirement
     * @param tests tests linked to the requirement
     * @param passed number of passed tests
     * @param failed number of failed and broken tests
     * @param skipped number of skipped tests
     * @param status verification status
     * @param levels test levels of the linked tests
     * @param manualNote explanation of the manual verification
     */
    public RequirementCoverage {
        tests = List.copyOf(tests);
        levels = List.copyOf(levels);
    }

    /**
     * Returns the number of linked tests.
     *
     * @return number of tests
     */
    public int total() {
        return tests.size();
    }
}
