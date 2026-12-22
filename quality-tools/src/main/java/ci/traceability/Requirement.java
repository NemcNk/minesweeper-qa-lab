package ci.traceability;

import java.util.List;

/**
 * One requirement of the SRS.
 *
 * @param id requirement identifier, for example {@code REQ-010}
 * @param title short requirement title
 * @param epic epic the requirement belongs to
 * @param type requirement type (FR, NFR, BR, UI or DR)
 * @param priority requirement priority (High, Medium or Low)
 * @param source user requirement the item originates from
 * @param criteria numbers of the acceptance criteria
 */
public record Requirement(
        String id,
        String title,
        String epic,
        String type,
        String priority,
        String source,
        List<Integer> criteria
) {

    /** Rank of the High priority. */
    private static final int RANK_HIGH = 0;

    /** Rank of the Medium priority. */
    private static final int RANK_MEDIUM = 1;

    /** Rank of the Low priority. */
    private static final int RANK_LOW = 2;

    /** Rank of an unknown priority: sorts after all known ones. */
    public static final int RANK_UNKNOWN = 9;

    /** Keeps an immutable copy of the criteria. */
    public Requirement {
        criteria = List.copyOf(criteria);
    }

    /** Creates a requirement without acceptance criteria.
     *
     * @param id requirement ID
     * @param title requirement title
     * @param epic epic of the requirement
     * @param type requirement type
     * @param priority High, Medium or Low
     * @param source source user requirement
     */
    public Requirement(
            final String id,
            final String title,
            final String epic,
            final String type,
            final String priority,
            final String source
    ) {
        this(id, title, epic, type, priority, source, List.of());
    }

    /** Returns the sort order of the priority.
     *
     * @return 0 for High, 1 for Medium, 2 for Low, 9 otherwise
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
