package ci;

/**
 * Provides a shared color palette for generated quality badges.
 *
 * <p>Colors are inspired by the GitHub dark theme.</p>
 */
public final class BadgePalette {

    /** Color used for successful results. */
    public static final String GREEN = "#0e8a16";

    /** Color used for intermediate results. */
    public static final String YELLOW = "#D29922";

    /** Color used for low results. */
    public static final String RED = "#F85149";

    /** Color used for unavailable results. */
    public static final String GRAY = "#8B949E";

    /** Maximum possible percentage value. */
    private static final int MAX_PERCENTAGE = 100;

    /**
     * Prevents instantiation of this utility class.
     */
    private BadgePalette() {
        throw new IllegalStateException(
                "Utility class must not be instantiated"
        );
    }

    /**
     * Returns a color according to the measured percentage.
     *
     * @param percentage measured percentage
     * @param greenThreshold minimum percentage for green
     * @param yellowThreshold minimum percentage for yellow
     * @return corresponding hexadecimal color
     */
    public static String colorFor(
            final int percentage,
            final int greenThreshold,
            final int yellowThreshold
    ) {
        if (percentage < 0 || percentage > MAX_PERCENTAGE) {
            throw new IllegalArgumentException(
                    "Percentage must be between 0 and "
                            + MAX_PERCENTAGE
            );
        }

        if (yellowThreshold < 0
                || greenThreshold > MAX_PERCENTAGE
                || greenThreshold < yellowThreshold) {
            throw new IllegalArgumentException(
                    "Invalid color thresholds"
            );
        }

        if (percentage >= greenThreshold) {
            return GREEN;
        }

        if (percentage >= yellowThreshold) {
            return YELLOW;
        }

        return RED;
    }
}

