package ci.traceability;

import java.util.List;

/** State of one acceptance criterion.
 *
 * @param requirement requirement that owns the criterion
 * @param number number of the criterion
 * @param tests tests labelled with the criterion
 * @param status coverage status
 * @param checks manual and exploratory checks of the criterion
 */
public record CriterionCoverage(
        Requirement requirement,
        int number,
        List<TestResult> tests,
        CoverageStatus status,
        List<ManualCriterion> checks
) {

    /** Keeps immutable copies of the lists. */
    public CriterionCoverage {
        tests = List.copyOf(tests);
        checks = List.copyOf(checks);
    }

    /** Returns the readable identifier.
     *
     * @return for example {@code REQ-005 AC-4}
     */
    public String id() {
        return requirement.id() + " AC-" + number;
    }

    /** Lists the check identifiers.
     *
     * @return comma-separated IDs, empty if there are none
     */
    public String checkIds() {
        return String.join(", ",
                checks.stream().map(ManualCriterion::checkId).toList());
    }
}
