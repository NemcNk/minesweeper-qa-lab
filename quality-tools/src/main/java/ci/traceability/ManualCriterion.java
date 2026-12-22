package ci.traceability;

/** One row of the list of manual checks: {@code REQ/AC -> TC ID}.
 *
 * @param requirement requirement ID
 * @param number number of the acceptance criterion
 * @param checkId test case ({@code TC-...}) or session ({@code ETR-...})
 * @param kind {@code Only manual} or {@code Supplement}
 * @param reason why a manual check is needed
 */
public record ManualCriterion(
        String requirement,
        int number,
        String checkId,
        String kind,
        String reason
) {

    /** Tells whether the check is a test case.
     *
     * <p>An exploratory session alone never verifies a criterion.
     *
     * @return {@code true} for a {@code TC-} identifier
     */
    public boolean isTestCase() {
        return checkId.startsWith("TC-");
    }

    /** Returns the key of the criterion.
     *
     * @return for example {@code REQ-005/AC-4}
     */
    public String key() {
        return requirement + "/AC-" + number;
    }
}
