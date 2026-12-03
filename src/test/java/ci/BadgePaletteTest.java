package ci;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit tests for {@link BadgePalette}.
 *
 * <p>Verifies color selection, threshold boundaries
 * and validation of percentage and threshold values.
 */
@Epic("QA Infrastructure")
@Feature("Badge Generation")
@Severity(SeverityLevel.CRITICAL)
@Tag("Unit")
class BadgePaletteTest {

    /** Verifies that the green color is returned
     * when the percentage reaches the green threshold.*/
    @Test
    @Story("Color selection")
    @org.junit.jupiter.api.DisplayName(
            "Should return green at the green threshold"
    )
    @Description(
            "Verifies that a percentage equal to the green threshold "
                    + "returns the GREEN color."
    )
    void shouldReturnGreenAtGreenThreshold() {
        assertThat(BadgePalette.colorFor(90, 90, 70))
                .isEqualTo(BadgePalette.GREEN);
    }

    /** Verifies that the green color is returned
     * when the percentage exceeds the green threshold.*/
    @Test
    @Story("Color selection")
    @org.junit.jupiter.api.DisplayName(
            "Should return green above the green threshold"
    )
    @Description(
            "Verifies that percentages above the green threshold "
                    + "are classified as GREEN."
    )
    void shouldReturnGreenAboveGreenThreshold() {
        assertThat(BadgePalette.colorFor(100, 90, 70))
                .isEqualTo(BadgePalette.GREEN);
    }

    /** Verifies that the yellow color is returned
     * when the percentage equals the yellow threshold.*/
    @Test
    @Story("Color selection")
    @org.junit.jupiter.api.DisplayName(
            "Should return yellow at the yellow threshold"
    )
    @Description(
            "Verifies that a percentage equal to the yellow threshold "
                    + "returns the YELLOW color."
    )
    void shouldReturnYellowAtYellowThreshold() {
        assertThat(BadgePalette.colorFor(70, 90, 70))
                .isEqualTo(BadgePalette.YELLOW);
    }

    /** Verifies that the yellow color is returned
     * between the yellow and green thresholds.*/
    @Test
    @Story("Color selection")
    @org.junit.jupiter.api.DisplayName(
            "Should return yellow between thresholds"
    )
    @Description(
            "Verifies that percentages between the yellow and green "
                    + "thresholds are classified as YELLOW."
    )
    void shouldReturnYellowBetweenThresholds() {
        assertThat(BadgePalette.colorFor(80, 90, 70))
                .isEqualTo(BadgePalette.YELLOW);
    }

    /** Verifies that the red color is returned
     * below the yellow threshold.*/
    @Test
    @Story("Color selection")
    @org.junit.jupiter.api.DisplayName(
            "Should return red below the yellow threshold"
    )
    @Description(
            "Verifies that percentages below the yellow threshold "
                    + "are classified as RED."
    )
    void shouldReturnRedBelowYellowThreshold() {
        assertThat(BadgePalette.colorFor(69, 90, 70))
                .isEqualTo(BadgePalette.RED);
    }

    /** Verifies that zero percent is accepted.*/
    @Test
    @Story("Boundary validation")
    @org.junit.jupiter.api.DisplayName(
            "Should accept zero percent"
    )
    @Description(
            "Verifies that zero is a valid percentage "
                    + "and returns the appropriate color."
    )
    void shouldAcceptZeroPercent() {
        assertThat(BadgePalette.colorFor(0, 90, 70))
                .isEqualTo(BadgePalette.RED);
    }

    /** Verifies that one hundred percent is accepted.*/
    @Test
    @Story("Boundary validation")
    @org.junit.jupiter.api.DisplayName(
            "Should accept one hundred percent"
    )
    @Description(
            "Verifies that one hundred is a valid percentage "
                    + "and returns the GREEN color."
    )
    void shouldAcceptOneHundredPercent() {
        assertThat(BadgePalette.colorFor(100, 90, 70))
                .isEqualTo(BadgePalette.GREEN);
    }

    /** Verifies that equal green and yellow thresholds are accepted.*/
    @Test
    @Story("Threshold validation")
    @org.junit.jupiter.api.DisplayName(
            "Should accept equal thresholds"
    )
    @Description(
            "Verifies that equal green and yellow thresholds "
                    + "represent a valid threshold configuration."
    )
    void shouldAcceptEqualThresholds() {
        assertThat(BadgePalette.colorFor(80, 80, 80))
                .isEqualTo(BadgePalette.GREEN);

        assertThat(BadgePalette.colorFor(79, 80, 80))
                .isEqualTo(BadgePalette.RED);
    }

    /** Verifies that negative percentages are rejected.*/
    @Test
    @Story("Input validation")
    @org.junit.jupiter.api.DisplayName(
            "Should reject negative percentages"
    )
    @Description(
            "Verifies that percentages below zero "
                    + "cause an IllegalArgumentException."
    )
    void shouldRejectNegativePercentage() {
        assertThatThrownBy(
                () -> BadgePalette.colorFor(-1, 90, 70)
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Percentage must be between 0 and 100");
    }

    /** Verifies that percentages above one hundred are rejected.*/
    @Test
    @Story("Input validation")
    @org.junit.jupiter.api.DisplayName(
            "Should reject percentages above one hundred"
    )
    @Description(
            "Verifies that percentages above one hundred "
                    + "cause an IllegalArgumentException."
    )
    void shouldRejectPercentageAboveOneHundred() {
        assertThatThrownBy(
                () -> BadgePalette.colorFor(101, 90, 70)
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Percentage must be between 0 and 100");
    }

    /** Verifies that negative yellow thresholds are rejected.*/
    @Test
    @Story("Threshold validation")
    @org.junit.jupiter.api.DisplayName(
            "Should reject negative yellow thresholds"
    )
    @Description(
            "Verifies that a negative yellow threshold "
                    + "is considered an invalid configuration."
    )
    void shouldRejectNegativeYellowThreshold() {
        assertThatThrownBy(
                () -> BadgePalette.colorFor(50, 90, -1)
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid color thresholds");
    }

    /** Verifies that yellow thresholds above one hundred are rejected.*/
    @Test
    @Story("Threshold validation")
    @org.junit.jupiter.api.DisplayName(
            "Should reject yellow thresholds above one hundred"
    )
    @Description(
            "Verifies that a yellow threshold above one hundred "
                    + "is considered an invalid configuration."
    )
    void shouldRejectYellowThresholdAboveOneHundred() {
        assertThatThrownBy(
                () -> BadgePalette.colorFor(50, 90, 101)
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid color thresholds");
    }

    /** Verifies that negative green thresholds are rejected.*/
    @Test
    @Story("Threshold validation")
    @org.junit.jupiter.api.DisplayName(
            "Should reject negative green thresholds"
    )
    @Description(
            "Verifies that a negative green threshold "
                    + "is considered an invalid configuration."
    )
    void shouldRejectNegativeGreenThreshold() {
        assertThatThrownBy(
                () -> BadgePalette.colorFor(50, -1, 0)
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid color thresholds");
    }

    /** Verifies that green thresholds above one hundred are rejected.*/
    @Test
    @Story("Threshold validation")
    @org.junit.jupiter.api.DisplayName(
            "Should reject green thresholds above one hundred"
    )
    @Description(
            "Verifies that a green threshold above one hundred "
                    + "is considered an invalid configuration."
    )
    void shouldRejectGreenThresholdAboveOneHundred() {
        assertThatThrownBy(
                () -> BadgePalette.colorFor(50, 101, 70)
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid color thresholds");
    }

    /** Verifies that green thresholds below yellow thresholds are rejected.*/
    @Test
    @Story("Threshold validation")
    @org.junit.jupiter.api.DisplayName(
            "Should reject green thresholds below yellow thresholds"
    )
    @Description(
            "Verifies that the green threshold cannot be lower "
                    + "than the yellow threshold."
    )
    void shouldRejectGreenThresholdBelowYellowThreshold() {
        assertThatThrownBy(
                () -> BadgePalette.colorFor(50, 60, 70)
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid color thresholds");
    }

    /** Verifies that the utility class cannot be instantiated.
     *
     * @throws Exception if reflection fails
     */
    @Test
    @Story("Utility class validation")
    @org.junit.jupiter.api.DisplayName(
            "Should prevent utility class instantiation"
    )
    @Description(
            "Verifies that the private constructor throws "
                    + "IllegalStateException when invoked."
    )
    void shouldPreventInstantiation() throws Exception {

        var constructor = BadgePalette.class.getDeclaredConstructor();

        constructor.setAccessible(true);

        assertThatThrownBy(constructor::newInstance)
                .isInstanceOf(java.lang.reflect.InvocationTargetException.class)
                .hasCauseInstanceOf(IllegalStateException.class)
                .cause()
                .hasMessage("Utility class must not be instantiated");
    }
}
