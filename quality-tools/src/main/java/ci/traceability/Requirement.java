package ci.traceability;

/**
 * One requirement of the SRS.
 *
 * @param id requirement identifier, for example {@code REQ-010}
 * @param title short requirement title
 * @param epic epic the requirement belongs to
 * @param type requirement type (FR, NFR, BR, UI or DR)
 * @param priority requirement priority (High, Medium or Low)
 * @param source user requirement the item originates from
 */
public record Requirement(
        String id,
        String title,
        String epic,
        String type,
        String priority,
        String source
) {

    /** Rank of the High priority. */
    private static final int RANK_HIGH = 0;

    /** Rank of the Medium priority. */
    private static final int RANK_MEDIUM = 1;

    /** Rank of the Low priority. */
    private static final int RANK_LOW = 2;

    /** Rank of an unknown priority: sorts after all known ones. */
    public static final int RANK_UNKNOWN = 9;

    /**
     * Returns a sortable rank of the priority; a smaller value means
     * a more important requirement.
     *
     * @return rank of the priority, {@link #RANK_UNKNOWN} if not recognised
     */
    public int priorityRank() {
        return switch (priority) {
            case "High" -> RANK_HIGH;
            case "Medium" -> RANK_MEDIUM;
            case "Low" -> RANK_LOW;
            default -> RANK_UNKNOWN;
        };
    }
}
