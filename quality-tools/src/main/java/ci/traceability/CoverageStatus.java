package ci.traceability;

/**
 * Verification status of one requirement.
 */
public enum CoverageStatus {

    /** All linked tests passed. */
    PASSED("Passed"),

    /** At least one linked test failed or is broken. */
    FAILED("Failed"),

    /** Tests are linked, but all of them were skipped. */
    SKIPPED("Skipped"),

    /** No automated test; the requirement is verified manually. */
    MANUAL("Manual"),

    /** No test and no manual verification. */
    NO_TESTS("No tests");

    /** Text shown in the reports. */
    private final String label;

    /**
     * Creates a status.
     *
     * @param label text shown in the reports
     */
    CoverageStatus(final String label) {
        this.label = label;
    }

    /**
     * Returns the text shown in the reports.
     *
     * @return display label
     */
    public String label() {
        return label;
    }
}
